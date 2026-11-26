package pattern;

import java.math.BigDecimal;

public interface CalculoLucro {

    BigDecimal calcular(BigDecimal vendas,
                        BigDecimal custos);
}
