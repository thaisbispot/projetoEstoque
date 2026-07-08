-- Script de inicialização do banco de dados
CREATE DATABASE IF NOT EXISTS estoque_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Garantir permissões remotas para o usuário (necessário dentro do Docker)
CREATE USER IF NOT EXISTS 'estoque_user'@'%' IDENTIFIED BY 'estoque123';
GRANT ALL PRIVILEGES ON estoque_db.* TO 'estoque_user'@'%';
FLUSH PRIVILEGES;

USE estoque_db;

-- Tabela de usuários do sistema
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    sobrenome VARCHAR(120) NOT NULL,
    matricula VARCHAR(50) UNIQUE NOT NULL,
    cpf VARCHAR(20) UNIQUE NOT NULL,
    sexo VARCHAR(30) NOT NULL,
    data_nascimento DATE NOT NULL,
    email VARCHAR(160) UNIQUE NOT NULL,
    telefone VARCHAR(30) NOT NULL,
    usuario VARCHAR(80) UNIQUE NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    funcao VARCHAR(100) NOT NULL,
    cep VARCHAR(20) NOT NULL,
    endereco VARCHAR(200) NOT NULL,
    cidade VARCHAR(120) NOT NULL,
    bairro VARCHAR(120) NOT NULL,
    estado VARCHAR(60) NOT NULL,
    numero VARCHAR(30) NOT NULL,
    complemento VARCHAR(120),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabela de categorias
CREATE TABLE IF NOT EXISTS categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de produtos
CREATE TABLE IF NOT EXISTS produtos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nome VARCHAR(200) NOT NULL,
    descricao TEXT,
    categoria_id BIGINT,
    prateleira VARCHAR(50) NOT NULL,
    quantidade_atual INT NOT NULL DEFAULT 0,
    quantidade_minima INT NOT NULL DEFAULT 5,
    quantidade_maxima INT NOT NULL DEFAULT 100,
    preco_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    unidade_medida VARCHAR(20) DEFAULT 'UN',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

-- Tabela de movimentações de estoque
CREATE TABLE IF NOT EXISTS movimentacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    produto_id BIGINT NOT NULL,
    tipo ENUM('ENTRADA', 'SAIDA') NOT NULL,
    quantidade INT NOT NULL,
    quantidade_antes INT NOT NULL,
    quantidade_depois INT NOT NULL,
    observacao VARCHAR(500),
    responsavel VARCHAR(100),
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

-- Dados iniciais - Categorias
INSERT INTO categorias (nome, descricao) VALUES
('Eletrônicos', 'Produtos eletrônicos e acessórios'),
('Escritório', 'Material de escritório e papelaria'),
('Limpeza', 'Produtos de higiene e limpeza'),
('Informática', 'Hardware e periféricos'),
('Alimentos', 'Alimentos não perecíveis');

-- Dados iniciais - Produtos
INSERT INTO produtos (codigo, nome, descricao, categoria_id, prateleira, quantidade_atual, quantidade_minima, quantidade_maxima, preco_unitario, unidade_medida) VALUES
('PROD001', 'Notebook Dell Inspiron', '15 polegadas, 8GB RAM, SSD 256GB', 1, 'A-01', 5, 2, 20, 3499.00, 'UN'),
('PROD002', 'Mouse Sem Fio Logitech', 'Mouse wireless com receptor USB', 1, 'A-02', 15, 5, 50, 89.90, 'UN'),
('PROD003', 'Teclado Mecânico', 'Switch Blue, ABNT2', 4, 'A-03', 3, 5, 30, 299.00, 'UN'),
('PROD004', 'Papel A4', 'Resma 500 folhas 75g/m²', 2, 'B-01', 80, 20, 200, 28.90, 'RS'),
('PROD005', 'Caneta Esferográfica Azul', 'Caixa com 50 unidades', 2, 'B-02', 12, 10, 100, 15.50, 'CX'),
('PROD006', 'Desinfetante 2L', 'Desinfetante multiuso fragância lavanda', 3, 'C-01', 2, 8, 50, 12.90, 'UN'),
('PROD007', 'Detergente 500ml', 'Detergente neutro concentrado', 3, 'C-02', 6, 10, 60, 4.50, 'UN'),
('PROD008', 'Cabo HDMI 2m', 'Cabo HDMI 2.0 4K 60Hz', 4, 'A-04', 20, 5, 40, 35.00, 'UN'),
('PROD009', 'Monitor 24"', 'Monitor Full HD IPS 75Hz', 1, 'A-05', 4, 2, 15, 899.00, 'UN'),
('PROD010', 'Grampeador', 'Grampeador 26/6 capacidade 30 folhas', 2, 'B-03', 7, 3, 20, 22.00, 'UN');

-- Movimentações iniciais de exemplo
INSERT INTO movimentacoes (produto_id, tipo, quantidade, quantidade_antes, quantidade_depois, observacao, responsavel) VALUES
(1, 'ENTRADA', 5, 0, 5, 'Estoque inicial', 'Sistema'),
(2, 'ENTRADA', 15, 0, 15, 'Estoque inicial', 'Sistema'),
(3, 'ENTRADA', 8, 0, 8, 'Estoque inicial', 'Sistema'),
(3, 'SAIDA', 5, 8, 3, 'Retirada para TI', 'João Silva'),
(4, 'ENTRADA', 100, 0, 100, 'Estoque inicial', 'Sistema'),
(4, 'SAIDA', 20, 100, 80, 'Uso interno', 'Maria Oliveira'),
(6, 'ENTRADA', 10, 0, 10, 'Estoque inicial', 'Sistema'),
(6, 'SAIDA', 8, 10, 2, 'Limpeza geral', 'Carlos Mendes');
