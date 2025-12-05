<template>
  <div class="page-wrapper bg-sky-50 min-h-screen p-6">
    <div class="max-w-6xl mx-auto">
      <!-- Header -->
      <div class="flex items-center justify-between">
        <h1 class="text-2xl font-semibold text-gray-800">公告管理</h1>
        <div class="flex items-center gap-3">
          <input v-model="q" placeholder="搜索标题或内容..." class="px-3 py-2 border rounded-md bg-white shadow-sm focus:outline-none" />
          <button @click="resetFilters" class="px-3 py-2 bg-gray-100 rounded-md">重置</button>
        </div>
      </div>

      <div class="grid lg:grid-cols-2 gap-6">
        <!-- Form Card -->
        <div class="bg-white rounded-2xl shadow p-6">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-lg font-medium">{{ isEditing ? '编辑公告' : '创建公告' }}</h2>
            <div class="text-sm text-gray-500">{{ formPreview }}</div>
          </div>

          <form @submit.prevent="saveAnnouncement" class="space-y-4">
            <div>
              <label class="block text-sm text-gray-700 mb-1">标题</label>
              <input v-model="form.title" required class="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-200" />
            </div>

            <div>
              <label class="block text-sm text-gray-700 mb-1">内容</label>
              <textarea v-model="form.content" rows="6" required class="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-200"></textarea>
            </div>

            <div class="flex items-center justify-between">
              <label class="inline-flex items-center gap-2">
                <input type="checkbox" v-model="form.active" class="rounded border-gray-300 text-blue-600" />
                <span class="text-sm text-gray-700">公开展示</span>
              </label>

              <div class="flex items-center gap-2">
                <button type="submit" :disabled="saving" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-60">
                  {{ saving ? '保存中...' : (isEditing ? '更新公告' : '创建公告') }}
                </button>
                <button v-if="isEditing" type="button" @click="cancelEdit" class="px-4 py-2 bg-white border rounded-md">取消</button>
              </div>
            </div>

            <div v-if="formError" class="text-sm text-red-600">{{ formError }}</div>
          </form>
        </div>

        <!-- Announcements List -->
        <div class="bg-white rounded-2xl shadow p-6">
          <div class="flex items-center justify-between mb-4">
            <h2 class="text-lg font-medium">所有公告</h2>
            <div class="text-sm text-gray-500">共 {{ filtered.length }} 条</div>
          </div>

          <div v-if="loading" class="py-8 text-center text-gray-500">
            <div class="inline-block animate-spin rounded-full h-8 w-8 border-4 border-gray-300 border-t-blue-600 mb-2"></div>
            加载中...
          </div>

          <div v-else-if="error" class="p-3 bg-red-50 text-red-700 rounded">{{ error }}</div>

          <div v-else>
            <div class="overflow-x-auto">
              <table class="w-full text-sm">
                <thead class="text-xs text-gray-500">
                  <tr class="border-b">
                    <th class="py-2 text-left">标题</th>
                    <th class="py-2 text-left">创建时间</th>
                    <th class="py-2 text-left">创建者</th>
                    <th class="py-2 text-left">状态</th>
                    <th class="py-2 text-left">操作</th>
                  </tr>
                </thead>
                <tbody class="text-gray-700">
                  <tr v-for="a in pageItems" :key="a.id" class="hover:bg-gray-50">
                    <td class="py-3 max-w-[200px] truncate">{{ a.title }}</td>
                    <td class="py-3">{{ formatDate(a.created_time) }}</td>
                    <td class="py-3">{{ a.creator_name || '系统' }}</td>
                    <td class="py-3">
                      <button @click="toggleActive(a)" :disabled="toggling[a.id]" class="px-2 py-1 rounded-full text-xs"
                              :class="a.active ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-100 text-gray-700'">
                        {{ a.active ? '已发布' : '草稿' }}
                      </button>
                    </td>
                    <td class="py-3 space-x-2">
                      <button @click="startEdit(a)" class="text-blue-600">编辑</button>
                      <button @click="preview(a)" class="text-indigo-600">预览</button>
                      <button @click="confirmDelete(a.id)" class="text-red-600">删除</button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- Pagination -->
            <div class="mt-4 flex items-center justify-between">
              <div class="text-sm text-gray-500">第 {{ page }} / {{ totalPages }} 页</div>
              <div class="flex items-center gap-2">
                <button @click="prevPage" :disabled="page===1" class="px-3 py-1 bg-gray-100 rounded">上一页</button>
                <button @click="nextPage" :disabled="page===totalPages" class="px-3 py-1 bg-gray-100 rounded">下一页</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Preview Modal -->
      <div v-if="showPreview" class="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
        <div class="bg-white rounded-xl max-w-2xl w-full p-6 shadow-lg">
          <div class="flex items-start justify-between">
            <h3 class="text-xl font-semibold">{{ selected.title }}</h3>
            <button @click="closePreview" class="text-gray-400 hover:text-gray-700">关闭</button>
          </div>
          <div class="mt-3 text-xs text-gray-500">发布者：{{ selected.creator_name || '系统' }} · {{ formatDate(selected.created_time) }}</div>
          <div class="mt-4 prose max-w-none text-gray-700"><pre class="whitespace-pre-wrap">{{ selected.content }}</pre></div>
          <div class="mt-4 flex justify-end">
            <button @click="closePreview" class="px-4 py-2 bg-gray-100 rounded-md">关闭</button>
            <button v-if="!selected.active" @click="editFromPreview" class="ml-2 px-4 py-2 bg-blue-600 text-white rounded-md">编辑此公告</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import axios from 'axios';

const announcements = ref([]);
const loading = ref(true);
const error = ref(null);

const q = ref('');
const page = ref(1);
const perPage = ref(8);

const form = reactive({
  title: '',
  content: '',
  active: true
});
const isEditing = ref(false);
const editingId = ref(null);
const saving = ref(false);
const formError = ref(null);

const selected = reactive({}); // 预览数据
const showPreview = ref(false);
const toggling = reactive({});

const getCookie = (name) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
  return null;
};

const fetchAnnouncements = async () => {
  try {
    loading.value = true;
    const token = getCookie('token');
    const res = await axios.get('/api/announcements', { headers: { Authorization: `${token}` } });
    if (res.data.success) announcements.value = res.data.data.sort((a,b)=>new Date(b.created_time)-new Date(a.created_time));
    else error.value = res.data.message || '获取公告失败';
  } catch (err) {
    error.value = err.message || '获取公告失败';
  } finally {
    loading.value = false;
  }
};

onMounted(fetchAnnouncements);

// computed & pagination
const filtered = computed(() => {
  const kk = q.value.trim().toLowerCase();
  if (!kk) return announcements.value;
  return announcements.value.filter(a => (a.title||'').toLowerCase().includes(kk) || (a.content||'').toLowerCase().includes(kk));
});

const totalPages = computed(()=> Math.max(1, Math.ceil(filtered.value.length / perPage.value)));
const pageItems = computed(()=>{
  const start = (page.value-1)*perPage.value;
  return filtered.value.slice(start, start+perPage.value);
});

const prevPage = () => { if (page.value>1) page.value--; };
const nextPage = () => { if (page.value<totalPages.value) page.value++; };

const formatDate = (d)=> {
  if (!d) return '';
  return new Date(d).toLocaleString('zh-CN',{year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit'});
};

// form actions
const resetForm = ()=> {
  form.title=''; form.content=''; form.active=true;
  isEditing.value=false; editingId.value=null; formError.value=null;
};

const saveAnnouncement = async ()=> {
  if (!form.title.trim() || !form.content.trim()) { formError.value = '标题和内容不能为空'; return; }
  saving.value = true; formError.value = null;
  try {
    const token = getCookie('token');
    const headers = { Authorization: `${token}` };
    let res;
    if (isEditing.value) {
      res = await axios.put(`/api/announcements/${editingId.value}`, { ...form }, { headers });
    } else {
      res = await axios.post('/api/announcements', { ...form }, { headers });
    }
    if (res.data.success) {
      resetForm();
      await fetchAnnouncements();
    } else {
      formError.value = res.data.message || '保存失败';
    }
  } catch (err) {
    formError.value = err.message || '保存失败';
  } finally {
    saving.value = false;
  }
};

const startEdit = (a) => {
  form.title = a.title; form.content = a.content; form.active = a.active;
  isEditing.value = true; editingId.value = a.id; window.scrollTo({top:0,behavior:'smooth'});
};

const cancelEdit = () => resetForm();

const confirmDelete = (id) => {
  if (!confirm('确定要删除这条公告吗？此操作不可恢复。')) return;
  deleteAnnouncement(id);
};

const deleteAnnouncement = async (id) => {
  try {
    const token = getCookie('token');
    const res = await axios.delete(`/api/announcements/${id}`, { headers: { Authorization: `${token}` } });
    if (res.data.success) {
      await fetchAnnouncements();
    } else {
      alert(res.data.message || '删除失败');
    }
  } catch (err) {
    alert(err.message || '删除失败');
  }
};

// toggle active state
const toggleActive = async (a) => {
  toggling[a.id] = true;
  try {
    const token = getCookie('token');
    const res = await axios.put(`/api/announcements/${a.id}`, { ...a, active: !a.active }, { headers: { Authorization: `${token}` } });
    if (res.data.success) {
      a.active = !a.active;
    } else {
      alert(res.data.message || '更新状态失败');
    }
  } catch (err) {
    alert(err.message || '更新状态失败');
  } finally {
    toggling[a.id] = false;
  }
};

// preview
const preview = (a) => {
  Object.assign(selected, a);
  showPreview.value = true;
};
const closePreview = ()=> { showPreview.value = false; };
const editFromPreview = ()=> { startEdit(selected); closePreview(); };

const resetFilters = ()=> { q.value=''; page.value=1; };

</script>

<style scoped>
/* 少量调整，主要靠 Tailwind */
.prose pre { white-space: pre-wrap; }
</style>
