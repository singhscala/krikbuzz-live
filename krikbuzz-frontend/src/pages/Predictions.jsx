import { useEffect, useState } from "react";
import { Target, Trophy, CheckCircle, AlertCircle } from "lucide-react";
import api from "../services/api";

function Predictions() {
  const [matches, setMatches] = useState([]);
  const [matchId, setMatchId] = useState("");
  const [score, setScore] = useState(null);
  const [balls, setBalls] = useState([]);
  const [over, setOver] = useState(1);
  const [bucket, setBucket] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    const loadMatches = async () => {
      try {
        const response = await api.get("/matches");
        const liveMatches = (response.data || []).filter(
          (match) => match.status === "LIVE",
        );

        setMatches(liveMatches);

        if (liveMatches.length > 0) {
          setMatchId(liveMatches[0].id);
        }
      } catch (err) {
        console.error("Matches API:", err.response || err);
        setError("Unable to load matches.");
      } finally {
        setLoading(false);
      }
    };

    loadMatches();
  }, []);

  useEffect(() => {
    if (!matchId) return;

    const loadMatch = async () => {
      setScore(null);
      setBalls([]);
      setError("");
      setMessage("");
      setBucket("");

      try {
        const [scoreResponse, ballsResponse] = await Promise.all([
          api.get(`/matches/${matchId}/scoreboard`),
          api.get(`/matches/${matchId}/balls?since=0`),
        ]);

        const scoreData = scoreResponse.data;
        const ballData = ballsResponse.data;
        const allBalls = Array.isArray(ballData)
          ? ballData
          : ballData.balls || [];

        setScore(scoreData);
        setBalls(allBalls);

        const currentBalls = allBalls.filter(
          (ball) =>
            ball.inningsNumber === scoreData.inningsNumber && ball.legal,
        );

        const legalBalls = currentBalls.length;
        const currentOver = Math.floor(legalBalls / 6) + 1;
        const overStarted = legalBalls % 6 !== 0;

        setOver(overStarted ? currentOver + 1 : currentOver);
      } catch (err) {
        console.error("Prediction match details error:", {
          status: err.response?.status,
          data: err.response?.data,
          url: err.config?.url,
        });

        setError(
          err.response?.data?.message ||
            `Unable to load match details (${err.response?.status || "Network error"}).`,
        );
      }
    };

    loadMatch();
  }, [matchId]);

  const submitPrediction = async () => {
    if (!bucket || !score) {
      setError("Please select a prediction.");
      return;
    }

    setSubmitting(true);
    setError("");
    setMessage("");
    const token = localStorage.getItem("token");

    if (!token) {
      setError("Please login to submit your prediction.");
      return;
    }

    try {
      const response = await api.post(`/matches/${matchId}/predictions`, {
        innings: score.inningsNumber,
        over: Number(over),
        bucket,
      });

      setMessage(
        `Prediction submitted successfully! Prediction ID: ${response.data.id}`,
      );
      setBucket("");
    } catch (err) {
      const status = err.response?.status;

      if (status === 401 || status === 403) {
        setError(
          "Please log in with a valid account to submit your prediction.",
        );
      } else {
        setError(
          err.response?.data?.message ||
            "Unable to submit prediction. Please try again.",
        );
      }
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <main className="container section">Loading predictions...</main>;
  }

  return (
    <main className="container predictions-page">
      <div className="predictions-heading">
        <Target size={38} />
        <span className="section-kicker">FAN ZONE</span>
        <h1>Match Predictions</h1>
        <p>Predict the runs scored in an over and earn points.</p>
      </div>

      {matches.length === 0 ? (
        <p className="empty-message">No matches available.</p>
      ) : (
        <div className="prediction-panel">
          <h2>Select Match</h2>

          <select value={matchId} onChange={(e) => setMatchId(e.target.value)}>
            {matches.map((match) => (
              <option value={match.id} key={match.id}>
                {match.name}
              </option>
            ))}
          </select>

          {score && (
            <>
              <div className="prediction-match-info">
                <div>
                  <span>Current Innings</span>
                  <strong>{score.inningsNumber}</strong>
                </div>
                <div>
                  <span>Current Score</span>
                  <strong>
                    {score.totalRuns}/{score.wickets}
                  </strong>
                </div>
                <div>
                  <span>Overs</span>
                  <strong>{score.overs}</strong>
                </div>
              </div>

              <div className="prediction-field">
                <h2>Select Over</h2>
                <input
                  type="number"
                  min={over}
                  value={over}
                  onChange={(e) => setOver(e.target.value)}
                />
                <p>Choose the current eligible or an upcoming over.</p>
              </div>

              <div className="prediction-field">
                <h2>Predict Total Runs</h2>

                <div className="bucket-options">
                  {["0-5", "6-10", "11+"].map((option) => (
                    <button
                      key={option}
                      className={`bucket-option ${
                        bucket === option ? "selected" : ""
                      }`}
                      onClick={() => setBucket(option)}
                    >
                      {option}
                      <span>runs</span>
                    </button>
                  ))}
                </div>
              </div>

              <button
                className="prediction-submit"
                onClick={submitPrediction}
                disabled={submitting || !bucket || Number(over) < 1}
              >
                {submitting ? "Submitting..." : "Submit Prediction"}
              </button>
            </>
          )}

          {error && (
            <p className="prediction-message error">
              <AlertCircle size={16} /> {error}
            </p>
          )}

          {message && (
            <p className="prediction-message success">
              <CheckCircle size={16} /> {message}
            </p>
          )}
        </div>
      )}

      <div className="prediction-info">
        <Trophy size={20} />
        <div>
          <strong>Prediction Rules</strong>
          <p>
            One prediction per innings and over. Predictions cannot be submitted
            after an over has started. Correct predictions can earn points when
            scoring is implemented.
          </p>
        </div>
      </div>
    </main>
  );
}

export default Predictions;
