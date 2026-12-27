import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ArrowRight, Radio, Trophy } from "lucide-react";
import api from "../services/api";

function Home() {
  const [matches, setMatches] = useState([]);
  const [scoreboards, setScoreboards] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    const fetchMatches = async () => {
      try {
        const response = await api.get("/matches");
        const data = response.data;

        setMatches(data);

        const liveMatches = data.filter((match) => match.status === "LIVE");

        const scores = await Promise.all(
          liveMatches.map(async (match) => {
            try {
              const result = await api.get(`/matches/${match.id}/scoreboard`);
              return [match.id, result.data];
            } catch {
              return [match.id, null];
            }
          }),
        );

        setScoreboards(Object.fromEntries(scores));
      } catch {
        setError("Unable to load matches. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchMatches();
  }, []);

  const liveMatches = matches.filter((m) => m.status === "LIVE");
  const upcomingMatches = matches.filter((m) => m.status === "UPCOMING");

  const MatchCard = ({ match }) => {
    const score = scoreboards[match.id];

    return (
      <article
        className={`match-card ${match.status === "LIVE" ? "live-match-card" : "upcoming-match-card"}`}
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
          {score && score.battingTeam === match.team1 && (
            <strong className="team-score">
              {score.totalRuns}/{score.wickets}
            </strong>
          )}
        </div>

        <div className="team-row">
          <span className="team-name">{match.team2}</span>
          {score && score.battingTeam === match.team2 && (
            <strong className="team-score">
              {score.totalRuns}/{score.wickets}
            </strong>
          )}
        </div>

        <div className="match-card-bottom">
          {score ? (
            <span>
              {score.overs} overs · RR {score.runRate}
            </span>
          ) : (
            <span>
              {match.status === "LIVE" ? "Loading score..." : "Match details"}
            </span>
          )}
          <ArrowRight size={17} />
        </div>
      </article>
    );
  };

  return (
    <main className="container home-page">
      <section className="hero">
        <div className="hero-content">
          <span className="hero-tag">
            <Radio size={15} /> THE GAME NEVER STOPS
          </span>

          <h1>
            Every Run.
            <br />
            Every Wicket.
            <br />
            <span>Every Moment.</span>
          </h1>

          <p>
            Your destination for live cricket scores, match predictions and fan
            conversations.
          </p>

          <button className="hero-button" onClick={() => navigate("/matches")}>
            Explore Matches <ArrowRight size={18} />
          </button>
        </div>

        <div className="hero-graphic">
          <div className="cricket-ball">🏏</div>
          <div className="hero-caption">
            <Trophy size={20} />
            <span>LIVE THE GAME</span>
          </div>
        </div>
      </section>

      {loading ? (
        <p className="page-message">Loading matches...</p>
      ) : error ? (
        <p className="page-message error-message">{error}</p>
      ) : (
        <>
          <section className="section">
            <div className="section-heading">
              <div>
                <span className="section-kicker">DON'T MISS A MOMENT</span>
                <h2 className="section-title">Live Matches</h2>
              </div>
              <span className="match-count">{liveMatches.length} LIVE</span>
            </div>

            {liveMatches.length ? (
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
              <div>
                <span className="section-kicker">WHAT'S COMING UP</span>
                <h2 className="section-title">Upcoming Matches</h2>
              </div>
              <span className="match-count">
                {upcomingMatches.length} MATCHES
              </span>
            </div>

            {upcomingMatches.length ? (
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

export default Home;
