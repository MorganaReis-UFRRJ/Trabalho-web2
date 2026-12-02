package br.ufrrj.sgha.model;

/** Em que fase do processo o parecer foi emitido. */
public enum EtapaParecer {

    ANALISE_INICIAL("Análise inicial"),
    RECURSO("Recurso à comissão"),
    COLEGIADO("Decisão do Colegiado");

    private final String rotulo;

    EtapaParecer(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
