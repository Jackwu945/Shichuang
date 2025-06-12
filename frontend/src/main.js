import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
// Import Tailwind CSS styles
import './assets/main.css';

// Import Element Plus for code editor
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

createApp(App)
  .use(router)
  .use(ElementPlus)
  .mount('#app')