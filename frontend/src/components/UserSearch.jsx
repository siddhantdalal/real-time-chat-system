import React, { useState, useCallback } from 'react';
import chatService from '../services/chatService';
import { useAuth } from '../context/AuthContext';

function UserSearch({ onSelectUser, excludeIds = [] }) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const { user } = useAuth();

  const handleSearch = useCallback(
    async (searchQuery) => {
      setQuery(searchQuery);
      if (searchQuery.length < 2) {
        setResults([]);
        return;
      }

      setLoading(true);
      try {
        const users = await chatService.searchUsers(searchQuery);
        const filtered = users.filter(
          (u) => u.id !== user?.id && !excludeIds.includes(u.id)
        );
        setResults(filtered);
      } catch (err) {
        console.error('Search failed:', err);
      } finally {
        setLoading(false);
      }
    },
    [user, excludeIds]
  );

  return (
    <div>
      <div className="form-group">
        <input
          type="text"
          value={query}
          onChange={(e) => handleSearch(e.target.value)}
          placeholder="Search users by name or email..."
        />
      </div>
      <div className="user-search-results">
        {loading && <p style={{ color: '#8888aa', fontSize: '13px' }}>Searching...</p>}
        {results.map((u) => (
          <div
            key={u.id}
            className="user-search-item"
            onClick={() => {
              onSelectUser(u);
              setQuery('');
              setResults([]);
            }}
          >
            <div className="avatar">
              {u.firstName?.[0]}
              {u.lastName?.[0]}
            </div>
            <div>
              <div className="name">
                {u.firstName} {u.lastName}
              </div>
              <div className="email">{u.email}</div>
            </div>
          </div>
        ))}
        {!loading && query.length >= 2 && results.length === 0 && (
          <p style={{ color: '#8888aa', fontSize: '13px', padding: '8px' }}>
            No users found
          </p>
        )}
      </div>
    </div>
  );
}

export default UserSearch;
