// src/constants/roleDescription.js
export const ROLE_DESCRIPTION = {
  ROLE_ADMIN: {
    label: "Administrador",
    badgeClass: "badge text-bg-primary"
  },
  ROLE_USER: {
    label: "Padrão",
    badgeClass: "badge text-bg-info"
  }  
};

// Helper para facilitar o uso na tela
export const roleDescription = (role) => {
  return ROLE_DESCRIPTION[role] || {
    label: role,
    badgeClass: "badge text-bg-secondary"
  };
};
