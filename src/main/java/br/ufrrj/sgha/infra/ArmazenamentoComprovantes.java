package br.ufrrj.sgha.infra;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import javax.servlet.ServletContext;
import javax.servlet.http.Part;

import br.ufrrj.sgha.model.RegraNegocioException;

/**
 * Grava os comprovantes numa pasta FORA do Tomcat.
 * Motivo: a pasta da aplicação dentro do Tomcat é apagada a cada novo deploy do WAR,
 * e os arquivos dos alunos seriam perdidos junto.
 *
 * A pasta é definida no web.xml (context-param "sgha.pastaComprovantes").
 * Se não for definida, usa a pasta "sgha-comprovantes" dentro do diretório do usuário do sistema operacional.
 */
public final class ArmazenamentoComprovantes {

    public static final String PARAMETRO_PASTA = "sgha.pastaComprovantes";
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("pdf", "png", "jpg", "jpeg");

    private final Path pasta;

    public ArmazenamentoComprovantes(ServletContext contexto) {
        String configurada = contexto.getInitParameter(PARAMETRO_PASTA);
        this.pasta = (configurada == null || configurada.isBlank())
                ? Paths.get(System.getProperty("user.home"), "sgha-comprovantes")
                : Paths.get(configurada);
    }

    /** Salva o arquivo com nome único (UUID) e devolve o caminho absoluto, que é o que fica na entidade. */
    public String salvar(Part arquivo) throws IOException {
        String nomeOriginal = nomeOriginal(arquivo);
        String extensao = extensao(nomeOriginal);
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new RegraNegocioException("Formato não aceito. Envie PDF, PNG ou JPG.");
        }
        Files.createDirectories(pasta);
        Path destino = pasta.resolve(UUID.randomUUID() + "." + extensao);
        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return destino.toAbsolutePath().toString();
    }

    public Path localizar(String caminhoArmazenado) {
        Path caminho = Paths.get(caminhoArmazenado).normalize();
        if (!caminho.startsWith(pasta.toAbsolutePath().normalize()) || !Files.exists(caminho)) {
            throw new RegraNegocioException("Comprovante não encontrado no servidor.");
        }
        return caminho;
    }

    public static boolean foiEnviado(Part arquivo) {
        return arquivo != null && arquivo.getSize() > 0 && !nomeOriginal(arquivo).isBlank();
    }

    public static String nomeOriginal(Part arquivo) {
        String nome = arquivo.getSubmittedFileName();
        return nome == null ? "" : Paths.get(nome).getFileName().toString();
    }

    private static String extensao(String nome) {
        int ponto = nome.lastIndexOf('.');
        return ponto < 0 ? "" : nome.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }

    public Path getPasta() {
        return pasta;
    }
}
