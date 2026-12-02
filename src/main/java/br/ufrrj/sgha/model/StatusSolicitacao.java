package br.ufrrj.sgha.model;

/**
 * Estados possíveis de uma solicitação.
 * As regras de "o que pode ser feito em cada estado" ficam aqui, no próprio enum,
 * para que o controller não precise conhecer a máquina de estados.
 */
public enum StatusSolicitacao {

    CRIADA("Criada"),
    ENVIADA("Enviada / Parecer pendente"),
    AVALIADA("Avaliada"),
    ACEITA("Aceita"),
    RECURSO("Em recurso"),
    AVALIADA_APOS_RECURSO("Avaliada após recurso"),
    RECURSO_COLEGIADO("Recurso ao Colegiado"),
    CANCELADA("Cancelada"),
    CONCLUIDO("Concluído");

    private final String rotulo;

    StatusSolicitacao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    /** Exclusão física só é permitida enquanto a solicitação é um rascunho. */
    public boolean permiteExclusao() {
        return this == CRIADA;
    }

    /** O discente só altera os dados enquanto a solicitação é um rascunho. */
    public boolean permiteEdicaoPeloDiscente() {
        return this == CRIADA;
    }

    /** Cancelamento é permitido em qualquer estado, exceto se já estiver cancelada. */
    public boolean permiteCancelamento() {
        return this != CANCELADA;
    }

    /** Estados em que a solicitação aguarda um parecer (aparece na fila da comissão). */
    public boolean aguardaParecer() {
        return this == ENVIADA || this == RECURSO || this == RECURSO_COLEGIADO;
    }

    /** Estados em que o discente precisa responder a um parecer (aceitar ou recorrer). */
    public boolean aguardaRespostaDoDiscente() {
        return this == AVALIADA || this == AVALIADA_APOS_RECURSO;
    }

    /** Estado em que o parecer é a decisão final (somente Coordenador/Colegiado). */
    public boolean exigeDecisaoDoColegiado() {
        return this == RECURSO_COLEGIADO;
    }

    /** Solicitações que contam para a consolidação de horas e para a busca de duplicidade. */
    public boolean estaAtiva() {
        return this != CANCELADA;
    }
}
