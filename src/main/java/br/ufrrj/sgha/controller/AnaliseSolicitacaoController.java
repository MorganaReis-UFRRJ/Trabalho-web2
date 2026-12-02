package br.ufrrj.sgha.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.AnaliseDuplicidade;
import br.ufrrj.sgha.model.Funcao;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.ResumoCargaHoraria;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.StatusSolicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/**
 * Tela de análise de uma solicitação pela comissão/coordenação/secretaria.
 * GET  -> mostra dados, alerta de duplicidade cruzada, pareceres e trilha de auditoria.
 * POST -> emitir parecer, ajustar nome do documento, restaurar ou cancelar administrativamente.
 */
@WebServlet("/gestao/solicitacao")
public class AnaliseSolicitacaoController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacoes = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Mandato mandato = SessaoUsuario.mandatoLogado(req).orElseThrow();
        Solicitacao s;
        try {
            s = solicitacaoVisivel(req.getParameter("id"), mandato);
        } catch (RegraNegocioException e) {
            SessaoUsuario.avisarErro(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/gestao/painel");
            return;
        }
        List<Solicitacao> doDiscente = solicitacoes.listarPorDiscente(s.getDiscente());
        Funcao funcao = mandato.getFuncao();

        req.setAttribute("mandato", mandato);
        req.setAttribute("solicitacao", s);
        req.setAttribute("semelhantes", AnaliseDuplicidade.buscarSemelhantes(s, doDiscente));
        req.setAttribute("resumoDiscente", new ResumoCargaHoraria(doDiscente));
        req.setAttribute("podeEmitirParecer", s.getStatus().aguardaParecer()
                && (s.getStatus().exigeDecisaoDoColegiado()
                        ? funcao == Funcao.COORDENADOR
                        : funcao.podeEmitirParecer(s.getComissaoDestino())));
        req.setAttribute("podeAjustarTitulo", funcao.podeEmitirParecer(s.getComissaoDestino())
                && s.getStatus() != StatusSolicitacao.CONCLUIDO);
        req.setAttribute("podeRestaurar", funcao.podeRestaurarCancelada() && s.getStatus() == StatusSolicitacao.CANCELADA);
        req.setAttribute("podeCancelarAdm", funcao == Funcao.COORDENADOR && s.getStatus().permiteCancelamento());
        req.getRequestDispatcher("/WEB-INF/views/gestao/solicitacao.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Mandato mandato = SessaoUsuario.mandatoLogado(req).orElseThrow();
        String id = req.getParameter("id");
        try {
            Solicitacao s = solicitacaoVisivel(id, mandato);
            String operacao = req.getParameter("operacao");
            switch (operacao == null ? "" : operacao) {
                case "parecer":
                    s.emitirParecer(mandato, ControllerUtil.lerHoras(req.getParameter("horasReconhecidas")),
                            req.getParameter("textoPublico"), req.getParameter("observacaoAdministrativa"));
                    SessaoUsuario.avisarSucesso(req, "Parecer registrado. Novo status: " + s.getStatus().getRotulo() + ".");
                    break;
                case "ajustar-titulo":
                    s.ajustarTituloDocumento(req.getParameter("novoTitulo"), mandato);
                    SessaoUsuario.avisarSucesso(req, "Nome do documento ajustado.");
                    break;
                case "restaurar":
                    s.restaurar(mandato);
                    SessaoUsuario.avisarSucesso(req, "Solicitação restaurada para " + s.getStatus().getRotulo() + ".");
                    break;
                case "cancelar-adm":
                    s.cancelarAdministrativamente(mandato, req.getParameter("motivo"));
                    SessaoUsuario.avisarSucesso(req, "Solicitação cancelada administrativamente.");
                    break;
                default:
                    throw new RegraNegocioException("Operação desconhecida.");
            }
            solicitacoes.salvar(s);
        } catch (RegraNegocioException e) {
            SessaoUsuario.avisarErro(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/gestao/solicitacao?id=" + id);
    }

    /** Impede que uma comissão acesse, pela URL, solicitações de outra comissão. */
    private Solicitacao solicitacaoVisivel(String id, Mandato mandato) {
        Solicitacao s = ControllerUtil.buscarSolicitacao(id);
        if (s.getStatus() == StatusSolicitacao.CRIADA || !mandato.getFuncao().podeVisualizar(s.getComissaoDestino())) {
            throw new RegraNegocioException("Você não tem acesso a esta solicitação.");
        }
        return s;
    }
}
