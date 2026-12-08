import { ChevronDown, CircleHelp, LayoutDashboard, LineChart, Menu, Search, Settings, Wallet, Bell } from "lucide-react";
import { Route, Routes } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import HistoryChart from "./components/HistoryChart";
import Onboarding from "./pages/Onboarding";
import RecommendationsPage from "./pages/RecommendationsPage";
import PortfolioPage from "./pages/PortfolioPage";
import AlertsPage from "./pages/AlertsPage";
import SettingsPage from "./pages/SettingsPage";
import NotificationBell from "./components/NotificationBell";
import { fetchPortfolio, fetchRecommendations } from "./api";

function Dashboard() {
  const portfolio = useQuery({ queryKey: ["portfolio"], queryFn: fetchPortfolio });
  const recommendations = useQuery({ queryKey: ["recommendations"], queryFn: fetchRecommendations, retry: false });
  const totalValue = portfolio.data?.totalValue ?? 0;
  const dayChange = portfolio.data?.dayChange ?? 0;
  const totalProfitLoss = portfolio.data?.totalProfitLoss ?? 0;
  const dayPercent = totalValue - dayChange > 0 ? dayChange / (totalValue - dayChange) * 100 : 0;
  const allocationColors = ["#18866e", "#7591da", "#e4b85e", "#dae2e8"];
  const holdings = portfolio.data?.holdings ?? [];
  let allocationCursor = 0;
  const allocationStops = holdings.slice(0, 4).map((holding, index) => {
    const start = allocationCursor;
    allocationCursor += holding.allocationPercent;
    return `${allocationColors[index]} ${start}% ${allocationCursor}%`;
  });
  if (allocationCursor < 100) allocationStops.push(`#dae2e8 ${allocationCursor}% 100%`);
  const allocationBackground = allocationStops.length ? `conic-gradient(${allocationStops.join(",")})` : "#e8edf1";
  const todayLabel = new Intl.DateTimeFormat("en-US", {
    weekday: "long", month: "long", day: "numeric", year: "numeric",
  }).format(new Date()).toUpperCase();
  const formatMoney = (value: number) => new Intl.NumberFormat("en-US", {
    style: "currency", currency: "USD",
  }).format(value);

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand" href="/" aria-label="StockPilot home"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></a>
        <div className="workspace-label">WORKSPACE</div>
        <nav className="main-nav" aria-label="Main navigation">
          <a className="nav-item selected" href="#"><LayoutDashboard size={18} />Overview</a>
          <a className="nav-item" href="/recommendations"><LineChart size={18} />Recommendations</a>
          <a className="nav-item" href="/portfolio"><Wallet size={18} />Portfolio{holdings.length > 0 && <span className="nav-count">{holdings.length}</span>}</a>
          <a className="nav-item" href="/alerts"><Bell size={18} />Alerts</a>
          <a className="nav-item" href="/onboarding"><Wallet size={18} />Investor profile</a>
        </nav>
        <div className="sidebar-bottom">
          <a className="nav-item" href="/settings"><Settings size={18} />Settings</a>
          <a className="nav-item" href="#"><CircleHelp size={18} />Help center</a>
          <div className="profile-chip"><div className="avatar">JD</div><div className="profile-text"><strong>Suryansh Kumar Pathak</strong><span>Personal account</span></div><ChevronDown size={16} /></div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="icon-button mobile-menu" aria-label="Open menu"><Menu size={20} /></button>
          <div className="breadcrumb">Overview <span>/</span> Dashboard</div>
          <div className="topbar-actions"><button className="search-pill" aria-label="Search"><Search size={16} /><span>Search anything</span><kbd>⌘ K</kbd></button><NotificationBell /><div className="top-avatar">JD</div></div>
        </header>

        <div className="page-content">
          <section className="welcome-row">
            <div><p className="eyebrow">{todayLabel}</p><h1>Your money, <span>in motion.</span></h1><p className="welcome-copy">A clear view of your investments, all in one place.</p></div>
            <button className="period-button">Last 6 months <ChevronDown size={15} /></button>
          </section>

          <section className="summary-grid" aria-label="Portfolio summary">
            <article className="summary-card balance-card"><div className="card-title">Total portfolio value <span className="info-dot" title="Total current market value">i</span></div><div className="metric-value">{portfolio.isLoading ? "Loading…" : formatMoney(totalValue)}</div><div className="metric-foot"><span>{holdings.length} invested position{holdings.length === 1 ? "" : "s"}</span><a className="inline-link" href="/portfolio">View portfolio →</a></div></article>
            <article className="summary-card"><div className="card-title">Today’s return <span className={dayChange >= 0 ? "summary-icon up" : "summary-icon down"}>{dayChange >= 0 ? "↗" : "↘"}</span></div><div className={`metric-value smaller ${dayChange >= 0 ? "positive-text" : "negative-text"}`}>{dayChange >= 0 ? "+" : "−"}{formatMoney(Math.abs(dayChange))}</div><div className="metric-foot"><span className={dayChange >= 0 ? "positive-pill" : "negative-pill"}>{dayChange >= 0 ? "↑" : "↓"} {Math.abs(dayPercent).toFixed(2)}%</span><span>since prior close</span></div></article>
            <article className="summary-card"><div className="card-title">Total gain / loss <span className="summary-icon trend">⌁</span></div><div className={`metric-value smaller ${totalProfitLoss >= 0 ? "positive-text" : "negative-text"}`}>{totalProfitLoss >= 0 ? "+" : "−"}{formatMoney(Math.abs(totalProfitLoss))}</div><div className="metric-foot"><span className={totalProfitLoss >= 0 ? "positive-pill" : "negative-pill"}>{totalProfitLoss >= 0 ? "↑" : "↓"} {Math.abs(portfolio.data?.totalProfitLossPercent ?? 0).toFixed(2)}%</span><span>all time</span></div><div className="metric-note">Unrealized gain / loss</div></article>
          </section>

          <section className="content-grid">
            <article className="panel portfolio-panel">
              <div className="panel-heading"><div><h2>Portfolio performance</h2><p>Track how your investments are doing</p></div><button className="subtle-select">Portfolio <ChevronDown size={14} /></button></div>
              <HistoryChart ticker="VOO" />
            </article>
            <article className="panel allocation-panel">
              <div className="panel-heading"><div><h2>Allocation</h2><p>How your portfolio is balanced</p></div><button className="more-button" aria-label="Allocation options">···</button></div>
              <div className="donut-wrap"><div className="donut" style={{ background: allocationBackground }}><div><strong>{formatMoney(totalValue)}</strong><span>total value</span></div></div></div>
              <div className="allocation-legend">{holdings.slice(0, 4).map((holding, index) => <div key={holding.id}><i className="legend-dot" style={{ backgroundColor: allocationColors[index] }} /><span>{holding.ticker}</span><strong>{holding.allocationPercent}%</strong></div>)}{holdings.length === 0 && <div className="allocation-empty"><span>No holdings yet</span><a href="/portfolio">Add a position →</a></div>}</div>
            </article>
          </section>

          <section className="panel watchlist-panel">
            <div className="panel-heading"><div><h2>Your recommendations</h2><p>A quick look at allocations from your investor profile</p></div><a className="view-all" href={recommendations.isError ? "/onboarding" : "/recommendations"}>{recommendations.isError ? "Set up profile" : "View all"} <span>→</span></a></div>
            {recommendations.data && <div className="table-scroll"><table><thead><tr><th>ASSET</th><th>EST. PRICE</th><th>ALLOCATION</th><th>RISK SCORE</th><th>SECTOR</th></tr></thead><tbody>{recommendations.data.slice(0, 5).map((item) => <tr key={item.ticker}><td><div className="asset-cell"><span className="stock-logo portfolio-stock">{item.ticker.slice(0, 1)}</span><span><strong>{item.ticker}</strong><small>{item.name}</small></span></div></td><td className="price-cell">{item.estimatedShares > 0 ? formatMoney(item.allocationAmount / item.estimatedShares) : "—"}</td><td>{formatMoney(item.allocationAmount)} <small className="pnl-percent">{item.allocationPercent}%</small></td><td>{item.riskScore}/100</td><td>{item.sector}</td></tr>)}</tbody></table></div>}
            {recommendations.isError && <div className="recommendation-empty"><p>Your tailored picks will show here once your investor profile is set up.</p><a className="primary-inline" href="/onboarding">Create investor profile</a></div>}
            {recommendations.data?.length === 0 && <div className="recommendation-empty"><p>No picks match those sector preferences. Update your profile to explore a broader mix.</p><a className="primary-inline" href="/onboarding">Update profile</a></div>}
          </section>

          <footer className="disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
        </div>
      </main>
    </div>
  );
}

export default function App() {
  return <Routes>
    <Route path="/onboarding" element={<Onboarding />} />
    <Route path="/recommendations" element={<RecommendationsPage />} />
    <Route path="/portfolio" element={<PortfolioPage />} />
    <Route path="/alerts" element={<AlertsPage />} />
    <Route path="/settings" element={<SettingsPage />} />
    <Route path="*" element={<Dashboard />} />
  </Routes>;
}
