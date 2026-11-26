import api from "../api/interceptor";

export const getContacts = async (page = 0, size = 5) => {
  const response = await api.get("/contacts", {
    params: {
      page,
      size,
      sort: "id,asc",
    },
  });
  return response.data;
};

export const deleteContact = async (contactId) => {
  const response = await api.delete(`/contacts/${contactId}`);
  return response.data;
};

export const updateContact = async (contactId, contactData) => {
  const response = await api.put(`/contacts/${contactId}`, contactData);
  return response.data;
};

export const syncContacts = async (page = 0, size = 5, googleAccessToken) => {
  const response = await api.post(
    "/contacts/sync",
    null,
    {
      params: {
        page,
        size,
        sort: "id,asc",
      },
      headers: {
        "X-Google-Access-Token": googleAccessToken,
      },
    },
  );
  return response.data;
};
