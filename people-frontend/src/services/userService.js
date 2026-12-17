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

export const getUsersByName = async (name, page = 0, size = 5) => {
  const response = await api.get(`/users/name/${encodeURIComponent(name)}`, {
    params: {
      page,
      size,
      sort: "id,asc",
    },
  });
  return response.data;
};

export const getUsersByRole  = async (role, page = 0, size = 5) => {
  const response = await api.get(`/users/role/${role}`, {
    params: {
      page,
      size,
      sort: "id,asc",
    },
  });
  return response.data;
};