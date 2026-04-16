import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useAuth } from '../context/AuthContext';
import { useWebSocket } from '../context/WebSocketContext';
import Navbar from '../components/Navbar';
import ConversationList from '../components/ConversationList';
import MessageList from '../components/MessageList';
import MessageInput from '../components/MessageInput';
import TypingIndicator from '../components/TypingIndicator';
import OnlineStatus from '../components/OnlineStatus';
import GroupCreateModal from '../components/GroupCreateModal';
import chatService from '../services/chatService';
import presenceService from '../services/presenceService';

function Chat() {
  const { user } = useAuth();
  const { connected, subscribe, unsubscribe, sendMessage, sendTyping } = useWebSocket();

  const [conversations, setConversations] = useState([]);
  const [activeConversation, setActiveConversation] = useState(null);
  const [messages, setMessages] = useState([]);
  const [typingUsers, setTypingUsers] = useState([]);
  const [onlineUsers, setOnlineUsers] = useState(new Set());
  const [showNewChat, setShowNewChat] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [hasMore, setHasMore] = useState(false);

  const typingTimeoutsRef = useRef({});
  const activeConversationRef = useRef(null);

  // Load conversations
  useEffect(() => {
    const loadConversations = async () => {
      try {
        const data = await chatService.getConversations();
        setConversations(data);
      } catch (err) {
        console.error('Failed to load conversations:', err);
      }
    };
    loadConversations();
  }, []);

  // Load online users
  useEffect(() => {
    const loadPresence = async () => {
      try {
        const data = await presenceService.getOnlineUsers();
        setOnlineUsers(new Set(data));
      } catch (err) {
        console.error('Failed to load presence:', err);
      }
    };
    loadPresence();
    const interval = setInterval(loadPresence, 30000);
    return () => clearInterval(interval);
  }, []);

  // Subscribe to presence updates
  useEffect(() => {
    if (!connected) return;

    subscribe('/topic/presence', (event) => {
      setOnlineUsers((prev) => {
        const next = new Set(prev);
        if (event.eventType === 'USER_ONLINE') {
          next.add(event.userId);
        } else if (event.eventType === 'USER_OFFLINE') {
          next.delete(event.userId);
        }
        return next;
      });
    });

    return () => unsubscribe('/topic/presence');
  }, [connected, subscribe, unsubscribe]);

  // Subscribe to conversation messages
  useEffect(() => {
    if (!connected || !activeConversation) return;

    const convId = activeConversation.id;
    activeConversationRef.current = convId;

    const msgDest = `/topic/conversation.${convId}`;
    const typeDest = `/topic/conversation.${convId}.typing`;

    subscribe(msgDest, (message) => {
      if (activeConversationRef.current === convId) {
        setMessages((prev) => [...prev, message]);
      }
      // Update conversation list
      setConversations((prev) =>
        prev.map((c) =>
          c.id === convId ? { ...c, lastMessage: message, updatedAt: message.createdAt } : c
        )
      );
    });

    subscribe(typeDest, (notification) => {
      if (notification.userId === user?.id) return;
      const userName = notification.userName || 'Someone';

      if (notification.typing) {
        setTypingUsers((prev) => (prev.includes(userName) ? prev : [...prev, userName]));
        clearTimeout(typingTimeoutsRef.current[notification.userId]);
        typingTimeoutsRef.current[notification.userId] = setTimeout(() => {
          setTypingUsers((prev) => prev.filter((u) => u !== userName));
        }, 3000);
      } else {
        setTypingUsers((prev) => prev.filter((u) => u !== userName));
        clearTimeout(typingTimeoutsRef.current[notification.userId]);
      }
    });

    return () => {
      unsubscribe(msgDest);
      unsubscribe(typeDest);
      setTypingUsers([]);
    };
  }, [connected, activeConversation, subscribe, unsubscribe, user]);

  // Load messages when conversation changes
  useEffect(() => {
    if (!activeConversation) return;

    const loadMessages = async () => {
      try {
        const data = await chatService.getMessages(activeConversation.id);
        setMessages(data.reverse());
        setHasMore(data.length >= 50);
        chatService.markAsRead(activeConversation.id);
      } catch (err) {
        console.error('Failed to load messages:', err);
      }
    };
    loadMessages();
  }, [activeConversation]);

  const handleSelectConversation = useCallback((conversation) => {
    setActiveConversation(conversation);
    setMessages([]);
    setTypingUsers([]);
  }, []);

  const handleSendMessage = useCallback(
    (content) => {
      if (!activeConversation || !content.trim()) return;
      sendMessage(activeConversation.id, content);
    },
    [activeConversation, sendMessage]
  );

  const handleTyping = useCallback(
    (typing) => {
      if (!activeConversation) return;
      const fullName = `${user?.firstName || ''} ${user?.lastName || ''}`.trim();
      sendTyping(activeConversation.id, fullName, typing);
    },
    [activeConversation, sendTyping, user]
  );

  const handleLoadMore = useCallback(async () => {
    if (!activeConversation || messages.length === 0) return;
    const oldestMessage = messages[0];
    try {
      const older = await chatService.getMessages(
        activeConversation.id,
        oldestMessage.createdAt,
        50
      );
      setMessages((prev) => [...older.reverse(), ...prev]);
      setHasMore(older.length >= 50);
    } catch (err) {
      console.error('Failed to load older messages:', err);
    }
  }, [activeConversation, messages]);

  const handleConversationCreated = useCallback((conversation) => {
    setConversations((prev) => [conversation, ...prev]);
    setActiveConversation(conversation);
  }, []);

  const getConversationDisplayName = () => {
    if (!activeConversation) return '';
    if (activeConversation.name) return activeConversation.name;
    if (activeConversation.type === 'DIRECT' && activeConversation.participants) {
      const other = activeConversation.participants.find((p) => p.id !== user?.id);
      if (other) return `${other.firstName || ''} ${other.lastName || ''}`.trim();
    }
    return 'Conversation';
  };

  const isOtherUserOnline = () => {
    if (!activeConversation || activeConversation.type !== 'DIRECT') return false;
    const other = activeConversation.participants?.find((p) => p.id !== user?.id);
    return other && onlineUsers.has(other.id);
  };

  const filteredConversations = conversations.filter((c) => {
    if (!searchQuery) return true;
    const q = searchQuery.toLowerCase();
    if (c.name?.toLowerCase().includes(q)) return true;
    return c.participants?.some(
      (p) =>
        p.firstName?.toLowerCase().includes(q) ||
        p.lastName?.toLowerCase().includes(q)
    );
  });

  return (
    <div className="app">
      <Navbar />
      <div className="chat-layout">
        {/* Sidebar */}
        <div className="sidebar">
          <div className="sidebar-header">
            <h2>Messages</h2>
            <div className="sidebar-actions">
              <button className="btn-icon" onClick={() => setShowNewChat(true)} title="New conversation">
                +
              </button>
            </div>
          </div>
          <div className="search-box">
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search conversations..."
            />
          </div>
          <ConversationList
            conversations={filteredConversations}
            activeConversationId={activeConversation?.id}
            onSelect={handleSelectConversation}
            onlineUsers={onlineUsers}
          />
        </div>

        {/* Chat Area */}
        <div className="chat-area">
          {activeConversation ? (
            <>
              <div className="chat-header">
                <div className="conversation-avatar" style={{ marginRight: '12px', width: '40px', height: '40px', fontSize: '14px' }}>
                  {getConversationDisplayName()
                    .split(' ')
                    .map((n) => n[0])
                    .join('')
                    .toUpperCase()
                    .slice(0, 2)}
                </div>
                <div className="chat-header-info">
                  <div className="chat-header-name">{getConversationDisplayName()}</div>
                  <div className="chat-header-status">
                    {activeConversation.type === 'DIRECT' ? (
                      <>
                        <OnlineStatus isOnline={isOtherUserOnline()} />
                        {isOtherUserOnline() ? 'Online' : 'Offline'}
                      </>
                    ) : (
                      `${activeConversation.participants?.length || 0} members`
                    )}
                  </div>
                </div>
              </div>
              <MessageList
                messages={messages}
                currentUserId={user?.id}
                onLoadMore={handleLoadMore}
                hasMore={hasMore}
              />
              <TypingIndicator typingUsers={typingUsers} />
              <MessageInput onSend={handleSendMessage} onTyping={handleTyping} />
            </>
          ) : (
            <div className="empty-state">
              <div className="empty-state-icon">&#128172;</div>
              <h3>Select a conversation</h3>
              <p>Choose a conversation from the sidebar or start a new one</p>
            </div>
          )}
        </div>
      </div>

      {showNewChat && (
        <GroupCreateModal
          onClose={() => setShowNewChat(false)}
          onCreated={handleConversationCreated}
        />
      )}
    </div>
  );
}

export default Chat;
