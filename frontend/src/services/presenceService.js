import api from './api';

const presenceService = {
  async getOnlineUsers() {
    const response = await api.get('/api/presence/online');
    return response.data.data;
  },

  async isUserOnline(userId) {
    const response = await api.get(`/api/presence/${userId}`);
    return response.data.data;
  },
};

export default presenceService;
