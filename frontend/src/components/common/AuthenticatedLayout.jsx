import React from 'react';
import ProtectedRoute from './ProtectedRoute';
import BottomNavigation from './BottomNavigation';

const AuthenticatedLayout = ({ children }) => (
    <ProtectedRoute>
        <div className="authenticated-layout">
            {children}
            <BottomNavigation />
        </div>
    </ProtectedRoute>
);

export default AuthenticatedLayout;