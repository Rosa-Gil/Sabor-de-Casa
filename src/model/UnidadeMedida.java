package model;

public enum  UnidadeMedida {

    UNIDADE("un"),
    QUILO("kg"),
    GRAMA("g"),
    LITRO("l"),
    MILILITRO("ml"),
    PACOTE("pct"),
    CAIXA("cx"),
    DUZIA("dz");

    private final String sigla;

    UnidadeMedida(String sigla) {
        this.sigla = sigla;
    }

    public String getSigla() {
        return sigla;
    }

    @Override
    public String toString() {
        return name() + " (" + sigla + ")";
    }
}
