import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { beforeEach, describe, expect, it, vi } from "vitest";
import HistoryChart from "./HistoryChart";

vi.mock("recharts", () => ({
  Area: () => null,
  AreaChart: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
  CartesianGrid: () => null,
  Line: () => null,
  ResponsiveContainer: () => <div>Chart loaded</div>,
  Tooltip: () => null,
  XAxis: () => null,
  YAxis: () => null,
}));

describe("HistoryChart", () => {
  beforeEach(() => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ ticker: "VOO", range: "1M", percentChange: -2.25, points: [] }),
    }));
  });

  it("loads range-specific history and presents a down return accessibly", async () => {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    render(<QueryClientProvider client={client}><HistoryChart ticker="VOO" /></QueryClientProvider>);
    fireEvent.click(screen.getByRole("button", { name: "1M" }));
    await waitFor(() => expect(screen.getByText("↓ 2.25%")).toBeInTheDocument());
    expect(fetch).toHaveBeenCalledWith(
      "/api/stocks/VOO/history?range=1M",
      expect.objectContaining({ signal: expect.any(AbortSignal) }),
    );
    expect(screen.getByText("Chart loaded")).toBeInTheDocument();
  });
});
