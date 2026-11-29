package manutencao.modelo;

public enum TipoManutencao {

    TROCA_OLEO("Troca de óleo"),
    REVISAO("Revisão"),
    FREIOS("Freios"),
    PNEUS("Pneus"),
    SUSPENSAO("Suspensão"),
    ELETRICA("Elétrica"),
    OUTROS("Outros");

    private final String descricao;

    TipoManutencao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isPeriodica() {
        return this == TROCA_OLEO || this == REVISAO;
    }
}
