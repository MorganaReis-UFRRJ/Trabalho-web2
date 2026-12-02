package br.ufrrj.sgha.controller;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;

/** Logout: invalida a sessão para que outra pessoa no mesmo computador não veja os dados. */
@WebServlet("/sair")
public class EncerrarSessaoController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessaoUsuario.encerrar(req);
        SessaoUsuario.avisarSucesso(req, "Sessão encerrada.");
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
