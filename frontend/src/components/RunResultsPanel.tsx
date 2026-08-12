import type { RunResult } from "../api/types";

export function RunResultsPanel({ result }: { result: RunResult }) {
  if (!result.ranSuccessfully) {
    return (
      <div className="result run-result">
        <pre>{result.errorMessage}</pre>
      </div>
    );
  }

  const passedCount = result.cases.filter((c) => c.passed).length;

  return (
    <div className="result run-result">
      <p>
        Sample results: <strong>{passedCount} / {result.cases.length} passed</strong>
      </p>
      {result.cases.map((c, i) => (
        <div key={i} className={`run-case ${c.passed ? "run-case-pass" : "run-case-fail"}`}>
          <div className="run-case-header">Case {i + 1}: {c.passed ? "Passed" : "Failed"}</div>
          <div>
            Input: <code>{c.input}</code>
          </div>
          <div>
            Expected: <code>{c.expectedOutput}</code>
          </div>
          {c.actual != null && (
            <div>
              Actual: <code>{c.actual}</code>
            </div>
          )}
          {c.error && <div>Error: <code>{c.error}</code></div>}
        </div>
      ))}
    </div>
  );
}
