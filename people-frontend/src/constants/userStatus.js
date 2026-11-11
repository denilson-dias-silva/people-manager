// src/constants/userStatus.js
export const USER_STATUS = {
  PENDING: {
    label: "Pendente",
    badgeClass: "badge text-bg-warning"
  },
  ACTIVE: {
    label: "Ativo",
    badgeClass: "badge text-bg-success"
  },
  SUSPENDED: {
    label: "Suspenso",
    badgeClass: "badge text-bg-secondary"
  },
  EXCLUDED: {
    label: "Excluído",
    badgeClass: "badge text-bg-danger"
  }  
};

// Helper para facilitar o uso na tela
export const userStatus = (statusKey) => {
  return USER_STATUS[statusKey] || {
    label: statusKey,
    badgeClass: "badge text-bg-secondary"
  };
};