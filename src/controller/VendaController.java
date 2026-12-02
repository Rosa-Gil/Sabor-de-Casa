package controller;

import dao.ClienteDAO;
import dao.VendaDAO;
import exception.SistemaException;
import model.Cliente;
import model.Transacao;
import model.Venda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class VendaController {

    private final VendaDAO vendaDAO;
    private final ClienteDAO clienteDAO;

    public VendaController(VendaDAO vendaDAO, ClienteDAO clienteDAO) {
        this.vendaDAO = vendaDAO;
        this.clienteDAO = clienteDAO;
    }

    public boolean temVendas() {
        return !vendaDAO.listarTodos().isEmpty();
    }

    public void registrar(Integer clienteId, LocalDate data, String produto,
                          BigDecimal quantidade, BigDecimal unitario, BigDecimal total)
            throws SistemaException {

        vendaDAO.salvar(montar(clienteId, data, produto,
                quantidade, unitario, total));
    }

    public void atualizar(Integer id, Integer clienteId, LocalDate data,
                          String produto, BigDecimal quantidade, BigDecimal unitario,
                          BigDecimal total) throws SistemaException {

        buscar(id);

        Venda atualizada = montar(clienteId, data, produto,
                quantidade, unitario, total);

        atualizada.setId(id);
        vendaDAO.atualizar(atualizada);
    }

    public void excluir(Integer id) throws SistemaException {
        buscar(id);
        vendaDAO.excluir(id);
    }

    public Venda buscar(Integer id) throws SistemaException {
        return vendaDAO.buscarObrigatorio(id, "Venda");
    }

    public void listar() {
        List<Venda> vendas = vendaDAO.listarTodos();

        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda registrada.");
            return;
        }

        vendas.forEach(System.out::println);

        // STREAMS: percorre as vendas, obtém os valores totais e calcula a soma.
        BigDecimal soma = vendas.stream()
                .map(Venda::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Total das vendas: R$ " + soma);
    }

    private Venda montar(Integer clienteId, LocalDate data,
                         String produto, BigDecimal quantidade,
                         BigDecimal unitario, BigDecimal total)
            throws SistemaException {

        if (clienteId == null) {
            throw new SistemaException("Informe o cliente!");
        }

        Cliente cliente = clienteDAO.buscarPorId(clienteId);

        if (cliente == null) {
            throw new SistemaException("Cliente não encontrado!");
        }

        if (produto == null || produto.trim().isEmpty()) {
            throw new SistemaException("O produto é obrigatório!");
        }

        if (data == null) {
            throw new SistemaException("A data da venda é obrigatória!");
        }

        BigDecimal[] valores = Transacao.calcularValores(
                quantidade, unitario, total);

        // BUILDER: constrói a venda utilizando os valores informados gradualmente.
        return new Venda.Builder()
                .data(data)
                .cliente(cliente)
                .produto(produto.trim())
                .quantidade(quantidade)
                .valorUnitario(valores[0])
                .valorTotal(valores[1])
                .build();
    }
}
