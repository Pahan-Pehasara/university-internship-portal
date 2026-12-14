import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api/auth': 'http://127.0.0.1:8081',
      '/api/students': 'http://127.0.0.1:8081',
      '/api/vacancies': 'http://127.0.0.1:8082',
      '/api/placements': 'http://127.0.0.1:8083',
      '/api/applications': 'http://127.0.0.1:8083',
      '/api/recruiter': 'http://127.0.0.1:8083',
    },
  },
})
