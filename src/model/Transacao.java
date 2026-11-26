package model;

import exception.SistemaException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class Transacao implements Entidade {

    protected Integer id;
    protected String produto;
    protected LocalDate data;
    protected BigDecimal quantidade;
    protected BigDecimal valorUnitario;
    protected BigDecimal valorTotal;

    public Transacao(String produto, LocalDate data, BigDecimal quantidade,
                     BigDecimal valorUnitario, BigDecimal valorTotal) {
        this.produto = produto;
        this.data = data;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
        this.valorTotal = valorTotal;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public String getProduto() {
        return produto;
    }

    public LocalDate getData() {
        return data;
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

    public static BigDecimal[] calcularValores(
            BigDecimal quantidade, BigDecimal unitario, BigDecimal total)
            throws SistemaException {

        if (quantidade == null || quantidade.signum() <= 0) {
            throw new SistemaException("A quantidade deve ser maior que zero.");
        }

        if (total != null) {
            if (total.signum() < 0) {
                throw new SistemaException("O valor total não pode ser negativo.");
            }

            if (unitario == null) {
                unitario = total.divide(quantidade, 2, RoundingMode.HALF_UP);
            }

            return new BigDecimal[]{
                    unitario.setScale(2, RoundingMode.HALF_UP),
                    total.setScale(2, RoundingMode.HALF_UP)
            };
        }

        if (unitario != null) {
            if (unitario.signum() < 0) {
                throw new SistemaException("O valor unitário não pode ser negativo.");
            }

            total = unitario.multiply(quantidade)
                    .setScale(2, RoundingMode.HALF_UP);

            return new BigDecimal[]{
                    unitario.setScale(2, RoundingMode.HALF_UP),
                    total
            };
        }

        throw new SistemaException("Informe o valor unitário ou o valor total.");
    }
}
