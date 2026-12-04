package io.github.henriteixeiranetto.cobrancas.pix;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.henriteixeiranetto.cobrancas.shared.domain.RegraDeNegocioException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EndToEndIdTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "E12345678202612031530abcdeFGHIJ1",
            "E00000000202602282359ZZZZZZZZZZZ"})  // ISPB com zeros à esquerda e último minuto de fevereiro
    void aceitaOFormatoDoPix(String valor) {
        assertThat(new EndToEndId(valor).valor()).isEqualTo(valor);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "D12345678202612031530abcdeFGHIJ1",    // D é de devolução
            "e12345678202612031530abcdeFGHIJ1",    // e minúsculo
            "E1234567A202612031530abcdeFGHIJ1",    // ISPB com letra
            "E12345678202613031530abcdeFGHIJ1",    // mês 13
            "E12345678202602301530abcdeFGHIJ1",    // 30 de fevereiro
            "E12345678202612031530abcde-GHIJ1",    // hífen
            "E12345678202612031530abcdeFGHIJ",     // 31 caracteres
            "E12345678202612031530abcdeFGHIJ12"})  // 33 caracteres
    void rejeitaFormatoInvalido(String valor) {
        assertThatThrownBy(() -> new EndToEndId(valor))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasFieldOrPropertyWithValue("propriedade", "endToEndId");
    }
}
