import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { CodeEditor } from "../components/Editor";
import { RunResultsPanel } from "../components/RunResultsPanel";
import { useDoubleConfirm } from "../hooks/useDoubleConfirm";
import { useAuthStore } from "../state/authStore";
import { subscribeWhenReady } from "../ws/connection";
import type { Language, MatchState, ProblemDetail, RunResult, SubmissionResult } from "../api/types";

const STUB_FIELD: Record<Language, keyof ProblemDetail> = {
  JAVA: "javaStub",
  PYTHON: "pythonStub",
  JAVASCRIPT: "jsStub",
};

const POLL_INTERVAL_MS = 1500;
const POLL_TIMEOUT_MS = 30000;

function formatClock(seconds: number): string {
  const s = Math.max(0, Math.floor(seconds));
  const m = Math.floor(s / 60);
  const rem = s % 60;
  return `${m}:${rem.toString().padStart(2, "0")}`;
}

export function MatchPage() {
  const { id } = useParams<{ id: string }>();
  const matchId = Number(id);
  const navigate = useNavigate();
  const myUserId = useAuthStore((s) => s.userId);

  const [match, setMatch] = useState<MatchState | null>(null);
  const [problem, setProblem] = useState<ProblemDetail | null>(null);
  const [language, setLanguage] = useState<Language>("JAVA");
  const [code, setCode] = useState("");
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [remainingSeconds, setRemainingSeconds] = useState<number | null>(null);
  const pollHandle = useRef<{ interval: number; timeout: number } | null>(null);

  useEffect(() => {
    if (!Number.isFinite(matchId)) return;
    api
      .get<MatchState>(`/api/matches/${matchId}`)
      .then((m) => {
        setMatch(m);
        if (m.problemId) {
          return api.get<ProblemDetail>(`/api/problems/by-id/${m.problemId}`);
        }
        return null;
      })
      .then((p) => {
        if (p) {
          setProblem(p);
          setCode(p[STUB_FIELD.JAVA] as string);
        }
      })
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load match"));

    const unsubscribe = subscribeWhenReady(`/topic/match.${matchId}`, (body) => {
      setMatch(JSON.parse(body) as MatchState);
    });
    return () => {
      unsubscribe();
      stopPolling();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [matchId]);

  useEffect(() => {
    if (!match?.startedAtEpochMs) return;
    const deadline = match.startedAtEpochMs + match.durationSeconds * 1000;
    const tick = () => setRemainingSeconds((deadline - Date.now()) / 1000);
    tick();
    const interval = window.setInterval(tick, 1000);
    return () => window.clearInterval(interval);
  }, [match?.startedAtEpochMs, match?.durationSeconds]);

  function stopPolling() {
    if (pollHandle.current) {
      clearInterval(pollHandle.current.interval);
      clearTimeout(pollHandle.current.timeout);
      pollHandle.current = null;
    }
  }

  function pollForResult(submissionId: number) {
    stopPolling();
    const interval = window.setInterval(async () => {
      try {
        const latest = await api.get<SubmissionResult>(`/api/submissions/${submissionId}`);
        setResult(latest);
        if (latest.status !== "PENDING" && latest.status !== "RUNNING") {
          stopPolling();
        }
      } catch {
        stopPolling();
      }
    }, POLL_INTERVAL_MS);
    const timeout = window.setTimeout(stopPolling, POLL_TIMEOUT_MS);
    pollHandle.current = { interval, timeout };
  }

  function handleLanguageChange(next: Language) {
    setLanguage(next);
    if (problem) {
      setCode(problem[STUB_FIELD[next]] as string);
    }
  }

  async function handleSubmit() {
    if (!problem || !match) return;
    setSubmitting(true);
    setError(null);
    setResult(null);
    try {
      const submitted = await api.post<SubmissionResult>("/api/submissions", {
        problemId: problem.id,
        language,
        matchId: match.id,
        sourceCode: code,
      });
      setResult(submitted);
      pollForResult(submitted.id);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Submit failed");
    } finally {
      setSubmitting(false);
    }
  }

  if (error) return <p className="error">{error}</p>;
  if (!match || !problem) return <p>Loading match...</p>;

  const finished = match.status === "FINISHED";
  const me = match.participants.find((p) => p.userId === myUserId);
  const opponents = match.participants.filter((p) => p.userId !== myUserId);

  return (
    <div className="match-page">
      <div className="match-header">
        <div>
          <span className={`badge badge-mode-${match.mode.toLowerCase()}`}>{match.mode}</span>
          <span className={`badge badge-status-${match.status.toLowerCase()}`}>{match.status}</span>
        </div>
        {remainingSeconds != null && !finished && (
          <div className="timer">{formatClock(remainingSeconds)}</div>
        )}
      </div>

      <div className="participants-panel">
        {match.participants.map((p) => (
          <div key={p.userId} className={`participant-card ${p.userId === myUserId ? "me" : ""}`}>
            <span className="username">{p.username}</span>
            <span className="rating">{p.rating}</span>
            <span className={`status status-${p.status.toLowerCase()}`}>{p.status}</span>
            {p.rank && <span className="rank">#{p.rank}</span>}
          </div>
        ))}
      </div>

      {finished && (
        <div className="match-result-banner">
          {me?.rank === 1 ? "You won!" : opponents.length > 0 ? "Match over." : "Time's up."}
        </div>
      )}

      <div className="practice-page">
        <div className="statement">
          <h1>{problem.title}</h1>
          <span className={`badge badge-${problem.difficulty.toLowerCase()}`}>{problem.difficulty}</span>
          <p className="statement-body">{problem.statementMarkdown}</p>
          <h3>Samples</h3>
          {problem.samples.map((s, i) => (
            <div key={i} className="sample">
              <div>
                Input: <code>{s.input}</code>
              </div>
              <div>
                Output: <code>{s.expectedOutput}</code>
              </div>
            </div>
          ))}
        </div>
        <div className="editor-pane">
          <select
            value={language}
            onChange={(e) => handleLanguageChange(e.target.value as Language)}
            disabled={finished}
          >
            <option value="JAVA">Java</option>
            <option value="PYTHON">Python</option>
            <option value="JAVASCRIPT">JavaScript</option>
          </select>
          <CodeEditor language={language} value={code} onChange={setCode} />
          <button onClick={handleSubmit} disabled={submitting || finished}>
            {submitting ? "Submitting..." : finished ? "Match finished" : "Submit"}
          </button>
          {result && (
            <div className="result">
              <p>
                Status: <strong>{result.status}</strong>
              </p>
              {result.totalTests != null && (
                <p>
                  Passed: {result.passedTests ?? 0} / {result.totalTests}
                </p>
              )}
              {result.failMessage && <pre>{result.failMessage}</pre>}
            </div>
          )}
          {finished && (
            <button onClick={() => navigate("/problems")}>Back to problems</button>
          )}
        </div>
      </div>
    </div>
  );
}
