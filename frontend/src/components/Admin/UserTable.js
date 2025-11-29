import React, { useState } from 'react';
import { deleteUser, registerUser, updateUser } from '../../services/api';
import '../../styles/Dashboard.css';

const UserTable = ({ users, onDataChange }) => {

    const [addFormData, setAddFormData] = useState({
        firstName: '', lastName: '', email: '', birthday: '', username: '', password: '', role: 'ROLE_CLIENT'
    });

    const [editingUserId, setEditingUserId] = useState(null);
    const [editFormData, setEditFormData] = useState({});

    const handleAddFormChange = (e) => {
        const { name, value } = e.target;
        setAddFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleAddUser = async (e) => {
        e.preventDefault();
        try {
            const payload = { ...addFormData };
            if (!payload.birthday) {
                delete payload.birthday;
            }

            await registerUser(payload);
            alert("User created successfully!");
            setAddFormData({
                firstName: '', lastName: '', email: '', birthday: '', username: '', password: '', role: 'ROLE_CLIENT'
            });
            onDataChange();
        } catch (error) {
            console.error("Failed to create user:", error.response?.data || error.message);
            alert("Failed to create user. Check for duplicate username/email.");
        }
    };

    const handleDelete = async (userId) => {
        if (window.confirm("Are you sure? This will delete the user AND their auth credentials.")) {
            try {
                await deleteUser(userId);
                alert("User deleted successfully.");
                onDataChange();
            } catch (error) {
                console.error("Failed to delete user:", error);
                alert("Failed to delete user.");
            }
        }
    };

    const handleEditClick = (user) => {
        setEditingUserId(user.id);
        setEditFormData({
            firstName: user.firstName,
            lastName: user.lastName,
            email: user.email,
            birthday: user.birthday || ''
        });
    };

    const handleCancelEdit = () => {
        setEditingUserId(null);
        setEditFormData({});
    };

    const handleEditFormChange = (e) => {
        const { name, value } = e.target;
        setEditFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleUpdateUser = async (userId) => {
        try {
            const payload = { ...editFormData };
            if (!payload.birthday) {
                payload.birthday = null;
            }

            await updateUser(userId, payload);
            alert("User updated successfully!");
            setEditingUserId(null);
            onDataChange();
        } catch (error) {
            console.error("Failed to update user:", error);
            alert("Failed to update user.");
        }
    };

    return (
        <div className="component-container">
            <h4>Add New User</h4>
            <form onSubmit={handleAddUser} className="add-form">
                <input name="firstName" placeholder="First Name" onChange={handleAddFormChange} value={addFormData.firstName} required />
                <input name="lastName" placeholder="Last Name" onChange={handleAddFormChange} value={addFormData.lastName} required />
                <input name="email" type="email" placeholder="Email" onChange={handleAddFormChange} value={addFormData.email} required />
                <input name="birthday" type="date" placeholder="Birthday" onChange={handleAddFormChange} value={addFormData.birthday} />

                <input name="username" placeholder="Username" onChange={handleAddFormChange} value={addFormData.username} required />
                <input name="password" type="password" placeholder="Password" onChange={handleAddFormChange} value={addFormData.password} required />
                <select name="role" onChange={handleAddFormChange} value={addFormData.role}>
                    <option value="ROLE_CLIENT">Client</option>
                    <option value="ROLE_ADMIN">Admin</option>
                </select>
                <button type="submit">Add User</button>
            </form>

            <h4>All Users</h4>
            <table>
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Birthday</th>
                    <th>Role</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {users.map(user => (
                    <tr key={user.id}>
                        {editingUserId === user.id ? (
                            <>
                                <td>
                                    <input type="text" name="firstName" value={editFormData.firstName} onChange={handleEditFormChange} />
                                    <input type="text" name="lastName" value={editFormData.lastName} onChange={handleEditFormChange} />
                                </td>
                                <td>{user.username}</td>
                                <td>
                                    <input type="email" name="email" value={editFormData.email} onChange={handleEditFormChange} />
                                </td>
                                <td>
                                    <input type="date" name="birthday" value={editFormData.birthday} onChange={handleEditFormChange} />
                                </td>
                                <td>{user.role}</td>
                                <td>
                                    <button onClick={() => handleUpdateUser(user.id)} className="btn-save">Save</button>
                                    <button onClick={handleCancelEdit} className="btn-cancel">Cancel</button>
                                </td>
                            </>
                        ) : (
                            <>
                                <td>{user.firstName} {user.lastName}</td>
                                <td>{user.username}</td>
                                <td>{user.email}</td>
                                <td>{user.birthday}</td>
                                <td>{user.role}</td>
                                <td>
                                    <button onClick={() => handleEditClick(user)} className="btn-edit">Update</button>
                                    <button onClick={() => handleDelete(user.id)} className="btn-danger">Delete</button>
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

export default UserTable;