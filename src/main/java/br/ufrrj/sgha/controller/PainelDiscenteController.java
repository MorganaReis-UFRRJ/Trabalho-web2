package br.ufrrj.sgha.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Comissao;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.ResumoCargaHoraria;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/**
 * Dashboard do discente: lista as solicitações, a consolidação de horas
 * e o formulário (nova solicitação ou edição de um rascunho via ?editar=ID).
 */
@WebServlet("/discente/painel")
public class PainelDiscenteController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacoes = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Discente discente = SessaoUsuario.discenteLogado(req).orElseThrow();
        List<Solicitacao> minhas = solicitacoes.listarPorDiscente(discente);

        req.setAttribute("discente", discente);
        req.setAttribute("solicitacoes", minhas);
        req.setAttribute("resumo", new ResumoCargaHoraria(minhas));
        req.setAttribute("comissoes", Comissao.values());

        String idEdicao = req.getParameter("editar");
        if (idEdicao != null) {
            minhas.stream()
                    .filter(s -> String.valueOf(s.getId()).equals(idEdicao) && s.isPodeEditar())
                    .findFirst()
                    .ifPresent(s -> req.setAttribute("emEdicao", s));
        }
        req.getRequestDispatcher("/WEB-INF/views/discente/painel.jsp").forward(req, resp);
    }
}
