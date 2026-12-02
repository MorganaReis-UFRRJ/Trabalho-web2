# SGHA — Entregável 3 (Web 2 · 2026.2)

Projeto Gradle: Tomcat 9 (`javax.servlet`), JPA 2.2 com Hibernate 5.6 e MySQL/MariaDB.

## O que mudou em relação ao Entregável 2
| E2 | E3 |
|---|---|
| Dynamic Web Project | Projeto **Gradle** (`build.gradle` baixa Hibernate, driver JDBC e JSTL sozinho) |
| `repositorio/*Repositorio` (memória) | `dao/*DAO` + `DAOGenerico` + `JPAUtil` (banco) |
| POJOs simples | Entidades **JPA** (`@Entity`, `@ManyToOne`, `@OneToMany`, `@Enumerated`) |
| `RegistroAuditoria` | `HistoricoStatus` (tabela `historico_status`), nome usado no enunciado |
| Dados somem ao reiniciar | Dados ficam no MySQL |

Controllers, JSPs e regras de negócio são os mesmos. Só a camada de persistência foi trocada, e é isso que o MVC permite.

## Pré-requisitos
- JDK 11 ou mais novo
- MySQL ou MariaDB (o **XAMPP** já traz o MariaDB e o phpMyAdmin)
- Tomcat 9 (zip baixado do site do Apache, rodando **fora do Eclipse**)

## Subir o sistema
1. Inicie o MySQL (no XAMPP, botão *Start* do MySQL).
2. No phpMyAdmin, aba **SQL**, rode `banco/criar-banco.sql`. Ele só cria o banco vazio.
3. Se o seu MySQL **não** usa `root` com senha vazia (padrão do XAMPP), ajuste usuário e senha em `src/main/resources/META-INF/persistence.xml`.
4. Na pasta do projeto, gere o WAR:
   - Windows: `gradlew.bat war`
   - Linux/Mac: `./gradlew war`

   O arquivo sai em `build/libs/sgha.war`. Na primeira vez o Gradle baixa as dependências e demora alguns minutos.
5. Copie `sgha.war` para a pasta `webapps` do Tomcat 9 e rode `bin/startup.bat` (ou `startup.sh`).
6. No log do Tomcat (`logs/catalina...log`) deve aparecer: `SGHA: conexão com o banco OK`.
7. Abra `http://localhost:8080/sgha/`.

Na primeira subida, o Hibernate **cria as 6 tabelas** e o sistema cadastra as contas administrativas.

> O WAR não fica no repositório: gere com `gradlew war`.

## Contas de teste (senha `123`)
`extensao`, `complementares`, `estagio`, `coordenacao`, `secretaria`. A conta `exmembro` tem mandato vencido, então o login é recusado.

## Eclipse (opcional, para editar)
**File > Import > Gradle > Existing Gradle Project** e selecione a pasta do projeto.

## Validar o modelo sem banco
`gradlew validarModelo`

## Arquivos-chave para a arguição
| Arquivo | O que explicar |
|---|---|
| `build.gradle` | `providedCompile` (servlet-api: o Tomcat já tem, não vai no WAR) × `implementation` (vai em `WEB-INF/lib`) |
| `persistence.xml` | `hbm2ddl.auto=update`: cria as tabelas na 1ª vez e depois só atualiza, sem apagar dados |
| `model/Solicitacao.java` | `cascade = ALL`: salvar a solicitação grava pareceres e históricos novos juntos. `FetchMode.SELECT` evita o erro de duas listas EAGER |
| `dao/DAOGenerico.java` | `persist` (novo) × `merge` (existente); transação com commit/rollback |
| `dao/JPAUtil.java` | Uma única `EntityManagerFactory` para a aplicação inteira, porque ela é cara de criar |
| `infra/InicializacaoAplicacao.java` | Conecta ao banco e faz o pré-cadastro quando o Tomcat sobe; fecha a conexão quando desce |
