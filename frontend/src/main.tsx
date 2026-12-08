import React from "react";
import ReactDOM from "react-dom/client";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter } from "react-router-dom";
import App from "./App";
import "./styles.css";

try {
  const preferences = JSON.parse(localStorage.getItem("stockpilot.preferences") ?? "{}") as { darkMode?: boolean };
  document.documentElement.dataset.theme = preferences.darkMode ? "dark" : "light";
} catch {
  document.documentElement.dataset.theme = "light";
}

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, staleTime: 60_000 } },
});

ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <App />
      </BrowserRouter>
    </QueryClientProvider>
  </React.StrictMode>,
);
