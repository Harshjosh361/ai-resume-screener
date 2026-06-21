import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { BrainCircuit, Upload, LayoutDashboard } from 'lucide-react';
import './Layout.css';

const Layout = ({ children }) => {
  const location = useLocation();

  return (
    <>
      <header className="navbar">
        <div className="container nav-container">
          <Link to="/" className="nav-brand">
            <BrainCircuit className="nav-logo" size={28} />
            <span className="nav-title">NextGen <span className="text-gradient">Screening</span></span>
          </Link>
          <nav className="nav-links">
            <Link to="/" className={`nav-link ${location.pathname === '/' ? 'active' : ''}`}>
              <Upload size={18} />
              Upload Resume
            </Link>
            <Link to="/dashboard" className={`nav-link ${location.pathname === '/dashboard' ? 'active' : ''}`}>
              <LayoutDashboard size={18} />
              Dashboard
            </Link>
          </nav>
        </div>
      </header>
      <main className="page-wrapper animate-fade-in">
        {children}
      </main>
    </>
  );
};

export default Layout;
