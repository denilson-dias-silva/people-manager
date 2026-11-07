export const NOTIFICATION_TYPE = {
  GLOBAL_MESSAGE: {
    label: "Mensagem global",
    badgeClass: "",
    icon: "bi bi-envelope"
  }
};

// Helper para facilitar o uso na tela
export const notificationsType = (typeKey) => {
  return NOTIFICATION_TYPE[typeKey] || {
    label: typeKey,
    badgeClass: "",
    icon: "bi bi-envelope"
  };
};