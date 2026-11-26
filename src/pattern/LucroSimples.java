package pattern;

import java.math.BigDecimal;

public class LucroSimples implements CalculoLucro {

    @Override
    public BigDecimal calcular(BigDecimal vendas,
                               BigDecimal custos) {

        return vendas.subtract(custos);
    }
}
