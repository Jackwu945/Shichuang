<template>
  <div class="page-wrapper bg-sky-50 min-h-screen py-10">
    <div class="max-w-5xl mx-auto px-4">
      <div class="bg-white rounded-2xl shadow-xl overflow-hidden">
        <div class="bg-gradient-to-r from-blue-600 to-indigo-600 px-6 py-8 text-white">
          <p class="text-sm tracking-wide uppercase opacity-80">最新动态</p>
          <h1 class="mt-2 text-3xl font-semibold">校园公告栏</h1>
          <p class="mt-3 text-white/80">每日发布的重要提醒、活动安排与系统通知，请及时查看。</p>
        </div>

        <div class="px-6 py-8 space-y-6">
          <!-- 搜索与筛选 -->
          <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div class="flex-1">
              <input
                v-model="query"
                type="text"
                placeholder="搜索标题或内容..."
                class="w-full border rounded-lg px-4 py-2 shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-200"
              />
            </div>
            <div class="flex items-center gap-3">
              <button
                @click="resetFilters"
                class="text-sm px-3 py-2 rounded-md bg-gray-100 hover:bg-gray-200"
              >
                重置
              </button>
              <div class="text-sm text-gray-500">共 {{ filteredCount }} 条公告</div>
            </div>
          </div>

          <div v-if="loading" class="flex flex-col items-center justify-center py-16 text-gray-500">
            <svg class="animate-spin h-10 w-10 text-blue-500" viewBox="0 0 24 24" fill="none">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" />
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
            </svg>
            <p class="mt-4">正在加载公告，请稍候...</p>
          </div>

          <div v-else-if="error" class="p-4 rounded-xl bg-red-50 text-red-600 border border-red-100">
            {{ error }}
          </div>

          <div v-else-if="filteredCount === 0" class="py-16 text-center text-gray-500">
            <p class="text-lg font-medium">暂无匹配公告</p>
            <p class="mt-2 text-sm">尝试修改搜索关键字或稍后再试。</p>
          </div>

          <div v-else class="space-y-6">
            <div
              v-for="announcement in paginatedAnnouncements"
              :key="announcement.id"
              class="bg-white border border-gray-100 rounded-2xl p-6 shadow hover:shadow-lg transition"
            >
              <div class="flex flex-wrap items-start gap-4">
                <div class="flex-1 min-w-0">
                  <p class="text-sm text-gray-400">公告编号 #{{ announcement.id }}</p>
                  <h2 class="text-2xl font-semibold text-gray-900 mt-1 truncate">{{ announcement.title }}</h2>
                </div>
                <span
                  class="px-4 py-1 rounded-full text-sm font-medium shrink-0"
                  :class="announcement.active ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-200 text-gray-600'"
                >
                  {{ announcement.active ? '已发布' : '草稿' }}
                </span>
              </div>

              <p class="mt-4 text-gray-700 leading-relaxed whitespace-pre-line">
                <span v-if="isExpanded(announcement.id)">
                  {{ announcement.content }}
                </span>
                <span v-else>
                  {{ excerpt(announcement.content, 220) }}
                </span>
              </p>

              <div class="mt-5 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 text-sm text-gray-500">
                <div class="flex items-center gap-2">
                  <span class="px-2.5 py-1 rounded-full bg-blue-50 text-blue-600 text-xs font-medium">发布人</span>
                  <span class="font-medium text-gray-700">{{ announcement.creator_name || '系统' }}</span>
                </div>
                <div class="flex items-center gap-2">
                  <div class="flex items-center gap-3">
                    <div class="text-gray-400 text-xs">{{ formatDate(announcement.created_time) }}</div>
                    <div class="flex items-center gap-2">
                      <button
                        @click="toggleExpand(announcement.id)"
                        class="text-sm text-blue-600 hover:underline"
                      >
                        {{ isExpanded(announcement.id) ? '收起' : '展开全文' }}
                      </button>
                      <router-link
                        :to="{ name: 'AnnouncementDetail', params: { id: announcement.id } }"
                        class="text-sm text-indigo-600 bg-indigo-50 px-3 py-1 rounded-md hover:bg-indigo-100"
                      >
                        查看详情
                      </router-link>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 分页 -->
            <div class="flex items-center justify-between pt-2">
              <div class="text-sm text-gray-500">第 {{ page }} / {{ totalPages }} 页</div>
              <div class="flex items-center gap-2">
                <button
                  @click="prevPage"
                  :disabled="page === 1"
                  class="px-3 py-1 rounded-md bg-gray-100 hover:bg-gray-200 disabled:opacity-50"
                >
                  上一页
                </button>
                <button
                  @click="nextPage"
                  :disabled="page === totalPages"
                  class="px-3 py-1 rounded-md bg-gray-100 hover:bg-gray-200 disabled:opacity-50"
                >
                  下一页
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';

const announcements = ref([]);
const loading = ref(true);
const error = ref(null);

const query = ref('');
const page = ref(1);
const perPage = ref(6);
const expanded = ref(new Set());

const formatDate = (dateString) => {
  if (!dateString) return '';
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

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
    const response = await axios.get('/api/announcements', {
      headers: { Authorization: `${token}` }
    });

    if (response.data.success) {
      // 仅展示已发布的公告（按时间降序）
      announcements.value = response.data.data
        .filter((a) => a.active)
        .sort((a, b) => new Date(b.created_time) - new Date(a.created_time));
    } else {
      error.value = response.data.message || '获取公告失败';
    }
  } catch (err) {
    error.value = err.message || '获取数据时发生错误';
  } finally {
    loading.value = false;
  }
};

onMounted(fetchAnnouncements);

// 交互函数
const excerpt = (text = '', max = 200) => {
  if (!text) return '';
  const cleaned = text.replace(/\n{2,}/g, '\n');
  return cleaned.length > max ? cleaned.slice(0, max).trim() + '...' : cleaned;
};

const toggleExpand = (id) => {
  if (expanded.value.has(id)) expanded.value.delete(id);
  else expanded.value.add(id);
};

const isExpanded = (id) => expanded.value.has(id);

const resetFilters = () => {
  query.value = '';
  page.value = 1;
};

const filteredAnnouncements = computed(() => {
  const q = query.value.trim().toLowerCase();
  if (!q) return announcements.value;
  return announcements.value.filter(a => {
    return (a.title || '').toLowerCase().includes(q) || (a.content || '').toLowerCase().includes(q);
  });
});

const filteredCount = computed(() => filteredAnnouncements.value.length);

const totalPages = computed(() => Math.max(1, Math.ceil(filteredCount.value / perPage.value)));

const paginatedAnnouncements = computed(() => {
  const start = (page.value - 1) * perPage.value;
  return filteredAnnouncements.value.slice(start, start + perPage.value);
});

const prevPage = () => {
  if (page.value > 1) page.value--;
};

const nextPage = () => {
  if (page.value < totalPages.value) page.value++;
};
</script>
