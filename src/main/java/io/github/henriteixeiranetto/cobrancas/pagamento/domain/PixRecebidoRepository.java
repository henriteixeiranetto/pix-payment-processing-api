package io.github.henriteixeiranetto.cobrancas.pagamento.domain;

import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import java.util.Optional;

/** Porta de persistência dos Pix recebidos. */
public interface PixRecebidoRepository {

    /** Um Pix recebido não muda: gravar de novo um endToEndId que já existe falha, em vez de sobrescrever. */
    void salvar(PixRecebido pix);

    Optional<PixRecebido> buscarPorEndToEndId(EndToEndId endToEndId);
}
