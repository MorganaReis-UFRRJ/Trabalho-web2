package br.ufrrj.sgha.model;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * Consolidação das horas do discente considerando TODAS as solicitações,
 * independentemente da comissão que avaliou.
 * Conta como "reconhecida" apenas solicitação CONCLUÍDA; "em análise" são as ainda abertas.
 */
public class ResumoCargaHoraria {

    private final Map<Comissao, Integer> reconhecidasPorComissao = new EnumMap<>(Comissao.class);
    private final Map<Comissao, Integer> emAnalisePorComissao = new EnumMap<>(Comissao.class);

    public ResumoCargaHoraria(Collection<Solicitacao> solicitacoes) {
        for (Comissao c : Comissao.values()) {
            reconhecidasPorComissao.put(c, 0);
            emAnalisePorComissao.put(c, 0);
        }
        for (Solicitacao s : solicitacoes) {
            if (s.getStatus() == StatusSolicitacao.CONCLUIDO && s.getHorasReconhecidas() != null) {
                reconhecidasPorComissao.merge(s.getComissaoDestino(), s.getHorasReconhecidas(), Integer::sum);
            } else if (s.getStatus().estaAtiva() && s.getStatus() != StatusSolicitacao.CRIADA) {
                emAnalisePorComissao.merge(s.getComissaoDestino(), s.getHorasPretendidas(), Integer::sum);
            }
        }
    }

    public Map<Comissao, Integer> getReconhecidasPorComissao() {
        return reconhecidasPorComissao;
    }

    public Map<Comissao, Integer> getEmAnalisePorComissao() {
        return emAnalisePorComissao;
    }

    public int getTotalReconhecido() {
        return reconhecidasPorComissao.values().stream().mapToInt(Integer::intValue).sum();
    }
}
