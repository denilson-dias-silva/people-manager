import api from "../api/interceptor";

export const getUsers = async () => {
  const response = await api.get("/users");
  return response.data;
};