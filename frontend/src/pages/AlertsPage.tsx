import { useQuery, useQueryClient } from "@tanstack/react-query";
import { AlertTriangle, ArrowLeft, CheckCheck, CircleAlert, Info } from "lucide-react";
import { Link } from "react-router-dom";
import { useState } from "react";
import { fetchAlerts, markAlertRead } from "../api";

const dateTime = (value: string) => new Intl.DateTimeFormat("en-US", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));

export default function AlertsPage() {
  const client = useQueryClient();
  const [markError, setMarkError] = useState("");
  const alerts = useQuery({ queryKey: ["alerts"], queryFn: fetchAlerts });
  const icons = { CRITICAL: CircleAlert, WARNING: AlertTriangle, INFO: Info };

  async function markRead(id: number) {
    setMarkError("");
    try {
      await markAlertRead(id);
      await client.invalidateQueries({ queryKey: ["alerts"] });
      await client.invalidateQueries({ queryKey: ["alert-count"] });
    } catch (reason) {
      setMarkError(reason instanceof Error ? reason.message : "Unable to mark the alert as read.");
    }
  }

  return <main className="workspace-page">
    <header className="recommendations-header"><Link to="/" className="brand"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></Link><Link to="/settings" className="edit-profile">Settings</Link></header>
    <div className="workspace-content"><Link to="/" className="back-link"><ArrowLeft size={14} /> Dashboard</Link><div className="workspace-heading"><div><span className="eyebrow">PORTFOLIO MONITORING</span><h1>Alerts</h1><p>Actionable signals for the holdings you’re tracking.</p></div><Link to="/settings" className="edit-profile"><CheckCheck size={15} /> Alert settings</Link></div>
      {alerts.isLoading && <div className="skeleton alerts-loading" aria-label="Loading alerts" />}
      {alerts.isError && <p role="alert" className="form-error">{alerts.error.message}</p>}
      {markError && <p role="alert" className="form-error">{markError}</p>}
      {alerts.data && <section className="alerts-list">{alerts.data.map((alert) => { const Icon = icons[alert.severity]; return <article className={`alert-card ${alert.readAt ? "read" : ""} ${alert.severity.toLowerCase()}`} key={alert.id}><span className="alert-icon"><Icon size={17} /></span><div className="alert-content"><div className="alert-meta"><strong>{alert.ticker} · {alert.type.replaceAll("_", " ")}</strong><time>{dateTime(alert.createdAt)}</time></div><p>{alert.message}</p><div className="alert-tags"><span>{alert.severity.toLowerCase()}</span>{alert.resolvedAt && <span className="resolved-tag">Resolved</span>}{!alert.readAt && <span className="unread-tag">Unread</span>}</div></div>{!alert.readAt && <button className="mark-read" onClick={() => void markRead(alert.id)}>Mark read</button>}</article>; })}{alerts.data.length === 0 && <div className="empty-state"><span className="empty-icon">✓</span><h2>All clear for now</h2><p>When a monitored holding crosses one of your risk thresholds, it will appear here.</p><Link to="/portfolio" className="primary-inline">Go to portfolio</Link></div>}</section>}
      <footer className="onboarding-disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
    </div>
  </main>;
}
