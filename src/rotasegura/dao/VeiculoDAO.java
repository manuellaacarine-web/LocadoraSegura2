package rotasegura.dao;

import rotasegura.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VeiculoDAO {
    public void inserir(Veiculo v) {
        String sql="INSERT INTO veiculos(placa,marca,modelo,ano,cor,categoria,disponivel) VALUES(?,?,?,?,?,?,?)";
        try(Connection c=BancoDados.conectar();PreparedStatement ps=c.prepareStatement(sql)) { preencher(ps,v); ps.setInt(7,v.isDisponivel()?1:0); ps.executeUpdate(); }
        catch(SQLException e){throw new IllegalStateException("Erro ao cadastrar veículo: "+e.getMessage(),e);}
    }
    public void atualizar(String placaOriginal,Veiculo v) {
        String sql="UPDATE veiculos SET placa=?,marca=?,modelo=?,ano=?,cor=?,categoria=? WHERE placa=?";
        try(Connection c=BancoDados.conectar();PreparedStatement ps=c.prepareStatement(sql)) { preencher(ps,v); ps.setString(7,placaOriginal); if(ps.executeUpdate()==0)throw new IllegalArgumentException("Veículo não encontrado."); }
        catch(SQLException e){throw new IllegalStateException("Erro ao atualizar veículo: "+e.getMessage(),e);}
    }
    private void preencher(PreparedStatement ps,Veiculo v)throws SQLException {
        ps.setString(1,v.getPlaca()); ps.setString(2,v.getMarca()); ps.setString(3,v.getModelo()); ps.setInt(4,v.getAno()); ps.setString(5,v.getCor());
        ps.setString(6,v instanceof Sedan?"SEDAN":v instanceof Suv?"SUV":"POPULAR");
    }
    public void excluir(String placa) {
        try(Connection c=BancoDados.conectar();PreparedStatement ps=c.prepareStatement("DELETE FROM veiculos WHERE placa=?")){ps.setString(1,placa);if(ps.executeUpdate()==0)throw new IllegalArgumentException("Veículo não encontrado.");}
        catch(SQLException e){throw new IllegalStateException("Não foi possível excluir o veículo. Verifique se ele possui locações no histórico. "+e.getMessage(),e);}
    }
    public void atualizarDisponibilidade(String placa,boolean disponivel)throws SQLException {
        try(Connection c=BancoDados.conectar();PreparedStatement ps=c.prepareStatement("UPDATE veiculos SET disponivel=? WHERE placa=?")){ps.setInt(1,disponivel?1:0);ps.setString(2,placa);ps.executeUpdate();}
    }
    public Veiculo buscar(String placa) {
        try(Connection c=BancoDados.conectar();PreparedStatement ps=c.prepareStatement("SELECT * FROM veiculos WHERE placa=?")){ps.setString(1,placa);try(ResultSet rs=ps.executeQuery()){if(rs.next())return mapear(rs);}}
        catch(SQLException e){throw new IllegalStateException("Erro ao buscar veículo: "+e.getMessage(),e);} throw new IllegalArgumentException("Veículo não encontrado: "+placa);
    }
    public List<Veiculo> listar() {
        List<Veiculo> lista=new ArrayList<>();
        try(Connection c=BancoDados.conectar();Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT * FROM veiculos ORDER BY modelo")){while(rs.next())lista.add(mapear(rs));}
        catch(SQLException e){throw new IllegalStateException("Erro ao listar veículos: "+e.getMessage(),e);} return lista;
    }
    private Veiculo mapear(ResultSet rs)throws SQLException {
        String marca=rs.getString("marca"),modelo=rs.getString("modelo"),cor=rs.getString("cor"),placa=rs.getString("placa");int ano=rs.getInt("ano");String cat=rs.getString("categoria");
        Veiculo v; switch(cat){case "SEDAN":v=new Sedan(marca,modelo,ano,cor,placa);break;case "SUV":v=new Suv(marca,modelo,ano,cor,placa);break;default:v=new Popular(marca,modelo,ano,cor,placa);}
        // O estado final será reconstruído a partir do histórico de locações pelo serviço.
        return v;
    }
}
