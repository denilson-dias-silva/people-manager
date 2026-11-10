function GridPagination() {
  return (
      <div className="card-footer clearfix" style={{borderTop: "nome"}}>
        <div className="float-start pt-1 fs-7 text-body-secondary">
          Showing 1 to 9 of 42 users
        </div>
        <ul className="pagination pagination-sm m-0 float-end">
          <li className="page-item disabled">
            <a className="page-link" href="#" aria-label="Previous"> « </a>
          </li>
          <li className="page-item active">
            <a className="page-link" href="#">1</a>
          </li>
          <li className="page-item">
            <a className="page-link" href="#">2</a>
          </li>
          <li className="page-item">
            <a className="page-link" href="#">3</a>
          </li>
          <li className="page-item">
            <a className="page-link" href="#">4</a>
          </li>
          <li className="page-item">
            <a className="page-link" href="#">5</a>
          </li>
          <li className="page-item">
            <a className="page-link" href="#" aria-label="Next"> » </a>
          </li>
        </ul>
      </div>
  );
}

export default GridPagination;