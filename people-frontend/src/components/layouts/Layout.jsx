import { useEffect } from "react";
import { initialize, teardown } from "admin-lte";
import Header from "./Header";
import Footer from "./Footer";
import Navbar from "./Navbar";

function Layout({ children }) {
  useEffect(() => {
    initialize();
    return teardown;
  }, []);

  return (
    <div className="app-wrapper">
      <Header />
      <Navbar />

      <main id="main" className="app-main">
        <div className="app-content">
          <div className="container-fluid py-3">{children}</div>
        </div>
      </main>

      <Footer />
    </div>
  );
}

export default Layout;