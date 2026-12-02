<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>SGHA | Minhas solicitações</title>
    <link rel="stylesheet" href="${raiz}/estilo/sgha.css">
</head>
<body>
<header class="topo">
    <h1>SGHA &middot; Área do Discente</h1>
    <div class="usuario">
        <c:out value="${discente.nomeCompleto}"/> (<c:out value="${discente.matricula}"/>)
        <a href="${raiz}/sair">Sair</a>
    </div>
</header>

<main>
    <%@ include file="/WEB-INF/views/comum/avisos.jspf" %>

    <%-- Consolidação: soma tudo do aluno, independentemente da comissão que avaliou --%>
    <div class="grade tres">
        <c:forEach var="c" items="${comissoes}">
            <div class="bloco indicador">
                <div class="legenda"><c:out value="${c.categoriaHoras}"/></div>
                <div class="valor">${resumo.reconhecidasPorComissao[c]}h</div>
                <div class="legenda">reconhecidas &middot; ${resumo.emAnalisePorComissao[c]}h em análise</div>
            </div>
        </c:forEach>
    </div>

    <h2>Minhas solicitações</h2>
    <c:choose>
        <c:when test="${empty solicitacoes}">
            <div class="bloco muted">Você ainda não possui solicitações. Use o formulário abaixo.</div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>#</th><th>Documento</th><th>Comissão</th><th>Horas</th>
                    <th>Status</th><th>Parecer</th><th>Operações</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${solicitacoes}">
                    <tr>
                        <td>${s.id}</td>
                        <td>
                            <c:out value="${s.tituloDocumento}"/>
                            <c:if test="${not empty s.caminhoComprovante}">
                                <div class="dica"><a href="${raiz}/comprovante?id=${s.id}" target="_blank">
                                    <c:out value="${s.nomeOriginalComprovante}"/></a></div>
                            </c:if>
                        </td>
                        <td><c:out value="${s.comissaoDestino.rotulo}"/></td>
                        <td>${s.horasPretendidas}h pretendidas
                            <c:if test="${s.horasReconhecidas != null}"><br><strong>${s.horasReconhecidas}h</strong> reconhecidas</c:if>
                        </td>
                        <td><span class="etiqueta st-${s.status}"><c:out value="${s.status.rotulo}"/></span></td>
                        <td>
                            <%-- O discente vê somente o parecer público, nunca a observação administrativa --%>
                            <c:choose>
                                <c:when test="${s.ultimoParecer != null}">
                                    <c:out value="${s.ultimoParecer.textoPublico}"/>
                                    <div class="dica"><c:out value="${s.ultimoParecer.etapa.rotulo}"/></div>
                                </c:when>
                                <c:otherwise><span class="muted">&mdash;</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <div class="acoes">
                                <c:if test="${s.podeEnviar}">
                                    <form method="post" action="${raiz}/discente/operacao">
                                        <input type="hidden" name="id" value="${s.id}">
                                        <button class="botao pequeno" name="operacao" value="enviar">Enviar</button>
                                    </form>
                                </c:if>
                                <c:if test="${s.podeEditar}">
                                    <a class="botao pequeno secundario" href="${raiz}/discente/painel?editar=${s.id}#formulario">Alterar</a>
                                </c:if>
                                <c:if test="${s.aguardaRespostaDoDiscente}">
                                    <form method="post" action="${raiz}/discente/operacao">
                                        <input type="hidden" name="id" value="${s.id}">
                                        <button class="botao pequeno" name="operacao" value="aceitar">Aceitar parecer</button>
                                    </form>
                                    <form method="post" action="${raiz}/discente/operacao" class="linha-recurso">
                                        <input type="hidden" name="id" value="${s.id}">
                                        <input type="text" name="justificativa" placeholder="Justificativa" required>
                                        <button class="botao pequeno secundario" name="operacao"
                                                value="${s.status == 'AVALIADA' ? 'recurso' : 'recurso-colegiado'}">
                                            ${s.status == 'AVALIADA' ? 'Recurso' : 'Recurso ao Colegiado'}
                                        </button>
                                    </form>
                                </c:if>
                                <c:if test="${s.podeCancelar}">
                                    <form method="post" action="${raiz}/discente/operacao"
                                          onsubmit="return confirm('Cancelar a solicitação #${s.id}?');">
                                        <input type="hidden" name="id" value="${s.id}">
                                        <button class="botao pequeno perigo" name="operacao" value="cancelar">Cancelar</button>
                                    </form>
                                </c:if>
                                <c:if test="${s.podeExcluir}">
                                    <form method="post" action="${raiz}/discente/operacao"
                                          onsubmit="return confirm('Excluir definitivamente a solicitação #${s.id}?');">
                                        <input type="hidden" name="id" value="${s.id}">
                                        <button class="botao pequeno perigo" name="operacao" value="excluir">Excluir</button>
                                    </form>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <h2 id="formulario">
        <c:choose>
            <c:when test="${emEdicao != null}">Alterar solicitação #${emEdicao.id}</c:when>
            <c:otherwise>Nova solicitação</c:otherwise>
        </c:choose>
    </h2>
    <section class="bloco">
        <%-- enctype multipart é obrigatório para o envio do arquivo --%>
        <form method="post" action="${raiz}/discente/solicitacao" enctype="multipart/form-data">
            <input type="hidden" name="id" value="${emEdicao.id}">

            <label for="tituloDocumento">Título / nome do documento</label>
            <input type="text" id="tituloDocumento" name="tituloDocumento" required maxlength="150"
                   value="<c:out value='${emEdicao.tituloDocumento}'/>">

            <div class="grade duas">
                <div>
                    <label for="comissaoDestino">Comissão de destino</label>
                    <select id="comissaoDestino" name="comissaoDestino" required>
                        <c:forEach var="c" items="${comissoes}">
                            <option value="${c}" ${emEdicao.comissaoDestino == c ? 'selected' : ''}>
                                <c:out value="${c.rotulo}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label for="horasPretendidas">Horas pretendidas</label>
                    <input type="number" id="horasPretendidas" name="horasPretendidas" min="1" required
                           value="${emEdicao.horasPretendidas}">
                </div>
            </div>

            <label for="comprovante">Comprovante (PDF, PNG ou JPG, até 4 MB)</label>
            <input type="file" id="comprovante" name="comprovante" accept=".pdf,.png,.jpg,.jpeg">
            <c:if test="${emEdicao != null && not empty emEdicao.nomeOriginalComprovante}">
                <div class="dica">Arquivo atual: <c:out value="${emEdicao.nomeOriginalComprovante}"/>.
                    Envie outro somente se quiser substituir.</div>
            </c:if>

            <label for="observacaoDiscente">Observação</label>
            <textarea id="observacaoDiscente" name="observacaoDiscente" maxlength="1000"><c:out value="${emEdicao.observacaoDiscente}"/></textarea>

            <div class="rodape-form">
                <button class="botao secundario" type="submit" name="acao" value="rascunho">Salvar rascunho</button>
                <button class="botao" type="submit" name="acao" value="enviar">Salvar e enviar à comissão</button>
                <c:if test="${emEdicao != null}">
                    <a class="botao secundario" href="${raiz}/discente/painel">Desistir da alteração</a>
                </c:if>
            </div>
        </form>
    </section>
</main>
</body>
</html>
