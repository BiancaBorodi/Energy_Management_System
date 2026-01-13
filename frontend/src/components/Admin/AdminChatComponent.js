import React, { useState, useEffect, useRef } from 'react';
import '../../styles/Chat.css';

const AdminChatComponent = ({ stompClient, allUsers }) => {
    const [isOpen, setIsOpen] = useState(false);
    const [conversations, setConversations] = useState({});
    const [activeUserId, setActiveUserId] = useState(null);
    const [input, setInput] = useState('');
    const [searchTerm, setSearchTerm] = useState('');
    const [unreadPerUser, setUnreadPerUser] = useState({});
    const messagesEndRef = useRef(null);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        if(isOpen) scrollToBottom();
    }, [conversations, activeUserId, isOpen]);

    useEffect(() => {
        if (activeUserId && isOpen) {
            setUnreadPerUser(prev => ({ ...prev, [activeUserId]: 0 }));
        }
    }, [activeUserId, isOpen]);

    useEffect(() => {
        if (!stompClient || !stompClient.connected) return;

        const subscription = stompClient.subscribe('/topic/admin', (message) => {
            const chatMsg = JSON.parse(message.body);
            const { userId, message: text, sender } = chatMsg;

            if (sender === 'user' || sender === 'system') {
                setConversations(prev => {
                    const userMsgs = prev[userId] || [];
                    return { ...prev, [userId]: [...userMsgs, { sender, message: text }] };
                });

                if (sender === 'user') {
                    if (!isOpen || activeUserId !== userId) {
                        setUnreadPerUser(prev => ({
                            ...prev,
                            [userId]: (prev[userId] || 0) + 1
                        }));
                    }
                }
            }
        });

        return () => subscription.unsubscribe();
    }, [stompClient, isOpen, activeUserId]);

    const sendReply = (e) => {
        e.preventDefault();
        if (!input.trim() || !activeUserId) return;

        setConversations(prev => ({
            ...prev,
            [activeUserId]: [...(prev[activeUserId] || []), { sender: 'me', message: input }]
        }));

        const payload = { userId: activeUserId, message: input, sender: 'admin' };
        stompClient.send("/app/admin-reply", {}, JSON.stringify(payload));
        setInput('');
    };

    const filteredUsers = allUsers.filter(u =>
        (u.username && u.username.toLowerCase().includes(searchTerm.toLowerCase())) ||
        (u.firstName && u.firstName.toLowerCase().includes(searchTerm.toLowerCase()))
    );

    const totalUnread = Object.values(unreadPerUser).reduce((a, b) => a + b, 0);

    return (
        <div className="chat-wrapper">
            {!isOpen && (
                <button className="chat-toggle-btn admin-chat-btn" onClick={() => setIsOpen(true)}>
                    💬 Admin Console
                    {totalUnread > 0 && <span className="notification-badge">{totalUnread}</span>}
                </button>
            )}

            {isOpen && (
                <div className="chat-window admin-chat-window" style={{ flexDirection: 'row' }}>

                    <div style={{ width: '250px', borderRight: '1px solid #ddd', display: 'flex', flexDirection: 'column' }}>
                        <div className="chat-header" style={{ borderRadius: '0' }}>Users</div>
                        <div className="chat-sidebar-search">
                            <input
                                type="text"
                                placeholder="Search users..."
                                value={searchTerm}
                                onChange={e => setSearchTerm(e.target.value)}
                            />
                        </div>
                        <div style={{ flex: 1, overflowY: 'auto' }}>
                            {filteredUsers.map(u => (
                                <div
                                    key={u.id}
                                    className={`chat-sidebar-item ${activeUserId === u.id ? 'active' : ''}`}
                                    onClick={() => setActiveUserId(u.id)}
                                >
                                    <strong>{u.firstName} {u.lastName}</strong>
                                    {unreadPerUser[u.id] > 0 && (
                                        <span className="sidebar-badge">{unreadPerUser[u.id]}</span>
                                    )}
                                    <br/>
                                    <small style={{color:'#777'}}>@{u.username}</small>
                                </div>
                            ))}
                        </div>
                    </div>

                    <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                        <div className="chat-header">
                            <h4>
                                {activeUserId
                                    ? `Chatting with ${allUsers.find(u => u.id === activeUserId)?.username || 'User'}`
                                    : 'Select a User'}
                            </h4>
                            <button onClick={() => setIsOpen(false)} style={{background:'none', border:'none', color:'white', fontSize:'16px', cursor:'pointer'}}>✕</button>
                        </div>

                        <div className="chat-messages">
                            {activeUserId && conversations[activeUserId] ? (
                                conversations[activeUserId].map((msg, index) => (
                                    <div key={index} className={`message ${msg.sender === 'me' ? 'me' : 'system'}`} style={{ background: msg.sender === 'me' ? '#2c3e50' : '#007bff', color: 'white' }}>
                                        {msg.message}
                                    </div>
                                ))
                            ) : (
                                <p style={{textAlign:'center', marginTop:'50px', color:'#999'}}>Select a user to view messages.</p>
                            )}
                            <div ref={messagesEndRef} />
                        </div>

                        {activeUserId && (
                            <form className="chat-input" onSubmit={sendReply}>
                                <input
                                    type="text"
                                    placeholder="Type a reply..."
                                    value={input}
                                    onChange={(e) => setInput(e.target.value)}
                                />
                                <button type="submit" style={{backgroundColor: '#2c3e50'}}>Send</button>
                            </form>
                        )}
                    </div>
                </div>
            )}
        </div>
    );
};

export default AdminChatComponent;