import api from "../api/interceptor";

export const getRoles = async () => {
  const response = await api.get("/roles");
  return response.data;
};
