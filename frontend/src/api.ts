import type { HistoryRange, Holding, PortfolioAlert, PortfolioSummary, Recommendation, StockHistory } from "./types";

export interface InvestorProfile {
  investableAmount: number;
  riskTolerance: "LOW" | "MEDIUM" | "HIGH";
  timeHorizon: "UNDER_1Y" | "YEARS_1_TO_5" | "OVER_5Y";
  includedSectors: string;
  avoidedSectors: string;
}

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    ...init,
    headers: { "Content-Type": "application/json", ...init?.headers },
  });
  if (!response.ok) {
    const body = await response.json().catch(() => undefined) as { error?: string } | undefined;
    throw new Error(body?.error ?? `Request failed (${response.status}).`);
  }
  return response.json() as Promise<T>;
}

export async function fetchHistory(
  ticker: string,
  range: HistoryRange,
  signal?: AbortSignal,
): Promise<StockHistory> {
  return request<StockHistory>(
    `/api/stocks/${encodeURIComponent(ticker)}/history?range=${range}`,
    { signal },
  );
}

export function saveProfile(profile: InvestorProfile): Promise<InvestorProfile> {
  return request("/api/profile", { method: "POST", body: JSON.stringify(profile) });
}

export function fetchRecommendations(): Promise<Recommendation[]> {
  return request("/api/recommendations");
}

export function fetchPortfolio(): Promise<PortfolioSummary> {
  return request("/api/portfolio");
}

export interface NewHolding {
  ticker: string;
  name: string;
  shares: number;
  buyPrice: number;
  hardStopPercent?: number;
  trailingStopPercent?: number;
  takeProfitPercent?: number;
}

export function addHolding(holding: NewHolding): Promise<Holding> {
  return request("/api/holdings", { method: "POST", body: JSON.stringify(holding) });
}

export function fetchAlerts(): Promise<PortfolioAlert[]> {
  return request("/api/alerts");
}

export function markAlertRead(id: number): Promise<PortfolioAlert> {
  return request(`/api/alerts/${id}/read`, { method: "POST" });
}

export function saveNotificationPreferences(preferences: { emailEnabled: boolean; emailAddress: string }): Promise<{ emailEnabled: boolean; emailAddress: string }> {
  return request("/api/settings/notifications", { method: "PUT", body: JSON.stringify(preferences) });
}
