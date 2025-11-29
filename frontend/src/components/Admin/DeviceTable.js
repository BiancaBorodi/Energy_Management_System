import React, { useState } from 'react';
import { assignDevice, createDevice, updateDevice, deleteDevice } from '../../services/api';
import '../../styles/Dashboard.css';

const DeviceTable = ({ devices, users, onDataChange }) => {
    const [addFormData, setAddFormData] = useState({
        name: '',
        maximumConsumption: ''
    });

    const [editingDeviceId, setEditingDeviceId] = useState(null);
    const [editFormData, setEditFormData] = useState({});
    const [selectedUsers, setSelectedUsers] = useState({});

    const getUserName = (userId) => {
        if (!userId) return "None";
        const user = users.find(u => u.id === userId);
        return user ? `${user.firstName} ${user.lastName}` : userId;
    };

    const handleAddChange = (e) => {
        const { name, value } = e.target;
        setAddFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleAddDevice = async (e) => {
        e.preventDefault();
        try {
            await createDevice(addFormData);
            alert("Device created successfully!");
            setAddFormData({ name: '', maximumConsumption: '' });
            onDataChange();
        } catch (error) {
            console.error("Failed to create device:", error);
            alert("Failed to create device.");
        }
    };

    const handleDelete = async (deviceId) => {
        if (window.confirm("Are you sure you want to delete this device?")) {
            try {
                await deleteDevice(deviceId);
                alert("Device deleted successfully.");
                onDataChange();
            } catch (error) {
                console.error("Failed to delete device:", error);
                alert("Failed to delete device.");
            }
        }
    };

    const handleEditClick = (device) => {
        setEditingDeviceId(device.id);
        setEditFormData({
            name: device.name,
            maximumConsumption: device.maximumConsumption
        });
    };

    const handleCancelEdit = () => {
        setEditingDeviceId(null);
        setEditFormData({});
    };

    const handleEditChange = (e) => {
        const { name, value } = e.target;
        setEditFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleUpdateDevice = async (deviceId) => {
        try {
            await updateDevice(deviceId, editFormData);
            alert("Device updated successfully!");
            setEditingDeviceId(null);
            onDataChange();
        } catch (error) {
            console.error("Failed to update device:", error);
            alert("Failed to update device.");
        }
    };

    const handleUserSelectChange = (deviceId, userId) => {
        setSelectedUsers(prev => ({ ...prev, [deviceId]: userId }));
    };

    const handleAssign = async (deviceId) => {
        const userIdToAssign = selectedUsers[deviceId];
        if (!userIdToAssign) {
            alert("Please select a user to assign.");
            return;
        }
        try {
            await assignDevice(deviceId, userIdToAssign);
            alert("Device assigned successfully!");
            onDataChange();
        } catch (error) {
            console.error("Failed to assign device:", error);
            alert("Failed to assign device.");
        }
    };

    return (
        <div className="component-container">
            <h4>Add New Device</h4>
            <form onSubmit={handleAddDevice} className="add-form">
                <input
                    name="name"
                    placeholder="Device Name"
                    onChange={handleAddChange}
                    value={addFormData.name}
                    required
                />
                <input
                    name="maximumConsumption"
                    type="number"
                    placeholder="Max Consumption"
                    onChange={handleAddChange}
                    value={addFormData.maximumConsumption}
                    required
                />
                <button type="submit">Add Device</button>
            </form>

            <h4>All Devices</h4>
            <table>
                <thead>
                <tr>
                    <th>Device Name</th>
                    <th>Max Consumption</th>
                    <th>Assigned To</th>
                    <th>Assign Action</th>
                    <th>Manage</th>
                </tr>
                </thead>
                <tbody>
                {devices.map(device => (
                    <tr key={device.id}>
                        {editingDeviceId === device.id ? (
                            <>
                                <td>
                                    <input
                                        type="text"
                                        name="name"
                                        value={editFormData.name}
                                        onChange={handleEditChange}
                                    />
                                </td>
                                <td>
                                    <input
                                        type="number"
                                        name="maximumConsumption"
                                        value={editFormData.maximumConsumption}
                                        onChange={handleEditChange}
                                    />
                                </td>
                                <td>{getUserName(device.userId)}</td>
                                <td>(Cannot assign while editing)</td>
                                <td>
                                    <button onClick={() => handleUpdateDevice(device.id)} className="btn-save">Save</button>
                                    <button onClick={handleCancelEdit} className="btn-cancel">Cancel</button>
                                </td>
                            </>
                        ) : (
                            <>
                                <td>{device.name}</td>
                                <td>{device.maximumConsumption}</td>

                                <td>{getUserName(device.userId)}</td>

                                <td>
                                    <select
                                        value={selectedUsers[device.id] || ""}
                                        onChange={(e) => handleUserSelectChange(device.id, e.target.value)}
                                    >
                                        <option value="" disabled>Select client</option>
                                        {users
                                            .filter(u => u.role === 'ROLE_CLIENT')
                                            .map(u => (
                                                <option key={u.id} value={u.id}>{u.firstName} {u.lastName}</option>
                                            ))}
                                    </select>
                                    <button onClick={() => handleAssign(device.id)}>Assign</button>
                                </td>

                                <td>
                                    <button onClick={() => handleEditClick(device)} className="btn-edit">Update</button>
                                    <button onClick={() => handleDelete(device.id)} className="btn-danger">Delete</button>
                                </td>
                            </>
                        )}
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

export default DeviceTable;