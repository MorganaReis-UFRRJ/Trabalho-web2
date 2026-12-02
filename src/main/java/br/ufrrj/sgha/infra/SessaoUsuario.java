package br.ufrrj.sgha.infra;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.UsuarioAdministrativo;
import br.ufrrj.sgha.dao.DiscenteDAO;
import br.ufrrj.sgha.dao.UsuarioAdministrativoDAO;

/**
 * Centraliza o que fica guardado na sessão HTTP.
 * Guardamos apenas o ID; o objeto é sempre buscado no repositório,
 * para que mudanças (ex.: mandato encerrado) valham imediatamente.
 */
public final class SessaoUsuario {

    private static final String DISCENTE_ID = "sgha.discenteId";
    private static final String USUARIO_ID = "sgha.usuarioAdministrativoId";
    private static final String MENSAGEM = "mensagemSucesso";
    private static final String ERRO = "mensagemErro";

    private SessaoUsuario() {
    }

    public static void iniciarComoDiscente(HttpServletRequest req, Discente discente) {
        HttpSession sessao = renovarSessao(req);
        sessao.setAttribute(DISCENTE_ID, discente.getId());
    }

    public static void iniciarComoAdministrativo(HttpServletRequest req, UsuarioAdministrativo usuario) {
        HttpSession sessao = renovarSessao(req);
        sessao.setAttribute(USUARIO_ID, usuario.getId());
    }

    public static Optional<Discente> discenteLogado(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) return Optional.empty();
        return new DiscenteDAO().buscarPorId((Long) sessao.getAttribute(DISCENTE_ID));
    }

    public static Optional<UsuarioAdministrativo> usuarioLogado(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) return Optional.empty();
        return new UsuarioAdministrativoDAO().buscarPorId((Long) sessao.getAttribute(USUARIO_ID));
    }

    /** Mandato vigente de quem está logado. Vazio se o mandato venceu durante a sessão. */
    public static Optional<Mandato> mandatoLogado(HttpServletRequest req) {
        return usuarioLogado(req).flatMap(UsuarioAdministrativo::mandatoVigente);
    }

    public static void encerrar(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) sessao.invalidate();
    }

    public static void avisarSucesso(HttpServletRequest req, String texto) {
        req.getSession().setAttribute(MENSAGEM, texto);
    }

    public static void avisarErro(HttpServletRequest req, String texto) {
        req.getSession().setAttribute(ERRO, texto);
    }

    /** Troca o ID da sessão no login (evita reaproveitar uma sessão anterior no mesmo computador). */
    private static HttpSession renovarSessao(HttpServletRequest req) {
        encerrar(req);
        return req.getSession(true);
    }
}
