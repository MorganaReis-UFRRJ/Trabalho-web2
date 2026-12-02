package br.ufrrj.sgha.infra;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import br.ufrrj.sgha.dao.DadosIniciais;
import br.ufrrj.sgha.dao.JPAUtil;

/**
 * Ciclo de vida da aplicação no Tomcat.
 * Na subida: conecta ao MySQL (o Hibernate cria/atualiza as tabelas) e faz o pré-cadastro.
 * Na descida: fecha as conexões.
 */
@WebListener
public class InicializacaoAplicacao implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try {
            JPAUtil.getFabrica();
            DadosIniciais.carregar();
            evento.getServletContext().log("SGHA: conexão com o banco OK e contas administrativas verificadas.");
        } catch (RuntimeException e) {
            evento.getServletContext().log("SGHA: NÃO FOI POSSÍVEL CONECTAR AO BANCO. Confira se o MySQL está "
                    + "rodando, se o banco 'sgha' existe e se usuário/senha do persistence.xml estão corretos.", e);
        }
        ArmazenamentoComprovantes armazenamento = new ArmazenamentoComprovantes(evento.getServletContext());
        evento.getServletContext().log("SGHA: comprovantes serão gravados em " + armazenamento.getPasta());
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        JPAUtil.encerrar();
    }
}
