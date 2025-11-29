import React, { useState, useEffect, useContext } from 'react';
import DatePicker from 'react-datepicker';
import "react-datepicker/dist/react-datepicker.css";
import { getMyDevices, getHourlyConsumption } from '../services/api';
import AuthContext from '../context/AuthContext';
import LogoutButton from '../components/common/LogoutButton';
import Header from '../components/common/Header';
import ClientDeviceTable from '../components/Client/ClientDeviceTable';
import EnergyChart from '../components/Client/EnergyChart';
import '../styles/Dashboard.css';

const ClientDashboard = () => {
    const { user } = useContext(AuthContext);

    const [devices, setDevices] = useState([]);
    const [consumptionData, setConsumptionData] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedDeviceId, setSelectedDeviceId] = useState(null);

    const [selectedDate, setSelectedDate] = useState(new Date());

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

                {selectedDeviceId ? (
                    <div className="table-section" style={{ marginTop: '20px' }}>
                        <div style={{
                            padding: '15px',
                            borderBottom: '1px solid #eee',
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            flexWrap: 'wrap'
                        }}>
                            <div>
                                <h3>Energy Consumption Chart</h3>
                                <p style={{ margin: '5px 0' }}>
                                    Device: <strong style={{ color: '#007bff' }}>
                                    {devices.find(d => d.id === selectedDeviceId)?.name || 'Unknown'}
                                </strong>
                                </p>
                            </div>

                            <div style={{ display: 'flex', alignItems: 'center' }}>
                                <label style={{ marginRight: '10px', fontWeight: 'bold' }}>Select Date:</label>
                                <DatePicker
                                    selected={selectedDate}
                                    onChange={(date) => setSelectedDate(date)}
                                    dateFormat="yyyy-MM-dd"
                                    className="date-picker-custom"
                                    maxDate={new Date()}
                                />
                            </div>
                        </div>

                        <div style={{ padding: '10px' }}>
                            <EnergyChart
                                data={consumptionData}
                                selectedDate={selectedDate}
                            />
                        </div>
                    </div>
                ) : (
                    !loading && devices.length === 0 && (
                        <p style={{ marginTop: '20px' }}>You have no devices assigned. Contact an admin.</p>
                    )
                )}
            </main>
        </div>
    );
};

export default ClientDashboard;