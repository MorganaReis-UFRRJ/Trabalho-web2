<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>SGHA | Gestão</title>
    <link rel="stylesheet" href="${raiz}/estilo/sgha.css">
</head>
<body>
<header class="topo gestao">
    <h1>SGHA &middot; Gestão</h1>
    <div class="usuario">
        <c:out value="${mandato.usuario.nomeCompleto}"/> &middot; <c:out value="${mandato.funcao.descricao}"/>
        <a href="${raiz}/sair">Sair</a>
    </div>
</header>

<main>
    <%@ include file="/WEB-INF/views/comum/avisos.jspf" %>

    <section class="bloco">
        <form method="get" action="${raiz}/gestao/painel" class="grade tres">
            <div>
                <label for="busca">Discente (nome ou matrícula)</label>
                <input type="text" id="busca" name="busca" value="<c:out value='${param.busca}'/>">
            </div>
            <div>
                <label for="comissao">Comissão</label>
                <select id="comissao" name="comissao" ${mandato.funcao.temVisaoGlobal() ? '' : 'disabled'}>
                    <option value="">Todas visíveis</option>
                    <c:forEach var="c" items="${comissoes}">
                        <option value="${c}" ${param.comissao == c.name() ? 'selected' : ''}><c:out value="${c.rotulo}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label><input type="checkbox" name="pendentes" ${param.pendentes == 'on' ? 'checked' : ''}>
                    Só aguardando parecer</label>
                <button class="botao" type="submit">Filtrar</button>
            </div>
        </form>
    </section>

    <h2>
        <c:choose>
            <c:when test="${mandato.funcao.temVisaoGlobal()}">Todas as solicitações</c:when>
            <c:otherwise>Fila da Comissão de <c:out value="${mandato.funcao.comissaoAvaliada.rotulo}"/></c:otherwise>
        </c:choose>
        <span class="muted">(${solicitacoes.size()})</span>
    </h2>

    <c:choose>
        <c:when test="${empty solicitacoes}">
            <div class="bloco muted">Nenhuma solicitação encontrada.</div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr><th>#</th><th>Discente</th><th>Documento</th><th>Comissão</th><th>Horas</th><th>Status</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${solicitacoes}">
                    <tr>
                        <td>${s.id}</td>
                        <td><c:out value="${s.discente.nomeCompleto}"/><div class="dica">${s.discente.matricula}</div></td>
                        <td><c:out value="${s.tituloDocumento}"/></td>
                        <td><c:out value="${s.comissaoDestino.rotulo}"/></td>
                        <td>${s.horasPretendidas}h<c:if test="${s.horasReconhecidas != null}"> / ${s.horasReconhecidas}h</c:if></td>
                        <td><span class="etiqueta st-${s.status}"><c:out value="${s.status.rotulo}"/></span></td>
                        <td><a class="botao pequeno" href="${raiz}/gestao/solicitacao?id=${s.id}">
                            ${s.status.aguardaParecer() && mandato.funcao.name() != 'SECRETARIO' ? 'Analisar' : 'Consultar'}</a></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
