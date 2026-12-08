import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Area,
  AreaChart,
  CartesianGrid,
  Line,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { fetchHistory } from "../api";
import type { HistoryRange } from "../types";

const ranges: HistoryRange[] = ["1W", "1M", "6M", "1Y", "5Y"];
const formatPrice = (value: number) =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(value);

export default function HistoryChart({ ticker }: { ticker: string }) {
  const [range, setRange] = useState<HistoryRange>("6M");
  const [compare, setCompare] = useState(false);
  const history = useQuery({
    queryKey: ["history", ticker, range],
    queryFn: ({ signal }) => fetchHistory(ticker, range, signal),
  });
  const benchmark = useQuery({
    queryKey: ["history", "SPY", range],
    queryFn: ({ signal }) => fetchHistory("SPY", range, signal),
    enabled: compare,
  });
  const positive = (history.data?.percentChange ?? 0) >= 0;
  const stroke = positive ? "#16856b" : "#c64d58";
  const firstPrice = history.data?.points[0]?.close ?? 1;
  const chartData = history.data?.points.map((point, index) => {
    const benchmarkPoint = benchmark.data?.points[Math.min(index, (benchmark.data?.points.length ?? 1) - 1)];
    return {
      ...point,
      benchmark: benchmarkPoint ? firstPrice * benchmarkPoint.close / (benchmark.data?.points[0]?.close ?? 1) : undefined,
    };
  });

  return (
    <section className="chart-panel" aria-label={`${ticker} performance chart`}>
      <div className="chart-heading">
        <div>
          <span className="eyebrow">PRICE PERFORMANCE</span>
          <div className="chart-result" aria-live="polite">
            {history.isLoading ? (
              <span className="skeleton result-skeleton" aria-label="Loading return" />
            ) : history.isError ? (
              <span className="muted">History unavailable</span>
            ) : history.data ? (
              <>
                <span className={positive ? "return-positive" : "return-negative"}>
                  {positive ? "↑" : "↓"} {Math.abs(history.data.percentChange).toFixed(2)}%
                </span>
                <span className="muted"> in {range}</span>
              </>
            ) : null}
          </div>
        </div>
        <div className="range-tabs" role="group" aria-label={`${ticker} chart range`}>
          {ranges.map((item) => (
            <button
              type="button"
              key={item}
              aria-pressed={range === item}
              className={range === item ? "range-tab active" : "range-tab"}
              onClick={() => setRange(item)}
            >
              {item}
            </button>
          ))}
        </div>
      </div>

      <div className="chart-body">
        {history.isLoading ? (
          <div className="skeleton chart-skeleton" aria-label="Loading price chart" />
        ) : history.isError ? (
          <div className="chart-message" role="alert">
            {history.error.message}
            <button className="text-button" onClick={() => void history.refetch()}>Try again</button>
          </div>
        ) : history.data ? (
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={chartData} margin={{ top: 8, right: 6, left: -20, bottom: 0 }}>
              <defs>
                <linearGradient id={`fill-${ticker}`} x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor={stroke} stopOpacity={0.18} />
                  <stop offset="100%" stopColor={stroke} stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid vertical={false} stroke="#edf0f4" />
              <XAxis dataKey="date" tickLine={false} axisLine={false} tick={{ fontSize: 10, fill: "#98a2b3" }} minTickGap={30} />
              <YAxis orientation="right" tickLine={false} axisLine={false} tick={{ fontSize: 10, fill: "#98a2b3" }} domain={["auto", "auto"]} tickFormatter={(value: number) => `$${value}`} />
              <Tooltip formatter={(value) => [formatPrice(Number(value)), "Close"]} labelStyle={{ color: "#17212b" }} contentStyle={{ borderRadius: 10, borderColor: "#e8ecf1", fontSize: 12 }} />
              <Area type="monotone" dataKey="close" stroke={stroke} strokeWidth={2} fill={`url(#fill-${ticker})`} activeDot={{ r: 4, strokeWidth: 0 }} />
              {compare && benchmark.data && <Line type="monotone" dataKey="benchmark" name="S&P 500 (relative)" stroke="#778cc5" strokeWidth={1.5} strokeDasharray="4 4" dot={false} activeDot={{ r: 3 }} />}
            </AreaChart>
          </ResponsiveContainer>
        ) : null}
      </div>
      <div className="chart-footer"><span>{compare ? "S&P 500 line indexed to starting price" : "Daily close · data source may be mock"}</span><button type="button" className={compare ? "compare-button compare-active" : "compare-button"} aria-pressed={compare} onClick={() => setCompare((value) => !value)}>Compare S&amp;P 500 <span aria-hidden="true">{compare ? "✓" : "+"}</span></button></div>
    </section>
  );
}
