<template>
  <div class="notification-test">
    <h2>通知测试</h2>
    <textarea v-model="message" placeholder="输入要发送的消息" rows="4" style="width:100%"></textarea>
    <div style="margin-top:8px">
      <button @click="send">发送到后端 (RabbitMQ)</button>
    </div>
    <pre v-if="result" style="margin-top:12px">{{ result }}</pre>
    <div style="margin-top:12px">
      <div>连接状态: <strong>{{ connected ? '已连接' : '未连接' }}</strong> &nbsp; 当前连接: {{ connectionUrl || '-' }}</div>
      <h3 style="margin-top:8px">实时消息</h3>
      <div style="max-height:240px; overflow:auto; border:1px solid #eee; padding:8px;">
        <div v-if="streamMessages.length===0" style="color:#999">暂无消息</div>
        <div v-for="(m, idx) in lastMessages" :key="idx" style="padding:4px 0; border-bottom:1px dashed #f0f0f0">{{ m }}</div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NotificationTest',
  data() {
    return {
      message: 'hello from frontend',
      result: null,
      streamMessages: [],
      connected: false,
      connectionUrl: null
    }
  },
  mounted() {
    this.connectSseWithRetry();
  },
  methods: {
    connectSseWithRetry(retry = 0) {
      // show connection attempt
      const maxRetry = 10;
      const baseDelay = 1000; // 1s
      try {
        const token = localStorage.getItem('token');
        // try dev proxy first (same origin /api), fallback to backend origin
        const proxyUrl = token ? `/api/notifications/stream?token=${encodeURIComponent(token)}` : '/api/notifications/stream';
        const backendUrl = token ? `http://localhost:8080/api/notifications/stream?token=${encodeURIComponent(token)}` : 'http://localhost:8080/api/notifications/stream';

        const tryConnect = (url) => {
          if (this._es) {
            try { this._es.close(); } catch (e) {}
            this._es = null;
          }
          const es = new EventSource(url);
          this._es = es;
          es.addEventListener('notification', (e) => {
            this.streamMessages.push(e.data);
          });
          es.onopen = () => {
            console.info('SSE connected to', url);
            this.connected = true;
            this.connectionUrl = url;
          };
          es.onerror = (err) => {
            console.warn('SSE connection error to', url, err);
            this.connected = false;
            try { es.close(); } catch (e) {}
            this._es = null;
            // if proxy URL failed, try backend direct once
            if (url === proxyUrl) {
              console.info('Falling back to backend URL');
              setTimeout(() => tryConnect(backendUrl), 500);
            } else if (retry < maxRetry) {
              const delay = baseDelay * Math.pow(2, retry);
              console.info('Retrying SSE in', delay, 'ms');
              setTimeout(() => this.connectSseWithRetry(retry + 1), delay);
            }
          };
        };

        tryConnect(proxyUrl);
      } catch (e) {
        console.error('SSE not supported or connection failed', e);
        if (retry < 10) setTimeout(() => this.connectSseWithRetry(retry + 1), 1000);
      }
    },
    async send() {
      try {
        const headers = { 'Content-Type': 'application/json' };
        const token = localStorage.getItem('token');
        if (token) headers['Authorization'] = `Bearer ${token}`;

        const res = await fetch('/api/notifications/test', {
          method: 'POST',
          headers,
          body: JSON.stringify({ message: this.message })
        })
        const text = await res.text();
        if (!text) {
          this.result = { status: res.status, ok: res.ok };
        } else {
          try {
            this.result = JSON.parse(text);
          } catch (e) {
            this.result = text;
          }
        }
      } catch (e) {
        this.result = { error: e.message }
      }
    }
  },
  computed: {
    lastMessages() {
      return this.streamMessages.slice(-50).reverse();
    }
  }
}
</script>

<style scoped>
.notification-test { padding: 16px }
button { padding: 6px 12px }
</style>
