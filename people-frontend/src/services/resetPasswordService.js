import api from "../api/interceptor";

export const resetPassword = async (username) => {
  const response = await api.get(`/auth/reset-password/${encodeURIComponent(username)}`);
  return response.data;
}

export const updatePassword = async (token, userData) => {
  const response = await api.put(`/auth/update-password/${encodeURIComponent(token)}`, userData);
  return response.data;
};