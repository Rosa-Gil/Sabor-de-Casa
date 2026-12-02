package dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// DTO: transporta somente os dados necessários da venda para os relatórios.
public class VendaDTO {

    private final Integer id;
    private final LocalDate dataVenda;
    private final String nomeCliente;
    private final String produto;
    private final BigDecimal quantidade;
    private final BigDecimal valorUnitario;
    private final BigDecimal valorTotal;

    public VendaDTO(Integer id, LocalDate dataVenda,
                    String nomeCliente, String produto,
                    BigDecimal quantidade, BigDecimal valorUnitario,
                    BigDecimal valorTotal) {

        this.id = id;
        this.dataVenda = dataVenda;
        this.nomeCliente = nomeCliente;
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.valorTotal = valorTotal;
    }

    public Integer getId() {
        return id;
    }

    public LocalDate getDataVenda() {
        return dataVenda;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getProduto() {
        return produto;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
