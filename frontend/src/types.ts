export type HistoryRange = "1W" | "1M" | "6M" | "1Y" | "5Y";

export interface PricePoint {
  date: string;
  close: number;
}

export interface StockHistory {
  ticker: string;
  range: HistoryRange;
  percentChange: number;
  points: PricePoint[];
}

export interface Recommendation {
  ticker: string;
  name: string;
  sector: string;
  allocationPercent: number;
  allocationAmount: number;
  estimatedShares: number;
  riskScore: number;
  suggestedStopLoss: number;
  rationale: string;
  disclaimer: string;
}

export interface Holding {
  id: number;
  ticker: string;
  name: string;
  shares: number;
  buyPrice: number;
  currentPrice: number;
  marketValue: number;
  profitLoss: number;
  profitLossPercent: number;
  allocationPercent: number;
}

export interface PortfolioSummary {
  totalValue: number;
  dayChange: number;
  totalProfitLoss: number;
  totalProfitLossPercent: number;
  holdings: Holding[];
}

export interface PortfolioAlert {
  id: number;
  ticker: string;
  type: string;
  message: string;
  severity: "INFO" | "WARNING" | "CRITICAL";
  createdAt: string;
  readAt: string | null;
  resolvedAt: string | null;
}
