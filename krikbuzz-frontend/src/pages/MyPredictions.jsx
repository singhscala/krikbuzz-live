import { useEffect, useState } from "react";
import { History, Trophy, Target } from "lucide-react";
import api from "../services/api";
import "./MyPredictions.css";

function MyPredictions() {
  const [predictions, setPredictions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchPredictions = async () => {
      try {
        const response = await api.get("/predictions/my");
        setPredictions(response.data);
      } catch (err) {
        setError(
          err.response?.status === 401 || err.response?.status === 403
            ? "Please log in to view your predictions."
            : "Unable to load predictions. Please try again.",
        );
      } finally {
        setLoading(false);
      }
    };

    fetchPredictions();
  }, []);

  const totalPoints = predictions
    .filter((p) => p.result !== "PENDING")
    .reduce((total, prediction) => total + (prediction.points || 0), 0);

  const completed = predictions.filter(
    (prediction) => prediction.result !== "PENDING",
  ).length;

  const won = predictions.filter((p) => p.result === "WON").length;
  const close = predictions.filter((p) => p.result === "CLOSE").length;
  const lost = predictions.filter((p) => p.result === "LOST").length;

  const successRate = completed > 0 ? Math.round((won / completed) * 100) : 0;

  return (
    <main className="my-predictions-page">
      <div className="my-predictions-heading">
        <History size={30} />
        <span>FAN ZONE</span>
        <h1>My Predictions</h1>
        <p>Track your predictions, results and earned points.</p>
      </div>

      <div className="prediction-stats">
        <div className="prediction-stat">
          <Target size={22} />
          <span>Total Predictions</span>
          <strong>{predictions.length}</strong>
        </div>

        <div className="prediction-stat">
          <History size={22} />
          <span>Completed</span>
          <strong>{completed}</strong>
        </div>

        <div className="prediction-stat">
          <Trophy size={22} />
          <span>Total Points</span>
          <strong>{totalPoints}</strong>
        </div>

        <div className="prediction-stat">
          <Target size={22} />
          <span>Success Rate</span>
          <strong>{successRate}%</strong>
        </div>
      </div>
      <div className="prediction-breakdown">
        <div>
          <span>Won</span>
          <strong>{won}</strong>
        </div>
        <div>
          <span>Close</span>
          <strong>{close}</strong>
        </div>
        <div>
          <span>Lost</span>
          <strong>{lost}</strong>
        </div>
      </div>

      {loading ? (
        <p className="prediction-message">Loading predictions...</p>
      ) : error ? (
        <p className="prediction-message error">{error}</p>
      ) : predictions.length === 0 ? (
        <div className="prediction-empty">
          <Target size={40} />
          <h3>No predictions yet</h3>
          <p>Submit your first match prediction to see it here.</p>
        </div>
      ) : (
        <div className="prediction-history">
          <h2>Prediction History</h2>

          {predictions.map((prediction) => (
            <div className="prediction-history-card" key={prediction.id}>
              <div className="prediction-history-top">
                <div>
                  <h3>{prediction.matchName}</h3>
                  <span>
                    Innings {prediction.innings} · Over {prediction.over}
                  </span>
                </div>

                <span
                  className={`prediction-result ${prediction.result.toLowerCase()}`}
                >
                  {prediction.result}
                </span>
              </div>

              <div className="prediction-history-details">
                <div>
                  <span>Your Prediction</span>
                  <strong>
                    {prediction.predictedBucket.replaceAll("_", "-")}
                  </strong>
                </div>

                <div>
                  <span>Actual Runs</span>
                  <strong>{prediction.actualRuns ?? "Pending"}</strong>
                </div>

                <div>
                  <span>Points</span>
                  <strong>{prediction.points}</strong>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </main>
  );
}

export default MyPredictions;
