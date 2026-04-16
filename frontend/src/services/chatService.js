import api from './api';

const chatService = {
  async getConversations() {
    const response = await api.get('/api/conversations');
    return response.data.data;
  },

  async getConversation(id) {
    const response = await api.get(`/api/conversations/${id}`);
    return response.data.data;
  },

  async createConversation(participantIds, name = null) {
    const response = await api.post('/api/conversations', {
      participantIds,
      name,
    });
    return response.data.data;
  },

  async getMessages(conversationId, cursor = null, limit = 50) {
    const params = { limit };
    if (cursor) params.cursor = cursor;
    const response = await api.get(`/api/messages/${conversationId}`, { params });
    return response.data.data;
  },

  async markAsRead(conversationId) {
    await api.put(`/api/messages/${conversationId}/read`);
  },

  async searchUsers(query) {
    const response = await api.get(`/api/users/search?q=${encodeURIComponent(query)}`);
    return response.data.data;
  },
};

export default chatService;
