import React, { useContext } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import AuthContext from './context/AuthContext';

import LoginPage from './pages/LoginPage';
import AdminDashboard from './pages/AdminDashboard';
import ClientDashboard from './pages/ClientDashboard';
import './styles/App.css';

const ProtectedRoute = ({ children, role }) => {
  const { user, token } = useContext(AuthContext);

  if (!token) {
    return <Navigate to="/login" />;
  }

  if (role && user?.role !== role) {
    const homePath = user.role === 'ROLE_ADMIN' ? '/admin' : '/client';
    return <Navigate to={homePath} />;
  }

  return children;
};

function App() {
  return (
      <div className="App">
        <Routes>
          <Route path="/login" element={<LoginPage />} />

          <Route
              path="/client"
              element={
                <ProtectedRoute role="ROLE_CLIENT">
                  <ClientDashboard />
                </ProtectedRoute>
              }
          />

          <Route
              path="/admin"
              element={
                <ProtectedRoute role="ROLE_ADMIN">
                  <AdminDashboard />
                </ProtectedRoute>
              }
          />

          <Route path="*" element={<Navigate to="/login" />} />
        </Routes>
      </div>
  );
}

export default App;