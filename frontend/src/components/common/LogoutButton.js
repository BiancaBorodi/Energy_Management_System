import React, { useContext } from 'react';
import AuthContext from '../../context/AuthContext';
import '../../styles/Dashboard.css';

const LogoutButton = () => {
    const { logout } = useContext(AuthContext);
    return (
        <button onClick={logout} className="logout-button">
            Logout
        </button>
    );
};

export default LogoutButton;