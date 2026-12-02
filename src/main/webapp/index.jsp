<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>SGHA | Acesso</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/estilo/sgha.css">
</head>
<body>
<div class="acesso">
    <div class="cabecalho">
        <h1>Sistema de Gestão de Horas Acadêmicas</h1>
        <div class="muted">Bacharelado em Sistemas de Informação &middot; UFRRJ</div>
    </div>

    <%@ include file="/WEB-INF/views/comum/avisos.jspf" %>

    <div class="grade duas">
        <section class="bloco">
            <h3>Sou discente</h3>
            <p class="muted">Informe nome e matrícula. No primeiro acesso o cadastro é criado automaticamente.</p>
            <form method="post" action="${pageContext.request.contextPath}/acesso/discente">
                <label for="nomeCompleto">Nome completo</label>
                <input type="text" id="nomeCompleto" name="nomeCompleto" required maxlength="120">
                <label for="matricula">Matrícula</label>
                <input type="text" id="matricula" name="matricula" required maxlength="20">
                <div class="rodape-form"><button class="botao" type="submit">Entrar</button></div>
            </form>
        </section>

        <section class="bloco">
            <h3>Comissões, Coordenação e Secretaria</h3>
            <p class="muted">Acesso com conta pré-cadastrada e mandato vigente.</p>
            <form method="post" action="${pageContext.request.contextPath}/acesso/administrativo">
                <label for="login">Login</label>
                <input type="text" id="login" name="login" required>
                <label for="senha">Senha</label>
                <input type="password" id="senha" name="senha" required>
                <div class="rodape-form"><button class="botao" type="submit">Entrar</button></div>
            </form>
            <p class="credenciais">
                Contas de teste (senha <code>123</code>): <code>extensao</code>, <code>complementares</code>,
                <code>estagio</code>, <code>coordenacao</code>, <code>secretaria</code> e
                <code>exmembro</code> (mandato vencido, login recusado).
            </p>
        </section>
    </div>
</div>
</body>
</html>
