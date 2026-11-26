package pattern;

import dao.ClienteDAO;
import dao.CustoDAO;
import dao.VendaDAO;
import dao.CompromissoDAO;

public class DAOFactory {

    public static ClienteDAO criarClienteDAO() {
        return new ClienteDAO();
    }

    public static CustoDAO criarCustoDAO() {
        return new CustoDAO();
    }

    public static VendaDAO criarVendaDAO() {
        return new VendaDAO();
    }

    public static CompromissoDAO criarCompromissoDAO() {
        return new CompromissoDAO();
    }
}
