import React from 'react';
import { useAuth } from '../context/AuthContext';

function ConversationItem({ conversation, isActive, onSelect, onlineUsers }) {
  const { user } = useAuth();

  const getDisplayName = () => {
    if (conversation.name) return conversation.name;
    if (conversation.type === 'DIRECT' && conversation.participants) {
      const other = conversation.participants.find((p) => p.id !== user?.id);
      if (other) {
        return `${other.firstName || ''} ${other.lastName || ''}`.trim() || 'User';
      }
    }
    return 'Conversation';
  };

  const getInitials = () => {
    const name = getDisplayName();
    return name
      .split(' ')
      .map((n) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  };

  const getPreview = () => {
    if (!conversation.lastMessage) return 'No messages yet';
    const msg = conversation.lastMessage;
    const prefix = msg.senderName ? `${msg.senderName.split(' ')[0]}: ` : '';
    return `${prefix}${msg.content}`;
  };

  const getTime = () => {
    if (!conversation.lastMessage?.createdAt) return '';
    const date = new Date(conversation.lastMessage.createdAt);
    const now = new Date();
    if (date.toDateString() === now.toDateString()) {
      return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    }
    return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
  };

  const isOtherOnline = () => {
    if (conversation.type !== 'DIRECT' || !conversation.participants) return false;
    const other = conversation.participants.find((p) => p.id !== user?.id);
    return other && onlineUsers.has(other.id);
  };

  return (
    <div
      className={`conversation-item ${isActive ? 'active' : ''}`}
      onClick={() => onSelect(conversation)}
    >
      <div className="conversation-avatar">
        {getInitials()}
        {isOtherOnline() && (
          <span
            style={{
              position: 'absolute',
              bottom: '0',
              right: '0',
              width: '12px',
              height: '12px',
              background: '#4caf50',
              borderRadius: '50%',
              border: '2px solid #1a1a2e',
            }}
          />
        )}
      </div>
      <div className="conversation-info">
        <div className="conversation-name">{getDisplayName()}</div>
        <div className="conversation-preview">{getPreview()}</div>
      </div>
      <div className="conversation-meta">
        <div className="conversation-time">{getTime()}</div>
        {conversation.unreadCount > 0 && (
          <span className="unread-badge">{conversation.unreadCount}</span>
        )}
      </div>
    </div>
  );
}

export default ConversationItem;
