import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api/vacancies': 'http://localhost:8082',
       '/api/auth': 'http://127.0.0.1:8081',
    },
  },
})