-- Registra a data e hora da última entrada da máquina em manutenção.
-- NULL significa que ainda não há manutenção registrada.
ALTER TABLE maquinas
    ADD COLUMN IF NOT EXISTS ultima_manutencao_em TIMESTAMP WITHOUT TIME ZONE NULL;
