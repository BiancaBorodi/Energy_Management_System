import React, { useState, useEffect, useContext } from 'react';
import DatePicker from 'react-datepicker';
import "react-datepicker/dist/react-datepicker.css";
import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

import { getMyDevices, getHourlyConsumption } from '../services/api';
import AuthContext from '../context/AuthContext';
import LogoutButton from '../components/common/LogoutButton';
import Header from '../components/common/Header';
import ClientDeviceTable from '../components/Client/ClientDeviceTable';
import EnergyChart from '../components/Client/EnergyChart';
import ChatComponent from '../components/common/ChatComponent';
import '../styles/Dashboard.css';

const ClientDashboard = () => {
    const { user } = useContext(AuthContext);

    const [devices, setDevices] = useState([]);
    const [consumptionData, setConsumptionData] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedDeviceId, setSelectedDeviceId] = useState(null);
    const [selectedDate, setSelectedDate] = useState(new Date());

    const [stompClient, setStompClient] = useState(null);

    useEffect(() => {
        if (!user || !user.id) return;

        const socket = new SockJS('http://localhost/ws');
        const client = Stomp.over(socket);
        const token = localStorage.getItem('token');

        client.connect({ 'Authorization': 'Bearer ' + token }, () => {
            console.log("✅ WebSocket Connected (Client)!");
            setStompClient(client);

            client.subscribe(`/topic/user/${user.id}`, (message) => {
                const notification = JSON.parse(message.body);

                if (notification.message && !notification.sender) {
                    alert(`⚠️ OVERCONSUMPTION ALERT ⚠️\n\n${notification.message}`);
                }
            });

        }, (error) => {
            console.error("❌ WebSocket Error:", error);
        });

        return () => {
            if (client && client.connected) {
                client.disconnect();
            }
        };
    }, [user]);

    useEffect(() => {
        const fetchDevices = async () => {
            setLoading(true);
            try {
                const deviceResponse = await getMyDevices();
                const deviceList = deviceResponse.data;
                setDevices(deviceList);

                if (deviceList.length > 0) {
                    setSelectedDeviceId(deviceList[0].id);
                }
            } catch (error) {
                console.error("Failed to fetch devices:", error);
            } finally {
                setLoading(false);
            }
        };
        fetchDevices();
    }, []);

    useEffect(() => {
        if (!selectedDeviceId) {
            setConsumptionData([]);
            return;
        }
        const fetchConsumption = async () => {
            try {
                const response = await getHourlyConsumption(selectedDeviceId);
                const allData = response.data;
                const filteredData = allData.filter(item => {
                    const itemDate = new Date(item.timestamp);
                    const targetDate = new Date(selectedDate);
                    return itemDate.getFullYear() === targetDate.getFullYear() &&
                        itemDate.getMonth() === targetDate.getMonth() &&
                        itemDate.getDate() === targetDate.getDate();
                });
                setConsumptionData(filteredData);
            } catch (error) {
                console.error("Failed to fetch consumption data:", error);
                setConsumptionData([]);
            }
        };
        fetchConsumption();
    }, [selectedDeviceId, selectedDate]);

    const handleDeviceSelect = (deviceId) => {
        setSelectedDeviceId(deviceId);
    };

    return (
        <div className="dashboard-container">
            <Header username={user?.username} />
            <LogoutButton />

            <main className="dashboard-content">
                <h2>My Devices</h2>

                {loading ? (
                    <p>Loading devices...</p>
                ) : (
                    <ClientDeviceTable
                        devices={devices}
                        onDeviceSelect={handleDeviceSelect}
                        selectedDeviceId={selectedDeviceId}
                    />
                )}

                {selectedDeviceId && (
                    <div className="table-section" style={{ marginTop: '20px' }}>
                        <div style={{ padding: '15px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <h3>Energy Consumption</h3>
                            <div>
                                <label style={{ marginRight: '10px', fontWeight: 'bold' }}>Date:</label>
                                <DatePicker
                                    selected={selectedDate}
                                    onChange={(date) => setSelectedDate(date)}
                                    dateFormat="yyyy-MM-dd"
                                    maxDate={new Date()}
                                />
                            </div>
                        </div>
                        <div style={{ padding: '10px' }}>
                            <EnergyChart data={consumptionData} selectedDate={selectedDate} />
                        </div>
                    </div>
                )}
            </main>

            <ChatComponent stompClient={stompClient} userId={user?.id} />
        </div>
    );
};

export default ClientDashboard;