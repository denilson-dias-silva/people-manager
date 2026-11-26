import { useEffect } from "react";

function ModalConfirmacao({
  id,
  show,
  onClose,
  title,
  message,
  confirmText,
  onConfirm,
  confirming = false,
  confirmDisabled = false,
  error = "",
}) {
  const titleId = `${id}-label`;

  useEffect(() => {
    if (!show) return undefined;

    const handleKeyDown = (event) => {
      if (event.key === "Escape" && !confirming) {
        onClose();
      }
    };

    document.body.classList.add("modal-open");
    document.addEventListener("keydown", handleKeyDown);

    return () => {
      document.body.classList.remove("modal-open");
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [show, confirming, onClose]);

  if (!show) return null;

  return (
    <>
      <div className="modal-backdrop fade show" />
      <div
        className="modal fade show d-block"
        id={id}
        tabIndex="-1"
        aria-labelledby={titleId}
        aria-modal="true"
        role="dialog"
      >
        <div className="modal-dialog">
          <div className="modal-content">
            <div className="modal-header">
              <h5 className="modal-title" id={titleId}>{title}</h5>
              <button
                type="button"
                className="btn-close"
                aria-label="Fechar"
                onClick={onClose}
                disabled={confirming}
              />
            </div>
            <div className="modal-body">
              {error && (
                <div className="alert alert-danger" role="alert">
                  {error}
                </div>
              )}
              <p className="mb-0">{message}</p>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={onClose}
                disabled={confirming}
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={onConfirm}
                className="btn btn-danger"
                disabled={confirming || confirmDisabled}
              >
                {confirmText}
              </button>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}

export default ModalConfirmacao;
