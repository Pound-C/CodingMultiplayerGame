import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { MatchHistoryEntry } from "../api/types";

function formatDate(epochMs: number | null): string {
  if (epochMs == null) return "-";
  return new Date(epochMs).toLocaleString();
}

function ratingDelta(before: number | null, after: number | null): string {
  if (before == null || after == null) return "-";
  const diff = after - before;
  if (diff === 0) return "±0";
  return diff > 0 ? `+${diff}` : `${diff}`;
}

export function MatchHistoryPage() {
  const [history, setHistory] = useState<MatchHistoryEntry[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .get<MatchHistoryEntry[]>("/api/matches/history")
      .then(setHistory)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load match history"));
  }, []);

  return (
    <div className="history-page">
      <h1>Match History</h1>
      {error && <p className="error">{error}</p>}
      {history && history.length === 0 && <p>No matches played yet.</p>}
      {history && history.length > 0 && (
        <table className="history-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Mode</th>
              <th>Problem</th>
              <th>Result</th>
              <th>Rating</th>
            </tr>
          </thead>
          <tbody>
            {history.map((h) => (
              <tr key={h.matchId}>
                <td>{formatDate(h.playedAtEpochMs)}</td>
                <td>
                  <span className={`badge badge-mode-${h.mode.toLowerCase()}`}>{h.mode}</span>
                </td>
                <td>
                  <Link to={`/matches/${h.matchId}`}>{h.problemTitle ?? "-"}</Link>
                </td>
                <td>{h.rank ? `#${h.rank}` : "DNF"}</td>
                <td
                  className={
                    h.ratingAfter != null && h.ratingBefore != null && h.ratingAfter > h.ratingBefore
                      ? "rating-up"
                      : h.ratingAfter != null && h.ratingBefore != null && h.ratingAfter < h.ratingBefore
                        ? "rating-down"
                        : ""
                  }
                >
                  {ratingDelta(h.ratingBefore, h.ratingAfter)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
