import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { fileURLToPath } from 'url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        ws: true,
        configure: (proxy) => {
          proxy.on('proxyReq', (proxyReq, req) => {
            // SSE 请求：设置长连接头
            if (req.url && (req.url.includes('/stream') || req.url.includes('/sse'))) {
              proxyReq.setHeader('Connection', 'keep-alive')
              proxyReq.setHeader('Cache-Control', 'no-cache')
            }
          })
          proxy.on('proxyRes', (proxyRes, req) => {
            // SSE 响应：立即刷新响应头，禁用缓冲
            if (req.url && (req.url.includes('/stream') || req.url.includes('/sse'))) {
              proxyRes.headers['cache-control'] = 'no-cache'
              proxyRes.headers['connection'] = 'keep-alive'
              proxyRes.headers['x-accel-buffering'] = 'no'
            }
          })
          proxy.on('error', (err, req, res) => {
            // SSE 连接断开时不打印完整堆栈，避免日志刷屏
            if (req.url && (req.url.includes('/stream') || req.url.includes('/sse'))) {
              res.writeHead(502, { 'Content-Type': 'text/plain' })
              res.end('Proxy error')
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
