import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowRight } from "lucide-react";
import api from "../services/api";

function Matches() {
  const [matches, setMatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    api
      .get("/matches")
      .then((response) => setMatches(response.data || []))
      .catch(() => setError("Unable to load matches."))
      .finally(() => setLoading(false));
  }, []);

  const liveMatches = matches.filter((match) => match.status === "LIVE");
  const upcomingMatches = matches.filter(
    (match) => match.status === "UPCOMING",
  );

  const MatchCard = ({ match }) => (
    <article
      className="match-card"
      onClick={() => navigate(`/matches/${match.id}`)}
    >
      <div className="match-card-top">
        <span className="match-name">{match.name}</span>
        {match.status === "LIVE" ? (
          <span className="live-badge">
            <span className="live-dot" /> LIVE
          </span>
        ) : (
          <span className="upcoming-label">UPCOMING</span>
        )}
      </div>

      <div className="team-row">
        <span className="team-name">{match.team1}</span>
      </div>
      <div className="team-row">
        <span className="team-name">{match.team2}</span>
      </div>

      <div className="match-card-bottom">
        <span>View match centre</span>
        <ArrowRight size={17} />
      </div>
    </article>
  );

  return (
    <main className="container matches-page">
      <div className="matches-heading">
        <span className="section-kicker">ALL THE ACTION</span>
        <h1>Cricket Matches</h1>
        <p>Follow live matches and explore upcoming fixtures.</p>
      </div>

      {loading ? (
        <p className="empty-message">Loading matches...</p>
      ) : error ? (
        <p className="error-message">{error}</p>
      ) : (
        <>
          <section className="section">
            <div className="section-heading">
              <h2 className="section-title">Live Matches</h2>
              <span className="match-count">{liveMatches.length} LIVE</span>
            </div>

            {liveMatches.length > 0 ? (
              <div className="match-grid">
                {liveMatches.map((match) => (
                  <MatchCard key={match.id} match={match} />
                ))}
              </div>
            ) : (
              <p className="empty-message">No live matches right now.</p>
            )}
          </section>

          <section className="section">
            <div className="section-heading">
              <h2 className="section-title">Upcoming Matches</h2>
              <span className="match-count">
                {upcomingMatches.length} MATCHES
              </span>
            </div>

            {upcomingMatches.length > 0 ? (
              <div className="match-grid">
                {upcomingMatches.map((match) => (
                  <MatchCard key={match.id} match={match} />
                ))}
              </div>
            ) : (
              <p className="empty-message">No upcoming matches.</p>
            )}
          </section>
        </>
      )}
    </main>
  );
}

export default Matches;
