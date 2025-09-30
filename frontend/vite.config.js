import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue(),tailwindcss(),],
  server: {
    host: 'localhost',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080/api',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '')
      },
      '/uploads': {
        target: 'http://localhost:8080/uploads',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/uploads/, '')
      }
    }
  },

})
