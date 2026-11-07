import api from "../api/interceptor";

export const login = async (username, password) => {
  const response = await api.post("/auth/login", {
    username,
    password,
  });

  return response.data;
};

const LOGOUT_EVENT_KEY = "logout";

export const logout = async () => {
  try {
    await api.post("/auth/logout", null, { timeout: 5000 });
  } catch (error) {
    console.error("Não foi possível encerrar a sessão na API.", error);
  } finally {
    removeTokens();
    localStorage.setItem(LOGOUT_EVENT_KEY, Date.now().toString());
    window.location.replace("/login");
  }
};

export const clearLegacyTokens = () => {
  localStorage.removeItem("access_token");
  localStorage.removeItem("refresh_token");
};

export const getToken = () => {
  return sessionStorage.getItem("access_token");
};

export const setToken = (token) => {
  sessionStorage.setItem("access_token", token);
};

export const removeTokens = () => {
  sessionStorage.removeItem("access_token");
  localStorage.removeItem("access_token");
  localStorage.removeItem("refresh_token");
};

export const refreshTokenRequest = async () => {
  const response = await api.post("/auth/refresh");
  return response.data;
};