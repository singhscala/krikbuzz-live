import { useEffect, useState } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import {
  Activity,
  Trophy,
  CalendarDays,
  Home,
  LogOut,
  History,
} from "lucide-react";
import authService from "../services/authService";

const Navbar = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState(() =>
    JSON.parse(localStorage.getItem("user") || "null"),
  );

  useEffect(() => {
    const updateUser = () => {
      setUser(JSON.parse(localStorage.getItem("user") || "null"));
    };

    window.addEventListener("authChanged", updateUser);

    return () => {
      window.removeEventListener("authChanged", updateUser);
    };
  }, []);

  const handleLogout = () => {
    authService.logout();
    navigate("/");
  };

  const links = [
    { name: "Home", path: "/", icon: Home },
    { name: "Matches", path: "/matches", icon: Activity },
    { name: "Predictions", path: "/predictions", icon: Trophy },
    { name: "My Predictions", path: "/my-predictions", icon: History },
    { name: "Leaderboard", path: "/leaderboard", icon: CalendarDays },
  ];

  return (
    <header className="navbar">
      <div className="nav-container">
        <NavLink to="/" className="brand">
          <span className="brand-icon">K</span>
          <span>
            KRIK<span className="brand-green">BUZZ</span>
          </span>
          <span className="brand-live">LIVE</span>
        </NavLink>

        <nav className="nav-links">
          {links.map(({ name, path, icon: Icon }) => (
            <NavLink
              key={path}
              to={path}
              className={({ isActive }) =>
                isActive ? "nav-link active" : "nav-link"
              }
            >
              <Icon size={17} />
              {name}
            </NavLink>
          ))}
        </nav>

        {user ? (
          <div className="nav-user">
            <span className="nav-user-name">Hi, {user.name}</span>
            <button className="nav-login" onClick={handleLogout}>
              <LogOut size={16} />
              Logout
            </button>
          </div>
        ) : (
          <NavLink to="/login" className="nav-login">
            Login
          </NavLink>
        )}
      </div>
    </header>
  );
};

export default Navbar;
