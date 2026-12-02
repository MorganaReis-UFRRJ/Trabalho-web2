package br.ufrrj.sgha.dao;

import java.time.LocalDate;

import br.ufrrj.sgha.model.Funcao;
import br.ufrrj.sgha.model.UsuarioAdministrativo;

/**
 * Pré-cadastro das contas administrativas.
 * Roda na subida da aplicação e só insere se a tabela estiver vazia,
 * então não duplica nada nos reinícios do Tomcat. Todas com senha "123".
 */
public final class DadosIniciais {

    private DadosIniciais() {
    }

    public static void carregar() {
        UsuarioAdministrativoDAO dao = new UsuarioAdministrativoDAO();
        if (dao.contar() > 0) return;

        LocalDate hoje = LocalDate.now();

        UsuarioAdministrativo extensao = new UsuarioAdministrativo("extensao", "123", "Prof. Bruno Reis");
        extensao.atribuirFuncao(Funcao.MEMBRO_COMISSAO_EXTENSAO, hoje.minusMonths(3), hoje.plusYears(1));

        UsuarioAdministrativo complementares = new UsuarioAdministrativo("complementares", "123", "Profa. Elisa Rocha");
        complementares.atribuirFuncao(Funcao.MEMBRO_COMISSAO_COMPLEMENTARES, hoje.minusMonths(8), hoje.plusMonths(4));

        UsuarioAdministrativo estagio = new UsuarioAdministrativo("estagio", "123", "Prof. Fábio Nunes");
        estagio.atribuirFuncao(Funcao.MEMBRO_COMISSAO_ESTAGIO, hoje.minusYears(1), null);

        // Foi da Comissão de Extensão e hoje é a Coordenadora: mesmo cadastro, novo mandato.
        UsuarioAdministrativo coordenacao = new UsuarioAdministrativo("coordenacao", "123", "Profa. Ana Lima");
        coordenacao.atribuirFuncao(Funcao.MEMBRO_COMISSAO_EXTENSAO, hoje.minusYears(2), hoje.minusMonths(6));
        coordenacao.atribuirFuncao(Funcao.COORDENADOR, hoje.minusMonths(6).plusDays(1), null);

        UsuarioAdministrativo secretaria = new UsuarioAdministrativo("secretaria", "123", "Carla Menezes");
        secretaria.atribuirFuncao(Funcao.SECRETARIO, hoje.minusYears(3), null);

        // Mandato encerrado ontem: a conta existe, mas o login é recusado.
        UsuarioAdministrativo exMembro = new UsuarioAdministrativo("exmembro", "123", "Prof. Davi Costa");
        exMembro.atribuirFuncao(Funcao.MEMBRO_COMISSAO_ESTAGIO, hoje.minusYears(2), hoje.minusDays(1));

        for (UsuarioAdministrativo u : new UsuarioAdministrativo[] {
                extensao, complementares, estagio, coordenacao, secretaria, exMembro }) {
            dao.salvar(u);
        }
    }
}
