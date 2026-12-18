package io.github.henriteixeiranetto.cobrancas.pagamento.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.henriteixeiranetto.cobrancas.cobranca.domain.Txid;
import io.github.henriteixeiranetto.cobrancas.pix.ChavePix;
import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import io.github.henriteixeiranetto.cobrancas.shared.domain.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PixRecebidoTest {

    private static final EndToEndId END_TO_END_ID = new EndToEndId("E12345678202612031530abcdeFGHIJ1");
    private static final ChavePix CHAVE = ChavePix.de("fulano@example.com");
    private static final Instant HORARIO = Instant.parse("2026-12-03T15:30:00Z");

    @Test
    void guardaOValorComDuasCasasDecimais() {
        PixRecebido pix = pix("10", null);

        assertThat(pix.valor()).isEqualTo(new BigDecimal("10.00"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "0.00", "-1.00", "10.001"})
    void rejeitaValorInvalido(String valor) {
        assertThatThrownBy(() -> pix(valor, null))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasFieldOrPropertyWithValue("propriedade", "valor");
    }

    @Test
    void aceitaInfoPagadorDeAte140Caracteres() {
        PixRecebido pix = pix("10.00", "a".repeat(140));

        assertThat(pix.infoPagador()).hasSize(140);
    }

    @Test
    void rejeitaInfoPagadorComMaisDe140Caracteres() {
        assertThatThrownBy(() -> pix("10.00", "a".repeat(141)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasFieldOrPropertyWithValue("propriedade", "infoPagador");
    }

    private static PixRecebido pix(String valor, String infoPagador) {
        return new PixRecebido(END_TO_END_ID, Txid.gerar(), valor == null ? null : new BigDecimal(valor),
                CHAVE, HORARIO, infoPagador);
    }
}
