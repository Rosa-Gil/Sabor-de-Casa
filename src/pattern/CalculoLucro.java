package pattern;

import java.math.BigDecimal;

// PATTERN COMPORTAMENTAL - STRATEGY: define uma estratégia para calcular o lucro.
public interface CalculoLucro {

    BigDecimal calcular(BigDecimal vendas,
                        BigDecimal custos);
}
