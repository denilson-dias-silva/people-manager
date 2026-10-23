import api from "../api/interceptor";

export const login = async (username, password) => {
  const response = await api.post("/auth/login", {
    username,
    password,
  });

  return response.data;
};

const LOGOUT_EVENT_KEY = "logout";

export const logout = () => {
  removeTokens();
  localStorage.setItem(LOGOUT_EVENT_KEY, Date.now().toString());
  window.location.href = "/login";
};

export const getRefreshToken = () => {
  return localStorage.getItem("refresh_token");
};

export const setRefreshToken = (token) => {
  localStorage.setItem("refresh_token", token);
};

export const getToken = () => {
  return localStorage.getItem("access_token");
};

export const setToken = (token) => {
  localStorage.setItem("access_token", token);
};

export const removeTokens = () => {
  localStorage.removeItem("access_token");
  localStorage.removeItem("refresh_token");
};

export const refreshTokenRequest = async () => {
  const refreshToken = getRefreshToken();

  const response = await api.post("/auth/refresh", {
    refreshToken,
  });

  return response.data;
};