import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client";
import { useAuthStore } from "../state/authStore";
import { subscribeWhenReady } from "../ws/connection";
import type { MatchState } from "../api/types";

export function LobbyRoomPage() {
  const { id } = useParams<{ id: string }>();
  const matchId = Number(id);
  const navigate = useNavigate();
  const myUserId = useAuthStore((s) => s.userId);

  const [match, setMatch] = useState<MatchState | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [starting, setStarting] = useState(false);
  const [leaving, setLeaving] = useState(false);

  useEffect(() => {
    if (!Number.isFinite(matchId)) return;
    api
      .get<MatchState>(`/api/matches/${matchId}`)
      .then(setMatch)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load room"));

    const unsubscribe = subscribeWhenReady(`/topic/match.${matchId}`, (body) => {
      setMatch(JSON.parse(body) as MatchState);
    });
    return unsubscribe;
  }, [matchId]);

  useEffect(() => {
    if (match?.status === "IN_PROGRESS") {
      navigate(`/matches/${matchId}`);
    }
  }, [match?.status, matchId, navigate]);

  async function handleStart() {
    setStarting(true);
    setError(null);
    try {
      await api.post<MatchState>(`/api/matches/${matchId}/start`);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not start the match");
      setStarting(false);
    }
  }

  async function handleLeave() {
    setLeaving(true);
    try {
      await api.post(`/api/matches/${matchId}/leave`);
    } catch {
      // best-effort
    } finally {
      navigate("/play/lobby");
    }
  }

  if (error) return <p className="error">{error}</p>;
  if (!match) return <p>Loading room...</p>;

  const isHost = match.hostUserId === myUserId;

  return (
    <div className="lobby-room-page">
      <h1>Lobby Room</h1>
      <div className="room-code-display">
        <span>Room code</span>
        <span className="room-code">{match.roomCode}</span>
      </div>

      <div className="participants-panel">
        {match.participants.map((p) => (
          <div key={p.userId} className={`participant-card ${p.userId === myUserId ? "me" : ""}`}>
            <span className="username">{p.username}</span>
            <span className="rating">{p.rating}</span>
            {p.userId === match.hostUserId && <span className="host-badge">HOST</span>}
          </div>
        ))}
      </div>

      <p className="lobby-hint">
        {match.participants.length < 2
          ? "Waiting for at least one more player..."
          : isHost
            ? "Ready when you are."
            : "Waiting for the host to start the match..."}
      </p>

      <div className="lobby-room-actions">
        {isHost && (
          <button className="primary" onClick={handleStart} disabled={starting || match.participants.length < 2}>
            {starting ? "Starting..." : "Start match"}
          </button>
        )}
        <button onClick={handleLeave} disabled={leaving}>
          {leaving ? "Leaving..." : "Leave room"}
        </button>
      </div>
    </div>
  );
}
