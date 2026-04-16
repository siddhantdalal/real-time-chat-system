import React from 'react';

function MessageBubble({ message, isOwn }) {
  const formatTime = (timestamp) => {
    if (!timestamp) return '';
    const date = new Date(timestamp);
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className={`message-bubble-wrapper ${isOwn ? 'own' : 'other'}`}>
      <div>
        {!isOwn && <div className="message-sender">{message.senderName}</div>}
        <div className="message-bubble">{message.content}</div>
        <div className="message-time">{formatTime(message.createdAt)}</div>
      </div>
    </div>
  );
}

export default MessageBubble;
