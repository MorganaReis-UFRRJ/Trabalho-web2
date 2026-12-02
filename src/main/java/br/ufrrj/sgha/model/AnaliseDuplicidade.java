package br.ufrrj.sgha.model;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detecta possíveis duplicidades entre solicitações do MESMO discente,
 * independentemente da comissão (duplicidade cruzada).
 *
 * Critérios:
 *  1) mesmo nome de arquivo enviado; ou
 *  2) títulos parecidos: compara as palavras relevantes dos títulos (índice de Jaccard >= 0,5).
 */
public final class AnaliseDuplicidade {

    private static final double LIMIAR_SEMELHANCA = 0.5;
    private static final Set<String> PALAVRAS_IGNORADAS = Set.of(
            "de", "da", "do", "das", "dos", "e", "em", "no", "na", "para", "por", "com", "um", "uma",
            "pdf", "png", "jpg", "jpeg", "certificado", "declaracao", "comprovante", "documento");

    private AnaliseDuplicidade() {
    }

    public static List<Solicitacao> buscarSemelhantes(Solicitacao alvo, Collection<Solicitacao> solicitacoesDoDiscente) {
        List<Solicitacao> semelhantes = new ArrayList<>();
        Set<String> palavrasAlvo = palavrasRelevantes(alvo.getTituloDocumento());
        for (Solicitacao outra : solicitacoesDoDiscente) {
            boolean mesmaSolicitacao = outra == alvo || (outra.getId() != null && outra.getId().equals(alvo.getId()));
            if (mesmaSolicitacao || !outra.getStatus().estaAtiva()
                    || !outra.getDiscente().equals(alvo.getDiscente())) {
                continue;
            }
            boolean mesmoArquivo = alvo.getNomeOriginalComprovante() != null
                    && alvo.getNomeOriginalComprovante().equalsIgnoreCase(outra.getNomeOriginalComprovante());
            double semelhanca = indiceJaccard(palavrasAlvo, palavrasRelevantes(outra.getTituloDocumento()));
            if (mesmoArquivo || semelhanca >= LIMIAR_SEMELHANCA) {
                semelhantes.add(outra);
            }
        }
        return semelhantes;
    }

    static Set<String> palavrasRelevantes(String texto) {
        Set<String> palavras = new HashSet<>();
        if (texto == null) return palavras;
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        for (String palavra : semAcento.toLowerCase().split("[^a-z0-9]+")) {
            if (palavra.length() > 1 && !PALAVRAS_IGNORADAS.contains(palavra)) {
                palavras.add(palavra);
            }
        }
        return palavras;
    }

    /** |A ∩ B| / |A ∪ B| — 1 quando os conjuntos são iguais, 0 quando não têm nada em comum. */
    static double indiceJaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        Set<String> intersecao = new HashSet<>(a);
        intersecao.retainAll(b);
        Set<String> uniao = new HashSet<>(a);
        uniao.addAll(b);
        return (double) intersecao.size() / uniao.size();
    }
}
