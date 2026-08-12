import { useEffect, useState } from "react";
import { api } from "../api/client";
import type { ProfileStats } from "../api/types";

export function ProfilePage() {
  const [stats, setStats] = useState<ProfileStats | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .get<ProfileStats>("/api/profile")
      .then(setStats)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load profile"));
  }, []);

  if (error) return <p className="error">{error}</p>;
  if (!stats) return <p>Loading profile...</p>;

  return (
    <div className="profile-page">
      <h1>{stats.username}</h1>
      <div className="profile-stats-grid">
        <div className="stat-card">
          <span className="stat-value">{stats.rating}</span>
          <span className="stat-label">Rating</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">#{stats.leaderboardRank}</span>
          <span className="stat-label">Leaderboard rank</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{stats.matchesPlayed}</span>
          <span className="stat-label">Duel/Lobby matches played</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{stats.wins}</span>
          <span className="stat-label">Wins</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{Math.round(stats.winRate * 100)}%</span>
          <span className="stat-label">Win rate</span>
        </div>
        <div className="stat-card">
          <span className="stat-value">{stats.problemsSolved}</span>
          <span className="stat-label">Problems solved</span>
        </div>
      </div>
    </div>
  );
}
