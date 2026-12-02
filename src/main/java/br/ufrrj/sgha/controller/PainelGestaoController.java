package br.ufrrj.sgha.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import br.ufrrj.sgha.infra.SessaoUsuario;
import br.ufrrj.sgha.model.Comissao;
import br.ufrrj.sgha.model.Funcao;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.StatusSolicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/**
 * Fila de trabalho dos perfis administrativos. A visibilidade depende da função do mandato vigente:
 *  - membros de comissão: só a própria comissão, sem rascunhos e sem canceladas;
 *  - Coordenador: tudo (inclusive canceladas, para poder restaurar), exceto rascunhos;
 *  - Secretário: consulta global com pesquisa por nome/matrícula.
 * Rascunhos (CRIADA) são visíveis apenas para o próprio discente.
 */
@WebServlet("/gestao/painel")
public class PainelGestaoController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacoes = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Mandato mandato = SessaoUsuario.mandatoLogado(req).orElseThrow();
        Funcao funcao = mandato.getFuncao();

        String termo = normalizar(req.getParameter("busca"));
        String filtroComissao = req.getParameter("comissao");
        boolean somentePendentes = "on".equals(req.getParameter("pendentes"));

        List<Solicitacao> visiveis = new ArrayList<>();
        for (Solicitacao s : solicitacoes.listarOrdenadas()) {
            if (s.getStatus() == StatusSolicitacao.CRIADA) continue;
            if (!funcao.podeVisualizar(s.getComissaoDestino())) continue;
            if (s.getStatus() == StatusSolicitacao.CANCELADA && !funcao.temVisaoGlobal()) continue;
            if (filtroComissao != null && !filtroComissao.isBlank()
                    && !s.getComissaoDestino().name().equals(filtroComissao)) continue;
            if (somentePendentes && !s.getStatus().aguardaParecer()) continue;
            if (!termo.isEmpty()
                    && !normalizar(s.getDiscente().getNomeCompleto()).contains(termo)
                    && !s.getDiscente().getMatricula().contains(termo)) continue;
            visiveis.add(s);
        }

        req.setAttribute("mandato", mandato);
        req.setAttribute("solicitacoes", visiveis);
        req.setAttribute("comissoes", Comissao.values());
        req.getRequestDispatcher("/WEB-INF/views/gestao/painel.jsp").forward(req, resp);
    }

    private static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
