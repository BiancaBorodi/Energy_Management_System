import React, { createContext, useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import * as api from '../services/api';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [token, setToken] = useState(localStorage.getItem('token'));
    const navigate = useNavigate();

    useEffect(() => {
        if (token) {
            const storedUser = localStorage.getItem('user');
            if (storedUser) {
                setUser(JSON.parse(storedUser));
            }
        }
    }, [token]);

    const login = async (username, password) => {
        try {
            const response = await api.login(username, password);

            console.log("LOGIN RESPONSE:", response.data);

            const { token, role, username: loggedInUsername, id, userId } = response.data;

            const finalId = id || userId;

            if (!finalId) {
                console.error("CRITICAL: Backend did not return a User ID!");
            }

            const userData = {
                username: loggedInUsername,
                role,
                id: finalId
            };

            setUser(userData);
            setToken(token);

            localStorage.setItem('token', token);
            localStorage.setItem('user', JSON.stringify(userData));

            if (role === 'ROLE_ADMIN') {
                navigate('/admin');
            } else if (role === 'ROLE_CLIENT') {
                navigate('/client');
            }

        } catch (error) {
            console.error("Login failed:", error);
            alert("Login failed!");
        }
    };

    const logout = () => {
        setUser(null);
        setToken(null);

        localStorage.removeItem('token');
        localStorage.removeItem('user');

        navigate('/login');
    };

    return (
        <AuthContext.Provider value={{ user, token, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

export default AuthContext;