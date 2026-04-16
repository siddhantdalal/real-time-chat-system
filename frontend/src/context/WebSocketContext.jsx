import React, { createContext, useContext, useEffect, useState, useCallback, useRef } from 'react';
import websocketService from '../services/websocketService';
import { useAuth } from './AuthContext';

const WebSocketContext = createContext(null);

export function WebSocketProvider({ children }) {
  const { token } = useAuth();
  const [connected, setConnected] = useState(false);
  const connectAttemptedRef = useRef(false);

  useEffect(() => {
    if (token && !connectAttemptedRef.current) {
      connectAttemptedRef.current = true;
      websocketService.connect(
        token,
        () => setConnected(true),
        () => setConnected(false)
      );
    }

    return () => {
      websocketService.disconnect();
      setConnected(false);
      connectAttemptedRef.current = false;
    };
  }, [token]);

  const subscribe = useCallback((destination, callback) => {
    return websocketService.subscribe(destination, callback);
  }, []);

  const unsubscribe = useCallback((destination) => {
    websocketService.unsubscribe(destination);
  }, []);

  const sendMessage = useCallback((conversationId, content, type) => {
    websocketService.sendMessage(conversationId, content, type);
  }, []);

  const sendTyping = useCallback((conversationId, userName, typing) => {
    websocketService.sendTyping(conversationId, userName, typing);
  }, []);

  const value = {
    connected,
    subscribe,
    unsubscribe,
    sendMessage,
    sendTyping,
  };

  return (
    <WebSocketContext.Provider value={value}>
      {children}
    </WebSocketContext.Provider>
  );
}

export function useWebSocket() {
  const context = useContext(WebSocketContext);
  if (!context) {
    throw new Error('useWebSocket must be used within a WebSocketProvider');
  }
  return context;
}
