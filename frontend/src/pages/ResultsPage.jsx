import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { ChevronLeft, Brain, Briefcase, Code, FileSearch, CheckCircle2, AlertTriangle, XCircle } from 'lucide-react';
import { resumeService } from '../services/api';
import './ResultsPage.css';

const ResultsPage = () => {
  const { id } = useParams();
  const [resume, setResume] = useState(null);
  const [score, setScore] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let interval;
    const fetchData = async () => {
      try {
        const resumeData = await resumeService.getResumeById(id);
        setResume(resumeData);
        
        if (resumeData.score) {
          setScore(resumeData.score);
          setLoading(false);
          if (interval) clearInterval(interval);
        } else {
          // If not scored yet, fetch score specifically or poll
          try {
            const scoreData = await resumeService.getScore(id);
            setScore(scoreData);
            setLoading(false);
            if (interval) clearInterval(interval);
          } catch (err) {
            // Not ready yet, will retry via interval
            console.log("Score not ready yet, polling...");
          }
        }
      } catch (err) {
        setError('Failed to fetch resume details. It may not exist.');
        setLoading(false);
        if (interval) clearInterval(interval);
      }
    };

    fetchData();
    
    // Poll every 2 seconds if still loading
    if (loading) {
      interval = setInterval(fetchData, 2000);
    }

    return () => {
      if (interval) clearInterval(interval);
    };
  }, [id, loading]);

  const getScoreColor = (value) => {
    if (value >= 80) return '#10b981'; // success
    if (value >= 60) return '#3b82f6'; // blue
    if (value >= 40) return '#f59e0b'; // warning
    return '#ef4444'; // error
  };

  const ScoreCircle = ({ label, value, icon: Icon }) => (
    <div className="score-circle-container">
      <div className="score-circle" style={{ '--progress': `${value}%`, '--color': getScoreColor(value) }}>
        <div className="score-circle-inner">
          <Icon size={24} style={{ color: getScoreColor(value), marginBottom: '0.25rem' }} />
          <span className="score-value">{Math.round(value)}</span>
        </div>
      </div>
      <p className="score-label">{label}</p>
    </div>
  );

  const RecommendationBanner = ({ recommendation }) => {
    const config = {
      'STRONG_YES': { icon: CheckCircle2, class: 'bg-success', text: 'Strong Hire' },
      'YES': { icon: CheckCircle2, class: 'bg-primary', text: 'Hire' },
      'MAYBE': { icon: AlertTriangle, class: 'bg-warning', text: 'Consider' },
      'NO': { icon: XCircle, class: 'bg-error', text: 'Do Not Hire' },
    };

    const rec = config[recommendation] || config['MAYBE'];
    const Icon = rec.icon;

    return (
      <div className={`recommendation-banner ${rec.class}`}>
        <Icon size={32} />
        <div>
          <p className="rec-subtitle">AI Recommendation</p>
          <h2 className="rec-title">{rec.text}</h2>
        </div>
      </div>
    );
  };

  if (loading) {
    return (
      <div className="container flex-center" style={{ minHeight: '60vh', display: 'flex', flexDirection: 'column', gap: '1rem', justifyContent: 'center', alignItems: 'center' }}>
        <div className="spinner"></div>
        <p className="text-muted">AI is analyzing the resume...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container text-center py-4">
        <p className="error-message justify-center">{error}</p>
        <Link to="/" className="btn btn-primary mt-4">Go Back</Link>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="results-header">
        <Link to="/dashboard" className="back-link">
          <ChevronLeft size={20} /> Back to Dashboard
        </Link>
      </div>

      <div className="results-grid">
        {/* Left Column - Candidate Profile */}
        <div className="profile-column">
          <div className="glass-panel profile-card">
            <div className="profile-header">
              <div className="profile-avatar">{resume.candidateName.charAt(0)}</div>
              <div>
                <h1 className="profile-name">{resume.candidateName}</h1>
                <p className="profile-title">{resume.jobTitle}</p>
              </div>
            </div>
            
            <div className="profile-details">
              <div className="detail-item">
                <span className="detail-label">Email</span>
                <span className="detail-value">{resume.email}</span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Experience</span>
                <span className="detail-value">{resume.experienceYears} Years</span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Status</span>
                <span className="detail-value"><span className="badge badge-yes">Scored</span></span>
              </div>
              <div className="detail-item">
                <span className="detail-label">Extracted Skills</span>
                <div className="skills-tags">
                  {resume.skills.split(',').map((skill, index) => (
                    <span key={index} className="skill-tag">{skill.trim()}</span>
                  ))}
                </div>
              </div>
            </div>
          </div>

          <div className="glass-panel resume-preview">
            <h3>Resume Excerpt</h3>
            <div className="resume-text">
              {resume.resumeText.substring(0, 500)}...
            </div>
          </div>
        </div>

        {/* Right Column - AI Analysis */}
        <div className="analysis-column">
          {score && <RecommendationBanner recommendation={score.recommendation} />}

          <div className="glass-panel score-card mt-4">
            <div className="score-header">
              <Brain size={24} className="text-primary" />
              <h3>AI Analysis Breakdown</h3>
            </div>

            <div className="overall-score-container">
              <div className="overall-score-text">
                <span className="overall-label">Overall Match</span>
                <span className="overall-number">{score.overallScore}</span>
              </div>
              <div className="progress-bar-bg">
                <div 
                  className="progress-bar-fill" 
                  style={{ 
                    width: `${score.overallScore}%`,
                    background: getScoreColor(score.overallScore)
                  }}
                ></div>
              </div>
            </div>

            <div className="score-circles-grid">
              <ScoreCircle 
                label="Skill Match" 
                value={score.skillMatchScore} 
                icon={Code} 
              />
              <ScoreCircle 
                label="Experience Level" 
                value={score.experienceScore} 
                icon={Briefcase} 
              />
              <ScoreCircle 
                label="Keyword Density" 
                value={score.keywordScore} 
                icon={FileSearch} 
              />
            </div>

            <div className="analysis-notes">
              <h4>Insights</h4>
              <ul>
                <li>The candidate has a <strong>{score.skillMatchScore}%</strong> match with the required skills for this role.</li>
                <li>With <strong>{resume.experienceYears} years</strong> of experience, they score {score.experienceScore}/100 on the seniority scale.</li>
                <li>The resume text {score.keywordScore > 50 ? 'shows strong usage' : 'could use more inclusion'} of technical keywords associated with this domain.</li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ResultsPage;
