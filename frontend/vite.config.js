import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 保持长连接并避免代理超时，便于支持 SSE/流式接口
        ws: true,
        timeout: 0,
        proxyTimeout: 0,
        headers: {
          connection: 'keep-alive'
        },
        configure: (proxy) => {
          // 确保代理请求也设置 keep-alive
          proxy.on('proxyReq', (proxyReq) => {
            try {
              proxyReq.setHeader('Connection', 'keep-alive')
            } catch (e) {
              // 忽略设置头失败
            }
          })
        }
      }
    }
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  }
})
