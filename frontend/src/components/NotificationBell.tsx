import { useEffect } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell } from "lucide-react";
import { Link } from "react-router-dom";

async function fetchUnreadCount(): Promise<number> {
  const response = await fetch("/api/alerts/unread-count");
  if (!response.ok) throw new Error("Unable to load unread notifications.");
  return response.json() as Promise<number>;
}

export default function NotificationBell() {
  const queryClient = useQueryClient();
  const count = useQuery({ queryKey: ["alert-count"], queryFn: fetchUnreadCount, refetchInterval: 30_000 });

  useEffect(() => {
    const stream = new EventSource("/api/alerts/stream");
    stream.addEventListener("alert", (event) => {
      void queryClient.invalidateQueries({ queryKey: ["alert-count"] });
      void queryClient.invalidateQueries({ queryKey: ["alerts"] });
      try {
        const preferences = JSON.parse(localStorage.getItem("stockpilot.preferences") ?? "{}") as { browserEnabled?: boolean };
        if (preferences.browserEnabled && "Notification" in window && Notification.permission === "granted") {
          const alert = JSON.parse((event as MessageEvent<string>).data) as { ticker: string; message: string };
          new Notification(`StockPilot · ${alert.ticker}`, { body: alert.message });
        }
      } catch {
        console.error("Unable to display the portfolio alert notification.");
      }
    });
    return () => stream.close();
  }, [queryClient]);

  return <Link className="icon-button notification-button" aria-label={`Notifications${count.data ? `, ${count.data} unread` : ""}`} to="/alerts">
    <Bell size={18} />{Boolean(count.data) && <i aria-hidden="true" />}
    {Boolean(count.data) && <span className="notification-count">{count.data}</span>}
  </Link>;
}
