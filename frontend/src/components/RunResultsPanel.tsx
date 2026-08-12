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
  const sampleCases = result.cases.filter((c) => !c.hidden);
  const hiddenCases = result.cases.filter((c) => c.hidden);

  return (
    <div className="result run-result">
      <p>
        Results: <strong>{passedCount} / {result.cases.length} passed</strong>
        {hiddenCases.length > 0 && (
          <span className="hidden-note"> ({hiddenCases.length} of them hidden — full details on Submit)</span>
        )}
      </p>
      {sampleCases.map((c, i) => (
        <div key={`sample-${i}`} className={`run-case ${c.passed ? "run-case-pass" : "run-case-fail"}`}>
          <div className="run-case-header">Sample {i + 1}: {c.passed ? "Passed" : "Failed"}</div>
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
      {hiddenCases.length > 0 && (
        <div className="hidden-cases-row">
          {hiddenCases.map((c, i) => (
            <span
              key={`hidden-${i}`}
              className={`hidden-case-chip ${c.passed ? "hidden-case-pass" : "hidden-case-fail"}`}
              title={c.passed ? "Passed" : "Failed"}
            >
              Hidden {i + 1}: {c.passed ? "✓" : "✗"}
            </span>
          ))}
        </div>
      )}
    </div>
  );
}
