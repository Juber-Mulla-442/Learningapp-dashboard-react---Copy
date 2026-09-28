import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

const Navbar = () => {
    const { isAuthenticated, role, logout } = useAuth();
    const location = useLocation();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login', { replace: true });
    };

    return (
        <nav className="app-navigation" aria-label="Main navigation">
            <span className="app-brand">Darul Ilm</span>
            <div className="app-navigation-links">
                {isAuthenticated ? (
                    <>
                        <Link to="/dashboard" aria-current={location.pathname === '/dashboard' ? 'page' : undefined}>Dashboard</Link>
                        <Link to="/courses" aria-current={location.pathname === '/courses' ? 'page' : undefined}>Courses</Link>
                        <Link to="/profile" aria-current={location.pathname === '/profile' ? 'page' : undefined}>Profile</Link>
                        <span className="app-role">{role}</span>
                        <button type="button" onClick={handleLogout}>Logout</button>
                    </>
                ) : (
                    <>
                        <Link to="/" aria-current={location.pathname === '/' ? 'page' : undefined}>Home</Link>
                        <Link to="/about" aria-current={location.pathname === '/about' ? 'page' : undefined}>About</Link>
                        <Link to="/login" aria-current={location.pathname === '/login' ? 'page' : undefined}>Login</Link>
                        <Link to="/register" aria-current={location.pathname === '/register' ? 'page' : undefined}>Register</Link>
                    </>
                )}
            </div>
        </nav>
    );
};

export default Navbar;