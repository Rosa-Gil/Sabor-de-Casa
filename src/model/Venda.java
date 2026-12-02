package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Venda extends Transacao {

    private Cliente cliente;

    public Venda(LocalDate dataVenda, Cliente cliente, String produto,
                 BigDecimal quantidade, BigDecimal valorUnitario,
                 BigDecimal valorTotal) {

        super(produto, dataVenda, quantidade, valorUnitario, valorTotal);
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    @Override
    public String toString() {
        return "Venda [" + id + "] " + data +
                " | " + cliente.getNome() +
                " | " + produto +
                " | Qtd: " + quantidade.stripTrailingZeros().toPlainString() +
                " | Total: R$ " + valorTotal;
    }

    // PATTERN CRIACIONAL - BUILDER: permite construir um objeto Venda passo a passo.
    public static class Builder {

        private LocalDate data;
        private Cliente cliente;
        private String produto;
        private BigDecimal quantidade;
        private BigDecimal valorUnitario;
        private BigDecimal valorTotal;

        public Builder data(LocalDate data) {
            this.data = data;
            return this;
        }

        public Builder cliente(Cliente cliente) {
            this.cliente = cliente;
            return this;
        }

        public Builder produto(String produto) {
            this.produto = produto;
            return this;
        }

        public Builder quantidade(BigDecimal quantidade) {
            this.quantidade = quantidade;
            return this;
        }

        public Builder valorUnitario(BigDecimal valorUnitario) {
            this.valorUnitario = valorUnitario;
            return this;
        }

        public Builder valorTotal(BigDecimal valorTotal) {
            this.valorTotal = valorTotal;
            return this;
        }

        // CLASSE ANINHADA
        public Venda build() {
            return new Venda(
                    data,
                    cliente,
                    produto,
                    quantidade,
                    valorUnitario,
                    valorTotal
            );
        }
    }
}
