import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api/client";
import type { MatchState } from "../api/types";

export function LobbyPage() {
  const navigate = useNavigate();
  const [creating, setCreating] = useState(false);
  const [joining, setJoining] = useState(false);
  const [roomCode, setRoomCode] = useState("");
  const [error, setError] = useState<string | null>(null);

  async function handleCreate() {
    setCreating(true);
    setError(null);
    try {
      const match = await api.post<MatchState>("/api/matches/lobby");
      navigate(`/lobby/${match.id}`);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not create a lobby room");
      setCreating(false);
    }
  }

  async function handleJoin(e: FormEvent) {
    e.preventDefault();
    setJoining(true);
    setError(null);
    try {
      const match = await api.post<MatchState>("/api/matches/lobby/join", { roomCode });
      navigate(`/lobby/${match.id}`);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not join that room");
      setJoining(false);
    }
  }

  return (
    <div className="lobby-landing-page">
      <h1>Lobby</h1>
      {error && <p className="error">{error}</p>}

      <div className="lobby-landing-card">
        <h3>Host a room</h3>
        <p>Create a room and share the code with up to 7 friends.</p>
        <button className="primary" onClick={handleCreate} disabled={creating}>
          {creating ? "Creating..." : "Create room"}
        </button>
      </div>

      <div className="lobby-landing-card">
        <h3>Join a room</h3>
        <form onSubmit={handleJoin}>
          <input
            value={roomCode}
            onChange={(e) => setRoomCode(e.target.value.toUpperCase())}
            placeholder="ROOM CODE"
            maxLength={6}
            required
          />
          <button type="submit" disabled={joining}>
            {joining ? "Joining..." : "Join"}
          </button>
        </form>
      </div>
    </div>
  );
}
