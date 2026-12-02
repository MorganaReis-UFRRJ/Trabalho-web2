package br.ufrrj.sgha.controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.dao.DiscenteDAO;

/**
 * Identificação simplificada: se a matrícula não existe, cadastra; se existe, recupera.
 * O cadastro não pode ser alterado depois, então um nome diferente para a mesma matrícula é recusado.
 */
@WebServlet("/acesso/discente")
public class AcessoDiscenteController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DiscenteDAO discentes = new DiscenteDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String matricula = req.getParameter("matricula");
        String nome = req.getParameter("nomeCompleto");
        try {
            Discente discente = discentes.buscarPorMatricula(matricula).orElse(null);
            if (discente == null) {
                discente = discentes.salvar(new Discente(matricula, nome));
                SessaoUsuario.iniciarComoDiscente(req, discente);
                SessaoUsuario.avisarSucesso(req, "Primeiro acesso: cadastro criado para " + discente.getNomeCompleto() + ".");
            } else if (!discente.getNomeCompleto().equalsIgnoreCase(nome == null ? "" : nome.trim())) {
                throw new RegraNegocioException("O nome informado não confere com o cadastro desta matrícula.");
            } else {
                SessaoUsuario.iniciarComoDiscente(req, discente);
            }
            resp.sendRedirect(req.getContextPath() + "/discente/painel");
        } catch (RegraNegocioException e) {
            SessaoUsuario.avisarErro(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/");
        }
    }
}
