-- Pix recebido (recurso /pix da API Pix)
CREATE TABLE pix_recebido (
    end_to_end_id VARCHAR(32)    NOT NULL,
    txid          VARCHAR(35)    NOT NULL,
    valor         NUMERIC(12, 2) NOT NULL,
    chave         VARCHAR(77)    NOT NULL,
    horario       TIMESTAMPTZ    NOT NULL,
    info_pagador  VARCHAR(140),

    -- um registro por endToEndId: é o que impede processar o mesmo Pix duas vezes
    CONSTRAINT pk_pix_recebido PRIMARY KEY (end_to_end_id),
    CONSTRAINT fk_pix_recebido_cobranca FOREIGN KEY (txid) REFERENCES cobranca (txid),
    CONSTRAINT ck_pix_recebido_valor_positivo CHECK (valor > 0)
);

-- O GET /pix filtra pelo período do horário e, opcionalmente, pelo txid
CREATE INDEX idx_pix_recebido_horario ON pix_recebido (horario);
CREATE INDEX idx_pix_recebido_txid ON pix_recebido (txid);
