import React from 'react';
import '../../styles/Dashboard.css';

const ClientDeviceTable = ({ devices, onDeviceSelect, selectedDeviceId }) => {
    return (
        <div className="component-container">
            <h4>Select a Device to View Consumption</h4>
            <table>
                <thead>
                <tr>
                    <th>Device ID</th>
                    <th>Name</th>
                    <th>Max Consumption</th>
                </tr>
                </thead>
                <tbody>
                {devices.length > 0 ? (
                    devices.map(device => (
                        <tr
                            key={device.id}
                            onClick={() => {
                                console.log("ROW CLICKED:", device.id);
                                if (onDeviceSelect) onDeviceSelect(device.id);
                                else console.error("onDeviceSelect prop is missing!");
                            }}
                            style={{
                                cursor: 'pointer',
                                backgroundColor: selectedDeviceId === device.id ? '#e2e6ea' : 'transparent'
                            }}
                        >
                            <td>{device.id}</td>
                            <td>{device.name}</td>
                            <td>{device.maximumConsumption}</td>
                        </tr>
                    ))
                ) : (
                    <tr>
                        <td colSpan="3">You have no devices assigned.</td>
                    </tr>
                )}
                </tbody>
            </table>
        </div>
    );
};

export default ClientDeviceTable;