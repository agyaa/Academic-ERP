import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The dev server must stay on port 5173: the backend's CORS rule and the
// Google OAuth redirect flow expect the frontend at http://localhost:5173.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});
