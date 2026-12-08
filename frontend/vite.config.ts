import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { "/api": "http://localhost:8080", "/actuator": "http://localhost:8080", "/v3/api-docs": "http://localhost:8080", "/swagger-ui.html": "http://localhost:8080" },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes("/node_modules/recharts/") || id.includes("/node_modules/d3-")) return "charts";
          if (id.includes("/node_modules/react/") || id.includes("/node_modules/react-dom/")
              || id.includes("/node_modules/react-router") || id.includes("/node_modules/@tanstack/")) return "react-vendor";
        },
      },
    },
  },
  test: { environment: "jsdom", setupFiles: "./src/test-setup.ts" },
});
