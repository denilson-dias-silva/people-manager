function DataGrid({ title, toolbar, children, footer, className = "" }) {
  return (
    <div className={`card mb-4 ${className}`.trim()}>
      <div className="card-header">
        <div className="row g-2 align-items-center">
          <div className="col-12 col-md-4">
            <h3 className="card-title">{title}</h3>
          </div>
          {toolbar && (
            <div className="col-12 col-md-8">
              <div className="d-flex flex-wrap justify-content-md-end gap-2">
                {toolbar}
              </div>
            </div>
          )}
        </div>
      </div>

      <div className="card-body p-0">
        <div className="table-responsive">{children}</div>
      </div>

      {footer}
    </div>
  );
}

export default DataGrid;
