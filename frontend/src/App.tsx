import { Link, Navigate, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { DuelQueuePage } from "./pages/DuelQueuePage";
import { LoginPage } from "./pages/LoginPage";
import { MatchPage } from "./pages/MatchPage";
import { ProblemPracticePage } from "./pages/ProblemPracticePage";
import { ProblemsPage } from "./pages/ProblemsPage";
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
        </>
      )}
      <div className="spacer" />
      {username ? (
        <>
          <span className="user-chip">
            {username} · {rating}
          </span>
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
            <Route path="/matches/:id" element={<MatchPage />} />
          </Route>
        </Routes>
      </main>
    </>
  );
}

export default App;
