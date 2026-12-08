import { useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, Plus, Trash2 } from "lucide-react";
import { Link } from "react-router-dom";
import { addHolding, fetchPortfolio, type NewHolding } from "../api";

const money = (value: number) => new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(value);

export default function PortfolioPage() {
  const [adding, setAdding] = useState(false);
  const [error, setError] = useState("");
  const [deleteError, setDeleteError] = useState("");
  const preferences = (() => {
    try { return JSON.parse(localStorage.getItem("stockpilot.preferences") ?? "{}") as { hardStopPercent?: number; trailingStopPercent?: number; takeProfitPercent?: number | null }; }
    catch { return {}; }
  })();
  const client = useQueryClient();
  const portfolio = useQuery({ queryKey: ["portfolio"], queryFn: fetchPortfolio });
  const add = useMutation({
    mutationFn: addHolding,
    onSuccess: async () => {
      await client.invalidateQueries({ queryKey: ["portfolio"] });
      setAdding(false);
    },
    onError: (reason: Error) => setError(reason.message),
  });

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const holding: NewHolding = {
      ticker: String(form.get("ticker")).trim().toUpperCase(),
      name: String(form.get("name")).trim(),
      shares: Number(form.get("shares")),
      buyPrice: Number(form.get("buyPrice")),
      hardStopPercent: Number(form.get("hardStopPercent")),
      trailingStopPercent: Number(form.get("trailingStopPercent")),
      takeProfitPercent: form.get("takeProfitPercent") ? Number(form.get("takeProfitPercent")) : undefined,
    };
    add.mutate(holding);
  }

  async function removeHolding(id: number) {
    setDeleteError("");
    try {
      const response = await fetch(`/api/holdings/${id}`, { method: "DELETE" });
      if (!response.ok) throw new Error(`Unable to remove holding (${response.status}).`);
      await client.invalidateQueries({ queryKey: ["portfolio"] });
    } catch (reason) {
      setDeleteError(reason instanceof Error ? reason.message : "Unable to remove holding.");
    }
  }

  return <main className="workspace-page">
    <header className="recommendations-header"><Link to="/" className="brand"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></Link><Link to="/settings" className="edit-profile">Settings</Link></header>
    <div className="workspace-content">
      <Link to="/" className="back-link"><ArrowLeft size={14} /> Dashboard</Link>
      <div className="workspace-heading"><div><span className="eyebrow">YOUR INVESTMENTS</span><h1>Portfolio</h1><p>Keep track of your invested positions and performance.</p></div><button className="primary-inline" onClick={() => setAdding((value) => !value)}><Plus size={15} /> Add holding</button></div>
      {portfolio.isLoading && <div className="skeleton portfolio-loading" aria-label="Loading portfolio" />}
      {portfolio.isError && <p className="form-error" role="alert">{portfolio.error.message}</p>}
      {portfolio.data && <>
        <div className="portfolio-stats"><article><span>TOTAL VALUE</span><strong>{money(portfolio.data.totalValue)}</strong></article><article><span>TODAY’S CHANGE</span><strong className={portfolio.data.dayChange >= 0 ? "positive-text" : "negative-text"}>{portfolio.data.dayChange >= 0 ? "↑" : "↓"} {money(Math.abs(portfolio.data.dayChange))}</strong></article><article><span>TOTAL P/L</span><strong className={portfolio.data.totalProfitLoss >= 0 ? "positive-text" : "negative-text"}>{portfolio.data.totalProfitLoss >= 0 ? "+" : "-"}{money(Math.abs(portfolio.data.totalProfitLoss))} ({portfolio.data.totalProfitLossPercent}%)</strong></article></div>
        {adding && <form className="holding-form" onSubmit={submit}><div className="holding-form-title"><div><h2>Add a holding</h2><p>Enter your purchase details to enable price monitoring.</p></div><button type="button" className="form-close" onClick={() => setAdding(false)} aria-label="Close form">×</button></div><div className="holding-fields"><label>Ticker<input name="ticker" required maxLength={10} pattern="[A-Za-z0-9.-]+" placeholder="AAPL" /></label><label>Company / fund<input name="name" required maxLength={120} placeholder="Apple Inc." /></label><label>Shares<input name="shares" type="number" min="0.000001" step="any" required placeholder="10" /></label><label>Buy price ($)<input name="buyPrice" type="number" min="0.01" step="any" required placeholder="190.00" /></label><label>Hard stop (%)<input name="hardStopPercent" type="number" min="0.01" step="0.1" defaultValue={preferences.hardStopPercent ?? 10} /></label><label>Trailing stop (%)<input name="trailingStopPercent" type="number" min="0.01" step="0.1" defaultValue={preferences.trailingStopPercent ?? 12} /></label><label>Take profit (%)<input name="takeProfitPercent" type="number" min="0.01" step="0.1" defaultValue={preferences.takeProfitPercent ?? ""} placeholder="Optional" /></label></div>{error && <p className="form-error" role="alert">{error}</p>}<button className="primary-button" disabled={add.isPending}>{add.isPending ? "Adding…" : "Add to portfolio"}</button></form>}
        <section className="holdings-panel">{deleteError && <p className="form-error" role="alert">{deleteError}</p>}<div className="table-scroll"><table><thead><tr><th>ASSET</th><th>SHARES</th><th>PRICE</th><th>MARKET VALUE</th><th>UNREALIZED P/L</th><th>ALLOCATION</th><th></th></tr></thead><tbody>{portfolio.data.holdings.map((holding) => <tr key={holding.id}><td><div className="asset-cell"><span className="stock-logo portfolio-stock">{holding.ticker.slice(0, 1)}</span><span><strong>{holding.ticker}</strong><small>{holding.name}</small></span></div></td><td>{holding.shares}</td><td>{money(holding.currentPrice)}</td><td>{money(holding.marketValue)}</td><td className={holding.profitLoss >= 0 ? "positive-text" : "negative-text"}>{holding.profitLoss >= 0 ? "+" : "-"}{money(Math.abs(holding.profitLoss))}<small className="pnl-percent"> {holding.profitLossPercent}%</small></td><td>{holding.allocationPercent}%</td><td><button className="row-more" aria-label={`Remove ${holding.ticker} holding`} onClick={() => void removeHolding(holding.id)}><Trash2 size={14} /></button></td></tr>)}</tbody></table>{portfolio.data.holdings.length === 0 && <div className="empty-state"><span className="empty-icon">↗</span><h2>Your portfolio is ready when you are</h2><p>Add invested positions to monitor their value and receive risk alerts.</p><button className="primary-inline" onClick={() => setAdding(true)}><Plus size={15} /> Add your first holding</button></div>}</div></section>
      </>}
      <footer className="onboarding-disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
    </div>
  </main>;
}
