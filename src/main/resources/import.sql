INSERT INTO marca (id, nome) VALUES
	(1, 'Petzl'),
	(2, 'Black Diamond'),
	(3, 'Kong'),
	(4, 'Camp');

INSERT INTO fornecedor (id, nome, cnpj, telefone) VALUES
	(1, 'Montanha Segura', '12.345.678/0001-90', '(11) 3333-1000'),
	(2, 'Vertical Equipamentos', '23.456.789/0001-01', '(21) 3333-2000'),
	(3, 'Trilha Alta', '34.567.890/0001-12', '(31) 3333-3000');

INSERT INTO norma (id, codigo) VALUES
	(1, 'EN 12275'),
	(2, 'UIAA 121');

INSERT INTO componente (id, nome, carga_ruptura, prazo_de_validade, peso, preco) VALUES
    (1, 'D assimetrico', 25000, 10, 0.045, 89.90),
    (2, 'Oval', 24000, 10, 0.062, 74.90),
    (3, 'HMS pera', 25000, 10, 0.085, 119.90),

    (4, 'Rosca', 25000, 10, 0.048, 99.90),
    (5, 'Automatica de 2 movimentos', 24000, 10, 0.064, 79.90),
    (6, 'Automatica de 3 movimentos', 25000, 10, 0.088, 129.90),

    (7, 'Curvo', 23000, 10, 0.052, 69.90),
    (8, 'Reto', 22000, 10, 0.068, 59.90),
    (9, 'Wire', 23000, 10, 0.092, 89.90);

INSERT INTO formato (id, geometria) VALUES
	(1, 'D assimetrico'),
	(2, 'Oval'),
	(3, 'Pera');

INSERT INTO travaseguranca (id, numero_passos) VALUES
	(4, 1),
	(5, 2),
	(6, 3);

INSERT INTO gatilho (id, espessura_gatilho, tipo_abertura) VALUES
	(7, 10.0, 'Rosca'),
	(8, 10.0, 'Reto'),
	(9, 8.0, 'Arame');

INSERT INTO mosquetao (id, nome, preco, formato, travaseguranca, gatilho, marca, norma, fornecedor, material, modalidade) VALUES
	(1, 'Petzl Spirit Screw-Lock', 259.70, 1, 4, 7, 1, 1, 1, 1, 2),
	(2, 'Petzl AmD Triact-Lock', 279.70, 1, 6, 8, 1, 1, 1, 1, 1),
	(3, 'Black Diamond RockLock', 259.70, 3, 5, 8, 2, 2, 2, 1, 3),
	(4, 'Black Diamond Oval Screwgate', 234.70, 2, 4, 8, 2, 1, 2, 2, 1),
	(5, 'Kong HMS Classic', 269.70, 3, 5, 7, 3, 2, 3, 2, 3),
	(6, 'Camp Orbit Wire', 279.70, 1, 4, 9, 4, 1, 3, 1, 2);

INSERT INTO usuario (id, login, senha, nome, cpf, email, versao, versao_conta, dataCriacao, dataAtualizacao) VALUES
	(1, 'admin', '{bcrypt}$2a$12$Nmx79sE.77TI4a7YxDt4VOXLkbZzUcBw6jikhqcMEleL/ry8HioBa', 'Administrador', '00000000000', 'admin@montanhismo.test', 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO usuario_perfil (usuario_id, perfil) VALUES
	(1, 3);

ALTER TABLE marca ALTER COLUMN id RESTART WITH 5;
ALTER TABLE fornecedor ALTER COLUMN id RESTART WITH 4;
ALTER TABLE norma ALTER COLUMN id RESTART WITH 3;
ALTER TABLE componente ALTER COLUMN id RESTART WITH 10;
ALTER TABLE mosquetao ALTER COLUMN id RESTART WITH 7;
ALTER TABLE usuario ALTER COLUMN id RESTART WITH 2;
