// src/constants/messagingStatusConfig.js
export const SEVERITY_STATUS = {
  LOW: {
    label: "Severidade Baixa",
    badgeClass: "",
    icon: "bi bi-star"
  },
  MEDIUM: {
    label: "Severidade Média",
    badgeClass: "text-warning",
    icon: "bi bi-star-fill"
  },
  HIGH: {
    label: "Severidade Alta",
    badgeClass: "text-danger",
    icon: "bi bi-star-fill"
  }
};

// Helper para facilitar o uso na tela
export const severityStatus = (statusKey) => {
  return SEVERITY_STATUS[statusKey] || {
    label: statusKey,
    badgeClass: "bg-light text-dark",
    icon: "bi bi-star-fill"
  };
};