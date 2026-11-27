package rotasegura.dao;

import rotasegura.modelo.Contrato;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocacaoDAO {
    public static class Registro {
        public final String cpf, placa; public final java.time.LocalDate inicio,fim; public final boolean encerrada;
        public Registro(String cpf,String placa,java.time.LocalDate inicio,java.time.LocalDate fim,boolean encerrada){this.cpf=cpf;this.placa=placa;this.inicio=inicio;this.fim=fim;this.encerrada=encerrada;}
    }
    public void inserir(Contrato contrato) {
        String sql="INSERT INTO locacoes(cliente_cpf,veiculo_placa,data_inicio,data_fim,encerrada) VALUES(?,?,?,?,0)";
        try(Connection c=BancoDados.conectar()) {
            c.setAutoCommit(false);
            try(PreparedStatement ps=c.prepareStatement(sql);PreparedStatement pv=c.prepareStatement("UPDATE veiculos SET disponivel=0 WHERE placa=? AND disponivel=1")) {
                ps.setString(1,contrato.getClienteResponsavel().getCpf());ps.setString(2,contrato.getVeiculoAlugado().getPlaca());ps.setString(3,contrato.getDataInicio().toString());ps.setString(4,contrato.getDataFim().toString());ps.executeUpdate();
                pv.setString(1,contrato.getVeiculoAlugado().getPlaca());if(pv.executeUpdate()!=1)throw new SQLException("O veículo não está disponível no banco de dados.");
                c.commit();
            } catch(SQLException e){c.rollback();throw e;}
        } catch(SQLException e){throw new IllegalStateException("Erro ao registrar locação: "+e.getMessage(),e);}
    }
    public void encerrar(Contrato contrato) {
        try(Connection c=BancoDados.conectar()) {
            c.setAutoCommit(false);
            try(PreparedStatement pl=c.prepareStatement("UPDATE locacoes SET encerrada=1 WHERE cliente_cpf=? AND veiculo_placa=? AND data_inicio=? AND data_fim=? AND encerrada=0");PreparedStatement pv=c.prepareStatement("UPDATE veiculos SET disponivel=1 WHERE placa=?")) {
                pl.setString(1,contrato.getClienteResponsavel().getCpf());pl.setString(2,contrato.getVeiculoAlugado().getPlaca());pl.setString(3,contrato.getDataInicio().toString());pl.setString(4,contrato.getDataFim().toString());
                if(pl.executeUpdate()!=1)throw new SQLException("Não foi possível localizar a locação aberta no banco.");
                pv.setString(1,contrato.getVeiculoAlugado().getPlaca());pv.executeUpdate();c.commit();
            } catch(SQLException e){c.rollback();throw e;}
        } catch(SQLException e){throw new IllegalStateException("Erro ao encerrar locação: "+e.getMessage(),e);}
    }
    public List<Registro> listarTodos() {
        List<Registro> lista=new ArrayList<>();String sql="SELECT cliente_cpf,veiculo_placa,data_inicio,data_fim,encerrada FROM locacoes ORDER BY id";
        try(Connection c=BancoDados.conectar();Statement st=c.createStatement();ResultSet rs=st.executeQuery(sql)) {
            while(rs.next())lista.add(new Registro(rs.getString(1),rs.getString(2),java.time.LocalDate.parse(rs.getString(3)),java.time.LocalDate.parse(rs.getString(4)),rs.getInt(5)==1));
        } catch(SQLException e){throw new IllegalStateException("Erro ao carregar locações: "+e.getMessage(),e);}return lista;
    }
}
