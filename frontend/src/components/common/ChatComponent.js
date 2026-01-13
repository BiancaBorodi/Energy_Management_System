import React, { useState, useEffect, useRef } from 'react';
import '../../styles/Chat.css';

const ChatComponent = ({ stompClient, userId }) => {
    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState('');
    const [activeTab, setActiveTab] = useState('bot');
    const [unreadCounts, setUnreadCounts] = useState({ bot: 0, admin: 0 });
    const messagesEndRef = useRef(null);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        if (isOpen) scrollToBottom();
    }, [messages, isOpen, activeTab]);

    useEffect(() => {
        if (isOpen) {
            setUnreadCounts(prev => ({ ...prev, [activeTab]: 0 }));
        }
    }, [activeTab, isOpen]);

    useEffect(() => {
        if (!stompClient || !stompClient.connected || !userId) return;

        const subscription = stompClient.subscribe(`/topic/user/${userId}/chat`, (message) => {
            const chatMsg = JSON.parse(message.body);

            let msgTab = 'bot';
            if (chatMsg.sender === 'admin') msgTab = 'admin';
            if (chatMsg.sender === 'system') msgTab = 'bot';

            setMessages(prev => [...prev, { ...chatMsg, targetTab: msgTab }]);

            if (chatMsg.sender !== 'me') {
                if (!isOpen || activeTab !== msgTab) {
                    setUnreadCounts(prev => ({
                        ...prev,
                        [msgTab]: prev[msgTab] + 1
                    }));
                }
            }
        });

        return () => subscription.unsubscribe();
    }, [stompClient, userId, isOpen, activeTab]);

    const sendMessage = (e) => {
        e.preventDefault();
        if (!input.trim() || !stompClient) return;

        const msgPayload = {
            userId: userId,
            message: input,
            sender: 'user'
        };

        if (activeTab === 'bot') {
            stompClient.send("/app/chat", {}, JSON.stringify(msgPayload));
        } else {
            stompClient.send("/app/chat-alive", {}, JSON.stringify(msgPayload));
        }

        setMessages(prev => [...prev, { sender: 'me', message: input, targetTab: activeTab }]);
        setInput('');
    };

    const getVisibleMessages = () => {
        return messages.filter(msg => {
            if (activeTab === 'bot') {
                return msg.sender === 'system' || (msg.sender === 'me' && msg.targetTab === 'bot');
            } else {
                return msg.sender === 'admin' || (msg.sender === 'me' && msg.targetTab === 'admin');
            }
        });
    };

    const totalUnread = unreadCounts.bot + unreadCounts.admin;

    return (
        <div className="chat-wrapper">
            {!isOpen && (
                <button className="chat-toggle-btn" onClick={() => setIsOpen(true)}>
                    💬 Need Help?
                    {totalUnread > 0 && <span className="notification-badge">{totalUnread}</span>}
                </button>
            )}

            {isOpen && (
                <div className="chat-window">
                    <div className="chat-header">
                        <h4>Assistant</h4>
                        <button onClick={() => setIsOpen(false)} style={{background:'none', border:'none', fontSize:'16px', cursor:'pointer', color:'white'}}>✕</button>
                    </div>

                    <div className="chat-tabs">
                        <button
                            className={`chat-tab ${activeTab === 'bot' ? 'active' : ''}`}
                            onClick={() => setActiveTab('bot')}
                        >
                            AI Bot
                            {unreadCounts.bot > 0 && <span className="notification-badge">{unreadCounts.bot}</span>}
                        </button>
                        <button
                            className={`chat-tab ${activeTab === 'admin' ? 'active' : ''}`}
                            onClick={() => setActiveTab('admin')}
                        >
                            Support
                            {unreadCounts.admin > 0 && <span className="notification-badge">{unreadCounts.admin}</span>}
                        </button>
                    </div>

                    <div className="chat-messages">
                        {getVisibleMessages().map((msg, index) => (
                            <div key={index} className={`message ${msg.sender === 'me' ? 'me' : (msg.sender === 'admin' ? 'admin' : 'system')}`}>
                                {msg.message}
                            </div>
                        ))}
                        <div ref={messagesEndRef} />
                    </div>

                    <form className="chat-input" onSubmit={sendMessage}>
                        <input
                            type="text"
                            placeholder={activeTab === 'bot' ? "Ask AI..." : "Message Admin..."}
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                        />
                        <button type="submit">➤</button>
                    </form>
                </div>
            )}
        </div>
    );
};

export default ChatComponent;