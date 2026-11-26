package model;

public enum CategoriaCusto {

    INGREDIENTE("Ingredientes"),
    EMBALAGEM("Embalagens"),
    UTENSILIO("Utensílios"),
    TRANSPORTE("Transporte"),
    GAS_ENERGIA("Gás e energia"),
    OUTROS("Outros");

    private final String descricao;

    CategoriaCusto(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return name() + " - " + descricao;
    }
}
