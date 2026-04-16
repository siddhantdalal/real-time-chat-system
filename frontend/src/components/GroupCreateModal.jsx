import React, { useState } from 'react';
import UserSearch from './UserSearch';
import chatService from '../services/chatService';

function GroupCreateModal({ onClose, onCreated }) {
  const [name, setName] = useState('');
  const [selectedUsers, setSelectedUsers] = useState([]);
  const [creating, setCreating] = useState(false);
  const [error, setError] = useState('');

  const handleSelectUser = (user) => {
    if (!selectedUsers.find((u) => u.id === user.id)) {
      setSelectedUsers([...selectedUsers, user]);
    }
  };

  const handleRemoveUser = (userId) => {
    setSelectedUsers(selectedUsers.filter((u) => u.id !== userId));
  };

  const handleCreate = async () => {
    if (selectedUsers.length === 0) {
      setError('Please add at least one participant');
      return;
    }

    setCreating(true);
    setError('');
    try {
      const participantIds = selectedUsers.map((u) => u.id);
      const conversationName = selectedUsers.length > 1 ? name || null : null;
      const conversation = await chatService.createConversation(participantIds, conversationName);
      onCreated(conversation);
      onClose();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create conversation');
    } finally {
      setCreating(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <h2>New Conversation</h2>

        {error && <div className="error-message">{error}</div>}

        <UserSearch
          onSelectUser={handleSelectUser}
          excludeIds={selectedUsers.map((u) => u.id)}
        />

        {selectedUsers.length > 0 && (
          <div className="selected-users">
            {selectedUsers.map((u) => (
              <span key={u.id} className="selected-user-tag">
                {u.firstName} {u.lastName}
                <button onClick={() => handleRemoveUser(u.id)}>&times;</button>
              </span>
            ))}
          </div>
        )}

        {selectedUsers.length > 1 && (
          <div className="form-group">
            <label>Group Name (optional)</label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g., Team Chat"
            />
          </div>
        )}

        <div className="modal-actions">
          <button className="btn-secondary" onClick={onClose}>
            Cancel
          </button>
          <button
            className="btn-primary"
            onClick={handleCreate}
            disabled={creating || selectedUsers.length === 0}
          >
            {creating ? 'Creating...' : 'Start Chat'}
          </button>
        </div>
      </div>
    </div>
  );
}

export default GroupCreateModal;
