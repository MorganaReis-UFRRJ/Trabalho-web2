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
 * Decisão emitida sobre uma solicitação.
 * Guarda uma "fotografia" de quem avaliou e qual função exercia naquele momento:
 * mesmo que o professor mude de função depois, o parecer continua mostrando a função original.
 */
@Entity
@Table(name = "parecer")
public class Parecer implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitacao_id")
    private Solicitacao solicitacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtapaParecer etapa;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mandato_avaliador_id")
    private Mandato mandatoAvaliador;

    @Column(name = "nome_avaliador", nullable = false, length = 120)
    private String nomeAvaliador;

    @Enumerated(EnumType.STRING)
    @Column(name = "funcao_avaliador", nullable = false, length = 40)
    private Funcao funcaoAvaliador;

    @Column(name = "horas_reconhecidas", nullable = false)
    private int horasReconhecidas;

    /** Visível para o discente e para as comissões. */
    @Column(name = "texto_publico", nullable = false, length = 2000)
    private String textoPublico;

    /** Visível apenas para perfis administrativos. */
    @Column(name = "observacao_administrativa", length = 2000)
    private String observacaoAdministrativa;

    @Column(name = "emitido_em", nullable = false)
    private LocalDateTime emitidoEm;

    protected Parecer() {
    }

    Parecer(Solicitacao solicitacao, EtapaParecer etapa, Mandato mandatoAvaliador,
            int horasReconhecidas, String textoPublico, String observacaoAdministrativa) {
        this.solicitacao = solicitacao;
        this.etapa = etapa;
        this.mandatoAvaliador = mandatoAvaliador;
        this.nomeAvaliador = mandatoAvaliador.getUsuario().getNomeCompleto();
        this.funcaoAvaliador = mandatoAvaliador.getFuncao();
        this.horasReconhecidas = horasReconhecidas;
        this.textoPublico = textoPublico;
        this.observacaoAdministrativa = observacaoAdministrativa;
        this.emitidoEm = LocalDateTime.now();
    }

    public boolean foiEmitidoPeloCoordenador() {
        return funcaoAvaliador == Funcao.COORDENADOR;
    }

    public Long getId() {
        return id;
    }

    public Solicitacao getSolicitacao() {
        return solicitacao;
    }

    public EtapaParecer getEtapa() {
        return etapa;
    }

    public Mandato getMandatoAvaliador() {
        return mandatoAvaliador;
    }

    public String getNomeAvaliador() {
        return nomeAvaliador;
    }

    public Funcao getFuncaoAvaliador() {
        return funcaoAvaliador;
    }

    public int getHorasReconhecidas() {
        return horasReconhecidas;
    }

    public String getTextoPublico() {
        return textoPublico;
    }

    public String getObservacaoAdministrativa() {
        return observacaoAdministrativa;
    }

    public LocalDateTime getEmitidoEm() {
        return emitidoEm;
    }
}
