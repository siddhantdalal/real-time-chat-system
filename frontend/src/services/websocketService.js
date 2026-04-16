import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const WS_URL = process.env.REACT_APP_WS_URL || 'http://localhost:8080/ws';

class WebSocketService {
  constructor() {
    this.client = null;
    this.subscriptions = new Map();
  }

  connect(token, onConnected, onError) {
    this.client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      onConnect: () => {
        console.log('WebSocket connected');
        if (onConnected) onConnected();
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame);
        if (onError) onError(frame);
      },
      onDisconnect: () => {
        console.log('WebSocket disconnected');
      },
    });

    this.client.activate();
  }

  disconnect() {
    if (this.client) {
      this.subscriptions.forEach((sub) => sub.unsubscribe());
      this.subscriptions.clear();
      this.client.deactivate();
      this.client = null;
    }
  }

  subscribe(destination, callback) {
    if (!this.client || !this.client.connected) {
      console.warn('WebSocket not connected, cannot subscribe to:', destination);
      return null;
    }

    if (this.subscriptions.has(destination)) {
      this.subscriptions.get(destination).unsubscribe();
    }

    const subscription = this.client.subscribe(destination, (message) => {
      const body = JSON.parse(message.body);
      callback(body);
    });

    this.subscriptions.set(destination, subscription);
    return subscription;
  }

  unsubscribe(destination) {
    if (this.subscriptions.has(destination)) {
      this.subscriptions.get(destination).unsubscribe();
      this.subscriptions.delete(destination);
    }
  }

  sendMessage(conversationId, content, type = 'TEXT') {
    if (!this.client || !this.client.connected) return;
    this.client.publish({
      destination: '/app/chat.send',
      body: JSON.stringify({ conversationId, content, type }),
    });
  }

  sendTyping(conversationId, userName, typing) {
    if (!this.client || !this.client.connected) return;
    this.client.publish({
      destination: '/app/chat.typing',
      body: JSON.stringify({ conversationId, userName, typing }),
    });
  }

  markAsRead(conversationId) {
    if (!this.client || !this.client.connected) return;
    this.client.publish({
      destination: '/app/chat.read',
      body: JSON.stringify({ conversationId }),
    });
  }

  isConnected() {
    return this.client && this.client.connected;
  }
}

const websocketService = new WebSocketService();
export default websocketService;
