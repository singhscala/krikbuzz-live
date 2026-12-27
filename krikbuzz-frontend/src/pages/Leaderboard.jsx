import { useEffect, useState } from "react";
import { Trophy, Medal, Globe, Target } from "lucide-react";
import api from "../services/api";
import "./Leaderboard.css";

function Leaderboard() {
  const [mode, setMode] = useState("global");
  const [matches, setMatches] = useState([]);
  const [matchId, setMatchId] = useState("");
  const [players, setPlayers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const currentUser = JSON.parse(localStorage.getItem("user") || "null");

  useEffect(() => {
    const fetchMatches = async () => {
      try {
        const response = await api.get("/matches");
        setMatches(response.data);

        if (response.data.length > 0) {
          setMatchId(response.data[0].id);
        }
      } catch {
        setError("Unable to load matches.");
      }
    };

    fetchMatches();
  }, []);

  useEffect(() => {
    if (mode === "match" && !matchId) return;

    const fetchLeaderboard = async () => {
      setLoading(true);
      setError("");

      try {
        const url =
          mode === "global"
            ? "/matches/global/leaderboard"
            : `/matches/${matchId}/leaderboard`;

        const response = await api.get(url);
        setPlayers(response.data);
      } catch {
        setPlayers([]);
        setError("Unable to load leaderboard.");
      } finally {
        setLoading(false);
      }
    };

    fetchLeaderboard();
  }, [mode, matchId]);

  const myRank = players.findIndex(
    (player) => Number(player.userId) === Number(currentUser?.id),
  );

  const getRankLabel = (index) => {
    if (index === 0) return "CHAMPION";
    if (index === 1) return "RUNNER-UP";
    if (index === 2) return "THIRD PLACE";
    return `#${index + 1}`;
  };

  return (
    <main className="leaderboard-page">
      <div className="leaderboard-heading">
        <Trophy size={32} />
        <span>FAN ZONE</span>
        <h1>Leaderboard</h1>
        <p>Compete with fans and climb the rankings.</p>
      </div>

      <div className="leaderboard-tabs">
        <button
          className={mode === "global" ? "active" : ""}
          onClick={() => setMode("global")}
        >
          <Globe size={17} /> Global
        </button>

        <button
          className={mode === "match" ? "active" : ""}
          onClick={() => setMode("match")}
        >
          <Target size={17} /> Match-wise
        </button>
      </div>

      {mode === "match" && (
        <div className="leaderboard-match-select">
          <label>Select Match</label>
          <select value={matchId} onChange={(e) => setMatchId(e.target.value)}>
            {matches.map((match) => (
              <option key={match.id} value={match.id}>
                {match.name} · {match.status}
              </option>
            ))}
          </select>
        </div>
      )}

      {loading ? (
        <p className="leaderboard-message">Loading leaderboard...</p>
      ) : error ? (
        <p className="leaderboard-message error">{error}</p>
      ) : players.length === 0 ? (
        <div className="leaderboard-empty">
          <Trophy size={42} />
          <h3>No rankings yet</h3>
          <p>Predictions will appear here once fans participate.</p>
        </div>
      ) : (
        <>
          {myRank !== -1 && (
            <div className="my-ranking-card">
              <div>
                <span>YOUR RANKING</span>
                <h2>
                  #{myRank + 1} · {getRankLabel(myRank)}
                </h2>
              </div>
              <div className="my-ranking-points">
                <strong>{players[myRank].totalPoints}</strong>
                <span>POINTS</span>
              </div>
            </div>
          )}

          <div className="leaderboard-table">
            <div className="leaderboard-row leaderboard-header">
              <span>Rank</span>
              <span>Player</span>
              <span>Correct</span>
              <span>Points</span>
            </div>

            {players.map((player, index) => {
              const isCurrentUser =
                Number(currentUser?.id) === Number(player.userId);

              return (
                <div
                  className={`leaderboard-row rank-${index + 1} ${
                    isCurrentUser ? "current-user" : ""
                  }`}
                  key={player.userId}
                >
                  <span className="leaderboard-rank">
                    {index < 3 ? <Medal size={21} /> : `#${index + 1}`}
                    {index < 3 && <small>{getRankLabel(index)}</small>}
                  </span>

                  <strong>
                    {player.name}
                    {isCurrentUser && <span className="you-label">YOU</span>}
                  </strong>

                  <span>{player.correctPredictions}</span>

                  <strong className="leaderboard-points">
                    {player.totalPoints}
                  </strong>
                </div>
              );
            })}
          </div>
        </>
      )}
    </main>
  );
}

export default Leaderboard;
