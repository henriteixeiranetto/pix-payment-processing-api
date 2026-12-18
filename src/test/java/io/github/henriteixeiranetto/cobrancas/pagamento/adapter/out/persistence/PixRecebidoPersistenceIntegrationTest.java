package io.github.henriteixeiranetto.cobrancas.pagamento.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.henriteixeiranetto.cobrancas.TestcontainersConfiguration;
import io.github.henriteixeiranetto.cobrancas.cobranca.domain.Cobranca;
import io.github.henriteixeiranetto.cobrancas.cobranca.domain.CobrancaRepository;
import io.github.henriteixeiranetto.cobrancas.cobranca.domain.DadosCobranca;
import io.github.henriteixeiranetto.cobrancas.cobranca.domain.Txid;
import io.github.henriteixeiranetto.cobrancas.pagamento.domain.PixRecebido;
import io.github.henriteixeiranetto.cobrancas.pagamento.domain.PixRecebidoRepository;
import io.github.henriteixeiranetto.cobrancas.pix.ChavePix;
import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Gravação do Pix recebido no PostgreSQL real, com a migração V3. Sem Docker, são pulados. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class PixRecebidoPersistenceIntegrationTest {

    private static final ChavePix CHAVE = ChavePix.de("fulano@example.com");
    private static final Instant AGORA = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    @Autowired
    private PixRecebidoRepository pixRecebidos;

    @Autowired
    private CobrancaRepository cobrancas;

    @Test
    void gravaELeOPixPeloEndToEndId() {
        PixRecebido pix = pixDe(novaCobranca(), "100.00", "Pedido 123");

        pixRecebidos.salvar(pix);

        assertThat(pixRecebidos.buscarPorEndToEndId(pix.endToEndId())).contains(pix);
    }

    @Test
    void naoSobrescreveUmEndToEndIdJaGravado() {
        Txid txid = novaCobranca();
        PixRecebido original = pixDe(txid, "100.00", null);
        pixRecebidos.salvar(original);
        var repetido = new PixRecebido(original.endToEndId(), txid, new BigDecimal("1.00"), CHAVE, AGORA, null);

        assertThatThrownBy(() -> pixRecebidos.salvar(repetido))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(pixRecebidos.buscarPorEndToEndId(original.endToEndId())).contains(original);
    }

    @Test
    void endToEndIdDesconhecidoNaoEncontraNada() {
        assertThat(pixRecebidos.buscarPorEndToEndId(novoEndToEndId())).isEmpty();
    }

    private Txid novaCobranca() {
        Txid txid = Txid.gerar();
        var dados = new DadosCobranca(3600, new BigDecimal("100.00"), CHAVE, null, null);
        cobrancas.salvar(Cobranca.criar(txid, dados, "pix.example.com/qr/v2/" + txid.valor(), "000201", AGORA));
        return txid;
    }

    private static PixRecebido pixDe(Txid txid, String valor, String infoPagador) {
        return new PixRecebido(novoEndToEndId(), txid, new BigDecimal(valor), CHAVE, AGORA, infoPagador);
    }

    // os testes dividem o mesmo banco, então cada Pix precisa de um endToEndId próprio
    private static EndToEndId novoEndToEndId() {
        String sufixo = "%011d".formatted(ThreadLocalRandom.current().nextLong(100_000_000_000L));
        return new EndToEndId("E12345678202612181200" + sufixo);
    }
}
