import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Users, Target, Activity, FileText, ChevronRight } from 'lucide-react';
import { resumeService } from '../services/api';
import './DashboardPage.css';

const DashboardPage = () => {
  const [metrics, setMetrics] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [metricsData, resumesData] = await Promise.all([
          resumeService.getAnalytics(),
          resumeService.getAllResumes()
        ]);
        
        setMetrics(metricsData);
        // Sort resumes by newest first
        setResumes(resumesData.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)));
      } catch (err) {
        console.error("Failed to fetch dashboard data:", err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const getRecommendationBadge = (recommendation) => {
    const format = recommendation?.toLowerCase().replace('_', '-') || 'maybe';
    const text = recommendation?.replace('_', ' ') || 'PENDING';
    return <span className={`badge badge-${format}`}>{text}</span>;
  };

  if (loading) {
    return (
      <div className="container flex-center" style={{ minHeight: '60vh', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="dashboard-header">
        <h2>Recruitment <span className="text-gradient">Analytics</span></h2>
      </div>

      <div className="grid-stats mb-4">
        <div className="glass-panel stat-card">
          <div className="stat-icon-wrapper blue">
            <Users size={24} />
          </div>
          <div className="stat-content">
            <p className="stat-label">Total Resumes</p>
            <h3 className="stat-value">{metrics?.totalResumesProcessed || 0}</h3>
          </div>
        </div>
        
        <div className="glass-panel stat-card">
          <div className="stat-icon-wrapper green">
            <Target size={24} />
          </div>
          <div className="stat-content">
            <p className="stat-label">Avg AI Score</p>
            <h3 className="stat-value">{metrics?.avgScore || 0}<span className="text-muted text-sm">/100</span></h3>
          </div>
        </div>

        <div className="glass-panel stat-card">
          <div className="stat-icon-wrapper purple">
            <Activity size={24} />
          </div>
          <div className="stat-content">
            <p className="stat-label">Top Skill Matched</p>
            <h3 className="stat-value">{metrics?.topSkill || 'N/A'}</h3>
          </div>
        </div>

        <div className="glass-panel stat-card">
          <div className="stat-icon-wrapper orange">
            <FileText size={24} />
          </div>
          <div className="stat-content">
            <p className="stat-label">Processed Today</p>
            <h3 className="stat-value">{metrics?.resumesToday || 0}</h3>
          </div>
        </div>
      </div>

      <div className="dashboard-section">
        <h3>Recent Candidates</h3>
        
        <div className="glass-panel table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Candidate</th>
                <th>Role</th>
                <th>Experience</th>
                <th>AI Score</th>
                <th>Recommendation</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {resumes.length === 0 ? (
                <tr>
                  <td colSpan="6" className="text-center text-muted py-4">No resumes processed yet.</td>
                </tr>
              ) : (
                resumes.map(resume => (
                  <tr key={resume.id}>
                    <td>
                      <div className="user-info">
                        <div className="user-avatar">{resume.candidateName.charAt(0)}</div>
                        <div>
                          <p className="user-name">{resume.candidateName}</p>
                          <p className="user-email">{resume.email}</p>
                        </div>
                      </div>
                    </td>
                    <td>{resume.jobTitle}</td>
                    <td>{resume.experienceYears} yrs</td>
                    <td>
                      {resume.score ? (
                        <div className="score-display">
                          <span className="score-number">{resume.score.overallScore}</span>
                        </div>
                      ) : (
                        <span className="text-muted">Processing...</span>
                      )}
                    </td>
                    <td>
                      {resume.score ? getRecommendationBadge(resume.score.recommendation) : <span className="badge badge-maybe">PROCESSING</span>}
                    </td>
                    <td>
                      <Link to={`/results/${resume.id}`} className="btn btn-secondary btn-sm action-btn">
                        View <ChevronRight size={16} />
                      </Link>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
