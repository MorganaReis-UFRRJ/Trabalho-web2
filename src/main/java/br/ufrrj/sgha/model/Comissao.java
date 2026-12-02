package br.ufrrj.sgha.model;

/**
 * Comissão avaliadora para a qual o discente direciona a solicitação.
 * Cada comissão corresponde a uma categoria de carga horária.
 */
public enum Comissao {

    EXTENSAO("Extensão", "Ações Extensionistas"),
    ATIVIDADES_COMPLEMENTARES("Atividades Complementares", "Horas Complementares"),
    ESTAGIO("Estágio", "Horas de Estágio");

    private final String rotulo;
    private final String categoriaHoras;

    Comissao(String rotulo, String categoriaHoras) {
        this.rotulo = rotulo;
        this.categoriaHoras = categoriaHoras;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getCategoriaHoras() {
        return categoriaHoras;
    }
}
