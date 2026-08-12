export type Difficulty = "EASY" | "MEDIUM" | "HARD";
export type Language = "JAVA" | "PYTHON" | "JAVASCRIPT";
export type SubmissionStatus =
  | "PENDING"
  | "RUNNING"
  | "ACCEPTED"
  | "WRONG_ANSWER"
  | "TIME_LIMIT_EXCEEDED"
  | "RUNTIME_ERROR"
  | "COMPILE_ERROR"
  | "INTERNAL_ERROR";

export interface AuthResponse {
  token: string;
  userId: number;
  username: string;
  rating: number;
}

export interface ProblemSummary {
  id: number;
  slug: string;
  title: string;
  difficulty: Difficulty;
}

export interface TestCaseSample {
  input: string;
  expectedOutput: string;
}

export interface ProblemDetail {
  id: number;
  slug: string;
  title: string;
  statementMarkdown: string;
  difficulty: Difficulty;
  functionName: string;
  paramsJson: string;
  returnType: string;
  javaStub: string;
  pythonStub: string;
  jsStub: string;
  timeLimitMs: number;
  samples: TestCaseSample[];
}

export interface SubmissionResult {
  id: number;
  status: SubmissionStatus;
  totalTests: number | null;
  passedTests: number | null;
  runtimeMs: number | null;
  failMessage: string | null;
}

export interface RunCaseResult {
  input: string;
  expectedOutput: string;
  passed: boolean;
  actual: string | null;
  error: string | null;
}

export interface RunResult {
  ranSuccessfully: boolean;
  errorMessage: string | null;
  cases: RunCaseResult[];
}

export interface MatchHistoryEntry {
  matchId: number;
  mode: MatchMode;
  problemTitle: string | null;
  ratingBefore: number | null;
  ratingAfter: number | null;
  rank: number | null;
  playedAtEpochMs: number | null;
}

export type MatchMode = "SINGLE" | "DUEL" | "LOBBY";
export type MatchStatus = "WAITING" | "IN_PROGRESS" | "FINISHED" | "CANCELLED";
export type ParticipantStatus = "JOINED" | "READY" | "SOLVED" | "LEFT" | "DNF";

export interface MatchParticipant {
  userId: number;
  username: string;
  rating: number;
  status: ParticipantStatus;
  finishTimeMs: number | null;
  rank: number | null;
}

export interface MatchState {
  id: number;
  mode: MatchMode;
  status: MatchStatus;
  roomCode: string | null;
  problemId: number | null;
  problemTitle: string | null;
  durationSeconds: number;
  startedAtEpochMs: number | null;
  participants: MatchParticipant[];
}
