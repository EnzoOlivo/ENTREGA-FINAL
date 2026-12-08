CREATE DATABASE IF NOT EXISTS veterinaria;
USE veterinaria;

CREATE TABLE CLIENTE (
    id_cliente INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    telefone VARCHAR(13) NOT NULL,
    email VARCHAR(100) NOT NULL,
    endereco VARCHAR(200)
);

CREATE TABLE PET (
    id_pet INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raca VARCHAR(50),
    data_nascimento DATE,
    idade_estimada INT NOT NULL,
    unidade_idade VARCHAR(10) NOT NULL,
    sexo VARCHAR(10) NOT NULL,
    peso_estimado DOUBLE NOT NULL,
    id_cliente INT NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES CLIENTE(id_cliente)
);

CREATE TABLE VETERINARIO (
    id_veterinario INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    crmv VARCHAR(20) NOT NULL,
    telefone VARCHAR(13) NOT NULL,
    especialidade VARCHAR(100)
);

CREATE TABLE SERVICO (
    id_servico INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    valor DOUBLE NOT NULL
);

CREATE TABLE CONSULTA (
    id_consulta INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    data DATE NOT NULL,
    horario TIME NOT NULL,
    motivo VARCHAR(200),
    observacoes TEXT,
    diagnostico TEXT,
    prescricao TEXT,
    status VARCHAR(20) NOT NULL,
    id_pet INT NOT NULL,
    id_veterinario INT NOT NULL,
    FOREIGN KEY (id_pet) REFERENCES PET(id_pet),
    FOREIGN KEY (id_veterinario) REFERENCES VETERINARIO(id_veterinario)
);

CREATE TABLE PRODUTO (
    id_produto INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT,
    categoria VARCHAR(50),
    valor DOUBLE NOT NULL,
    quantidade_estoque INT NOT NULL DEFAULT 0
);

CREATE TABLE MOVIMENTACAO_ESTOQUE (
    id_movimentacao INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(10) NOT NULL,
    quantidade INT NOT NULL,
    data DATE NOT NULL,
    descricao VARCHAR(200),
    id_produto INT NOT NULL,
    FOREIGN KEY (id_produto) REFERENCES PRODUTO(id_produto)
);

-- DADOS INICIAIS (ENTREGA 4)
INSERT INTO CLIENTE (nome, cpf, telefone, email, endereco) VALUES
('Maria Oliveira', '12345678900', '45999998888', 'maria@email.com', 'Rua Paraná, 100'),
('João Silva', '11122233344', '45988887777', 'joao@email.com', 'Av. Brasil, 500');

INSERT INTO VETERINARIO (nome, cpf, crmv, telefone, especialidade) VALUES
('Dr. Carlos Souza', '98765432111', 'CRMV-PR 4321', '45977776666', 'Clínica Geral'),
('Dra. Ana Costa', '55566677788', 'CRMV-PR 1234', '45966665555', 'Cirurgia');

INSERT INTO SERVICO (nome, descricao, valor) VALUES
('Tosa', 'Tosa higiênica para animais', 40.00),
('Banho Completo', 'Banho com shampoo hipoalergênico', 60.00);

INSERT INTO PRODUTO (nome, descricao, categoria, valor, quantidade_estoque) VALUES
('Ração Premium', 'Saco 10kg para cães adultos', 'Alimentação', 150.00, 20),
('Vacina V10', 'Dose importada para cães', 'Vacinas', 120.00, 15);

INSERT INTO PET (nome, especie, raca, data_nascimento, idade_estimada, unidade_idade, sexo, peso_estimado, id_cliente) VALUES
('Thor', 'Cachorro', 'Labrador', '2021-03-15', 5, 'anos', 'M', 28.5, 1),
('Mia', 'Gato', 'Siamês', '2023-07-10', 3, 'anos', 'F', 4.2, 2);

INSERT INTO CONSULTA (data, horario, motivo, observacoes, diagnostico, prescricao, status, id_pet, id_veterinario) VALUES
('2026-11-27', '14:00:00', 'Consulta de rotina', 'Animal tranquilo', 'Saudável', 'Manter vacinação em dia', 'Concluída', 1, 1),
('2026-11-28', '10:30:00', 'Falta de apetite', 'Leve desidratação', 'Gastrite leve', 'Dieta leve e protetor gástrico', 'Agendada', 2, 2);

INSERT INTO MOVIMENTACAO_ESTOQUE (tipo, quantidade, data, descricao, id_produto) VALUES
('ENTRADA', 10, '2026-11-27', 'Reposição de fornecedor', 1),
('SAIDA', 2, '2026-11-27', 'Uso interno na clínica', 2);