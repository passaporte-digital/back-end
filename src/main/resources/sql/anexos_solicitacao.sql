CREATE TABLE IF NOT EXISTS anexos_solicitacao (
                                                  id             BIGSERIAL PRIMARY KEY,
                                                  solicitacao_id BIGINT       NOT NULL REFERENCES solicitacoes (id) ON DELETE CASCADE,
    url_arquivo    VARCHAR(500) NOT NULL,
    tamanho_bytes  BIGINT
    );

CREATE INDEX IF NOT EXISTS idx_anexos_solicitacao_solicitacao_id
    ON anexos_solicitacao (solicitacao_id);
