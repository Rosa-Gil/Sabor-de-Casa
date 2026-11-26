package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Custo extends Transacao {

    private UnidadeMedida unidade;
    private String localCompra;
    private CategoriaCusto categoria;

    public Custo(String produto, BigDecimal quantidade,
                 UnidadeMedida unidade, LocalDate dataCompra,
                 String localCompra, BigDecimal valorUnitario,
                 BigDecimal valorTotal, CategoriaCusto categoria) {

        super(produto, dataCompra, quantidade, valorUnitario, valorTotal);

        this.unidade = unidade;
        this.localCompra = localCompra;
        this.categoria = categoria;
    }

    public UnidadeMedida getUnidade() {
        return unidade;
    }

    public String getLocalCompra() {
        return localCompra;
    }

    public CategoriaCusto getCategoria() {
        return categoria;
    }

    @Override
    public String toString() {
        return "Custo [" + id + "] " + data +
                " | " + produto +
                " | " + quantidade.stripTrailingZeros().toPlainString() +
                " " + unidade.getSigla() +
                " | " + localCompra +
                " | " + categoria.getDescricao() +
                " | Total: R$ " + valorTotal;
    }
}
