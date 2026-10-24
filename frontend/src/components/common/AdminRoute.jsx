import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const AdminRoute = ({ children }) => {
    const { role, loading } = useAuth();

    if (loading) return <main className="auth-loading" id="main-content" aria-live="polite">Checking your session…</main>;
    if (role !== 'ADMIN') return <Navigate to="/dashboard" replace />;
    return children;
};

export default AdminRoute;