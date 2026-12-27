import { useEffect, useRef, useState } from "react";
import { MessageCircle, Send, X } from "lucide-react";
import api from "../services/api";

function LiveChat({ matchId, onClose }) {
  const [messages, setMessages] = useState([]);
  const [message, setMessage] = useState("");
  const [sending, setSending] = useState(false);
  const [error, setError] = useState("");
  const messagesRef = useRef(null);
  const currentUser = JSON.parse(localStorage.getItem("user") || "null");

  useEffect(() => {
    const loadMessages = async () => {
      try {
        const response = await api.get(`/matches/${matchId}/chat`);
        setMessages(response.data);
      } catch {
        setError("Unable to load messages.");
      }
    };

    loadMessages();

    const handleIncomingMessage = (event) => {
      const incoming = event.detail;

      setMessages((prev) =>
        prev.some((item) => item.id === incoming.id)
          ? prev
          : [...prev, incoming],
      );
    };

    window.addEventListener("matchChatMessage", handleIncomingMessage);

    return () =>
      window.removeEventListener("matchChatMessage", handleIncomingMessage);
  }, [matchId]);

  useEffect(() => {
    if (messagesRef.current) {
      messagesRef.current.scrollTop = messagesRef.current.scrollHeight;
    }
  }, [messages]);

  const handleSend = async (e) => {
    e.preventDefault();

    const text = message.trim();
    if (!text || sending) return;

    setSending(true);
    setError("");

    try {
      const response = await api.post(`/matches/${matchId}/chat`, { text });

      setMessages((prev) =>
        prev.some((item) => item.id === response.data.id)
          ? prev
          : [...prev, response.data],
      );

      setMessage("");
    } catch (err) {
      setError(err.response?.data?.message || "Unable to send message.");
    } finally {
      setSending(false);
    }
  };

  return (
    <section className="live-chat-panel">
      <div className="live-chat-header">
        <div>
          <h2>
            <MessageCircle size={18} /> Live Chat
          </h2>
          <span>Chat with other match viewers</span>
        </div>

        <button onClick={onClose} aria-label="Close chat">
          <X size={20} />
        </button>
      </div>

      <div className="live-chat-messages" ref={messagesRef}>
        {messages.length === 0 && (
          <p className="live-chat-empty">
            No messages yet. Start the conversation!
          </p>
        )}

        {messages.map((item) => {
          const isMine = String(item.userId) === String(currentUser?.id);

          return (
            <article
              className={`live-chat-message ${isMine ? "own-message" : "other-message"}`}
              key={item.id}
            >
              {!isMine && (
                <strong className="live-chat-username">{item.name}</strong>
              )}

              <div className="live-chat-bubble">
                <p>{item.text}</p>
                <time>
                  {item.createdAt
                    ? new Date(item.createdAt).toLocaleTimeString([], {
                        hour: "2-digit",
                        minute: "2-digit",
                      })
                    : ""}
                </time>
              </div>
            </article>
          );
        })}

        {error && <p className="live-chat-error">{error}</p>}
      </div>

      <form className="live-chat-input" onSubmit={handleSend}>
        <input
          type="text"
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          placeholder="Type your message..."
          maxLength={500}
          disabled={sending}
        />

        <button type="submit" disabled={sending || !message.trim()}>
          <Send size={18} />
        </button>
      </form>
    </section>
  );
}

export default LiveChat;
