function GridPagination({
  page,
  size,
  totalElements,
  totalPages,
  onPageChange,
  onSizeChange,
  itemLabel = "usuários",
}) {
  const firstItem = totalElements === 0 ? 0 : page * size + 1;
  const lastItem = Math.min((page + 1) * size, totalElements);

  return (
    <div className="card-footer d-flex flex-wrap align-items-center justify-content-between gap-2" style={{ borderTop: "none" }}>
      <div className="d-flex flex-wrap align-items-center gap-3">
        <span className="fs-7 text-body-secondary">
          Exibindo {firstItem} a {lastItem} de {totalElements} {itemLabel}
        </span>

        <div className="d-flex align-items-center gap-2">
          <label htmlFor={`page-size-${itemLabel}`} className="fs-7 text-body-secondary">
            Itens por página
          </label>
          <select
            id={`page-size-${itemLabel}`}
            className="form-select form-select-sm w-auto"
            aria-label="Itens por página"
            value={size}
            onChange={(event) => onSizeChange(Number(event.target.value))}
          >
            {[5, 10, 25, 50].map((pageSize) => (
              <option key={pageSize} value={pageSize}>
                {pageSize}
              </option>
            ))}
          </select>
        </div>
      </div>

      <nav className="ms-auto" aria-label={`Navegação da lista de ${itemLabel}`}>
        <ul className="pagination pagination-sm m-0">
          <li className={`page-item ${page === 0 ? "disabled" : ""}`}>
            <button
              type="button"
              className="page-link"
              aria-label="Página anterior"
              disabled={page === 0}
              onClick={() => onPageChange(page - 1)}
            >
              «
            </button>
          </li>

          {Array.from({ length: totalPages }, (_, index) => (
            <li
              key={index}
              className={`page-item ${index === page ? "active" : ""}`}
            >
              <button
                type="button"
                className="page-link"
                aria-current={index === page ? "page" : undefined}
                onClick={() => onPageChange(index)}
              >
                {index + 1}
              </button>
            </li>
          ))}

          <li className={`page-item ${page >= totalPages - 1 ? "disabled" : ""}`}>
            <button
              type="button"
              className="page-link"
              aria-label="Próxima página"
              disabled={page >= totalPages - 1}
              onClick={() => onPageChange(page + 1)}
            >
              »
            </button>
          </li>
        </ul>
      </nav>
    </div>
  );
}

export default GridPagination;