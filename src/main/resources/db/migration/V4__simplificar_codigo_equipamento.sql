-- Remove os zeros à esquerda dos códigos no padrão EQ-numero.
-- Exemplo: EQ-000001 passa a ser EQ-1.
UPDATE equipamento
SET identificador_interno =
        'EQ-' || CAST(
                CAST(SUBSTRING(identificador_interno FROM 4) AS BIGINT)
            AS VARCHAR
                 )
WHERE identificador_interno ~ '^EQ-[0-9]+$';