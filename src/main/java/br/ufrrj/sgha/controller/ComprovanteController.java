package br.ufrrj.sgha.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.ArmazenamentoComprovantes;
import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.Solicitacao;

/**
 * Entrega o arquivo do comprovante. Como ele está fora do Tomcat, não existe URL direta:
 * o acesso passa por aqui, que confere se quem pede é o dono ou um perfil com visibilidade.
 */
@WebServlet("/comprovante")
public class ComprovanteController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Solicitacao s = ControllerUtil.buscarSolicitacao(req.getParameter("id"));
            Optional<Discente> discente = SessaoUsuario.discenteLogado(req);
            Optional<Mandato> mandato = SessaoUsuario.mandatoLogado(req);
            boolean ehDono = discente.map(d -> d.equals(s.getDiscente())).orElse(false);
            boolean ehAdministrativo = mandato.map(m -> m.getFuncao().podeVisualizar(s.getComissaoDestino())).orElse(false);
            if (!ehDono && !ehAdministrativo) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            if (s.getCaminhoComprovante() == null) {
                throw new RegraNegocioException("Solicitação sem comprovante.");
            }
            Path arquivo = new ArmazenamentoComprovantes(getServletContext()).localizar(s.getCaminhoComprovante());
            String tipo = Files.probeContentType(arquivo);
            resp.setContentType(tipo == null ? "application/octet-stream" : tipo);
            resp.setContentLengthLong(Files.size(arquivo));
            resp.setHeader("Content-Disposition", "inline; filename*=UTF-8''"
                    + URLEncoder.encode(s.getNomeOriginalComprovante(), StandardCharsets.UTF_8).replace("+", "%20"));
            Files.copy(arquivo, resp.getOutputStream());
        } catch (RegraNegocioException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
