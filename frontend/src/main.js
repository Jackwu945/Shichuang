import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
// Import Tailwind CSS styles
import './assets/main.css';
createApp(App)
  .use(router)
  .mount('#app')