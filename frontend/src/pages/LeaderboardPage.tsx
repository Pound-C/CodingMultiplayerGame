import { useEffect, useState } from "react";
import { api } from "../api/client";
import { useAuthStore } from "../state/authStore";
import type { LeaderboardEntry } from "../api/types";

export function LeaderboardPage() {
  const myUserId = useAuthStore((s) => s.userId);
  const [entries, setEntries] = useState<LeaderboardEntry[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .get<LeaderboardEntry[]>("/api/leaderboard")
      .then(setEntries)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load leaderboard"));
  }, []);

  return (
    <div className="leaderboard-page">
      <h1>Leaderboard</h1>
      {error && <p className="error">{error}</p>}
      {entries && entries.length === 0 && <p>No ranked players yet.</p>}
      {entries && entries.length > 0 && (
        <table className="history-table">
          <thead>
            <tr>
              <th>Rank</th>
              <th>Player</th>
              <th>Rating</th>
            </tr>
          </thead>
          <tbody>
            {entries.map((e) => (
              <tr key={e.userId} className={e.userId === myUserId ? "leaderboard-row-me" : ""}>
                <td>#{e.rank}</td>
                <td>{e.username}</td>
                <td>{e.rating}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
