import Header from "./Header";
import Footer from "./Footer";
import Navbar from "./Navbar";

function Layout({ children }) {
  return (
    <div className="d-flex flex-column">
      <Header />
      <Navbar />
      
      <main className="flex-grow-1 bg-light" style={{ minHeight: "79vh", marginTop: "10px"}}>
        {children}
      </main>

      <Footer />
    </div>
  );
}

export default Layout;