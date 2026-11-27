package rotasegura.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Gerencia a conexão SQLite e cria as tabelas na primeira execução. */
public final class BancoDados {
    private static final String URL = "jdbc:sqlite:locadora_rota_segura.db";
    private BancoDados() { }

    public static Connection conectar() throws SQLException {
        Connection conexao = DriverManager.getConnection(URL);
        try (Statement st = conexao.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conexao;
    }

    public static void inicializar() {
        String[] comandos = {
            "CREATE TABLE IF NOT EXISTS clientes (cpf TEXT PRIMARY KEY, nome TEXT NOT NULL, telefone TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS veiculos (placa TEXT PRIMARY KEY, marca TEXT NOT NULL, modelo TEXT NOT NULL, ano INTEGER NOT NULL, cor TEXT NOT NULL, categoria TEXT NOT NULL CHECK(categoria IN ('POPULAR','SEDAN','SUV')), disponivel INTEGER NOT NULL DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS locacoes (id INTEGER PRIMARY KEY AUTOINCREMENT, cliente_cpf TEXT NOT NULL, veiculo_placa TEXT NOT NULL, data_inicio TEXT NOT NULL, data_fim TEXT NOT NULL, encerrada INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(cliente_cpf) REFERENCES clientes(cpf) ON UPDATE CASCADE ON DELETE RESTRICT, FOREIGN KEY(veiculo_placa) REFERENCES veiculos(placa) ON UPDATE CASCADE ON DELETE RESTRICT, CHECK(data_fim >= data_inicio))"
        };
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            for (String sql : comandos) st.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível inicializar o banco SQLite: " + e.getMessage(), e);
        }
    }
}
