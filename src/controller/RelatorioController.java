package controller;

import dao.CustoDAO;
import dao.VendaDAO;
import model.Transacao;
import pattern.CalculoLucro;
import pattern.LucroSimples;
import dto.VendaDTO;
import java.util.function.Function;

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

            ResumoMensal resumo = new ResumoMensal(
                    mes,
                    vendas.getOrDefault(mes, BigDecimal.ZERO),
                    custos.getOrDefault(mes, BigDecimal.ZERO)
            );

            acumulado = acumulado.add(resumo.getLucro());

            System.out.printf("%02d/%d %12s %12s %12s%n",
                    resumo.getMes().getMonthValue(),
                    resumo.getMes().getYear(),
                    resumo.getTotalVendas(),
                    resumo.getTotalCustos(),
                    resumo.getLucro()
            );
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

    // recebe os dados simplificados das vendas para gerar o relatório.
    public void produtosMaisVendidos() {
        List<VendaDTO> vendas = vendaDAO.listarDTOs();

        imprimirRanking("Produtos mais vendidos",
                agruparVendas(
                        vendas,
                        VendaDTO::getProduto,
                        VendaDTO::getValorTotal
                ));
    }

    public void melhoresClientes() {
        List<VendaDTO> vendas = vendaDAO.listarDTOs();

        imprimirRanking("Melhores clientes",
                agruparVendas(
                        vendas,
                        VendaDTO::getNomeCliente,
                        VendaDTO::getValorTotal
                ));
    }

    // STREAMS: agrupa as transações por mês e soma os valores utilizando operações funcionais.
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

    // FUNCTION: recebe funções como parâmetros para definir como agrupar e somar os dados.
    private <T> Map<String, BigDecimal> agruparVendas(
            List<T> vendas,
            Function<T, String> criterio,
            Function<T, BigDecimal> valor) {

        return vendas.stream()
                .collect(Collectors.groupingBy(
                        criterio,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                valor,
                                BigDecimal::add
                        )
                ));
    }

    // CLASSE INTERNA: representa o resumo financeiro mensal e acessa os dados da classe externa.
    private class ResumoMensal {

        private final YearMonth mes;
        private final BigDecimal totalVendas;
        private final BigDecimal totalCustos;
        private final BigDecimal lucro;

        public ResumoMensal(YearMonth mes,
                            BigDecimal totalVendas,
                            BigDecimal totalCustos) {

            this.mes = mes;
            this.totalVendas = totalVendas;
            this.totalCustos = totalCustos;

            this.lucro = RelatorioController.this.calculoLucro.calcular(
                    totalVendas, totalCustos
            );
        }

        public YearMonth getMes() {
            return mes;
        }

        public BigDecimal getTotalVendas() {
            return totalVendas;
        }

        public BigDecimal getTotalCustos() {
            return totalCustos;
        }

        public BigDecimal getLucro() {
            return lucro;
        }
    }
}
