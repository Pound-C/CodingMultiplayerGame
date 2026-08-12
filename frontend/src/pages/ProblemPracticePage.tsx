import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api/client";
import { ConfirmDialog } from "../components/ConfirmDialog";
import { CodeEditor } from "../components/Editor";
import { RunResultsPanel } from "../components/RunResultsPanel";
import { useDoubleConfirm } from "../hooks/useDoubleConfirm";
import type { Language, MatchState, ProblemDetail, RunResult, SubmissionResult } from "../api/types";

const STUB_FIELD: Record<Language, keyof ProblemDetail> = {
  JAVA: "javaStub",
  PYTHON: "pythonStub",
  JAVASCRIPT: "jsStub",
};

const POLL_INTERVAL_MS = 1500;
const POLL_TIMEOUT_MS = 30000;

export function ProblemPracticePage() {
  const { slug } = useParams<{ slug: string }>();
  const navigate = useNavigate();
  const [problem, setProblem] = useState<ProblemDetail | null>(null);
  const [language, setLanguage] = useState<Language>("JAVA");
  const [code, setCode] = useState("");
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [runResult, setRunResult] = useState<RunResult | null>(null);
  const [running, setRunning] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [startingSolo, setStartingSolo] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const pollHandle = useRef<{ interval: number; timeout: number } | null>(null);

  useEffect(() => {
    if (!slug) return;
    api
      .get<ProblemDetail>(`/api/problems/${slug}`)
      .then((p) => {
        setProblem(p);
        setCode(p[STUB_FIELD.JAVA] as string);
        setLanguage("JAVA");
      })
      .catch((e) => setError(e instanceof Error ? e.message : "Failed to load problem"));

    return () => stopPolling();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [slug]);

  function stopPolling() {
    if (pollHandle.current) {
      clearInterval(pollHandle.current.interval);
      clearTimeout(pollHandle.current.timeout);
      pollHandle.current = null;
    }
  }

  function handleLanguageChange(next: Language) {
    setLanguage(next);
    if (problem) {
      setCode(problem[STUB_FIELD[next]] as string);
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
    if (!problem) return;
    setSubmitting(true);
    setError(null);
    setResult(null);
    try {
      const submitted = await api.post<SubmissionResult>("/api/submissions", {
        problemId: problem.id,
        language,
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

  const submitConfirm = useDoubleConfirm(handleSubmit);

  async function handlePlaySolo() {
    if (!problem) return;
    setStartingSolo(true);
    setError(null);
    try {
      const match = await api.post<MatchState>("/api/matches/single", { problemId: problem.id });
      navigate(`/matches/${match.id}`);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not start a solo match");
      setStartingSolo(false);
    }
  }

  if (error) return <p className="error">{error}</p>;
  if (!problem) return <p>Loading...</p>;

  return (
    <div className="practice-page">
      <div className="statement">
        <h1>{problem.title}</h1>
        <span className={`badge badge-${problem.difficulty.toLowerCase()}`}>{problem.difficulty}</span>
        <button className="play-solo-btn" onClick={handlePlaySolo} disabled={startingSolo}>
          {startingSolo ? "Starting..." : "Play solo (timed)"}
        </button>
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
        <select value={language} onChange={(e) => handleLanguageChange(e.target.value as Language)}>
          <option value="JAVA">Java</option>
          <option value="PYTHON">Python</option>
          <option value="JAVASCRIPT">JavaScript</option>
        </select>
        <CodeEditor language={language} value={code} onChange={setCode} />
        <div className="editor-actions">
          <button onClick={handleRun} disabled={running || submitting}>
            {running ? "Running..." : "Run"}
          </button>
          <button className="primary" onClick={submitConfirm.request} disabled={submitting || running}>
            {submitting ? "Submitting..." : "Submit"}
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
      </div>

      {submitConfirm.step === 1 && (
        <ConfirmDialog
          title="Submit your solution?"
          message="This will be graded against all test cases (not just the samples). Are you sure you want to submit?"
          confirmLabel="Yes, continue"
          onConfirm={submitConfirm.confirmFirst}
          onCancel={submitConfirm.cancel}
        />
      )}
      {submitConfirm.step === 2 && (
        <ConfirmDialog
          title="Are you absolutely sure?"
          message="This is your official attempt. Confirm to submit for real."
          confirmLabel="Submit"
          onConfirm={submitConfirm.confirmSecond}
          onCancel={submitConfirm.cancel}
        />
      )}
    </div>
  );
}
