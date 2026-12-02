package br.ufrrj.sgha.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Pedido de aproveitamento de carga horária.
 *
 * Toda mudança de status passa por um método de negócio desta classe
 * (enviar, cancelar, emitirParecer, abrirRecurso...). Não existe setStatus público:
 * assim é impossível pular etapas da máquina de estados a partir do controller,
 * e cada transição gera automaticamente um registro na trilha de auditoria.
 */
@Entity
@Table(name = "solicitacao")
public class Solicitacao implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "discente_id")
    private Discente discente;

    @Column(name = "titulo_documento", nullable = false, length = 150)
    private String tituloDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "comissao_destino", nullable = false, length = 30)
    private Comissao comissaoDestino;

    @Column(name = "horas_pretendidas", nullable = false)
    private int horasPretendidas;

    @Column(name = "horas_reconhecidas")
    private Integer horasReconhecidas;

    @Column(name = "observacao_discente", length = 1000)
    private String observacaoDiscente;

    /** Só o caminho vai para o banco; o arquivo fica numa pasta fora do Tomcat. */
    @Column(name = "caminho_comprovante", length = 500)
    private String caminhoComprovante;

    @Column(name = "nome_original_comprovante", length = 255)
    private String nomeOriginalComprovante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusSolicitacao status;

    /** Guardado no cancelamento para que o Coordenador possa restaurar. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_antes_cancelamento", length = 30)
    private StatusSolicitacao statusAntesDoCancelamento;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private LocalDateTime atualizadaEm;

    /*
     * Pareceres e histórico pertencem à solicitação: CascadeType.ALL faz com que,
     * ao salvar a solicitação, os pareceres e registros novos sejam gravados junto.
     * FetchMode.SELECT evita o erro do Hibernate ao carregar duas listas EAGER na mesma consulta.
     */
    @OneToMany(mappedBy = "solicitacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SELECT)
    @OrderBy("id")
    private List<Parecer> pareceres = new ArrayList<>();

    @OneToMany(mappedBy = "solicitacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SELECT)
    @OrderBy("id")
    private List<HistoricoStatus> trilhaAuditoria = new ArrayList<>();

    /** Exigido pelo JPA. */
    protected Solicitacao() {
    }

    public Solicitacao(Discente discente, String tituloDocumento, Comissao comissaoDestino,
                       int horasPretendidas, String observacaoDiscente) {
        if (discente == null) {
            throw new RegraNegocioException("A solicitação precisa estar vinculada a um discente.");
        }
        this.discente = discente;
        preencherDados(tituloDocumento, comissaoDestino, horasPretendidas, observacaoDiscente);
        this.status = StatusSolicitacao.CRIADA;
        this.criadaEm = LocalDateTime.now();
        this.atualizadaEm = criadaEm;
        trilhaAuditoria.add(HistoricoStatus.doDiscente(this, null, StatusSolicitacao.CRIADA,
                "Solicitação criada como rascunho."));
    }

    // ------------------------------------------------------------------
    // Operações do discente
    // ------------------------------------------------------------------

    /** Alterar: só enquanto CRIADA. */
    public void alterarDados(String tituloDocumento, Comissao comissaoDestino,
                             int horasPretendidas, String observacaoDiscente) {
        exigirStatus("alterar", StatusSolicitacao.CRIADA);
        preencherDados(tituloDocumento, comissaoDestino, horasPretendidas, observacaoDiscente);
        registrarDoDiscente(status, "Dados da solicitação alterados pelo discente.");
    }

    public void anexarComprovante(String caminhoArmazenado, String nomeOriginal) {
        exigirStatus("anexar comprovante", StatusSolicitacao.CRIADA);
        this.caminhoComprovante = caminhoArmazenado;
        this.nomeOriginalComprovante = nomeOriginal;
        this.atualizadaEm = LocalDateTime.now();
    }

    /** CRIADA -> ENVIADA. A partir daqui a solicitação não pode mais ser excluída. */
    public void enviarParaComissao() {
        exigirStatus("enviar", StatusSolicitacao.CRIADA);
        if (caminhoComprovante == null) {
            throw new RegraNegocioException("Anexe o comprovante antes de enviar a solicitação.");
        }
        registrarDoDiscente(StatusSolicitacao.ENVIADA,
                "Encaminhada para a Comissão de " + comissaoDestino.getRotulo() + ".");
    }

    /** Exclusão física: o model apenas valida; quem remove de fato é o repositório. */
    public void validarExclusao() {
        if (!status.permiteExclusao()) {
            throw new RegraNegocioException("Somente solicitações no status CRIADA podem ser excluídas. "
                    + "Use a opção Cancelar.");
        }
    }

    public void cancelarPeloDiscente() {
        if (status == StatusSolicitacao.CONCLUIDO) {
            throw new RegraNegocioException("Solicitação concluída só pode ser cancelada administrativamente.");
        }
        exigirQue(status.permiteCancelamento(), "A solicitação já está cancelada.");
        this.statusAntesDoCancelamento = status;
        registrarDoDiscente(StatusSolicitacao.CANCELADA, "Cancelada pelo discente.");
    }

    /** AVALIADA -> ACEITA -> CONCLUÍDO (o sistema conclui automaticamente). AVALIADA APÓS RECURSO -> CONCLUÍDO. */
    public void aceitarParecer() {
        exigirStatus("aceitar o parecer", StatusSolicitacao.AVALIADA, StatusSolicitacao.AVALIADA_APOS_RECURSO);
        if (status == StatusSolicitacao.AVALIADA) {
            registrarDoDiscente(StatusSolicitacao.ACEITA, "Discente concordou com o parecer.");
            registrarDoSistema(StatusSolicitacao.CONCLUIDO, "Concluída automaticamente após o aceite.");
        } else {
            registrarDoDiscente(StatusSolicitacao.CONCLUIDO, "Discente concordou com o parecer do recurso.");
        }
    }

    /** AVALIADA -> RECURSO (volta para a mesma comissão). */
    public void abrirRecurso(String justificativa) {
        exigirStatus("abrir recurso", StatusSolicitacao.AVALIADA);
        exigirTexto(justificativa, "Informe a justificativa do recurso.");
        registrarDoDiscente(StatusSolicitacao.RECURSO, "Recurso: " + justificativa.trim());
    }

    /** AVALIADA APÓS RECURSO -> RECURSO COLEGIADO (decisão final do Coordenador/Colegiado). */
    public void abrirRecursoColegiado(String justificativa) {
        exigirStatus("recorrer ao Colegiado", StatusSolicitacao.AVALIADA_APOS_RECURSO);
        exigirTexto(justificativa, "Informe a justificativa do recurso ao Colegiado.");
        registrarDoDiscente(StatusSolicitacao.RECURSO_COLEGIADO, "Recurso ao Colegiado: " + justificativa.trim());
    }

    // ------------------------------------------------------------------
    // Operações administrativas (sempre recebem o mandato de quem age)
    // ------------------------------------------------------------------

    /**
     * Emite parecer e avança o status conforme a etapa:
     * ENVIADA -> AVALIADA | RECURSO -> AVALIADA APÓS RECURSO | RECURSO COLEGIADO -> CONCLUÍDO.
     */
    public Parecer emitirParecer(Mandato mandato, int horas, String textoPublico, String observacaoAdministrativa) {
        exigirMandatoVigente(mandato);
        exigirQue(status.aguardaParecer(), "A solicitação não está aguardando parecer (status atual: "
                + status.getRotulo() + ").");
        if (status.exigeDecisaoDoColegiado()) {
            exigirQue(mandato.getFuncao() == Funcao.COORDENADOR,
                    "Somente o Coordenador registra a decisão do Colegiado.");
        } else {
            exigirQue(mandato.getFuncao().podeEmitirParecer(comissaoDestino),
                    mandato.getFuncao().getDescricao() + " não pode emitir parecer para "
                            + comissaoDestino.getRotulo() + ".");
        }
        exigirQue(horas >= 0, "As horas reconhecidas não podem ser negativas.");
        exigirQue(horas <= horasPretendidas, "Não é possível reconhecer mais horas do que as pretendidas.");
        exigirTexto(textoPublico, "O parecer público é obrigatório.");

        EtapaParecer etapa;
        StatusSolicitacao proximo;
        switch (status) {
            case ENVIADA:
                etapa = EtapaParecer.ANALISE_INICIAL;
                proximo = StatusSolicitacao.AVALIADA;
                break;
            case RECURSO:
                etapa = EtapaParecer.RECURSO;
                proximo = StatusSolicitacao.AVALIADA_APOS_RECURSO;
                break;
            default:
                etapa = EtapaParecer.COLEGIADO;
                proximo = StatusSolicitacao.CONCLUIDO;
        }

        Parecer parecer = new Parecer(this, etapa, mandato, horas, textoPublico.trim(),
                observacaoAdministrativa == null ? "" : observacaoAdministrativa.trim());
        pareceres.add(parecer);
        this.horasReconhecidas = horas;

        String autoria = parecer.foiEmitidoPeloCoordenador() ? " (parecer emitido pelo Coordenador)" : "";
        registrarDoMandato(proximo, mandato, etapa.getRotulo() + ": " + horas + "h reconhecidas" + autoria + ".");
        return parecer;
    }

    /** A comissão corrige o nome do documento quando diverge do comprovante. Não muda o status. */
    public void ajustarTituloDocumento(String novoTitulo, Mandato mandato) {
        exigirMandatoVigente(mandato);
        exigirQue(mandato.getFuncao().podeEmitirParecer(comissaoDestino),
                "Somente a comissão responsável ou o Coordenador podem ajustar o nome do documento.");
        exigirQue(status != StatusSolicitacao.CONCLUIDO, "Solicitação concluída não pode ser alterada.");
        exigirTexto(novoTitulo, "O novo nome do documento não pode ficar vazio.");
        String anterior = this.tituloDocumento;
        this.tituloDocumento = novoTitulo.trim();
        registrarDoMandato(status, mandato, "Nome do documento ajustado de \"" + anterior
                + "\" para \"" + this.tituloDocumento + "\".");
    }

    /** Prerrogativa exclusiva do Coordenador: devolve a solicitação ao status que tinha antes do cancelamento. */
    public void restaurar(Mandato mandato) {
        exigirMandatoVigente(mandato);
        exigirQue(mandato.getFuncao().podeRestaurarCancelada(), "Apenas o Coordenador pode restaurar solicitações.");
        exigirStatus("restaurar", StatusSolicitacao.CANCELADA);
        StatusSolicitacao destino = statusAntesDoCancelamento;
        this.statusAntesDoCancelamento = null;
        registrarDoMandato(destino, mandato, "Solicitação restaurada pelo Coordenador.");
    }

    /** Cancelamento administrativo: único caminho para cancelar uma solicitação CONCLUÍDA. */
    public void cancelarAdministrativamente(Mandato mandato, String motivo) {
        exigirMandatoVigente(mandato);
        exigirQue(mandato.getFuncao() == Funcao.COORDENADOR, "Apenas o Coordenador cancela administrativamente.");
        exigirQue(status.permiteCancelamento(), "A solicitação já está cancelada.");
        exigirTexto(motivo, "Informe o motivo do cancelamento administrativo.");
        this.statusAntesDoCancelamento = status;
        registrarDoMandato(StatusSolicitacao.CANCELADA, mandato, "Cancelamento administrativo: " + motivo.trim());
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public Parecer getUltimoParecer() {
        return pareceres.isEmpty() ? null : pareceres.get(pareceres.size() - 1);
    }

    public boolean isPodeExcluir() {
        return status.permiteExclusao();
    }

    public boolean isPodeEditar() {
        return status.permiteEdicaoPeloDiscente();
    }

    public boolean isPodeCancelar() {
        return status.permiteCancelamento() && status != StatusSolicitacao.CONCLUIDO;
    }

    public boolean isPodeEnviar() {
        return status == StatusSolicitacao.CRIADA;
    }

    public boolean isAguardaRespostaDoDiscente() {
        return status.aguardaRespostaDoDiscente();
    }

    // ------------------------------------------------------------------
    // Apoio interno
    // ------------------------------------------------------------------

    private void preencherDados(String titulo, Comissao comissao, int horas, String observacao) {
        exigirTexto(titulo, "Informe o título/nome do documento.");
        exigirQue(comissao != null, "Selecione a comissão de destino.");
        exigirQue(horas > 0, "A quantidade de horas pretendidas deve ser maior que zero.");
        this.tituloDocumento = titulo.trim();
        this.comissaoDestino = comissao;
        this.horasPretendidas = horas;
        this.observacaoDiscente = observacao == null ? "" : observacao.trim();
        this.atualizadaEm = LocalDateTime.now();
    }

    private void registrarDoDiscente(StatusSolicitacao destino, String descricao) {
        StatusSolicitacao origem = status;
        mudarStatus(destino);
        trilhaAuditoria.add(HistoricoStatus.doDiscente(this, origem, destino, descricao));
    }

    private void registrarDoMandato(StatusSolicitacao destino, Mandato mandato, String descricao) {
        StatusSolicitacao origem = status;
        mudarStatus(destino);
        trilhaAuditoria.add(HistoricoStatus.doMandato(this, origem, destino, mandato, descricao));
    }

    private void registrarDoSistema(StatusSolicitacao destino, String descricao) {
        StatusSolicitacao origem = status;
        mudarStatus(destino);
        trilhaAuditoria.add(HistoricoStatus.doSistema(this, origem, destino, descricao));
    }

    private void mudarStatus(StatusSolicitacao destino) {
        this.status = destino;
        this.atualizadaEm = LocalDateTime.now();
    }

    private void exigirStatus(String operacao, StatusSolicitacao... permitidos) {
        for (StatusSolicitacao s : permitidos) {
            if (status == s) return;
        }
        throw new RegraNegocioException("Não é possível " + operacao + " uma solicitação com status "
                + status.getRotulo() + ".");
    }

    private static void exigirMandatoVigente(Mandato mandato) {
        exigirQue(mandato != null && mandato.estaVigenteEm(LocalDate.now()),
                "Mandato inexistente ou fora do período de vigência.");
    }

    private static void exigirQue(boolean condicao, String mensagem) {
        if (!condicao) throw new RegraNegocioException(mensagem);
    }

    private static void exigirTexto(String texto, String mensagem) {
        exigirQue(texto != null && !texto.isBlank(), mensagem);
    }

    // ------------------------------------------------------------------
    // Getters (somente leitura para a view)
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Discente getDiscente() {
        return discente;
    }

    public String getTituloDocumento() {
        return tituloDocumento;
    }

    public Comissao getComissaoDestino() {
        return comissaoDestino;
    }

    public int getHorasPretendidas() {
        return horasPretendidas;
    }

    public Integer getHorasReconhecidas() {
        return horasReconhecidas;
    }

    public String getObservacaoDiscente() {
        return observacaoDiscente;
    }

    public String getCaminhoComprovante() {
        return caminhoComprovante;
    }

    public String getNomeOriginalComprovante() {
        return nomeOriginalComprovante;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public StatusSolicitacao getStatusAntesDoCancelamento() {
        return statusAntesDoCancelamento;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getAtualizadaEm() {
        return atualizadaEm;
    }

    public List<Parecer> getPareceres() {
        return Collections.unmodifiableList(pareceres);
    }

    public List<HistoricoStatus> getTrilhaAuditoria() {
        return Collections.unmodifiableList(trilhaAuditoria);
    }
}
