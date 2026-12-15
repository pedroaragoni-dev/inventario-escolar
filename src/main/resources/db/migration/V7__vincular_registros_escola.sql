-- Flyway executa esta migration em uma transação no PostgreSQL.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM escola WHERE codigo = 'DORIVAL') THEN
        RAISE EXCEPTION 'Escola DORIVAL ausente';
    END IF;
END $$;

ALTER TABLE categoria ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE categoria SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE categoria ALTER COLUMN id_escola SET NOT NULL;

ALTER TABLE fabricante ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE fabricante SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE fabricante ALTER COLUMN id_escola SET NOT NULL;

ALTER TABLE localizacao ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE localizacao SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE localizacao ALTER COLUMN id_escola SET NOT NULL;

ALTER TABLE modelo ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE modelo SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE modelo ALTER COLUMN id_escola SET NOT NULL;

ALTER TABLE equipamento ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE equipamento SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE equipamento ALTER COLUMN id_escola SET NOT NULL;

ALTER TABLE movimentacao_equipamento ADD COLUMN id_escola BIGINT REFERENCES escola(id_escola);
UPDATE movimentacao_equipamento SET id_escola = (SELECT id_escola FROM escola WHERE codigo = 'DORIVAL');
ALTER TABLE movimentacao_equipamento ALTER COLUMN id_escola SET NOT NULL;

-- Unicidade dentro da escola. Os IDs continuam globais.
ALTER TABLE categoria DROP CONSTRAINT categoria_nome_key,
    ADD UNIQUE (id_escola, nome);
ALTER TABLE fabricante DROP CONSTRAINT fabricante_nome_key,
    ADD UNIQUE (id_escola, nome);
ALTER TABLE localizacao DROP CONSTRAINT localizacao_codigo_key,
    ADD UNIQUE (id_escola, codigo);
ALTER TABLE equipamento DROP CONSTRAINT equipamento_numero_serie_key,
    ADD UNIQUE (id_escola, numero_serie);
ALTER TABLE equipamento DROP CONSTRAINT equipamento_identificador_interno_key,
    ADD UNIQUE (id_escola, identificador_interno);
-- A unicidade de modelo já inclui os IDs globais do fabricante e da categoria.

-- Impede vínculos entre registros de escolas diferentes.
ALTER TABLE categoria ADD UNIQUE (id_escola, id_categoria);
ALTER TABLE fabricante ADD UNIQUE (id_escola, id_fabricante);
ALTER TABLE localizacao ADD UNIQUE (id_escola, id_localizacao);
ALTER TABLE modelo ADD UNIQUE (id_escola, id_modelo);
ALTER TABLE equipamento ADD UNIQUE (id_escola, id_equipamento);

ALTER TABLE modelo ADD FOREIGN KEY (id_escola, id_fabricante)
    REFERENCES fabricante (id_escola, id_fabricante);
ALTER TABLE modelo ADD FOREIGN KEY (id_escola, id_categoria)
    REFERENCES categoria (id_escola, id_categoria);
ALTER TABLE equipamento ADD FOREIGN KEY (id_escola, id_modelo)
    REFERENCES modelo (id_escola, id_modelo);
ALTER TABLE equipamento ADD FOREIGN KEY (id_escola, id_localizacao)
    REFERENCES localizacao (id_escola, id_localizacao);
ALTER TABLE movimentacao_equipamento ADD FOREIGN KEY (id_escola, id_equipamento)
    REFERENCES equipamento (id_escola, id_equipamento);
ALTER TABLE movimentacao_equipamento ADD FOREIGN KEY (id_escola, id_localizacao_origem)
    REFERENCES localizacao (id_escola, id_localizacao);
ALTER TABLE movimentacao_equipamento ADD FOREIGN KEY (id_escola, id_localizacao_destino)
    REFERENCES localizacao (id_escola, id_localizacao);

-- Cada escola tem seu próprio contador, atualizado atomicamente.
ALTER TABLE escola ADD COLUMN ultimo_codigo_equipamento BIGINT NOT NULL DEFAULT 0;
UPDATE escola SET ultimo_codigo_equipamento = GREATEST(
    COALESCE((SELECT MAX(substring(identificador_interno FROM 4)::bigint)
              FROM equipamento WHERE identificador_interno ~ '^EQ-[0-9]+$'), 0),
    (SELECT CASE WHEN is_called THEN last_value ELSE 0 END FROM equipamento_codigo_seq)
) WHERE codigo = 'DORIVAL';

CREATE FUNCTION proximo_codigo_equipamento(escola_id BIGINT)
RETURNS BIGINT LANGUAGE sql VOLATILE AS $$
    UPDATE escola
    SET ultimo_codigo_equipamento = ultimo_codigo_equipamento + 1
    WHERE id_escola = escola_id
    RETURNING ultimo_codigo_equipamento;
$$;
