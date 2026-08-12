import { Link, Navigate, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { DuelQueuePage } from "./pages/DuelQueuePage";
import { LeaderboardPage } from "./pages/LeaderboardPage";
import { LobbyPage } from "./pages/LobbyPage";
import { LobbyRoomPage } from "./pages/LobbyRoomPage";
import { LoginPage } from "./pages/LoginPage";
import { MatchHistoryPage } from "./pages/MatchHistoryPage";
import { MatchPage } from "./pages/MatchPage";
import { ProblemPracticePage } from "./pages/ProblemPracticePage";
import { ProblemsPage } from "./pages/ProblemsPage";
import { ProfilePage } from "./pages/ProfilePage";
import { RegisterPage } from "./pages/RegisterPage";
import { useAuthStore } from "./state/authStore";
import "./App.css";

function NavBar() {
  const username = useAuthStore((s) => s.username);
  const rating = useAuthStore((s) => s.rating);
  const logout = useAuthStore((s) => s.logout);

  return (
    <nav className="navbar">
      <Link to="/problems" className="brand">
        LeetDuel
      </Link>
      {username && (
        <>
          <Link to="/problems">Problems</Link>
          <Link to="/play/duel">Duel</Link>
          <Link to="/play/lobby">Lobby</Link>
          <Link to="/history">History</Link>
          <Link to="/leaderboard">Leaderboard</Link>
        </>
      )}
      <div className="spacer" />
      {username ? (
        <>
          <Link to="/profile" className="user-chip">
            {username} · {rating}
          </Link>
          <button onClick={logout}>Log out</button>
        </>
      ) : (
        <>
          <Link to="/login">Log in</Link>
          <Link to="/register">Register</Link>
        </>
      )}
    </nav>
  );
}

function App() {
  return (
    <>
      <NavBar />
      <main>
        <Routes>
          <Route path="/" element={<Navigate to="/problems" replace />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route element={<ProtectedRoute />}>
            <Route path="/problems" element={<ProblemsPage />} />
            <Route path="/problems/:slug" element={<ProblemPracticePage />} />
            <Route path="/play/duel" element={<DuelQueuePage />} />
            <Route path="/play/lobby" element={<LobbyPage />} />
            <Route path="/lobby/:id" element={<LobbyRoomPage />} />
            <Route path="/matches/:id" element={<MatchPage />} />
            <Route path="/history" element={<MatchHistoryPage />} />
            <Route path="/leaderboard" element={<LeaderboardPage />} />
            <Route path="/profile" element={<ProfilePage />} />
          </Route>
        </Routes>
      </main>
    </>
  );
}

export default App;
