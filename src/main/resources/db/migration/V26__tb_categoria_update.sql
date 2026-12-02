INSERT INTO TB_CATEGORIA (NOME, SLUG, DESCRICAO) VALUES
    ('Casa e manutenção',  'casa-e-manutencao',  'Eletricistas, encanadores, pedreiros, pintores e pequenos reparos.'),
    ('Automotivo',         'automotivo',         'Mecânicos, eletricistas automotivos, funilaria e lavagem.'),
    ('Beleza e bem-estar', 'beleza-e-bem-estar', 'Manicures, cabeleireiros, maquiadores, massagistas e esteticistas.'),
    ('Limpeza',            'limpeza',            'Diaristas, faxina pós-obra, limpeza de estofados e vidros.'),
    ('Tecnologia',         'tecnologia',         'Manutenção de computadores e celulares, redes e suporte técnico.'),
    ('Aulas e educação',   'aulas-e-educacao',   'Professores particulares, reforço escolar, idiomas e música.')
ON CONFLICT DO NOTHING;
