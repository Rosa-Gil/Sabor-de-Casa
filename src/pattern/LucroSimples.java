package pattern;

import java.math.BigDecimal;

// STRATEGY CONCRETA: implementa o cálculo do lucro subtraindo custos das vendas.
public class LucroSimples implements CalculoLucro {

    @Override
    public BigDecimal calcular(BigDecimal vendas,
                               BigDecimal custos) {

        return vendas.subtract(custos);
    }
}
