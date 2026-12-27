import { Link, useNavigate, useLocation } from "react-router-dom";
import { LogIn } from "lucide-react";
import authService from "../services/authService";
import { useState, useEffect } from "react";

function Login() {
  const navigate = useNavigate();

  const location = useLocation();
  const [showSuccess, setShowSuccess] = useState(
    Boolean(location.state?.signupSuccess),
  );

  useEffect(() => {
    if (!showSuccess) return;

    const timer = setTimeout(() => {
      setShowSuccess(false);
      navigate("/login", { replace: true, state: {} });
    }, 10000);

    return () => clearTimeout(timer);
  }, [showSuccess, navigate]);
  const [form, setForm] = useState({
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
    setLoading(true);

    try {
      const data = await authService.login(form);

      console.log("Login successful:", data.user);

      navigate("/", { replace: true });
      window.location.reload();
    } catch (err) {
      const data = err.response?.data;
      setError(
        data?.message ||
          data?.validationErrors?.email ||
          "Unable to login. Please check your credentials.",
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="container auth-page">
      <div className="auth-card">
        <div className="auth-icon">
          <LogIn size={28} />
        </div>

        <span className="section-kicker">WELCOME BACK</span>
        <h1>Login to Krikbuzz</h1>
        <p className="auth-subtitle">
          Sign in to follow matches and make predictions.
        </p>
        {showSuccess && (
          <div className="auth-success">
            Account created successfully! Please log in.
          </div>
        )}

        <form onSubmit={handleSubmit}>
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
            placeholder="Enter your password"
            value={form.password}
            onChange={handleChange}
            required
          />

          {error && <div className="auth-error">{error}</div>}

          <button className="auth-submit" disabled={loading}>
            {loading ? "Logging in..." : "Login"}
          </button>
        </form>

        <p className="auth-switch">
          Don't have an account? <Link to="/signup">Sign up</Link>
        </p>
      </div>
    </main>
  );
}

export default Login;
