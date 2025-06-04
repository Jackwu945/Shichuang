<template>
  <div class="announcement-management">
    <h1>Announcement Management</h1>

    <div class="form-container">
      <h2>{{ isEditing ? 'Edit Announcement' : 'Create New Announcement' }}</h2>
      <form @submit.prevent="saveAnnouncement">
        <div class="form-group">
          <label for="title">Title:</label>
          <input id="title" v-model="form.title" required />
        </div>

        <div class="form-group">
          <label for="content">Content:</label>
          <textarea id="content" v-model="form.content" rows="5" required></textarea>
        </div>

        <div class="form-group">
          <label>
            <input type="checkbox" v-model="form.active" />
            Active
          </label>
        </div>

        <div class="button-group">
          <button type="submit">{{ isEditing ? 'Update' : 'Create' }}</button>
          <button v-if="isEditing" type="button" @click="cancelEdit">Cancel</button>
        </div>
      </form>
    </div>

    <div class="announcements-list">
      <h2>All Announcements</h2>
      <div v-if="loading">Loading...</div>
      <div v-else-if="error">{{ error }}</div>
      <table v-else>
        <thead>
          <tr>
            <th>Title</th>
            <th>Created</th>
            <th>Creator</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="announcement in announcements" :key="announcement.id">
            <td>{{ announcement.title }}</td>
            <td>{{ formatDate(announcement.createdTime) }}</td>
            <td>{{ announcement.creatorName }}</td>
            <td>{{ announcement.active ? 'Active' : 'Inactive' }}</td>
            <td>
              <button @click="editAnnouncement(announcement)">Edit</button>
              <button @click="deleteAnnouncement(announcement.id)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const announcements = ref([]);
const loading = ref(true);
const error = ref(null);
const isEditing = ref(false);
const editingId = ref(null);

const form = ref({
  title: '',
  content: '',
  active: true
});

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString();
};

const fetchAnnouncements = async () => {
  try {
    loading.value = true;
    const token = localStorage.getItem('token');
    const response = await axios.get('/api/announcements', {
      headers: { Authorization: `Bearer ${token}` }
    });

    if (response.data.code === 200) {
      announcements.value = response.data.data;
    } else {
      error.value = response.data.message || 'Failed to load announcements';
    }
  } catch (err) {
    error.value = err.message || 'An error occurred';
  } finally {
    loading.value = false;
  }
};

const saveAnnouncement = async () => {
  try {
    const token = localStorage.getItem('token');
    const headers = { Authorization: `Bearer ${token}` };

    if (isEditing.value) {
      await axios.put(`/api/announcements/${editingId.value}`, form.value, { headers });
    } else {
      await axios.post('/api/announcements', form.value, { headers });
    }

    resetForm();
    fetchAnnouncements();
  } catch (err) {
    error.value = err.message || 'Failed to save announcement';
  }
};

const editAnnouncement = (announcement) => {
  form.value.title = announcement.title;
  form.value.content = announcement.content;
  form.value.active = announcement.active;
  isEditing.value = true;
  editingId.value = announcement.id;
};

const cancelEdit = () => {
  resetForm();
};

const resetForm = () => {
  form.value = {
    title: '',
    content: '',
    active: true
  };
  isEditing.value = false;
  editingId.value = null;
};

const deleteAnnouncement = async (id) => {
  if (!confirm('Are you sure you want to delete this announcement?')) {
    return;
  }

  try {
    const token = localStorage.getItem('token');
    await axios.delete(`/api/announcements/${id}`, {
      headers: { Authorization: `Bearer ${token}` }
    });
    fetchAnnouncements();
  } catch (err) {
    error.value = err.message || 'Failed to delete announcement';
  }
};

onMounted(() => {
  fetchAnnouncements();
});
</script>

<style scoped>
.announcement-management {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.form-container {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 5px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.button-group {
  display: flex;
  gap: 10px;
}

button {
  padding: 8px 16px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background-color: #3aa876;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 10px;
  border: 1px solid #ddd;
  text-align: left;
}

th {
  background-color: #f2f2f2;
}
</style>