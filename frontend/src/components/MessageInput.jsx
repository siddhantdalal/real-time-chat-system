import React, { useState, useRef, useCallback } from 'react';

function MessageInput({ onSend, onTyping }) {
  const [message, setMessage] = useState('');
  const typingTimeoutRef = useRef(null);

  const handleChange = (e) => {
    setMessage(e.target.value);

    if (onTyping) {
      onTyping(true);
      clearTimeout(typingTimeoutRef.current);
      typingTimeoutRef.current = setTimeout(() => {
        onTyping(false);
      }, 2000);
    }
  };

  const handleSubmit = useCallback(
    (e) => {
      e.preventDefault();
      const trimmed = message.trim();
      if (!trimmed) return;

      onSend(trimmed);
      setMessage('');

      if (onTyping) {
        clearTimeout(typingTimeoutRef.current);
        onTyping(false);
      }
    },
    [message, onSend, onTyping]
  );

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      handleSubmit(e);
    }
  };

  return (
    <div className="message-input-area">
      <form className="message-input-container" onSubmit={handleSubmit}>
        <input
          type="text"
          value={message}
          onChange={handleChange}
          onKeyDown={handleKeyDown}
          placeholder="Type a message..."
          autoFocus
        />
        <button type="submit" className="btn-send" disabled={!message.trim()}>
          &#10148;
        </button>
      </form>
    </div>
  );
}

export default MessageInput;
