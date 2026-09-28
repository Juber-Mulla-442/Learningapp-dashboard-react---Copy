import React, { createContext, useContext, useEffect, useState } from 'react';
import { AUTH_TOKEN_KEY } from '../api/apiClient';
import * as authApi from '../api/authApi';

export const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
    const [token, setToken] = useState(() => window.sessionStorage.getItem(AUTH_TOKEN_KEY));
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        let active = true;
        if (!token) {
            setLoading(false);
            return () => { active = false; };
        }

        authApi.getCurrentUser()
            .then((currentUser) => {
                if (active) setUser(currentUser);
            })
            .catch(() => {
                window.sessionStorage.removeItem(AUTH_TOKEN_KEY);
                if (active) {
                    setToken(null);
                    setUser(null);
                }
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => { active = false; };
    }, []);

    const saveAuthentication = async (authResponse) => {
        if (!authResponse?.token) {
            throw new Error('The server did not return an authentication token.');
        }
        window.sessionStorage.setItem(AUTH_TOKEN_KEY, authResponse.token);
        setToken(authResponse.token);
        const currentUser = await authApi.getCurrentUser();
        setUser(currentUser);
        return currentUser;
    };

    const login = async (credentials) => {
        setLoading(true);
        try {
            return await saveAuthentication(await authApi.login(credentials));
        } catch (error) {
            window.sessionStorage.removeItem(AUTH_TOKEN_KEY);
            setToken(null);
            setUser(null);
            throw error;
        } finally {
            setLoading(false);
        }
    };

    const register = async (registrationData) => {
        setLoading(true);
        try {
            return await saveAuthentication(await authApi.register(registrationData));
        } catch (error) {
            window.sessionStorage.removeItem(AUTH_TOKEN_KEY);
            setToken(null);
            setUser(null);
            throw error;
        } finally {
            setLoading(false);
        }
    };

    const logout = () => {
        window.sessionStorage.removeItem(AUTH_TOKEN_KEY);
        setToken(null);
        setUser(null);
        setLoading(false);
    };

    useEffect(() => {
        const handleUnauthorized = () => logout();
        window.addEventListener('learningapp:unauthorized', handleUnauthorized);
        return () => window.removeEventListener('learningapp:unauthorized', handleUnauthorized);
    }, []);

    const value = {
        user,
        token,
        role: user?.role || null,
        loading,
        isAuthenticated: Boolean(token && user),
        login,
        register,
        logout,
    };

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) throw new Error('useAuth must be used within an AuthProvider.');
    return context;
};