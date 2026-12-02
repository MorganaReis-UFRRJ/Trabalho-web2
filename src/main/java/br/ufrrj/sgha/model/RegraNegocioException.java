package br.ufrrj.sgha.model;

/**
 * Lançada quando uma operação viola uma regra de negócio
 * (transição de status inválida, perfil sem permissão, mandato vencido etc.).
 * O controller captura e mostra a mensagem para o usuário.
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
