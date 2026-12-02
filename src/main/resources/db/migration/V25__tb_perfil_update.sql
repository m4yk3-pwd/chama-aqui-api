INSERT INTO TB_PERFIL (CODIGO, NOME, DESCRICAO, AUTOATRIBUIVEL) VALUES
    ('CLIENTE',       'Cliente',       'Procura e contrata serviços.',             TRUE),
    ('PRESTADOR',     'Prestador',     'Oferece serviços e gerencia seu perfil.',  TRUE),
    ('ADMINISTRADOR', 'Administrador', 'Gerencia usuários, categorias e conteúdo.', FALSE)
ON CONFLICT (CODIGO) DO NOTHING;
