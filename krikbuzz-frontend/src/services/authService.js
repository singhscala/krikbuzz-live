import api from "./api";

const login = async (credentials) => {
  const response = await api.post("/auth/login", credentials);

  localStorage.setItem("token", response.data.token);
  localStorage.setItem("user", JSON.stringify(response.data.user));

  window.dispatchEvent(new Event("authChanged"));

  return response.data;
};

const signup = async (userData) => {
  const response = await api.post("/auth/signup", userData);
  return response.data;
};

const logout = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("user");

  window.dispatchEvent(new Event("authChanged"));
};

export default { login, signup, logout };
