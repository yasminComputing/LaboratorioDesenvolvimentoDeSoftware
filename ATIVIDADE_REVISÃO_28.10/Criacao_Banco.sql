CREATE DATABASE bd_produtos;
USE bd_produtos;

CREATE TABLE CATEGORIA(
	id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE PRODUTO(
	id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    preco DECIMAL(10,2) NOT NULL,
    quantidade INT DEFAULT 0,
    categoria_id INT,
    CONSTRAINT ck_prd_preco CHECK (preco > 0),
    CONSTRAINT ck_prod_quantidade CHECK (quantidade >= 0),
    FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

-- INSERÇÃO DE DADOS SOLICITADO PARA UMA IA
INSERT INTO CATEGORIA (nome) VALUES 
('Eletrônicos'),
('Móveis'),
('Roupas');

INSERT INTO PRODUTO (nome, preco, quantidade, categoria_id) VALUES 
('Celular', 1500.00, 10, 1),
('Televisão', 2500.00, 5, 1),
('Fone', 100.00, 30, 1),
('Mesa', 400.00, 4, 2),
('Cadeira', 150.00, 12, 2),
('Cama', 800.00, 3, 2),
('Camiseta', 50.00, 50, 3),
('Calça', 90.00, 40, 3),
('Casaco', 180.00, 15, 3),
('Meia', 15.00, 100, 3),
('Boné', 45.00, 20, 3),
('Bermuda', 65.00, 25, 3);

SELECT *
FROM CATEGORIA;

SELECT *
FROM PRODUTO;