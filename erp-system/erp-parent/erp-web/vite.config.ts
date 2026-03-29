import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

// https://vite.dev/config/
export default defineConfig(({ mode }) => ({
  plugins: [react()],
  // 根据mode设置base路径
  // 开发环境 base: '/dev/'
  // 生产环境 base: '/'
  base: mode === 'development' ? '/dev/' : '/',
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      // 开发环境API代理
      '/dev-api': {
        target: 'http://localhost:9001',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/dev-api/, ''),
      },
      // 生产环境API代理（本地调试时使用）
      '/api': {
        target: 'http://localhost:8001',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
  build: {
    outDir: mode === 'development' ? 'dist-dev' : 'dist',
    sourcemap: mode === 'development',
  },
}))
