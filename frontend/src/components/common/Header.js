import React from 'react';
import '../../styles/Dashboard.css';

const Header = ({ username }) => {
    return (
        <header className="dashboard-header">
            <h1>Welcome, {username}!</h1>
        </header>
    );
};

export default Header;