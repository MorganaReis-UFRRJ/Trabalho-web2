<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="s" value="${solicitacao}"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>SGHA | Solicitação #${s.id}</title>
    <link rel="stylesheet" href="${raiz}/estilo/sgha.css">
</head>
<body>
<header class="topo gestao">
    <h1>SGHA &middot; Solicitação #${s.id}</h1>
    <div class="usuario">
        <c:out value="${mandato.usuario.nomeCompleto}"/> &middot; <c:out value="${mandato.funcao.descricao}"/>
        <a href="${raiz}/gestao/painel">Voltar à lista</a>
        <a href="${raiz}/sair">Sair</a>
    </div>
</header>

<main>
    <%@ include file="/WEB-INF/views/comum/avisos.jspf" %>

    <%-- Alerta de duplicidade cruzada: compara com TODAS as solicitações do aluno, de qualquer comissão --%>
    <c:if test="${not empty semelhantes}">
        <div class="aviso duplicidade">
            <strong>Possível duplicidade:</strong> o discente tem ${semelhantes.size()} outra(s) solicitação(ões)
            para documento semelhante. Confira antes de reconhecer horas.
            <table style="margin-top:8px">
                <tr><th>#</th><th>Documento</th><th>Comissão</th><th>Status</th><th>Horas</th><th>Último parecer</th></tr>
                <c:forEach var="d" items="${semelhantes}">
                    <tr>
                        <td><a href="${raiz}/gestao/solicitacao?id=${d.id}">${d.id}</a></td>
                        <td><c:out value="${d.tituloDocumento}"/></td>
                        <td><c:out value="${d.comissaoDestino.rotulo}"/></td>
                        <td><span class="etiqueta st-${d.status}"><c:out value="${d.status.rotulo}"/></span></td>
                        <td>${d.horasPretendidas}h<c:if test="${d.horasReconhecidas != null}"> / ${d.horasReconhecidas}h</c:if></td>
                        <td>
                            <c:choose>
                                <c:when test="${d.ultimoParecer != null}">
                                    <c:out value="${d.ultimoParecer.textoPublico}"/>
                                    <c:if test="${not empty d.ultimoParecer.observacaoAdministrativa}">
                                        <div class="dica">Adm.: <c:out value="${d.ultimoParecer.observacaoAdministrativa}"/></div>
                                    </c:if>
                                </c:when>
                                <c:otherwise><span class="muted">sem parecer</span></c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </c:if>

    <div class="grade duas">
        <section class="bloco">
            <h3>Dados da solicitação</h3>
            <p><span class="etiqueta st-${s.status}"><c:out value="${s.status.rotulo}"/></span></p>
            <p><strong>Discente:</strong> <c:out value="${s.discente.nomeCompleto}"/> (${s.discente.matricula})</p>
            <p><strong>Comissão:</strong> <c:out value="${s.comissaoDestino.rotulo}"/></p>
            <p><strong>Documento:</strong> <c:out value="${s.tituloDocumento}"/></p>
            <p><strong>Horas pretendidas:</strong> ${s.horasPretendidas}h
                <c:if test="${s.horasReconhecidas != null}"> &middot; <strong>reconhecidas:</strong> ${s.horasReconhecidas}h</c:if></p>
            <p><strong>Observação do discente:</strong>
                <c:out value="${empty s.observacaoDiscente ? '—' : s.observacaoDiscente}"/></p>
            <c:if test="${not empty s.caminhoComprovante}">
                <a class="botao secundario" href="${raiz}/comprovante?id=${s.id}" target="_blank">Abrir comprovante
                    (<c:out value="${s.nomeOriginalComprovante}"/>)</a>
            </c:if>

            <c:if test="${podeAjustarTitulo}">
                <form method="post" action="${raiz}/gestao/solicitacao">
                    <input type="hidden" name="id" value="${s.id}">
                    <input type="hidden" name="operacao" value="ajustar-titulo">
                    <label for="novoTitulo">Corrigir nome do documento</label>
                    <input type="text" id="novoTitulo" name="novoTitulo" required value="<c:out value='${s.tituloDocumento}'/>">
                    <div class="rodape-form"><button class="botao secundario">Salvar novo nome</button></div>
                </form>
            </c:if>
        </section>

        <section class="bloco">
            <h3>Carga horária do discente (todas as comissões)</h3>
            <c:forEach var="entrada" items="${resumoDiscente.reconhecidasPorComissao}">
                <p><c:out value="${entrada.key.categoriaHoras}"/>: <strong>${entrada.value}h</strong> reconhecidas
                    &middot; ${resumoDiscente.emAnalisePorComissao[entrada.key]}h em análise</p>
            </c:forEach>
            <p><strong>Total reconhecido: ${resumoDiscente.totalReconhecido}h</strong></p>
        </section>
    </div>

    <c:if test="${podeEmitirParecer}">
        <section class="bloco">
            <h3>
                <c:choose>
                    <c:when test="${s.status == 'RECURSO_COLEGIADO'}">Registrar decisão do Colegiado (final)</c:when>
                    <c:when test="${s.status == 'RECURSO'}">Parecer do recurso</c:when>
                    <c:otherwise>Emitir parecer</c:otherwise>
                </c:choose>
            </h3>
            <form method="post" action="${raiz}/gestao/solicitacao">
                <input type="hidden" name="id" value="${s.id}">
                <input type="hidden" name="operacao" value="parecer">
                <label for="horasReconhecidas">Horas reconhecidas (0 a ${s.horasPretendidas})</label>
                <input type="number" id="horasReconhecidas" name="horasReconhecidas" min="0" max="${s.horasPretendidas}" required>
                <label for="textoPublico">Parecer público (o discente verá)</label>
                <textarea id="textoPublico" name="textoPublico" required></textarea>
                <label for="observacaoAdministrativa">Observação administrativa (privada: comissões, coordenação e secretaria)</label>
                <textarea id="observacaoAdministrativa" name="observacaoAdministrativa" class="privado"></textarea>
                <div class="rodape-form"><button class="botao">Registrar parecer</button></div>
            </form>
        </section>
    </c:if>

    <c:if test="${podeRestaurar || podeCancelarAdm}">
        <section class="bloco">
            <h3>Ações da Coordenação</h3>
            <div class="acoes">
                <c:if test="${podeRestaurar}">
                    <form method="post" action="${raiz}/gestao/solicitacao">
                        <input type="hidden" name="id" value="${s.id}">
                        <button class="botao" name="operacao" value="restaurar">
                            Restaurar para <c:out value="${s.statusAntesDoCancelamento.rotulo}"/></button>
                    </form>
                </c:if>
                <c:if test="${podeCancelarAdm}">
                    <form method="post" action="${raiz}/gestao/solicitacao" class="linha-recurso">
                        <input type="hidden" name="id" value="${s.id}">
                        <input type="text" name="motivo" placeholder="Motivo do cancelamento" required>
                        <button class="botao perigo" name="operacao" value="cancelar-adm">Cancelar administrativamente</button>
                    </form>
                </c:if>
            </div>
        </section>
    </c:if>

    <h2>Pareceres emitidos</h2>
    <c:choose>
        <c:when test="${empty s.pareceres}"><div class="bloco muted">Nenhum parecer até o momento.</div></c:when>
        <c:otherwise>
            <table>
                <tr><th>Etapa</th><th>Avaliador / função na data</th><th>Horas</th><th>Parecer público</th><th>Observação administrativa</th><th>Data</th></tr>
                <c:forEach var="p" items="${s.pareceres}">
                    <tr>
                        <td><c:out value="${p.etapa.rotulo}"/></td>
                        <td><c:out value="${p.nomeAvaliador}"/><div class="dica"><c:out value="${p.funcaoAvaliador.descricao}"/></div></td>
                        <td>${p.horasReconhecidas}h</td>
                        <td><c:out value="${p.textoPublico}"/></td>
                        <td class="privado"><c:out value="${empty p.observacaoAdministrativa ? '—' : p.observacaoAdministrativa}"/></td>
                        <td>${fn:replace(fn:substring(p.emitidoEm, 0, 16), 'T', ' ')}</td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>

    <h2>Trilha de auditoria</h2>
    <table>
        <tr><th>Data</th><th>De</th><th>Para</th><th>Responsável</th><th>Descrição</th></tr>
        <c:forEach var="r" items="${s.trilhaAuditoria}">
            <tr>
                <td>${fn:replace(fn:substring(r.registradoEm, 0, 19), 'T', ' ')}</td>
                <td>${empty r.statusOrigem ? '—' : r.statusOrigem.rotulo}</td>
                <td>${r.statusDestino.rotulo}</td>
                <td><c:out value="${r.responsavel}"/><div class="dica"><c:out value="${r.papelResponsavel}"/></div></td>
                <td><c:out value="${r.descricao}"/></td>
            </tr>
        </c:forEach>
    </table>
</main>
</body>
</html>
