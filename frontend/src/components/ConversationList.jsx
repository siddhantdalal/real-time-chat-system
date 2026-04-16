import React from 'react';
import ConversationItem from './ConversationItem';

function ConversationList({ conversations, activeConversationId, onSelect, onlineUsers }) {
  if (conversations.length === 0) {
    return (
      <div className="empty-state" style={{ padding: '40px 20px' }}>
        <p>No conversations yet</p>
        <p style={{ fontSize: '12px', marginTop: '8px' }}>Start a new chat to begin messaging</p>
      </div>
    );
  }

  return (
    <div className="conversation-list">
      {conversations.map((conversation) => (
        <ConversationItem
          key={conversation.id}
          conversation={conversation}
          isActive={conversation.id === activeConversationId}
          onSelect={onSelect}
          onlineUsers={onlineUsers}
        />
      ))}
    </div>
  );
}

export default ConversationList;
