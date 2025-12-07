import api from './api';

/**
 * Authentication service
 */
export const authService = {
  /**
   * Register a new user
   */
  async register(username, email, password) {
    const response = await api.post('/auth/register', {
      username,
      email,
      password,
    });
    return response.data;
  },

  /**
   * Login user
   */
  async login(email, password) {
    const response = await api.post('/auth/login', {
      email,
      password,
    });
    return response.data;
  },

  /**
   * Logout user
   */
  async logout() {
    try {
      await api.post('/auth/logout');
    } catch (error) {
      console.error('Logout error:', error);
    }
  },

  /**
   * Get current user
   */
  async getCurrentUser() {
    const response = await api.get('/auth/me');
    return response.data;
  },

  /**
   * Refresh token
   */
  async refreshToken(refreshToken) {
    const response = await api.post('/auth/refresh-token', {
      refreshToken,
    });
    return response.data;
  },
};
