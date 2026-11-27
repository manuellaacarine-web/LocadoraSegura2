-- Esquema do banco de dados Locadora Rota Segura (SQLite)
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS clientes (
    cpf TEXT PRIMARY KEY,
    nome TEXT NOT NULL,
    telefone TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS veiculos (
    placa TEXT PRIMARY KEY,
    marca TEXT NOT NULL,
    modelo TEXT NOT NULL,
    ano INTEGER NOT NULL,
    cor TEXT NOT NULL,
    categoria TEXT NOT NULL CHECK(categoria IN ('POPULAR','SEDAN','SUV')),
    disponivel INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS locacoes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_cpf TEXT NOT NULL,
    veiculo_placa TEXT NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT NOT NULL,
    encerrada INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY(cliente_cpf) REFERENCES clientes(cpf) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY(veiculo_placa) REFERENCES veiculos(placa) ON UPDATE CASCADE ON DELETE RESTRICT,
    CHECK(data_fim >= data_inicio)
);
