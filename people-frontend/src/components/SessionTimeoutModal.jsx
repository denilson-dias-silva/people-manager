function SessionTimeoutModal({ onContinue }) {
  return (
    <div style={styles.overlay}>
      <div style={styles.modal}>
        <h2>Sessão expirando</h2>
        <p>Sua sessão será encerrada por inatividade.</p>
        <button 
          className="btn btn-primary"
          onClick={onContinue}
        >
          <i className="bi bi-arrow-repeat" aria-hidden="true" /> Continuar sessão
        </button>
      </div>
    </div>
  );
}

const styles = {
  overlay: {
    position: "fixed",
    top: 0,
    left: 0,
    width: "100%",
    height: "100%",
    backgroundColor: "rgba(0,0,0,0.5)",
    display: "flex",
    justifyContent: "center",
    alignItems: "center",
    zIndex: 9999,
  },
  modal: {
    background: "#fff",
    padding: "20px",
    borderRadius: "8px",
    textAlign: "center",
  },
};

export default SessionTimeoutModal;