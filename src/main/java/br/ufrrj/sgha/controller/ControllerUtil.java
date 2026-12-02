package br.ufrrj.sgha.controller;

import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.RegraNegocioException;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.dao.SolicitacaoDAO;

/** Buscas repetidas entre controllers. */
final class ControllerUtil {

    private ControllerUtil() {
    }

    static Solicitacao buscarSolicitacao(String id) {
        try {
            return new SolicitacaoDAO().buscarPorId(Long.valueOf(id))
                    .orElseThrow(() -> new RegraNegocioException("Solicitação não encontrada."));
        } catch (NumberFormatException | NullPointerException e) {
            throw new RegraNegocioException("Solicitação não informada.");
        }
    }

    /** Garante que o discente só manipule as próprias solicitações. */
    static Solicitacao solicitacaoDoDiscente(String id, Discente discente) {
        Solicitacao s = buscarSolicitacao(id);
        if (!s.getDiscente().equals(discente)) {
            throw new RegraNegocioException("Solicitação não encontrada.");
        }
        return s;
    }

    static int lerHoras(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new RegraNegocioException("Informe as horas como número inteiro.");
        }
    }
}
