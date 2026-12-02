package br.ufrrj.sgha.controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/**
 * Operações do dashboard do discente. O controller só traduz o botão clicado
 * para o método de negócio; quem decide se a operação é válida é o model.
 */
@WebServlet("/discente/operacao")
public class OperacaoDiscenteController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacoes = new SolicitacaoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Discente discente = SessaoUsuario.discenteLogado(req).orElseThrow();
        String operacao = req.getParameter("operacao");
        String justificativa = req.getParameter("justificativa");
        try {
            Solicitacao s = ControllerUtil.solicitacaoDoDiscente(req.getParameter("id"), discente);
            String resultado;
            switch (operacao == null ? "" : operacao) {
                case "enviar":
                    s.enviarParaComissao();
                    resultado = "enviada para a comissão";
                    break;
                case "cancelar":
                    s.cancelarPeloDiscente();
                    resultado = "cancelada";
                    break;
                case "excluir":
                    s.validarExclusao();
                    solicitacoes.remover(s.getId());
                    resultado = "excluída";
                    break;
                case "aceitar":
                    s.aceitarParecer();
                    resultado = "concluída (parecer aceito)";
                    break;
                case "recurso":
                    s.abrirRecurso(justificativa);
                    resultado = "devolvida à comissão em recurso";
                    break;
                case "recurso-colegiado":
                    s.abrirRecursoColegiado(justificativa);
                    resultado = "encaminhada ao Colegiado";
                    break;
                default:
                    throw new RegraNegocioException("Operação desconhecida.");
            }
            if (!"excluir".equals(operacao)) {
                solicitacoes.salvar(s);
            }
            SessaoUsuario.avisarSucesso(req, "Solicitação #" + s.getId() + " " + resultado + ".");
        } catch (RegraNegocioException e) {
            SessaoUsuario.avisarErro(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/discente/painel");
    }
}
