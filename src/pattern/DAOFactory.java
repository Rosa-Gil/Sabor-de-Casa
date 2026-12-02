package pattern;

import dao.ClienteDAO;
import dao.CustoDAO;
import dao.VendaDAO;
import dao.CompromissoDAO;

// STREAMS: percorre as vendas, obtém os valores totais e calcula a soma.
public class DAOFactory {

    public static ClienteDAO criarClienteDAO() {
        return new ClienteDAO();
    }

    public static CustoDAO criarCustoDAO() {
        return new CustoDAO();
    }

    public static VendaDAO criarVendaDAO(ClienteDAO clienteDAO) {
        return new VendaDAO(clienteDAO);
    }

    public static CompromissoDAO criarCompromissoDAO(ClienteDAO clienteDAO) {
        return new CompromissoDAO(clienteDAO);
    }
}
