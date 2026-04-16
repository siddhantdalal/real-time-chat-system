import React, { useEffect, useRef } from 'react';
import MessageBubble from './MessageBubble';

function MessageList({ messages, currentUserId, onLoadMore, hasMore }) {
  const messagesEndRef = useRef(null);
  const containerRef = useRef(null);
  const prevMessagesLengthRef = useRef(0);

  useEffect(() => {
    if (messages.length > prevMessagesLengthRef.current) {
      const newMessagesAtEnd =
        messages.length > 0 &&
        prevMessagesLengthRef.current > 0 &&
        messages[messages.length - 1]?.id !== messages[prevMessagesLengthRef.current - 1]?.id;

      if (newMessagesAtEnd || prevMessagesLengthRef.current === 0) {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
      }
    }
    prevMessagesLengthRef.current = messages.length;
  }, [messages]);

  const handleScroll = () => {
    if (containerRef.current && containerRef.current.scrollTop === 0 && hasMore) {
      onLoadMore();
    }
  };

  return (
    <div className="message-list" ref={containerRef} onScroll={handleScroll}>
      {hasMore && (
        <div style={{ textAlign: 'center', padding: '12px' }}>
          <button
            onClick={onLoadMore}
            style={{
              background: '#2a2a4a',
              border: 'none',
              color: '#aaaacc',
              padding: '6px 16px',
              borderRadius: '6px',
              cursor: 'pointer',
              fontSize: '12px',
            }}
          >
            Load older messages
          </button>
        </div>
      )}
      {messages.map((message) => (
        <MessageBubble
          key={message.id}
          message={message}
          isOwn={message.senderId === currentUserId}
        />
      ))}
      <div ref={messagesEndRef} />
    </div>
  );
}

export default MessageList;
