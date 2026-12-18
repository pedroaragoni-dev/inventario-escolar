-- Associa modelos aos seus carrinhos de referência.
CREATE TABLE modelo_carrinho (
                                 id_escola BIGINT NOT NULL,

                                 id_modelo BIGINT NOT NULL,

                                 id_carrinho BIGINT NOT NULL,

                                 CONSTRAINT pk_modelo_carrinho
                                     PRIMARY KEY (id_escola, id_modelo, id_carrinho),

                                 CONSTRAINT fk_modelo_carrinho_modelo
                                     FOREIGN KEY (id_escola, id_modelo)
                                         REFERENCES modelo(id_escola, id_modelo),

                                 CONSTRAINT fk_modelo_carrinho_carrinho
                                     FOREIGN KEY (id_escola, id_carrinho)
                                         REFERENCES carrinho(id_escola, id_carrinho)
);

-- Facilita a consulta dos modelos de cada carrinho.
CREATE INDEX idx_modelo_carrinho_carrinho
    ON modelo_carrinho (id_escola, id_carrinho);

-- Referência individual e opcional de armazenamento.
ALTER TABLE equipamento
    ADD COLUMN referencia_armazenamento VARCHAR(255);