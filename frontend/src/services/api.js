import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost',
});

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

export const login = (username, password) => {
    return api.post('/auth/login', { username, password });
};

export const getUsers = () => {
    return api.get('/users');
};

export const registerUser = (userData) => {
    return api.post('/auth/register', userData);
};

export const deleteUser = (userId) => {
    return api.delete(`/users/${userId}`);
};

export const getAllDevices = () => {
    return api.get('/devices');
};

export const createDevice = (deviceData) => {
    return api.post('/devices', deviceData);
};

export const updateDevice = (deviceId, deviceData) => {
    return api.put(`/devices/${deviceId}`, { ...deviceData, id: deviceId });
};

export const deleteDevice = (deviceId) => {
    return api.delete(`/devices/${deviceId}`);
};

export const assignDevice = (deviceId, userId) => {
    return api.post(`/devices/${deviceId}/assign/${userId}`);
};

export const getAllAuthUsers = () => {
    return api.get('/auth/all');
};

export const updateUser = (userId, userData) => {
    const updateData = { ...userData, id: userId };
    return api.put(`/users/${userId}`, updateData);
};

export const getMyDevices = () => {
    return api.get('/devices/my-devices');
};

export const getHourlyConsumption = (deviceId) => {
    return api.get(`/monitoring/${deviceId}`);
};

export default api;