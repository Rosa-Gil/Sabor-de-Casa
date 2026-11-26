package controller;

import dao.ClienteDAO;
import dao.VendaDAO;
import exception.SistemaException;
import model.Cliente;
import java.util.List;

public class ClienteController {

    private final ClienteDAO clienteDAO;
    private final VendaDAO vendaDAO;

    public ClienteController(ClienteDAO clienteDAO, VendaDAO vendaDAO) {
        this.clienteDAO = clienteDAO;
        this.vendaDAO = vendaDAO;
    }

    public boolean temClientes() {
        return !clienteDAO.listarTodos().isEmpty();
    }

    public void cadastrar(String nome, String telefone) throws SistemaException {
        validar(nome, telefone);
        clienteDAO.salvar(new Cliente(nome.trim(), apenasDigitos(telefone)));
    }

    public void atualizar(Integer id, String nome, String telefone) throws SistemaException {
        buscar(id);
        validar(nome, telefone);

        Cliente atualizado = new Cliente(nome.trim(), apenasDigitos(telefone));
        atualizado.setId(id);

        clienteDAO.atualizar(atualizado);
    }

    public void excluir(Integer id) throws SistemaException {
        buscar(id);

        boolean temVendas = vendaDAO.listarTodos().stream()
                .anyMatch(v -> v.getCliente().getId().equals(id));

        if (temVendas) {
            throw new SistemaException("Cliente possui vendas e não pode ser excluído!");
        }

        clienteDAO.excluir(id);
    }

    public Cliente buscar(Integer id) throws SistemaException {
        Cliente cliente = clienteDAO.buscarPorId(id);

        if (cliente == null) {
            throw new SistemaException(
                    "Cliente com ID " + id + " não encontrado!"
            );
        }

        return cliente;
    }

    public void listar() {
        List<Cliente> clientes = clienteDAO.listarTodos();

        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }

        for (Cliente cliente : clientes) {
            System.out.println(cliente);
        }
    }


    private void validar(String nome, String telefone) throws SistemaException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new SistemaException("O nome é obrigatório!");
        }

        if (!nome.trim().matches("[\\p{L} ]+")) {
            throw new SistemaException("O nome não pode conter números ou caracteres inválidos!");
        }

        String digitos = apenasDigitos(telefone);

        if (digitos.length() < 10 || digitos.length() > 11) {
            throw new SistemaException(
                    "Telefone inválido: informe DDD + número (10 ou 11 dígitos)."
            );
        }
    }


    private String apenasDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }
}
