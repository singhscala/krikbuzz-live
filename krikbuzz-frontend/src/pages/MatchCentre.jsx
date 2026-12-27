import { useEffect, useRef, useState } from "react";
import { useParams } from "react-router-dom";
import { Radio } from "lucide-react";
import api from "../services/api";
import "./MatchCentre.css";
import { MessageCircle, X, Bot, Send } from "lucide-react";
import LiveChat from "../components/LiveChat";

function MatchCentre() {
  const { matchId } = useParams();

  const [score, setScore] = useState(null);
  const [balls, setBalls] = useState([]);
  const [commentaries, setCommentaries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [connected, setConnected] = useState(false);
  const [expandedOver, setExpandedOver] = useState(null);
  const [showAllCommentary, setShowAllCommentary] = useState(false);
  const [chatOpen, setChatOpen] = useState(false);
  const [question, setQuestion] = useState("");
  const [chatMessages, setChatMessages] = useState([]);
  const [asking, setAsking] = useState(false);
  const [askError, setAskError] = useState("");
  const [displayedAnswer, setDisplayedAnswer] = useState("");
  const chatMessagesRef = useRef(null);
  const chatInputRef = useRef(null);
  const [liveChatOpen, setLiveChatOpen] = useState(false);

  const lastSeqRef = useRef(0);

  const groupedOvers = balls.reduce((groups, ball) => {
    const key = `${ball.cycleNumber}-${ball.inningsNumber}-${ball.overNumber}`;

    if (!groups[key]) {
      groups[key] = {
        cycleNumber: ball.cycleNumber,
        inningsNumber: ball.inningsNumber,
        overNumber: ball.overNumber,
        balls: [],
      };
    }

    groups[key].balls.push(ball);
    return groups;
  }, {});

  const overs = Object.values(groupedOvers).sort(
    (a, b) =>
      a.cycleNumber - b.cycleNumber ||
      a.inningsNumber - b.inningsNumber ||
      a.overNumber - b.overNumber,
  );

  const currentCycleOvers = overs.filter(
    (over) => Number(over.cycleNumber) === Number(score?.currentCycle),
  );

  const handleAsk = async (e) => {
    e.preventDefault();

    const userQuestion = question.trim();

    if (!userQuestion || asking) return;

    setChatMessages((prev) => [
      ...prev,
      { role: "user", content: userQuestion },
    ]);

    setQuestion("");
    setAsking(true);
    setAskError("");

    try {
      const response = await api.post(`/matches/${matchId}/ask`, {
        question: userQuestion,
      });

      setChatMessages((prev) => [
        ...prev,
        { role: "assistant", content: response.data.answer },
      ]);
    } catch (err) {
      setAskError(
        err.response?.data?.message ||
          "Unable to get an answer. Please try again.",
      );
    } finally {
      setAsking(false);
    }
  };

  useEffect(() => {
    if (chatMessagesRef.current) {
      chatMessagesRef.current.scrollTop = chatMessagesRef.current.scrollHeight;
    }
  }, [chatMessages, displayedAnswer, asking]);
  useEffect(() => {
    if (chatOpen && !asking) {
      chatInputRef.current?.focus();
    }
  }, [chatOpen, asking]);
  useEffect(() => {
    const lastMessage = chatMessages[chatMessages.length - 1];

    if (!lastMessage || lastMessage.role !== "assistant") return;

    let index = 0;
    setDisplayedAnswer("");

    const timer = setInterval(() => {
      index++;

      setDisplayedAnswer(lastMessage.content.slice(0, index));

      if (index >= lastMessage.content.length) {
        clearInterval(timer);
      }
    }, 20);

    return () => clearInterval(timer);
  }, [chatMessages]);

  useEffect(() => {
    let socket;
    let reconnectTimer;
    let cancelled = false;

    const fetchScore = async () => {
      try {
        const response = await api.get(`/matches/${matchId}/scoreboard`);
        setScore(response.data);
      } catch (err) {
        console.error("Scoreboard error:", err);
      }
    };

    const connectWebSocket = () => {
      if (cancelled) return;

      const wsUrl = import.meta.env.VITE_WS_URL || "ws://localhost:8080/ws";

      socket = new WebSocket(
        `${wsUrl}?matchId=${matchId}&since=${lastSeqRef.current}`,
      );

      socket.onopen = () => {
        setConnected(true);
        console.log("WebSocket connected");

        const token = localStorage.getItem("token");

        if (token) {
          socket.send(
            JSON.stringify({
              type: "authenticate",
              token: token,
            }),
          );
        }
      };

      socket.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data);

          if (message.type === "auth") {
            console.log("Chat authentication:", message.authenticated);
          }

          if (message.type === "chat") {
            window.dispatchEvent(
              new CustomEvent("matchChatMessage", { detail: message }),
            );
          }

          if (message.type === "ball") {
            const ball = message.ball || message.data || message;

            if (typeof ball.seq === "number") {
              lastSeqRef.current = Math.max(lastSeqRef.current, ball.seq);
            }

            setBalls((prev) => {
              if (prev.some((item) => item.seq === ball.seq)) return prev;

              return [...prev, ball].sort((a, b) => a.seq - b.seq);
            });

            fetchScore();
          }

          if (message.type === "commentary") {
            const commentary = message.commentary || message.data || message;

            setCommentaries((prev) => {
              if (prev.some((item) => item.id === commentary.id)) {
                return prev;
              }

              return [commentary, ...prev];
            });
          }
        } catch (err) {
          console.error("WebSocket message error:", err);
        }
      };

      socket.onclose = () => {
        setConnected(false);

        if (!cancelled) {
          reconnectTimer = setTimeout(connectWebSocket, 3000);
        }
      };

      socket.onerror = (err) => {
        console.error("WebSocket error:", err);
        socket.close();
      };
    };

    const initialize = async () => {
      try {
        const [scoreResponse, ballsResponse, commentaryResponse] =
          await Promise.all([
            api.get(`/matches/${matchId}/scoreboard`),
            api.get(`/matches/${matchId}/balls?since=0`),
            api.get(`/matches/${matchId}/commentaries`),
          ]);

        if (cancelled) return;

        setScore(scoreResponse.data);
        setCommentaries(commentaryResponse.data);

        const data = ballsResponse.data;
        const initialBalls = Array.isArray(data) ? data : data.balls || [];

        setBalls(initialBalls);

        lastSeqRef.current = initialBalls.reduce(
          (max, ball) => Math.max(max, ball.seq || 0),
          0,
        );

        connectWebSocket();
      } catch (err) {
        setError("Unable to load match details.");
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    initialize();

    return () => {
      cancelled = true;
      clearTimeout(reconnectTimer);

      if (socket) {
        socket.onclose = null;
        socket.close();
      }
    };
  }, [matchId]);

  if (loading)
    return <main className="container section">Loading match...</main>;
  if (error)
    return <main className="container section error-message">{error}</main>;
  if (!score) return null;

  return (
    <main
      className={`container match-centre ${liveChatOpen ? "with-live-chat" : ""}`}
    >
      <div className="match-main-content">
        <section className="scoreboard">
          <div className="scoreboard-top">
            <span>MATCH CENTRE</span>
            <span className="live-badge">
              <span className="live-dot" />
              {connected ? "LIVE CONNECTED" : "RECONNECTING"}
            </span>
          </div>

          <div className="score-teams">
            {score.innings.map((inning) => (
              <div className="team-score-card" key={inning.inningsNumber}>
                <h2>{inning.battingTeam}</h2>

                <strong>
                  {inning.totalRuns}/{inning.wickets}
                </strong>

                <p>
                  {inning.overs} overs · RR {inning.runRate}
                </p>

                <span className="innings-status">
                  {inning.status === "IN_PROGRESS"
                    ? "CURRENT INNINGS"
                    : inning.status}
                </span>
              </div>
            ))}
          </div>

          <div className="score-details">
            <span>Overs: {score.overs}</span>
            <span>Run Rate: {score.runRate}</span>
            <span>Innings: {score.inningsNumber}</span>
          </div>
          <button
            className="live-chat-toggle"
            onClick={() => setLiveChatOpen(!liveChatOpen)}
          >
            <MessageCircle size={16} />
            {liveChatOpen ? "Close chat" : "Join live chat"}
          </button>
        </section>

        <div className="match-details-grid">
          {/* AI COMMENTARY */}
          <section className="section commentary-section">
            <div className="details-heading">
              <h2 className="section-title">AI Commentary</h2>
              <span className="commentary-count">
                {commentaries.length} updates
              </span>
            </div>

            {commentaries.length === 0 ? (
              <p className="empty-message">Waiting for commentary...</p>
            ) : (
              <>
                <div className="commentary-list">
                  {(showAllCommentary
                    ? commentaries
                    : commentaries.slice(0, 1)
                  ).map((item) => (
                    <article
                      className="commentary-card ai-commentary"
                      key={item.id}
                    >
                      <Radio size={17} />
                      <p>{item.content}</p>
                    </article>
                  ))}
                </div>

                {commentaries.length > 1 && (
                  <button
                    className="show-commentary-btn"
                    onClick={() => setShowAllCommentary(!showAllCommentary)}
                  >
                    {showAllCommentary ? "Show Less" : "View All Commentary"}
                  </button>
                )}
              </>
            )}
          </section>

          {/* OVER SCORECARD */}
          <section className="section over-section">
            <div className="details-heading">
              <h2 className="section-title">Over-by-Over</h2>
              <span className="commentary-count">
                {currentCycleOvers.length} overs
              </span>
            </div>

            {currentCycleOvers.length === 0 ? (
              <p className="empty-message">No deliveries yet.</p>
            ) : (
              <div className="over-list">
                {currentCycleOvers
                  .slice()
                  .reverse()
                  .map((over) => {
                    const key = `${over.cycleNumber}-${over.inningsNumber}-${over.overNumber}`;
                    const isExpanded = expandedOver === key;
                    const totalRuns = over.balls.reduce(
                      (sum, ball) => sum + ball.totalRuns,
                      0,
                    );

                    return (
                      <div className="over-card" key={key}>
                        <button
                          className="over-header"
                          onClick={() =>
                            setExpandedOver(isExpanded ? null : key)
                          }
                        >
                          <strong>
                            Cycle {over.cycleNumber} · Innings{" "}
                            {over.inningsNumber} · Over {over.overNumber}
                          </strong>

                          <span className="over-summary">
                            {totalRuns} runs · {over.balls.length} balls
                          </span>

                          <span className="over-toggle">
                            {isExpanded ? "−" : "+"}
                          </span>
                        </button>

                        {isExpanded && (
                          <div className="over-balls">
                            {over.balls.map((ball) => (
                              <article
                                className="commentary-card"
                                key={ball.seq}
                              >
                                <span className="ball-number">
                                  {ball.overNumber}.{ball.ballNumber}
                                </span>

                                <div>
                                  <strong>{ball.batter}</strong>
                                  <p>
                                    {ball.totalRuns} runs · {ball.bowler}
                                    {ball.wicket ? " · WICKET" : ""}
                                  </p>
                                </div>

                                <span className="ball-runs">
                                  {ball.totalRuns}
                                </span>
                              </article>
                            ))}
                          </div>
                        )}
                      </div>
                    );
                  })}
              </div>
            )}
          </section>
        </div>

        {/* AI CHAT WIDGET */}
        <button
          className="ai-chat-toggle"
          onClick={() => setChatOpen(!chatOpen)}
          aria-label="Open AI chat"
        >
          <MessageCircle size={26} />
        </button>

        {chatOpen && (
          <div className="ai-chat-panel">
            <div className="ai-chat-header">
              <div>
                <strong>Krikbuzz AI</strong>
                <span>Match Assistant</span>
              </div>

              <button
                onClick={() => setChatOpen(false)}
                aria-label="Close chat"
              >
                <X size={22} />
              </button>
            </div>

            <div className="ai-chat-messages" ref={chatMessagesRef}>
              {chatMessages.length === 0 && (
                <div className="ai-chat-welcome">
                  <Bot size={32} />
                  <h3>Welcome to Krikbuzz AI!</h3>
                  <p>Ask me anything about this match.</p>
                </div>
              )}

              {chatMessages.map((message, index) => {
                const isLastAssistant =
                  message.role === "assistant" &&
                  index === chatMessages.length - 1;

                return (
                  <div
                    key={index}
                    className={`ai-chat-message ${message.role}`}
                  >
                    {isLastAssistant ? displayedAnswer : message.content}
                  </div>
                );
              })}

              {asking && (
                <div className="ai-chat-message assistant">Thinking...</div>
              )}

              {askError && <p className="ai-chat-error">{askError}</p>}
            </div>

            <form className="ai-chat-input" onSubmit={handleAsk}>
              <input
                ref={chatInputRef}
                type="text"
                value={question}
                onChange={(e) => setQuestion(e.target.value)}
                placeholder="Ask about this match..."
                disabled={asking}
              />

              <button type="submit" disabled={asking || !question.trim()}>
                <Send size={19} />
              </button>
            </form>
          </div>
        )}
      </div>
      {liveChatOpen && (
        <LiveChat matchId={matchId} onClose={() => setLiveChatOpen(false)} />
      )}
    </main>
  );
}

export default MatchCentre;
