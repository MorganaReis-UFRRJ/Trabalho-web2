package br.ufrrj.sgha.model;

/**
 * Funções administrativas do sistema (os 5 perfis do RBAC).
 * A função não fica presa ao usuário: ela é atribuída por um {@link Mandato},
 * que tem período de validade. Assim a mesma pessoa pode mudar de função ao longo do tempo.
 */
public enum Funcao {

    MEMBRO_COMISSAO_EXTENSAO("Membro da Comissão de Extensão", Comissao.EXTENSAO),
    MEMBRO_COMISSAO_COMPLEMENTARES("Membro da Comissão de Atividades Complementares", Comissao.ATIVIDADES_COMPLEMENTARES),
    MEMBRO_COMISSAO_ESTAGIO("Membro da Comissão de Estágio", Comissao.ESTAGIO),
    COORDENADOR("Coordenador do Curso", null),
    SECRETARIO("Secretário do Curso", null);

    private final String descricao;
    /** Comissão que esta função avalia. Null para funções de alcance global. */
    private final Comissao comissaoAvaliada;

    Funcao(String descricao, Comissao comissaoAvaliada) {
        this.descricao = descricao;
        this.comissaoAvaliada = comissaoAvaliada;
    }

    public String getDescricao() {
        return descricao;
    }

    public Comissao getComissaoAvaliada() {
        return comissaoAvaliada;
    }

    /** Coordenador e Secretário enxergam todas as solicitações. */
    public boolean temVisaoGlobal() {
        return this == COORDENADOR || this == SECRETARIO;
    }

    /** Pode visualizar solicitações direcionadas para a comissão informada? */
    public boolean podeVisualizar(Comissao comissao) {
        return temVisaoGlobal() || comissaoAvaliada == comissao;
    }

    /** Pode emitir parecer para solicitações da comissão informada? Secretário nunca decide. */
    public boolean podeEmitirParecer(Comissao comissao) {
        return this == COORDENADOR || comissaoAvaliada == comissao;
    }

    public boolean podeRestaurarCancelada() {
        return this == COORDENADOR;
    }
}
