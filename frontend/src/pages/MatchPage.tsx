import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { CodeEditor } from "../components/Editor";
import { RunResultsPanel } from "../components/RunResultsPanel";
import { useConfirm } from "../hooks/useConfirm";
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

// You see your own exact score (need the precision to know what to fix); opponents only ever
// see a percentage, so they can't read off exactly how many hidden test cases there are.
function formatScore(passed: number, total: number, isMe: boolean): string {
  if (isMe) return `${passed}/${total}`;
  return `${Math.round((passed / total) * 100)}%`;
}

export function MatchPage() {
  const { id } = useParams<{ id: string }>();
  const matchId = Number(id);
  const navigate = useNavigate();
  const myUserId = useAuthStore((s) => s.userId);
  const updateRating = useAuthStore((s) => s.updateRating);
  const ratingSyncedRef = useRef(false);

  const [match, setMatch] = useState<MatchState | null>(null);
  const [problem, setProblem] = useState<ProblemDetail | null>(null);
  const [language, setLanguage] = useState<Language>("JAVA");
  const [code, setCode] = useState("");
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [runResult, setRunResult] = useState<RunResult | null>(null);
  const [running, setRunning] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [remainingSeconds, setRemainingSeconds] = useState<number | null>(null);
  const pollHandle = useRef<{ interval: number; timeout: number } | null>(null);

  useEffect(() => {
    if (!Number.isFinite(matchId)) return;
    ratingSyncedRef.current = false;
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

  // The match record carries the authoritative post-match rating; the navbar's cached rating
  // (set once at login) would otherwise stay stale until the next login.
  useEffect(() => {
    if (match?.status !== "FINISHED" || ratingSyncedRef.current) return;
    const me = match.participants.find((p) => p.userId === myUserId);
    if (me) {
      updateRating(me.rating);
      ratingSyncedRef.current = true;
    }
  }, [match, myUserId, updateRating]);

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

  async function handleRun() {
    if (!problem) return;
    setRunning(true);
    setError(null);
    setRunResult(null);
    try {
      const outcome = await api.post<RunResult>("/api/submissions/run", {
        problemId: problem.id,
        language,
        sourceCode: code,
      });
      setRunResult(outcome);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Run failed");
    } finally {
      setRunning(false);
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

  const submitConfirm = useConfirm(handleSubmit);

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
            {p.totalTests != null && p.passedTests != null && (
              <span className="score">{formatScore(p.passedTests, p.totalTests, p.userId === myUserId)}</span>
            )}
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
          <div className="editor-actions">
            <button onClick={handleRun} disabled={running || submitting || finished}>
              {running ? "Running..." : "Run"}
            </button>
            <button className="primary" onClick={submitConfirm.request} disabled={submitting || running || finished}>
              {submitting ? "Submitting..." : finished ? "Match finished" : "Submit"}
            </button>
          </div>

          {runResult && <RunResultsPanel result={runResult} />}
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

      {submitConfirm.confirming && (
        <ConfirmDialog
          title="Submit your solution?"
          message="This is your official attempt in this match, graded against all test cases. Are you sure you want to submit?"
          confirmLabel="Submit"
          onConfirm={submitConfirm.confirm}
          onCancel={submitConfirm.cancel}
        />
      )}
    </div>
  );
}
