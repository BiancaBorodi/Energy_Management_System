import React, { useState, useEffect, useContext } from 'react';
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

import { getUsers, getAllDevices, getAllAuthUsers } from '../services/api';
import AuthContext from '../context/AuthContext';
import LogoutButton from '../components/common/LogoutButton';
import Header from '../components/common/Header';
import UserTable from '../components/Admin/UserTable';
import DeviceTable from '../components/Admin/DeviceTable';
import AdminChatComponent from '../components/Admin/AdminChatComponent';
import '../styles/Dashboard.css';

const AdminDashboard = () => {
    const { user } = useContext(AuthContext);
    const [users, setUsers] = useState([]);
    const [devices, setDevices] = useState([]);
    const [authUsers, setAuthUsers] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [stompClient, setStompClient] = useState(null);

    const fetchData = async () => {
        setLoading(true);
        setError(null);
        try {
            const [userResponse, deviceResponse, authResponse] = await Promise.all([
                getUsers(),
                getAllDevices(),
                getAllAuthUsers()
            ]);
            setUsers(userResponse.data);
            setDevices(deviceResponse.data);
            setAuthUsers(authResponse.data);
        } catch (err) {
            console.error("Failed to fetch data:", err);
            setError("Failed to load data.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchData();
    }, []);

    useEffect(() => {
        if (!user) return;

        const socket = new SockJS('http://localhost/ws');
        const client = Stomp.over(socket);
        const token = localStorage.getItem('token');

        client.connect({ 'Authorization': 'Bearer ' + token }, () => {
            console.log("✅ WebSocket Connected (Admin)!");
            setStompClient(client);
        }, (error) => {
            console.error("❌ WebSocket Error:", error);
        });

        return () => {
            if (client && client.connected) client.disconnect();
        };
    }, [user]);

    const combinedUsers = users.map(u => {
        const authInfo = authUsers.find(auth => auth.userId === u.id);
        return {
            ...u,
            role: authInfo ? authInfo.role : 'N/A',
            username: authInfo ? authInfo.username : 'N/A'
        };
    });

    return (
        <div className="dashboard-container">
            <Header username={user?.username} />
            <LogoutButton />

            <main className="dashboard-content">
                <h2>Admin Dashboard</h2>
                {loading && <p>Loading data...</p>}
                {error && <p className="error">{error}</p>}

                {!loading && !error && (
                    <>
                        <div className="table-section">
                            <h3>Users</h3>
                            <UserTable users={combinedUsers} onDataChange={fetchData} />
                        </div>

                        <div className="table-section">
                            <h3>Devices</h3>
                            <DeviceTable devices={devices} users={combinedUsers} onDataChange={fetchData} />
                        </div>
                    </>
                )}
            </main>

            <AdminChatComponent stompClient={stompClient} allUsers={combinedUsers} />
        </div>
    );
};

export default AdminDashboard;