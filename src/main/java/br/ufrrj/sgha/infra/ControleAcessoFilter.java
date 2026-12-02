package br.ufrrj.sgha.infra;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Executa antes de qualquer controller:
 *  - fixa UTF-8 (acentos dos formulários);
 *  - bloqueia /discente/* sem discente na sessão;
 *  - bloqueia /gestao/* sem usuário administrativo com mandato vigente.
 * Quando a sessão expira (2 minutos sem uso), o usuário volta para a tela de acesso.
 */
@WebFilter("/*")
public class ControleAcessoFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");

        String caminho = req.getRequestURI().substring(req.getContextPath().length());
        boolean areaDiscente = caminho.startsWith("/discente/");
        boolean areaGestao = caminho.startsWith("/gestao/");

        if (areaDiscente && SessaoUsuario.discenteLogado(req).isEmpty()) {
            negarAcesso(req, resp, "Sua sessão expirou ou você não está identificado. Acesse novamente.");
            return;
        }
        if (areaGestao && SessaoUsuario.mandatoLogado(req).isEmpty()) {
            negarAcesso(req, resp, "Sessão expirada ou mandato fora de vigência. Faça login novamente.");
            return;
        }
        chain.doFilter(request, response);
    }

    private void negarAcesso(HttpServletRequest req, HttpServletResponse resp, String motivo) throws IOException {
        SessaoUsuario.encerrar(req);
        SessaoUsuario.avisarErro(req, motivo);
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
