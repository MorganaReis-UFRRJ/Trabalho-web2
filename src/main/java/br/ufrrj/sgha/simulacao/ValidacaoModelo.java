package br.ufrrj.sgha.simulacao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import br.ufrrj.sgha.model.AnaliseDuplicidade;
import br.ufrrj.sgha.model.Comissao;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Funcao;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Parecer;
import br.ufrrj.sgha.model.HistoricoStatus;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.ResumoCargaHoraria;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.UsuarioAdministrativo;

/**
 * Simula, sem servidor e sem banco, a criação e o relacionamento dos objetos do modelo.
 * Cada cenário mostra uma regra de negócio sendo respeitada ou bloqueada.
 *
 * Executar: botão direito > Run As > Java Application.
 */
public class ValidacaoModelo {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    public static void main(String[] args) {
        LocalDate hoje = LocalDate.now();

        titulo("1. Usuários administrativos e vigência de mandatos");
        UsuarioAdministrativo ana = new UsuarioAdministrativo("ana.lima", "123", "Profa. Ana Lima");
        ana.atribuirFuncao(Funcao.MEMBRO_COMISSAO_EXTENSAO, hoje.minusYears(2), hoje.minusMonths(6));
        Mandato coordenacaoAna = ana.atribuirFuncao(Funcao.COORDENADOR, hoje.minusMonths(6).plusDays(1), null);

        UsuarioAdministrativo bruno = new UsuarioAdministrativo("bruno.reis", "123", "Prof. Bruno Reis");
        Mandato extensaoBruno = bruno.atribuirFuncao(Funcao.MEMBRO_COMISSAO_EXTENSAO, hoje.minusMonths(3), hoje.plusYears(1));

        UsuarioAdministrativo davi = new UsuarioAdministrativo("davi.costa", "123", "Prof. Davi Costa");
        Mandato estagioDavi = davi.atribuirFuncao(Funcao.MEMBRO_COMISSAO_ESTAGIO, hoje.minusYears(1), hoje.minusDays(1));

        UsuarioAdministrativo carla = new UsuarioAdministrativo("carla.secretaria", "123", "Carla Menezes");
        Mandato secretariaCarla = carla.atribuirFuncao(Funcao.SECRETARIO, hoje.minusYears(3), null);

        for (UsuarioAdministrativo u : List.of(ana, bruno, davi, carla)) {
            System.out.printf("%-18s ativo? %-5s | função hoje: %s | mandatos registrados: %d%n",
                    u.getNomeCompleto(), u.estaAtivo(),
                    u.mandatoVigente().map(m -> m.getFuncao().getDescricao()).orElse("nenhuma (login bloqueado)"),
                    u.getMandatos().size());
        }
        tentar("Dar à Profa. Ana um 2º mandato sobreposto ao de Coordenadora",
                () -> ana.atribuirFuncao(Funcao.MEMBRO_COMISSAO_ESTAGIO, hoje, hoje.plusMonths(1)));

        titulo("2. Primeiro acesso do discente e criação de solicitações");
        Discente joana = new Discente("202301234", "Joana Pereira");
        System.out.println("Discente cadastrada: " + joana.getNomeCompleto() + " (" + joana.getMatricula() + ")");

        Solicitacao monitoria = new Solicitacao(joana, "Monitoria na Semana de Tecnologia 2026",
                Comissao.EXTENSAO, 40, "Atuei na organização dos 4 dias do evento.");
        monitoria.setId(1L);
        tentar("Enviar sem anexar comprovante", monitoria::enviarParaComissao);
        monitoria.anexarComprovante("/sgha-arquivos/a1b2-monitoria.pdf", "monitoria_semana_tec.pdf");
        tentar("Enviar após anexar comprovante", monitoria::enviarParaComissao);
        tentar("Excluir solicitação já ENVIADA", monitoria::validarExclusao);

        Solicitacao mesmaAcao = new Solicitacao(joana, "Certificado Semana de Tecnologia 2026 - monitoria",
                Comissao.ATIVIDADES_COMPLEMENTARES, 20, "");
        mesmaAcao.setId(2L);
        mesmaAcao.anexarComprovante("/sgha-arquivos/c3d4-semana.pdf", "certificado_semana.pdf");
        mesmaAcao.enviarParaComissao();

        Solicitacao curso = new Solicitacao(joana, "Curso de Python Básico", Comissao.ATIVIDADES_COMPLEMENTARES, 20, "");
        curso.setId(3L);
        List<Solicitacao> todasDaJoana = List.of(monitoria, mesmaAcao, curso);

        titulo("3. Alerta de duplicidade cruzada (entre comissões diferentes)");
        for (Solicitacao s : List.of(mesmaAcao, curso)) {
            List<Solicitacao> semelhantes = AnaliseDuplicidade.buscarSemelhantes(s, todasDaJoana);
            System.out.printf("#%d \"%s\" -> %s%n", s.getId(), s.getTituloDocumento(),
                    semelhantes.isEmpty() ? "sem duplicidade"
                            : "ALERTA: semelhante à #" + semelhantes.get(0).getId()
                            + " (" + semelhantes.get(0).getComissaoDestino().getRotulo() + ")");
        }

        titulo("4. Parecer, recurso e recurso ao Colegiado");
        tentar("Comissão de Estágio (mandato vencido) emitir parecer de Extensão",
                () -> monitoria.emitirParecer(estagioDavi, 10, "Indeferido.", ""));
        tentar("Secretária emitir parecer", () -> monitoria.emitirParecer(secretariaCarla, 10, "Parcial.", ""));
        tentar("Comissão de Extensão ajustar o nome do documento",
                () -> monitoria.ajustarTituloDocumento("Declaração de Monitoria - Semana de Tecnologia UFRRJ 2026", extensaoBruno));
        tentar("Comissão de Extensão emitir parecer (20h)",
                () -> monitoria.emitirParecer(extensaoBruno, 20, "Deferido parcialmente: comprovados 2 dias.",
                        "Há solicitação semelhante (#2) em Complementares."));
        tentar("Discente abrir recurso", () -> monitoria.abrirRecurso("Anexo a escala dos 4 dias."));
        tentar("Comissão emitir parecer do recurso (30h)",
                () -> monitoria.emitirParecer(extensaoBruno, 30, "Recurso parcialmente deferido.", ""));
        tentar("Discente recorrer ao Colegiado", () -> monitoria.abrirRecursoColegiado("Peço as 40h integrais."));
        tentar("Comissão de Extensão decidir o recurso ao Colegiado",
                () -> monitoria.emitirParecer(extensaoBruno, 40, "Deferido.", ""));
        tentar("Coordenadora decidir o recurso ao Colegiado (35h)",
                () -> monitoria.emitirParecer(coordenacaoAna, 35, "Decisão do Colegiado: 35h.", "Reunião de 18/11."));

        titulo("5. Cancelamento e restauração");
        tentar("Discente cancelar solicitação #2", mesmaAcao::cancelarPeloDiscente);
        tentar("Secretária restaurar a #2", () -> mesmaAcao.restaurar(secretariaCarla));
        tentar("Coordenadora restaurar a #2", () -> mesmaAcao.restaurar(coordenacaoAna));
        tentar("Discente cancelar solicitação CONCLUÍDA #1", monitoria::cancelarPeloDiscente);

        titulo("6. Consolidação da carga horária da discente");
        ResumoCargaHoraria resumo = new ResumoCargaHoraria(todasDaJoana);
        for (Comissao c : Comissao.values()) {
            System.out.printf("%-26s reconhecidas: %3dh | em análise: %3dh%n", c.getCategoriaHoras(),
                    resumo.getReconhecidasPorComissao().get(c), resumo.getEmAnalisePorComissao().get(c));
        }
        System.out.println("Total reconhecido: " + resumo.getTotalReconhecido() + "h");

        titulo("7. Pareceres e trilha de auditoria da solicitação #1");
        System.out.println("Status final: " + monitoria.getStatus().getRotulo());
        for (Parecer p : monitoria.getPareceres()) {
            System.out.printf("Parecer [%s] %dh por %s (%s)%n", p.getEtapa().getRotulo(),
                    p.getHorasReconhecidas(), p.getNomeAvaliador(), p.getFuncaoAvaliador().getDescricao());
        }
        System.out.println();
        for (HistoricoStatus r : monitoria.getTrilhaAuditoria()) {
            System.out.printf("%s | %-22s -> %-22s | %-18s | %-45s | %s%n",
                    r.getRegistradoEm().format(FORMATO),
                    r.getStatusOrigem() == null ? "-" : r.getStatusOrigem(),
                    r.getStatusDestino(), r.getResponsavel(), r.getPapelResponsavel(), r.getDescricao());
        }
    }

    private static void tentar(String descricao, Runnable acao) {
        try {
            acao.run();
            System.out.println("[PERMITIDO] " + descricao);
        } catch (RegraNegocioException e) {
            System.out.println("[BLOQUEADO] " + descricao + " -> " + e.getMessage());
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }
}
