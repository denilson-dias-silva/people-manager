import api from "../api/interceptor";

// signal, para cancelar uma requisição se o usuário sair ou mudar durante o carregamento
export const getSummary = async (signal) => {
  const response = await api.get("/messaging/summary", { signal });
  return response.data;
}