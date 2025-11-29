import React from 'react';
import {
    LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer
} from 'recharts';

const EnergyChart = ({ data, selectedDate }) => {

    const isToday = new Date().toDateString() === new Date(selectedDate).toDateString();
    const currentHour = new Date().getHours();
    const maxHour = isToday ? currentHour : 23;

    const chartData = [];
    for (let i = 0; i <= maxHour; i++) {
        const found = data.find(item => {
            const itemDate = new Date(item.timestamp);
            return itemDate.getHours() === i;
        });

        chartData.push({
            hour: i.toString().padStart(2, '0') + ':00',
            consumption: found ? found.totalConsumption : 0
        });
    }

    if (chartData.length === 0) {
        return (
            <div style={{ padding: '40px', textAlign: 'center', color: '#666' }}>
                <p>No data available for the selected date.</p>
            </div>
        );
    }

    return (
        <div style={{ width: '100%', height: 400, marginTop: '20px' }}>
            <ResponsiveContainer width="100%" height="100%">
                <LineChart
                    data={chartData}
                    margin={{ top: 10, right: 30, left: 20, bottom: 40 }}
                >
                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis
                        dataKey="hour"
                        label={{ value: 'Time (Hour)', position: 'bottom', offset: 0, dy: 20 }}
                    />

                    <YAxis
                        label={{ value: 'Energy (kWh)', angle: -90, position: 'insideLeft' }}
                    />

                    <Tooltip formatter={(value) => [`${value.toFixed(2)} kWh`, 'Consumption']} />

                    <Legend verticalAlign="top" height={36}/>

                    <Line
                        type="monotone"
                        dataKey="consumption"
                        stroke="#8884d8"
                        strokeWidth={2}
                        activeDot={{ r: 8 }}
                        name="Hourly Consumption"
                        isAnimationActive={false}
                    />
                </LineChart>
            </ResponsiveContainer>
        </div>
    );
};

export default EnergyChart;