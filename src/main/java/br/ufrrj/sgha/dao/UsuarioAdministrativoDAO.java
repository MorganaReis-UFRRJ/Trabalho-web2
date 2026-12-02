package br.ufrrj.sgha.dao;

import java.util.Optional;

import br.ufrrj.sgha.model.UsuarioAdministrativo;

/** Contas pré-cadastradas. Não há tela de cadastro: os dados vêm de {@link DadosIniciais}. */
public class UsuarioAdministrativoDAO extends DAOGenerico<UsuarioAdministrativo> {

    public UsuarioAdministrativoDAO() {
        super(UsuarioAdministrativo.class);
    }

    public Optional<UsuarioAdministrativo> buscarPorLogin(String login) {
        String alvo = login == null ? "" : login.trim().toLowerCase();
        return consultar(em -> em.createQuery(
                        "SELECT u FROM UsuarioAdministrativo u WHERE LOWER(u.login) = :login", UsuarioAdministrativo.class)
                .setParameter("login", alvo)
                .getResultList().stream()
                .findFirst());
    }
}
