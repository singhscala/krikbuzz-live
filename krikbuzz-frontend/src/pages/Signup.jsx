import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { UserPlus } from "lucide-react";
import authService from "../services/authService";

function Signup() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (form.password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    setLoading(true);

    try {
      await authService.signup(form);

      navigate("/login", {
        replace: true,
        state: { signupSuccess: true },
      });
    } catch (err) {
      const status = err.response?.status;
      const data = err.response?.data;

      if (status === 409) {
        setError(
          "Email already registered. Please login or use another email.",
        );
      } else {
        setError(
          data?.message ||
            Object.values(data?.validationErrors || {})[0] ||
            "Unable to create your account. Please try again.",
        );
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="container auth-page">
      <div className="auth-card">
        <div className="auth-icon">
          <UserPlus size={28} />
        </div>

        <span className="section-kicker">JOIN THE FAN ZONE</span>
        <h1>Create Account</h1>
        <p className="auth-subtitle">
          Join Krikbuzz and become part of the cricket community.
        </p>

        <form onSubmit={handleSubmit} noValidate>
          <label>Full Name</label>
          <input
            type="text"
            name="name"
            placeholder="Enter your name"
            value={form.name}
            onChange={handleChange}
            minLength={2}
            maxLength={100}
            required
          />

          <label>Email Address</label>
          <input
            type="email"
            name="email"
            placeholder="Enter your email"
            value={form.email}
            onChange={handleChange}
            required
          />

          <label>Password</label>
          <input
            type="password"
            name="password"
            placeholder="Create a password"
            value={form.password}
            onChange={handleChange}
            minLength={8}
            maxLength={72}
            required
          />

          {error && <div className="auth-error">{error}</div>}

          <button className="auth-submit" disabled={loading}>
            {loading ? "Creating account..." : "Create Account"}
          </button>
        </form>

        <p className="auth-switch">
          Already have an account? <Link to="/login">Login</Link>
        </p>
      </div>
    </main>
  );
}

export default Signup;
