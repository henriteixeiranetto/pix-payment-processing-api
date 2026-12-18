package io.github.henriteixeiranetto.cobrancas.pagamento.adapter.out.persistence;

import io.github.henriteixeiranetto.cobrancas.pagamento.domain.PixRecebido;
import io.github.henriteixeiranetto.cobrancas.pagamento.domain.PixRecebidoRepository;
import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Implementação JPA do {@link PixRecebidoRepository}. */
@Repository
class PixRecebidoPersistenceAdapter implements PixRecebidoRepository {

    private final PixRecebidoJpaRepository jpa;

    PixRecebidoPersistenceAdapter(PixRecebidoJpaRepository jpa) {
        this.jpa = jpa;
    }

    // flush aqui para o endToEndId repetido falhar nesta chamada, e não só no commit
    @Override
    public void salvar(PixRecebido pix) {
        jpa.saveAndFlush(PixRecebidoEntity.de(pix));
    }

    @Override
    public Optional<PixRecebido> buscarPorEndToEndId(EndToEndId endToEndId) {
        return jpa.findById(endToEndId.valor()).map(PixRecebidoEntity::paraDominio);
    }
}
