import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import type { ProblemSummary } from "../api/types";

export function ProblemsPage() {
  const [problems, setProblems] = useState<ProblemSummary[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .get<ProblemSummary[]>("/api/problems")
      .then(setProblems)
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load problems"));
  }, []);

  return (
    <div className="problems-page">
      <h1>Problems</h1>
      {error && <p className="error">{error}</p>}
      <ul className="problem-list">
        {problems.map((p) => (
          <li key={p.id}>
            <Link to={`/problems/${p.slug}`}>{p.title}</Link>
            <span className={`badge badge-${p.difficulty.toLowerCase()}`}>{p.difficulty}</span>
          </li>
        ))}
      </ul>
    </div>
  );
}
