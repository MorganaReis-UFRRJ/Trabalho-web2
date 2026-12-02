package br.ufrrj.sgha.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

/**
 * Conta pré-cadastrada (comissões, coordenação e secretaria).
 * A conta é permanente; o que muda ao longo do tempo são os mandatos.
 * Só consegue fazer login quem tem um mandato vigente na data de hoje.
 */
@Entity
@Table(name = "usuario_administrativo")
public class UsuarioAdministrativo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String login;

    /** Guardada em texto plano: o enunciado dispensa a parte de segurança. */
    @Column(nullable = false, length = 60)
    private String senha;

    @Column(name = "nome_completo", nullable = false, length = 120)
    private String nomeCompleto;

    /**
     * EAGER: toda vez que o usuário é carregado, os mandatos vêm junto,
     * porque a checagem de vigência acontece em todas as requisições.
     * CascadeType.ALL: salvar o usuário salva também os mandatos novos.
     */
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("inicio")
    private List<Mandato> mandatos = new ArrayList<>();

    protected UsuarioAdministrativo() {
    }

    public UsuarioAdministrativo(String login, String senha, String nomeCompleto) {
        this.login = login;
        this.senha = senha;
        this.nomeCompleto = nomeCompleto;
    }

    /**
     * Registra uma nova função para o usuário.
     * Regra: uma pessoa não exerce duas funções ao mesmo tempo, então mandatos não podem se sobrepor.
     */
    public Mandato atribuirFuncao(Funcao funcao, LocalDate inicio, LocalDate fim) {
        Mandato novo = new Mandato(this, funcao, inicio, fim);
        for (Mandato existente : mandatos) {
            if (existente.sobrepoe(novo)) {
                throw new RegraNegocioException(nomeCompleto + " já possui o mandato de "
                        + existente.getFuncao().getDescricao() + " nesse período.");
            }
        }
        mandatos.add(novo);
        return novo;
    }

    public Optional<Mandato> mandatoVigenteEm(LocalDate data) {
        return mandatos.stream().filter(m -> m.estaVigenteEm(data)).findFirst();
    }

    public Optional<Mandato> mandatoVigente() {
        return mandatoVigenteEm(LocalDate.now());
    }

    /** Conta ativa = existe mandato vigente hoje. Ex-membros ficam inativos automaticamente. */
    public boolean estaAtivo() {
        return mandatoVigente().isPresent();
    }

    public boolean autenticar(String senhaInformada) {
        return senha != null && senha.equals(senhaInformada);
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public List<Mandato> getMandatos() {
        return Collections.unmodifiableList(mandatos);
    }
}
