package br.ufrrj.sgha.dao;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Cria a EntityManagerFactory uma única vez (é um objeto caro: lê o persistence.xml,
 * mapeia as entidades e abre o pool de conexões) e entrega um EntityManager por operação.
 *
 * Os dados de conexão vêm do persistence.xml. Para rodar em outra máquina sem recompilar,
 * dá para sobrescrever com variáveis de ambiente: SGHA_DB_URL, SGHA_DB_USUARIO, SGHA_DB_SENHA.
 */
public final class JPAUtil {

    private static final String UNIDADE_PERSISTENCIA = "sgha";
    private static EntityManagerFactory fabrica;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory getFabrica() {
        if (fabrica == null) {
            fabrica = Persistence.createEntityManagerFactory(UNIDADE_PERSISTENCIA, sobrescritasDoAmbiente());
        }
        return fabrica;
    }

    public static EntityManager criarEntityManager() {
        return getFabrica().createEntityManager();
    }

    /** Chamado quando o Tomcat desliga a aplicação, para liberar as conexões com o MySQL. */
    public static synchronized void encerrar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }

    private static Map<String, String> sobrescritasDoAmbiente() {
        Map<String, String> propriedades = new HashMap<>();
        copiar("SGHA_DB_URL", "javax.persistence.jdbc.url", propriedades);
        copiar("SGHA_DB_USUARIO", "javax.persistence.jdbc.user", propriedades);
        copiar("SGHA_DB_SENHA", "javax.persistence.jdbc.password", propriedades);
        return propriedades;
    }

    private static void copiar(String variavel, String propriedade, Map<String, String> destino) {
        String valor = System.getenv(variavel);
        if (valor == null) valor = System.getProperty(variavel);
        if (valor != null) destino.put(propriedade, valor);
    }
}
