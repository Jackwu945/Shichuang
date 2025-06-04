<template>
    <nav>
      <router-link to="/">Home</router-link> |
      <router-link to="/announcements">Announcements</router-link>
      <router-link v-if="isAdmin" to="/admin/announcements">Manage Announcements</router-link>
    </nav>
    <router-view />
  </template>

  <script setup>
  import { ref, onMounted } from 'vue';

  const isAdmin = ref(false);

  onMounted(() => {
    const userRole = localStorage.getItem('userRole');
    isAdmin.value = userRole === 'ROLE_ADMIN';
  });
  </script>

  <style>
  nav {
    padding: 30px;
  }

  nav a {
    font-weight: bold;
    color: #2c3e50;
    margin-right: 10px;
  }

  nav a.router-link-exact-active {
    color: #42b983;
  }
  </style>