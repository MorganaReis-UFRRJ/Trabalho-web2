package br.ufrrj.sgha.dao;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

/**
 * Operações comuns a todos os DAOs (CRUD básico).
 * Cada operação abre um EntityManager, executa e fecha. Como as coleções das entidades
 * são EAGER, o objeto devolvido já vem completo e pode ser usado na JSP depois de fechado.
 */
public abstract class DAOGenerico<T> {

    private final Class<T> tipo;

    protected DAOGenerico(Class<T> tipo) {
        this.tipo = tipo;
    }

    /**
     * Objeto novo (sem ID) -> persist: o INSERT acontece e o ID gerado é preenchido no próprio objeto.
     * Objeto existente -> merge: o UPDATE acontece e pareceres/históricos novos são inseridos em cascata.
     */
    public T salvar(T entidade) {
        return emTransacao(em -> {
            Object id = em.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entidade);
            if (id == null) {
                em.persist(entidade);
                return entidade;
            }
            return em.merge(entidade);
        });
    }

    public Optional<T> buscarPorId(Long id) {
        if (id == null) return Optional.empty();
        return consultar(em -> Optional.ofNullable(em.find(tipo, id)));
    }

    public List<T> listarTodos() {
        return consultar(em -> em.createQuery("SELECT e FROM " + tipo.getSimpleName() + " e", tipo).getResultList());
    }

    public long contar() {
        return consultar(em -> em.createQuery("SELECT COUNT(e) FROM " + tipo.getSimpleName() + " e", Long.class)
                .getSingleResult());
    }

    public void remover(Long id) {
        emTransacao(em -> {
            T encontrada = em.find(tipo, id);
            if (encontrada != null) em.remove(encontrada);
            return null;
        });
    }

    /** Leitura: não precisa de transação. */
    protected <R> R consultar(Function<EntityManager, R> operacao) {
        EntityManager em = JPAUtil.criarEntityManager();
        try {
            return operacao.apply(em);
        } finally {
            em.close();
        }
    }

    /** Escrita: commit se tudo der certo, rollback se der erro (nada fica gravado pela metade). */
    protected <R> R emTransacao(Function<EntityManager, R> operacao) {
        EntityManager em = JPAUtil.criarEntityManager();
        EntityTransaction transacao = em.getTransaction();
        try {
            transacao.begin();
            R resultado = operacao.apply(em);
            transacao.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (transacao.isActive()) transacao.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
