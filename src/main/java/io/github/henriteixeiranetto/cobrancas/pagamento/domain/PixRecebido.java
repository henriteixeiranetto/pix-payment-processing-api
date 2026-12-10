package io.github.henriteixeiranetto.cobrancas.pagamento.domain;

import static java.util.Objects.requireNonNull;

import io.github.henriteixeiranetto.cobrancas.cobranca.domain.Txid;
import io.github.henriteixeiranetto.cobrancas.pix.ChavePix;
import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import io.github.henriteixeiranetto.cobrancas.shared.domain.RegraDeNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/**
 * Pix recebido ("pix" na API Pix).
 *
 * @param txid        a cobrança que o pagador leu no QR
 * @param infoPagador opcional; mensagem que o pagador escreveu
 */
public record PixRecebido(
        EndToEndId endToEndId,
        Txid txid,
        BigDecimal valor,
        ChavePix chave,
        Instant horario,
        String infoPagador) {

    public static final int TAMANHO_MAXIMO_INFO_PAGADOR = 140;

    public PixRecebido {
        requireNonNull(endToEndId);
        requireNonNull(txid);
        requireNonNull(chave);
        requireNonNull(horario);
        valor = validarValor(valor);
        if (infoPagador != null && infoPagador.length() > TAMANHO_MAXIMO_INFO_PAGADOR) {
            throw new RegraDeNegocioException("infoPagador",
                    "A informação do pagador deve ter no máximo " + TAMANHO_MAXIMO_INFO_PAGADOR + " caracteres.");
        }
    }

    private static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 2) {
            throw new RegraDeNegocioException("valor",
                    "O valor do Pix deve ser maior que zero e ter no máximo 2 casas decimais.");
        }
        return valor.setScale(2, RoundingMode.UNNECESSARY);
    }
}
