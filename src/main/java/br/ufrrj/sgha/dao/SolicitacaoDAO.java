package br.ufrrj.sgha.dao;

import java.util.List;

import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Solicitacao;

public class SolicitacaoDAO extends DAOGenerico<Solicitacao> {

    public SolicitacaoDAO() {
        super(Solicitacao.class);
    }

    /** Todas as solicitações do discente, de todas as comissões (base da consolidação e da duplicidade). */
    public List<Solicitacao> listarPorDiscente(Discente discente) {
        return consultar(em -> em.createQuery(
                        "SELECT s FROM Solicitacao s WHERE s.discente.id = :discente ORDER BY s.atualizadaEm DESC",
                        Solicitacao.class)
                .setParameter("discente", discente.getId())
                .getResultList());
    }

    public List<Solicitacao> listarOrdenadas() {
        return consultar(em -> em.createQuery(
                        "SELECT s FROM Solicitacao s ORDER BY s.atualizadaEm DESC", Solicitacao.class)
                .getResultList());
    }
}
