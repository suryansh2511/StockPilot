import { useEffect, useState, type FormEvent } from "react";
import { ArrowLeft, BellRing, Mail, Moon, ShieldCheck } from "lucide-react";
import { Link } from "react-router-dom";
import { saveNotificationPreferences } from "../api";
import { useQuery } from "@tanstack/react-query";

interface Preferences {
  emailEnabled: boolean;
  emailAddress: string;
  browserEnabled: boolean;
  hardStopPercent: number;
  trailingStopPercent: number;
  takeProfitPercent: number | null;
  darkMode: boolean;
}

const storageKey = "stockpilot.preferences";
const defaults: Preferences = {
  emailEnabled: false, emailAddress: "", browserEnabled: false,
  hardStopPercent: 10, trailingStopPercent: 12, takeProfitPercent: null, darkMode: false,
};

function readPreferences(): Preferences {
  try {
    return { ...defaults, ...JSON.parse(localStorage.getItem(storageKey) ?? "{}") as Partial<Preferences> };
  } catch {
    return defaults;
  }
}

export default function SettingsPage() {
  const [preferences, setPreferences] = useState(readPreferences);
  const [saved, setSaved] = useState(false);
  const [saveError, setSaveError] = useState("");
  const notificationSettings = useQuery({
    queryKey: ["notification-settings"],
    queryFn: async () => {
      const response = await fetch("/api/settings/notifications");
      if (!response.ok) throw new Error("Unable to load notification settings.");
      return response.json() as Promise<{ emailEnabled: boolean; emailAddress: string }>;
    },
  });

  useEffect(() => {
    if (notificationSettings.data) {
      setPreferences((current) => ({
        ...current,
        emailEnabled: notificationSettings.data.emailEnabled,
        emailAddress: notificationSettings.data.emailAddress,
      }));
    }
  }, [notificationSettings.data]);

  function update<K extends keyof Preferences>(key: K, value: Preferences[K]) {
    setPreferences((current) => ({ ...current, [key]: value }));
    setSaved(false);
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaveError("");
    try {
      await saveNotificationPreferences({
        emailEnabled: preferences.emailEnabled,
        emailAddress: preferences.emailAddress,
      });
    } catch (reason) {
      setSaveError(reason instanceof Error ? reason.message : "Unable to save notification settings.");
      return;
    }
    localStorage.setItem(storageKey, JSON.stringify(preferences));
    document.documentElement.dataset.theme = preferences.darkMode ? "dark" : "light";
    setSaved(true);
  }

  async function enableBrowserNotifications() {
    if (!("Notification" in window)) return;
    const permission = await Notification.requestPermission();
    update("browserEnabled", permission === "granted");
  }

  return <main className="workspace-page">
    <header className="recommendations-header"><Link to="/" className="brand"><span className="brand-mark">S</span><span>stock<span className="brand-light">pilot</span></span></Link></header>
    <div className="workspace-content"><Link to="/" className="back-link"><ArrowLeft size={14} /> Dashboard</Link><div className="workspace-heading"><div><span className="eyebrow">YOUR PREFERENCES</span><h1>Settings</h1><p>Choose how you’d like StockPilot to keep you in the loop.</p></div></div>
      <form className="settings-layout" onSubmit={submit}>
        <section className="settings-panel"><div className="settings-section-head"><span className="settings-section-icon"><BellRing size={17} /></span><div><h2>Notifications</h2><p>Select the channels you want to use for portfolio alerts.</p></div></div><label className="settings-toggle"><span><strong>In-app alerts</strong><small>Live updates and unread count in your dashboard.</small></span><input type="checkbox" checked readOnly aria-label="In-app alerts enabled" /><i /></label><label className="settings-toggle"><span><strong>Email notifications</strong><small>Send actionable alerts to your email address. SMTP must be configured by the operator.</small></span><input type="checkbox" checked={preferences.emailEnabled} onChange={(event) => update("emailEnabled", event.target.checked)} /><i /></label>{preferences.emailEnabled && <label className="settings-input-label"><span><Mail size={14} /> Email address</span><input type="email" required value={preferences.emailAddress} onChange={(event) => update("emailAddress", event.target.value)} placeholder="you@example.com" /></label>}<label className="settings-toggle"><span><strong>Browser notifications</strong><small>Show a system notification when an alert is triggered.</small></span><input type="checkbox" checked={preferences.browserEnabled} onChange={(event) => void (event.target.checked ? enableBrowserNotifications() : update("browserEnabled", false))} /><i /></label></section>
        <section className="settings-panel"><div className="settings-section-head"><span className="settings-section-icon"><ShieldCheck size={17} /></span><div><h2>Default alert thresholds</h2><p>Applied to new holdings; existing holdings keep their own rules.</p></div></div><div className="threshold-grid"><label>Hard stop-loss (%)<input type="number" min="0.01" max="90" step="0.1" value={preferences.hardStopPercent} onChange={(event) => update("hardStopPercent", Number(event.target.value))} /></label><label>Trailing stop (%)<input type="number" min="0.01" max="90" step="0.1" value={preferences.trailingStopPercent} onChange={(event) => update("trailingStopPercent", Number(event.target.value))} /></label><label>Take-profit (%)<input type="number" min="0.01" max="500" step="0.1" placeholder="Disabled" value={preferences.takeProfitPercent ?? ""} onChange={(event) => update("takeProfitPercent", event.target.value ? Number(event.target.value) : null)} /></label></div></section>
        <section className="settings-panel appearance-panel"><div className="settings-section-head"><span className="settings-section-icon"><Moon size={17} /></span><div><h2>Appearance</h2><p>Keep the workspace easy on your eyes.</p></div></div><label className="settings-toggle"><span><strong>Dark mode</strong><small>Use a darker palette throughout the app.</small></span><input type="checkbox" checked={preferences.darkMode} onChange={(event) => update("darkMode", event.target.checked)} /><i /></label></section>
        <div className="settings-actions">{saved && <span role="status" className="form-success">Preferences saved.</span>}{saveError && <span role="alert" className="form-error">{saveError}</span>}<button className="primary-inline" type="submit">Save settings</button></div>
      </form>
      <footer className="onboarding-disclaimer">StockPilot provides educational insights only and is not financial advice. Investing involves risk, including possible loss of principal.</footer>
    </div>
  </main>;
}
