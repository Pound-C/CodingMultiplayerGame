import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api/client";
import { subscribeWhenReady } from "../ws/connection";
import type { MatchState } from "../api/types";

export function DuelQueuePage() {
  const navigate = useNavigate();
  const [searching, setSearching] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const unsubscribeRef = useRef<(() => void) | null>(null);
  const leftRef = useRef(false);

  async function startSearch() {
    setError(null);
    leftRef.current = false;
    try {
      await api.post("/api/matches/duel/queue");
      setSearching(true);
      unsubscribeRef.current = subscribeWhenReady("/user/queue/match-found", (body) => {
        const state = JSON.parse(body) as MatchState;
        navigate(`/matches/${state.id}`);
      });
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not join the queue");
    }
  }

  async function cancelSearch() {
    leftRef.current = true;
    unsubscribeRef.current?.();
    unsubscribeRef.current = null;
    setSearching(false);
    try {
      await api.delete("/api/matches/duel/queue");
    } catch {
      // best-effort
    }
  }

  useEffect(() => {
    return () => {
      unsubscribeRef.current?.();
      if (searching && !leftRef.current) {
        api.delete("/api/matches/duel/queue").catch(() => {});
      }
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div className="duel-queue-page">
      <h1>1v1 Duel</h1>
      {error && <p className="error">{error}</p>}
      {!searching ? (
        <button className="primary" onClick={startSearch}>
          Find opponent
        </button>
      ) : (
        <div className="searching">
          <div className="spinner" />
          <p>Searching for an opponent...</p>
          <button onClick={cancelSearch}>Cancel</button>
        </div>
      )}
    </div>
  );
}
