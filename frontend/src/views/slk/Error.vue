<template>
  <div class="error-page">
    <div class="error-card">
      <div class="error-badge">
        <span class="dot"></span>
        <span class="label">Link Notice</span>
      </div>

      <h1 class="title">链接暂时无法访问</h1>
      <p class="subtitle">
        我们在为你打开目标页面时遇到了一点问题，可能是链接已失效或配置异常。
      </p>

      <div class="panel">
        <div class="panel-header">
          <span class="icon">!</span>
          <span>提示信息</span>
        </div>
        <p class="panel-body">
          {{ message || '请稍后重试，或联系分享者 / 管理员获取新的访问链接。' }}
        </p>
      </div>

      <div class="footer">
        <div class="brand">
          <span class="brand-mark"></span>
          <span class="brand-text">STAR·LINK</span>
        </div>
        <button class="btn" type="button" @click="goBack">
          返回上一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  message?: string
}>()

const goBack = () => {
  if (window.history.length > 1) {
    window.history.back()
  } else {
    window.location.href = '/'
  }
}
</script>

<style scoped>
.error-page {
  min-height: 100vh;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: radial-gradient(circle at top, #1f2937 0, #020617 55%, #000 100%);
  color: #e5e7eb;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
    "Helvetica Neue", Arial, sans-serif;
}

.error-card {
  width: 100%;
  max-width: 460px;
  padding: 32px 26px 26px;
  border-radius: 24px;
  background: rgba(15, 23, 42, 0.9);
  box-shadow:
    0 22px 70px rgba(15, 23, 42, 0.85),
    0 0 0 1px rgba(148, 163, 184, 0.12);
  backdrop-filter: blur(18px);
  position: relative;
  overflow: hidden;
}

.error-card::before {
  content: "";
  position: absolute;
  inset: -40%;
  background:
    radial-gradient(circle at 0% 0%, rgba(56, 189, 248, 0.28), transparent 55%),
    radial-gradient(circle at 100% 100%, rgba(168, 85, 247, 0.35), transparent 55%);
  opacity: 0.55;
  mix-blend-mode: screen;
  pointer-events: none;
}

.error-badge {
  position: relative;
  z-index: 1;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  background: rgba(15, 23, 42, 0.75);
  color: #bfdbfe;
  border: 1px solid rgba(59, 130, 246, 0.5);
}

.error-badge .dot {
  width: 7px;
  height: 7px;
  border-radius: 999px;
  background: radial-gradient(circle at 30% 30%, #a5b4fc, #60a5fa);
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.3);
}

.title {
  position: relative;
  z-index: 1;
  margin: 18px 0 8px;
  font-size: 22px;
  line-height: 1.25;
  font-weight: 700;
  color: #f9fafb;
}

.subtitle {
  position: relative;
  z-index: 1;
  font-size: 13px;
  color: #9ca3af;
  margin-bottom: 22px;
}

.panel {
  position: relative;
  z-index: 1;
  padding: 14px;
  border-radius: 16px;
  background: rgba(15, 23, 42, 0.85);
  border: 1px solid rgba(148, 163, 184, 0.45);
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 4px;
  color: #f97373;
}

.panel-header .icon {
  width: 18px;
  height: 18px;
  border-radius: 999px;
  background: radial-gradient(circle at 30% 30%, #fecaca, #f87171);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #111827;
}

.panel-body {
  font-size: 13px;
  color: #e5e7eb;
  line-height: 1.6;
}

.footer {
  position: relative;
  z-index: 1;
  margin-top: 22px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #6b7280;
}

.brand {
  display: flex;
  align-items: center;
  gap: 6px;
}

.brand-mark {
  width: 18px;
  height: 18px;
  border-radius: 999px;
  background:
    radial-gradient(circle at 30% 30%, #fcd34d, #fb7185),
    radial-gradient(circle at 70% 70%, #38bdf8, #6366f1);
  box-shadow: 0 0 18px rgba(129, 140, 248, 0.85);
}

.brand-text {
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.btn {
  padding: 6px 14px;
  border-radius: 999px;
  border: none;
  cursor: pointer;
  background: linear-gradient(135deg, #38bdf8, #6366f1);
  color: #f9fafb;
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-weight: 600;
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.5);
  transition: transform 0.15s ease, box-shadow 0.15s ease, opacity 0.15s ease;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 14px 30px rgba(37, 99, 235, 0.6);
}

.btn:active {
  transform: translateY(0);
  box-shadow: 0 6px 15px rgba(37, 99, 235, 0.5);
  opacity: 0.9;
}

@media (max-width: 480px) {
  .error-card {
    padding: 24px 18px 18px;
    border-radius: 20px;
  }

  .title {
    font-size: 19px;
  }
}
</style>

