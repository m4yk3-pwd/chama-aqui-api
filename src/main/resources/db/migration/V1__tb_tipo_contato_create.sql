CREATE TABLE TB_TIPO_CONTATO (
    PK_TIPO_CONTATO UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    CODIGO          TEXT      NOT NULL,
    NOME            TEXT      NOT NULL,
    ICONE           TEXT,
    ATIVO           BOOLEAN   NOT NULL DEFAULT TRUE,
    CREATED_AT      TIMESTAMP NOT NULL DEFAULT now(),
    UPDATED_AT      TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT UK_TIPO_CONTATO_CODIGO UNIQUE (CODIGO)
);

INSERT INTO TB_TIPO_CONTATO (CODIGO, NOME) VALUES
    ('WHATSAPP', 'WhatsApp'),
    ('TELEFONE', 'Telefone'),
    ('EMAIL', 'E-mail'),
    ('INSTAGRAM', 'Instagram'),
    ('SITE', 'Site'),
    ('OUTRO', 'Outro');
