package br.ufrrj.sgha.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Discente identificado por nome e matrícula.
 * Cadastrado automaticamente no primeiro acesso e, depois disso, imutável
 * (não há alteração nem exclusão de conta), por isso não há setters de nome/matrícula.
 */
@Entity
@Table(name = "discente")
public class Discente implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @Column(name = "nome_completo", nullable = false, length = 120)
    private String nomeCompleto;

    @Column(name = "cadastrado_em", nullable = false)
    private LocalDateTime cadastradoEm;

    /** Exigido pelo JPA: o Hibernate usa este construtor para montar o objeto ao ler do banco. */
    protected Discente() {
    }

    public Discente(String matricula, String nomeCompleto) {
        if (matricula == null || matricula.isBlank()) {
            throw new RegraNegocioException("A matrícula é obrigatória.");
        }
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new RegraNegocioException("O nome completo é obrigatório.");
        }
        this.matricula = matricula.trim();
        this.nomeCompleto = nomeCompleto.trim();
        this.cadastradoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    /** Usado apenas na simulação sem banco (ValidacaoModelo). Com JPA o ID é gerado pelo MySQL. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public LocalDateTime getCadastradoEm() {
        return cadastradoEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Discente)) return false;
        return matricula.equals(((Discente) o).matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }
}
