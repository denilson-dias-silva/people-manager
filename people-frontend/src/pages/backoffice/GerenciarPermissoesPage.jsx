import { getRoles } from "../../services/roleService";
import BackofficeResourcePage from "./BackofficeResourcePage";

function GerenciarPermissoesPage() {
  return <BackofficeResourcePage title="Permissões" loadData={getRoles} />;
}

export default GerenciarPermissoesPage;