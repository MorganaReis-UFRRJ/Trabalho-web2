-- SGHA - criação do banco (rodar UMA vez no phpMyAdmin, aba SQL, ou no terminal do MySQL).
-- As tabelas NÃO precisam ser criadas à mão: o Hibernate cria todas na primeira vez que o
-- Tomcat sobe a aplicação (hibernate.hbm2ddl.auto = update no persistence.xml).
-- As contas administrativas também são criadas automaticamente nessa primeira subida.

CREATE DATABASE IF NOT EXISTS sgha
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Para recomeçar os testes do zero (apaga TUDO):
-- DROP DATABASE sgha;
-- e depois rode o CREATE DATABASE acima de novo e reinicie o Tomcat.
