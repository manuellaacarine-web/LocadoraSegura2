package rotasegura.dao;

import rotasegura.modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public void inserir(Cliente c) {
        String sql = "INSERT INTO clientes(nome, cpf, telefone) VALUES(?,?,?)";
        try (Connection con = BancoDados.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,c.getNome()); ps.setString(2,c.getCpf()); ps.setString(3,c.getTelefone()); ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException("Erro ao cadastrar cliente: " + e.getMessage(),e); }
    }
    public void atualizar(String cpfOriginal, Cliente c) {
        String sql = "UPDATE clientes SET nome=?, cpf=?, telefone=? WHERE cpf=?";
        try (Connection con = BancoDados.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,c.getNome()); ps.setString(2,c.getCpf()); ps.setString(3,c.getTelefone()); ps.setString(4,cpfOriginal);
            if(ps.executeUpdate()==0) throw new IllegalArgumentException("Cliente não encontrado.");
        } catch (SQLException e) { throw new IllegalStateException("Erro ao atualizar cliente: " + e.getMessage(),e); }
    }
    public void excluir(String cpf) {
        try (Connection con=BancoDados.conectar(); PreparedStatement ps=con.prepareStatement("DELETE FROM clientes WHERE cpf=?")) {
            ps.setString(1,cpf); if(ps.executeUpdate()==0) throw new IllegalArgumentException("Cliente não encontrado.");
        } catch(SQLException e) { throw new IllegalStateException("Não foi possível excluir o cliente. Verifique se ele possui locações no histórico. " + e.getMessage(),e); }
    }
    public Cliente buscar(String cpf) {
        try(Connection con=BancoDados.conectar(); PreparedStatement ps=con.prepareStatement("SELECT * FROM clientes WHERE cpf=?")) {
            ps.setString(1,cpf); try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return mapear(rs); }
            throw new IllegalArgumentException("Cliente não encontrado: " + cpf);
        } catch(SQLException e){throw new IllegalStateException("Erro ao buscar cliente: "+e.getMessage(),e);}
    }
    public List<Cliente> listar() {
        List<Cliente> lista=new ArrayList<>();
        try(Connection con=BancoDados.conectar(); Statement st=con.createStatement(); ResultSet rs=st.executeQuery("SELECT * FROM clientes ORDER BY nome")) { while(rs.next()) lista.add(mapear(rs)); }
        catch(SQLException e){throw new IllegalStateException("Erro ao listar clientes: "+e.getMessage(),e);} return lista;
    }
    private Cliente mapear(ResultSet rs)throws SQLException{return new Cliente(rs.getString("nome"),rs.getString("cpf"),rs.getString("telefone"));}
}
