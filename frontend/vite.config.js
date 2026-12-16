import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Desarrollo local: /api se reenvía al gateway, así el navegador nunca hace
// peticiones a otro origen y no hace falta CORS (D-12).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
