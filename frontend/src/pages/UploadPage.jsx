import React, { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { UploadCloud, FileText, CheckCircle, AlertCircle, Loader2, BrainCircuit } from 'lucide-react';
import { resumeService } from '../services/api';
import './UploadPage.css';

const UploadPage = () => {
  const navigate = useNavigate();
  const fileInputRef = useRef(null);
  
  const [file, setFile] = useState(null);
  const [dragActive, setDragActive] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');
  
  const [formData, setFormData] = useState({
    candidateName: '',
    email: '',
    jobTitle: '',
    skills: '',
    experienceYears: ''
  });

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      handleFileSelection(e.dataTransfer.files[0]);
    }
  };

  const handleChange = (e) => {
    e.preventDefault();
    if (e.target.files && e.target.files[0]) {
      handleFileSelection(e.target.files[0]);
    }
  };

  const handleFileSelection = (selectedFile) => {
    setError('');
    if (selectedFile.type !== 'application/pdf') {
      setError('Please upload a PDF file.');
      return;
    }
    if (selectedFile.size > 20 * 1024 * 1024) {
      setError('File size must be less than 20MB.');
      return;
    }
    setFile(selectedFile);
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!file) {
      setError('Please select a resume file.');
      return;
    }

    setIsLoading(true);
    setError('');

    try {
      const submitData = new FormData();
      submitData.append('file', file);
      submitData.append('candidateName', formData.candidateName);
      submitData.append('email', formData.email);
      submitData.append('jobTitle', formData.jobTitle);
      submitData.append('skills', formData.skills);
      submitData.append('experienceYears', formData.experienceYears);

      const response = await resumeService.uploadPdf(submitData);
      
      // Navigate to results after a short delay to allow Kafka processing
      setTimeout(() => {
        navigate(`/results/${response.resumeId}`);
      }, 2000);

    } catch (err) {
      console.error('Upload failed:', err);
      setError(err.response?.data?.message || err.message || 'An error occurred during upload.');
      setIsLoading(false);
    }
  };

  return (
    <div className="container">
      <div className="upload-header">
        <h1>AI-Powered <span className="text-gradient">Resume Screening</span></h1>
        <p className="subtitle">Upload your PDF resume to receive instant, intelligent feedback on your profile matching.</p>
      </div>

      <div className="upload-content">
        <form className="glass-panel upload-form" onSubmit={handleSubmit}>
          
          <div className="form-grid">
            <div className="input-group">
              <label className="input-label">Full Name</label>
              <input type="text" name="candidateName" value={formData.candidateName} onChange={handleInputChange} className="input-field" placeholder="Jane Doe" required />
            </div>
            
            <div className="input-group">
              <label className="input-label">Email Address</label>
              <input type="email" name="email" value={formData.email} onChange={handleInputChange} className="input-field" placeholder="jane@example.com" required />
            </div>

            <div className="input-group">
              <label className="input-label">Target Job Title</label>
              <input type="text" name="jobTitle" value={formData.jobTitle} onChange={handleInputChange} className="input-field" placeholder="Senior Backend Developer" required />
            </div>

            <div className="input-group">
              <label className="input-label">Years of Experience</label>
              <input type="number" name="experienceYears" value={formData.experienceYears} onChange={handleInputChange} className="input-field" min="0" placeholder="5" required />
            </div>
          </div>

          <div className="input-group full-width">
            <label className="input-label">Core Skills (comma separated)</label>
            <input type="text" name="skills" value={formData.skills} onChange={handleInputChange} className="input-field" placeholder="Java, Spring Boot, PostgreSQL, Kafka..." required />
          </div>

          <div className="input-group full-width">
            <label className="input-label">Resume Document (PDF)</label>
            <div 
              className={`upload-zone ${dragActive ? 'drag-active' : ''}`}
              onDragEnter={handleDrag}
              onDragLeave={handleDrag}
              onDragOver={handleDrag}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current.click()}
            >
              <input
                ref={fileInputRef}
                type="file"
                accept=".pdf"
                onChange={handleChange}
                style={{ display: 'none' }}
              />
              
              {!file ? (
                <div className="upload-prompt">
                  <UploadCloud size={48} className="upload-icon" />
                  <p><strong>Click to upload</strong> or drag and drop</p>
                  <p className="upload-hint">PDF up to 20MB</p>
                </div>
              ) : (
                <div className="file-selected">
                  <FileText size={32} className="file-icon" />
                  <div className="file-info">
                    <p className="file-name">{file.name}</p>
                    <p className="file-size">{(file.size / (1024 * 1024)).toFixed(2)} MB</p>
                  </div>
                  <CheckCircle size={24} className="success-icon" />
                </div>
              )}
            </div>
          </div>

          {error && (
            <div className="error-message">
              <AlertCircle size={18} />
              <span>{error}</span>
            </div>
          )}

          <div className="form-actions">
            <button 
              type="submit" 
              className="btn btn-primary submit-btn" 
              disabled={isLoading || !file}
            >
              {isLoading ? (
                <>
                  <Loader2 className="spin" size={20} />
                  Analyzing Resume...
                </>
              ) : (
                <>
                  Analyze Resume
                  <BrainCircuit size={20} />
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default UploadPage;
