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
}
