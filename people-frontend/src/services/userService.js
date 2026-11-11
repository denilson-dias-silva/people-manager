import api from "../api/interceptor";

export const getUsers = async (page = 0, size = 5) => {
  const response = await api.get("/users", {
    params: {
      page,
      size,
      sort: "id,asc",
    },
  });

  return response.data;
};