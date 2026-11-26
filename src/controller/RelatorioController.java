package controller;

import dao.CustoDAO;
import dao.VendaDAO;
import model.Transacao;
import model.Venda;
import pattern.CalculoLucro;
import pattern.LucroSimples;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class RelatorioController {

    private final CustoDAO custoDAO;
    private final VendaDAO vendaDAO;
    private CalculoLucro calculoLucro;

    public RelatorioController(CustoDAO custoDAO, VendaDAO vendaDAO) {

        this.custoDAO = custoDAO;
        this.vendaDAO = vendaDAO;
        this.calculoLucro = new LucroSimples();
    }

    public void lucroPorMes() {
        Map<YearMonth, BigDecimal> vendas = somarPorMes(vendaDAO.listarTodos());
        Map<YearMonth, BigDecimal> custos = somarPorMes(custoDAO.listarTodos());

        TreeSet<YearMonth> meses = new TreeSet<>(vendas.keySet());
        meses.addAll(custos.keySet());

        if (meses.isEmpty()) {
            System.out.println("Ainda não há vendas nem custos registrados.");
            return;
        }

        BigDecimal acumulado = BigDecimal.ZERO;

        System.out.printf("%-8s %12s %12s %12s%n",
                "Mês", "Vendas", "Custos", "Lucro");

        for (YearMonth mes : meses) {
            BigDecimal v = vendas.getOrDefault(mes, BigDecimal.ZERO);
            BigDecimal c = custos.getOrDefault(mes, BigDecimal.ZERO);
            BigDecimal lucro = calculoLucro.calcular(v, c);

            acumulado = acumulado.add(lucro);

            System.out.printf("%02d/%d %12s %12s %12s%n",
                    mes.getMonthValue(), mes.getYear(), v, c, lucro);
        }

        System.out.println("Lucro acumulado: R$ " + acumulado);
    }

    public void custosPorCategoria() {
        imprimirRanking("Custos por categoria",
                custoDAO.listarTodos().stream()
                        .collect(Collectors.groupingBy(
                                c -> c.getCategoria().getDescricao(),
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        c -> c.getValorTotal(),
                                        BigDecimal::add
                                )
                        )));
    }

    public void custosPorLocal() {
        imprimirRanking("Custos por local de compra",
                custoDAO.listarTodos().stream()
                        .collect(Collectors.groupingBy(
                                c -> c.getLocalCompra(),
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        c -> c.getValorTotal(),
                                        BigDecimal::add
                                )
                        )));
    }

    public void produtosMaisVendidos() {
        imprimirRanking("Produtos mais vendidos",
                vendaDAO.listarTodos().stream()
                        .collect(Collectors.groupingBy(
                                Venda::getProduto,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Venda::getValorTotal,
                                        BigDecimal::add
                                )
                        )));
    }

    public void melhoresClientes() {
        imprimirRanking("Melhores clientes",
                vendaDAO.listarTodos().stream()
                        .collect(Collectors.groupingBy(
                                v -> v.getCliente().getNome(),
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Venda::getValorTotal,
                                        BigDecimal::add
                                )
                        )));
    }

    private <T extends Transacao> Map<YearMonth, BigDecimal> somarPorMes(List<T> itens) {
        return itens.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getData()),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transacao::getValorTotal,
                                BigDecimal::add
                        )
                ));
    }

    private void imprimirRanking(String titulo, Map<String, BigDecimal> dados) {
        System.out.println("\n" + titulo);

        if (dados.isEmpty()) {
            System.out.println("Sem dados.");
            return;
        }

        dados.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(e -> System.out.printf("%-30s R$ %s%n",
                        e.getKey(), e.getValue()));
    }
}
