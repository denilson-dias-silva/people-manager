import { Link } from "react-router-dom";

function Breadcrumb({ title, items = [] }) {
  return (
    <div className="header-breadcrumb">
      <div className="container-fluid">
        <div className="row">
          <div className="col-sm-6">
            <h1 className="mb-0 fs-3">{title}</h1>
          </div>
          <div className="col-sm-6">
            <nav aria-label="breadcrumb">
              <ol className="breadcrumb float-sm-end">
                {items.map((item) => (
                  <li className="breadcrumb-item" key={item.to}>
                    <Link to={item.to}>{item.label}</Link>
                  </li>
                ))}
                <li className="breadcrumb-item active" aria-current="page">
                  {title}
                </li>
              </ol>
            </nav>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Breadcrumb;