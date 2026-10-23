import api from "../api/interceptor";

export const getContacts = async () => {
  const response = await api.get("/contacts");
  return response.data;
};

export const syncContacts = async () => {
  const response = await api.post("/contacts/sync");
  return response.data;
};