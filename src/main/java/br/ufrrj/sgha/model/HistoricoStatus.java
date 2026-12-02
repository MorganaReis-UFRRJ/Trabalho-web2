package br.ufrrj.sgha.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Linha da trilha de auditoria de uma solicitação.
 * Registra a transição (de/para), quem fez, com qual papel e quando.
 * Também registra ações que não mudam o status, como o ajuste do nome do documento.
 * Não há setters: um registro de auditoria nunca é alterado depois de gravado.
 */
@Entity
@Table(name = "historico_status")
public class HistoricoStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitacao_id")
    private Solicitacao solicitacao;

    /** Null apenas no registro de criação. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_origem", length = 30)
    private StatusSolicitacao statusOrigem;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_destino", nullable = false, length = 30)
    private StatusSolicitacao statusDestino;

    @Column(nullable = false, length = 120)
    private String responsavel;

    /** "Discente" ou a descrição da função administrativa na data da ação. */
    @Column(name = "papel_responsavel", nullable = false, length = 80)
    private String papelResponsavel;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Column(name = "registrado_em", nullable = false)
    private LocalDateTime registradoEm;

    protected HistoricoStatus() {
    }

    private HistoricoStatus(Solicitacao solicitacao, StatusSolicitacao origem, StatusSolicitacao destino,
                            String responsavel, String papelResponsavel, String descricao) {
        this.solicitacao = solicitacao;
        this.statusOrigem = origem;
        this.statusDestino = destino;
        this.responsavel = responsavel;
        this.papelResponsavel = papelResponsavel;
        this.descricao = descricao;
        this.registradoEm = LocalDateTime.now();
    }

    static HistoricoStatus doDiscente(Solicitacao s, StatusSolicitacao origem,
                                      StatusSolicitacao destino, String descricao) {
        return new HistoricoStatus(s, origem, destino,
                s.getDiscente().getNomeCompleto(), "Discente", descricao);
    }

    static HistoricoStatus doMandato(Solicitacao s, StatusSolicitacao origem, StatusSolicitacao destino,
                                     Mandato mandato, String descricao) {
        return new HistoricoStatus(s, origem, destino,
                mandato.getUsuario().getNomeCompleto(), mandato.getFuncao().getDescricao(), descricao);
    }

    static HistoricoStatus doSistema(Solicitacao s, StatusSolicitacao origem,
                                     StatusSolicitacao destino, String descricao) {
        return new HistoricoStatus(s, origem, destino, "SGHA", "Sistema (automático)", descricao);
    }

    public boolean houveMudancaDeStatus() {
        return statusOrigem != statusDestino;
    }

    public Long getId() {
        return id;
    }

    public Solicitacao getSolicitacao() {
        return solicitacao;
    }

    public StatusSolicitacao getStatusOrigem() {
        return statusOrigem;
    }

    public StatusSolicitacao getStatusDestino() {
        return statusDestino;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public String getPapelResponsavel() {
        return papelResponsavel;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getRegistradoEm() {
        return registradoEm;
    }
}
