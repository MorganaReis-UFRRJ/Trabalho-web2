package br.ufrrj.sgha.model;

import java.io.Serializable;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Período em que um usuário administrativo exerce uma função.
 * Separar o mandato do usuário permite que a mesma pessoa saia da comissão,
 * vire coordenadora e depois volte, sem precisar de um novo cadastro.
 */
@Entity
@Table(name = "mandato")
public class Mandato implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private UsuarioAdministrativo usuario;

    /** STRING grava o nome da constante (ex.: "COORDENADOR"), não a posição, que mudaria se o enum fosse reordenado. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Funcao funcao;

    @Column(nullable = false)
    private LocalDate inicio;

    /** Null significa mandato em aberto (sem data de término definida). */
    private LocalDate fim;

    protected Mandato() {
    }

    public Mandato(UsuarioAdministrativo usuario, Funcao funcao, LocalDate inicio, LocalDate fim) {
        if (usuario == null || funcao == null || inicio == null) {
            throw new RegraNegocioException("Usuário, função e data de início são obrigatórios no mandato.");
        }
        if (fim != null && fim.isBefore(inicio)) {
            throw new RegraNegocioException("O fim do mandato não pode ser anterior ao início.");
        }
        this.usuario = usuario;
        this.funcao = funcao;
        this.inicio = inicio;
        this.fim = fim;
    }

    public boolean estaVigenteEm(LocalDate data) {
        boolean jaComecou = !data.isBefore(inicio);
        boolean aindaNaoTerminou = fim == null || !data.isAfter(fim);
        return jaComecou && aindaNaoTerminou;
    }

    public boolean estaVigenteHoje() {
        return estaVigenteEm(LocalDate.now());
    }

    /** Dois mandatos se sobrepõem se existe pelo menos um dia em comum entre eles. */
    public boolean sobrepoe(Mandato outro) {
        LocalDate fimEste = fim == null ? LocalDate.MAX : fim;
        LocalDate fimOutro = outro.fim == null ? LocalDate.MAX : outro.fim;
        return !inicio.isAfter(fimOutro) && !outro.inicio.isAfter(fimEste);
    }

    /** Encerra o mandato antecipadamente (ex.: professor saiu da comissão). */
    public void encerrarEm(LocalDate data) {
        if (data.isBefore(inicio)) {
            throw new RegraNegocioException("Não é possível encerrar o mandato antes do seu início.");
        }
        this.fim = data;
    }

    public Long getId() {
        return id;
    }

    public UsuarioAdministrativo getUsuario() {
        return usuario;
    }

    public Funcao getFuncao() {
        return funcao;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }
}
