import { useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ArrowLeft, ArrowRight, Check, ShieldAlert } from "lucide-react";
import { Link } from "react-router-dom";
import { addHolding, fetchRecommendations, type NewHolding } from "../api";
import HistoryChart from "../components/HistoryChart";
import type { Recommendation } from "../types";

const money = (value: number) => new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(value);

export default function RecommendationsPage() {
  const recommendations = useQuery({ queryKey: ["recommendations"], queryFn: fetchRecommendations });

  return <main className="recommendations-shell">
    <header className="recommendations-header"><Link to="/" className="brand"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></Link><Link to="/onboarding" className="edit-profile">Edit investor profile</Link></header>
    <div className="recommendations-content">
      <Link to="/" className="back-link"><ArrowLeft size={14} /> Dashboard</Link>
      <div className="recommendations-title"><div><span className="eyebrow">YOUR PERSONALIZED WATCHLIST</span><h1>Built for your next move.</h1><p>Explore a diversified starting point based on your investor profile.</p></div><div className="recommendation-badge"><ShieldAlert size={16} /> For learning, not advice</div></div>
      {recommendations.isLoading && <div className="recommendation-loading" aria-label="Loading recommendations"><div className="skeleton" /><div className="skeleton" /></div>}
      {recommendations.isError && <div className="recommendation-error" role="alert"><p>{recommendations.error.message}</p><Link to="/onboarding" className="primary-button">Set up investor profile <ArrowRight size={15} /></Link></div>}
      {recommendations.data && <div className="recommendation-list">{recommendations.data.map((item) => <RecommendationCard item={item} key={item.ticker} />)}</div>}
      <footer className="onboarding-disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
    </div>
  </main>;
}

function RecommendationCard({ item }: { item: Recommendation }) {
  const [investForm, setInvestForm] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState("");
  const queryClient = useQueryClient();
  const add = useMutation({
    mutationFn: addHolding,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["portfolio"] });
      setSaved(true);
      setInvestForm(false);
    },
    onError: (reason: Error) => setError(reason.message),
  });
  const defaultShares = Math.max(item.estimatedShares, 0.0001);
  const defaultPrice = item.allocationAmount / defaultShares;

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const holding: NewHolding = {
      ticker: item.ticker,
      name: item.name,
      shares: Number(form.get("shares")),
      buyPrice: Number(form.get("buyPrice")),
    };
    add.mutate(holding);
  }

  return <article className="recommendation-card">
    <div className="recommendation-card-head"><div className="recommendation-asset"><span className="recommendation-symbol">{item.ticker.slice(0, 1)}</span><div><h2>{item.ticker}<span className="sector-chip">{item.sector}</span></h2><p>{item.name}</p></div></div><div className="allocation-amount"><strong>{money(item.allocationAmount)}</strong><span>{item.allocationPercent}% allocation</span></div></div>
    <div className="recommendation-details"><div><span>EST. SHARES</span><strong>{item.estimatedShares}</strong></div><div><span>RISK SCORE</span><strong>{item.riskScore}/100</strong></div><div><span>SUGGESTED STOP</span><strong>{money(item.suggestedStopLoss)}</strong></div></div>
    <p className="recommendation-rationale">{item.rationale}</p>
    <HistoryChart ticker={item.ticker} />
    <p className="recommendation-disclaimer">{item.disclaimer}</p>
    {saved ? <p className="invested-success" role="status"><Check size={14} /> Added to your portfolio</p> : investForm ? <form className="invest-form" onSubmit={submit}><label>Shares bought<input name="shares" type="number" step="any" min="0.000001" defaultValue={defaultShares.toFixed(4)} required /></label><label>Buy price ($)<input name="buyPrice" type="number" step="any" min="0.01" defaultValue={defaultPrice.toFixed(2)} required /></label>{error && <span role="alert" className="form-error">{error}</span>}<button type="submit" className="primary-inline" disabled={add.isPending}>{add.isPending ? "Saving…" : "Confirm invested"}</button></form> : <button className="mark-invested" onClick={() => setInvestForm(true)}>Mark as invested <ArrowRight size={13} /></button>}
  </article>;
}
