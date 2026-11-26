    package controller;

import dao.CustoDAO;
import exception.SistemaException;
import model.CategoriaCusto;
import model.Custo;
import model.Transacao;
import model.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CustoController {

    private final CustoDAO custoDAO;

    public CustoController(CustoDAO custoDAO) {
        this.custoDAO = custoDAO;
    }

    public void registrar(String produto, BigDecimal quantidade,
                          UnidadeMedida unidade, LocalDate data, String local,
                          BigDecimal unitario, BigDecimal total, CategoriaCusto categoria)
            throws SistemaException {

        custoDAO.salvar(montar(produto, quantidade, unidade, data,
                local, unitario, total, categoria));
    }

    public boolean temCustos() {
        return !custoDAO.listarTodos().isEmpty();
    }

    public void atualizar(Integer id, String produto, BigDecimal quantidade,
                          UnidadeMedida unidade, LocalDate data, String local,
                          BigDecimal unitario, BigDecimal total, CategoriaCusto categoria)
            throws SistemaException {

        buscar(id);

        Custo atualizado = montar(produto, quantidade, unidade, data,
                local, unitario, total, categoria);

        atualizado.setId(id);
        custoDAO.atualizar(atualizado);
    }

    public void excluir(Integer id) throws SistemaException {
        buscar(id);
        custoDAO.excluir(id);
    }

    public Custo buscar(Integer id) throws SistemaException {
        Custo custo = custoDAO.buscarPorId(id);

        if (custo == null) {
            throw new SistemaException("Custo não encontrado!");
        }

        return custo;
    }

    public void listar() {
        List<Custo> custos = custoDAO.listarTodos();

        if (custos.isEmpty()) {
            System.out.println("Nenhum custo registrado.");
            return;
        }

        custos.forEach(System.out::println);

        BigDecimal soma = custos.stream()
                .map(Custo::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Total dos custos: R$ " + soma);
    }

    private Custo montar(String produto, BigDecimal quantidade,
                         UnidadeMedida unidade, LocalDate data, String local,
                         BigDecimal unitario, BigDecimal total, CategoriaCusto categoria)
            throws SistemaException {

        if (produto == null || produto.trim().isEmpty()) {
            throw new SistemaException("O produto é obrigatório!");
        }

        if (local == null || local.trim().isEmpty()) {
            throw new SistemaException("O local da compra é obrigatório!");
        }

        if (unidade == null || data == null || categoria == null) {
            throw new SistemaException("Unidade, data e categoria são obrigatórias!");
        }

        BigDecimal quantidadeCalculo = quantidade;

        if (unidade == UnidadeMedida.GRAMA ||
                unidade == UnidadeMedida.MILILITRO) {

            quantidadeCalculo = quantidade.divide(
                    new BigDecimal("1000"), 6,
                    java.math.RoundingMode.HALF_UP
            );
        }

        BigDecimal[] valores = Transacao.calcularValores(
                quantidadeCalculo, unitario, total);

        return new Custo(produto.trim(), quantidade, unidade, data,
                local.trim(), valores[0], valores[1], categoria);
    }
}
