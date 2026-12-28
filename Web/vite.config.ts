import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

const RENDER_TARGET = 'https://sfood-backend.onrender.com';

export default defineConfig({
  plugins: [react()],
  optimizeDeps: {
    exclude: ['maplibre-gl'],
  },
  server: {
    port: 5173,
    open: false,
    proxy: {
      '/api': {
        target: RENDER_TARGET,
        changeOrigin: true,
        secure: true,
        timeout: 90000,
        proxyTimeout: 90000,
      },
      '/actuator': {
        target: RENDER_TARGET,
        changeOrigin: true,
        secure: true,
        timeout: 90000,
        proxyTimeout: 90000,
      },
    },
  },
});
