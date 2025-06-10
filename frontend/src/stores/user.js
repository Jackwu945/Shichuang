// src/stores/user.js
import { defineStore } from 'pinia';

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: null,
    token: null,
    username: null,
    role: null
  }),

  actions: {
    setUser(userData) {
      this.userId = userData.userId;
      this.token = userData.token;
      this.username = userData.username;
      this.role = userData.role;
    },

    clearUser() {
      this.userId = null;
      this.token = null;
      this.username = null;
      this.role = null;
    }
  },

  persist: true
});