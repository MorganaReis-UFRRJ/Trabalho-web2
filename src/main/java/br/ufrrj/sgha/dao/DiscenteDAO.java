package br.ufrrj.sgha.dao;

import java.util.Optional;

import br.ufrrj.sgha.model.Discente;

public class DiscenteDAO extends DAOGenerico<Discente> {

    public DiscenteDAO() {
        super(Discente.class);
    }

    public Optional<Discente> buscarPorMatricula(String matricula) {
        String alvo = matricula == null ? "" : matricula.trim();
        return consultar(em -> em.createQuery(
                        "SELECT d FROM Discente d WHERE d.matricula = :matricula", Discente.class)
                .setParameter("matricula", alvo)
                .getResultList().stream()
                .findFirst());
    }
}
