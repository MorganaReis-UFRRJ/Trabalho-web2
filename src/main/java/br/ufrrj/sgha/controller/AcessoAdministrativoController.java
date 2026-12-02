package br.ufrrj.sgha.controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.UsuarioAdministrativo;
import br.ufrrj.sgha.dao.UsuarioAdministrativoDAO;

/** Login das contas pré-cadastradas. Só entra quem tem mandato vigente hoje. */
@WebServlet("/acesso/administrativo")
public class AcessoAdministrativoController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioAdministrativoDAO usuarios = new UsuarioAdministrativoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UsuarioAdministrativo usuario = usuarios.buscarPorLogin(req.getParameter("login"))
                .filter(u -> u.autenticar(req.getParameter("senha")))
                .orElse(null);

        if (usuario == null) {
            SessaoUsuario.avisarErro(req, "Login ou senha inválidos.");
            resp.sendRedirect(req.getContextPath() + "/");
        } else if (!usuario.estaAtivo()) {
            SessaoUsuario.avisarErro(req, "Conta inativa: não há mandato vigente para " + usuario.getNomeCompleto() + ".");
            resp.sendRedirect(req.getContextPath() + "/");
        } else {
            SessaoUsuario.iniciarComoAdministrativo(req, usuario);
            resp.sendRedirect(req.getContextPath() + "/gestao/painel");
        }
    }
}
