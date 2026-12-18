package io.github.henriteixeiranetto.cobrancas.pagamento.adapter.out.persistence;

import io.github.henriteixeiranetto.cobrancas.cobranca.domain.Txid;
import io.github.henriteixeiranetto.cobrancas.pagamento.domain.PixRecebido;
import io.github.henriteixeiranetto.cobrancas.pix.ChavePix;
import io.github.henriteixeiranetto.cobrancas.pix.EndToEndId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

/** Mapeamento JPA da tabela pix_recebido. */
@Entity
@Table(name = "pix_recebido")
public class PixRecebidoEntity implements Persistable<String> {

    @Id
    private String endToEndId;
    private String txid;
    private BigDecimal valor;
    private String chave;
    private Instant horario;
    private String infoPagador;

    // Com id preenchido e sem @Version, o save() do Spring Data acharia que a entidade já existe e
    // faria merge: um endToEndId repetido viraria UPDATE em vez de erro.
    @Transient
    private boolean nova = true;

    protected PixRecebidoEntity() {
        // exigido pelo JPA
    }

    static PixRecebidoEntity de(PixRecebido pix) {
        var entidade = new PixRecebidoEntity();
        entidade.endToEndId = pix.endToEndId().valor();
        entidade.txid = pix.txid().valor();
        entidade.valor = pix.valor();
        entidade.chave = pix.chave().valor();
        entidade.horario = pix.horario();
        entidade.infoPagador = pix.infoPagador();
        return entidade;
    }

    PixRecebido paraDominio() {
        return new PixRecebido(new EndToEndId(endToEndId), new Txid(txid), valor, ChavePix.de(chave),
                horario, infoPagador);
    }

    @Override
    public String getId() {
        return endToEndId;
    }

    @Override
    public boolean isNew() {
        return nova;
    }

    @PostLoad
    @PostPersist
    void marcarComoGravada() {
        nova = false;
    }
}
