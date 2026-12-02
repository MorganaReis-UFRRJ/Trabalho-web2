package br.ufrrj.sgha.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import br.ufrrj.sgha.infra.ArmazenamentoComprovantes;
import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Comissao;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/**
 * Cria ou altera uma solicitação com upload do comprovante.
 * Limites: arquivo até 4 MB; requisição inteira até 8 MB; acima de 512 KB o Tomcat
 * usa arquivo temporário em disco em vez de memória.
 */
@WebServlet("/discente/solicitacao")
@MultipartConfig(
        fileSizeThreshold = 512 * 1024,
        maxFileSize = 4 * 1024 * 1024,
        maxRequestSize = 8 * 1024 * 1024)
public class SolicitacaoDiscenteController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacoes = new SolicitacaoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Discente discente = SessaoUsuario.discenteLogado(req).orElseThrow();
        try {
            String titulo = req.getParameter("tituloDocumento");
            Comissao comissao = Comissao.valueOf(req.getParameter("comissaoDestino"));
            int horas = ControllerUtil.lerHoras(req.getParameter("horasPretendidas"));
            String observacao = req.getParameter("observacaoDiscente");

            Solicitacao solicitacao;
            String idEdicao = req.getParameter("id");
            if (idEdicao == null || idEdicao.isBlank()) {
                solicitacao = new Solicitacao(discente, titulo, comissao, horas, observacao);
            } else {
                solicitacao = ControllerUtil.solicitacaoDoDiscente(idEdicao, discente);
                solicitacao.alterarDados(titulo, comissao, horas, observacao);
            }

            Part arquivo = req.getPart("comprovante");
            if (ArmazenamentoComprovantes.foiEnviado(arquivo)) {
                String caminho = new ArmazenamentoComprovantes(getServletContext()).salvar(arquivo);
                solicitacao.anexarComprovante(caminho, ArmazenamentoComprovantes.nomeOriginal(arquivo));
            }

            boolean enviarAgora = "enviar".equals(req.getParameter("acao"));
            if (enviarAgora) {
                solicitacao.enviarParaComissao();
            }
            solicitacoes.salvar(solicitacao);
            SessaoUsuario.avisarSucesso(req, enviarAgora
                    ? "Solicitação #" + solicitacao.getId() + " enviada para a comissão."
                    : "Solicitação #" + solicitacao.getId() + " salva como rascunho (CRIADA).");
        } catch (RegraNegocioException e) {
            SessaoUsuario.avisarErro(req, e.getMessage());
        } catch (IllegalStateException e) {
            SessaoUsuario.avisarErro(req, "Arquivo muito grande: o limite é 4 MB.");
        } catch (IllegalArgumentException | NullPointerException e) {
            SessaoUsuario.avisarErro(req, "Preencha todos os campos obrigatórios corretamente.");
        }
        resp.sendRedirect(req.getContextPath() + "/discente/painel");
    }
}
