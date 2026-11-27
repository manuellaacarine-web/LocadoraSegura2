package rotasegura.servico;

import rotasegura.dao.*;
import rotasegura.documentos.Recibo;
import rotasegura.modelo.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Camada de regras de negócio: coordena os modelos e os objetos de acesso a dados. */
public class SistemaLocacao {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private final List<Veiculo> frota = new ArrayList<>();
    private final List<Cliente> cadastroClientes = new ArrayList<>();
    private final List<Contrato> historicoLocacoes = new ArrayList<>();

    public SistemaLocacao() {
        BancoDados.inicializar();
        cadastroClientes.addAll(clienteDAO.listar());
        frota.addAll(veiculoDAO.listar());
        // Reconstrói o estado de disponibilidade aplicando o histórico em ordem.
        for (LocacaoDAO.Registro r : locacaoDAO.listarTodos()) {
            Cliente cliente = buscarClientePorCpf(r.cpf);
            Veiculo veiculo = buscarVeiculoPorPlaca(r.placa);
            Contrato contrato = new Contrato(cliente, veiculo, r.inicio, r.fim);
            if (r.encerrada) contrato.encerrarLocacao();
            historicoLocacoes.add(contrato);
        }
    }

    public void cadastrarVeiculo(Veiculo v) {
        if(v==null)throw new IllegalArgumentException("Veículo não informado.");
        veiculoDAO.inserir(v); frota.add(v);
    }
    public void cadastroCliente(Cliente c) {
        if(c==null)throw new IllegalArgumentException("Cliente não informado.");
        clienteDAO.inserir(c); cadastroClientes.add(c);
    }
    public void registrarLocacao(Contrato c) {
        if(c==null)throw new IllegalArgumentException("Locação não informada.");
        try { locacaoDAO.inserir(c); historicoLocacoes.add(c); }
        catch(RuntimeException e){ try{c.getVeiculoAlugado().devolver();}catch(Exception ignored){} throw e; }
    }
    public Recibo fecharLocacao(Contrato c) {
        if(c==null)throw new IllegalArgumentException("Contrato não informado.");
        locacaoDAO.encerrar(c); c.encerrarLocacao(); return new Recibo(c);
    }
    public List<Veiculo> listarVeiculos(){return Collections.unmodifiableList(frota);}
    public List<Cliente> listarClientes(){return Collections.unmodifiableList(cadastroClientes);}
    public List<Contrato> listarLocacoesAbertas(){List<Contrato> l=new ArrayList<>();for(Contrato c:historicoLocacoes)if(!c.isEncerrada())l.add(c);return l;}
    public Veiculo buscarVeiculoPorPlaca(String placa){for(Veiculo v:frota)if(v.getPlaca().equalsIgnoreCase(placa))return v;throw new IllegalArgumentException("Veículo não encontrado: "+placa);}
    public Cliente buscarClientePorCpf(String cpf){for(Cliente c:cadastroClientes)if(c.getCpf().equalsIgnoreCase(cpf))return c;throw new IllegalArgumentException("Cliente não encontrado: "+cpf);}
    public List<Contrato> listarHistoricoLocacoes(){return Collections.unmodifiableList(historicoLocacoes);}
    public void atualizarCliente(String cpfOriginal,Cliente atualizado){
        if(atualizado==null)throw new IllegalArgumentException("Cliente não informado.");
        Cliente atual=buscarClientePorCpf(cpfOriginal);
        for(Cliente c:cadastroClientes)if(!c.getCpf().equalsIgnoreCase(cpfOriginal)&&c.getCpf().equalsIgnoreCase(atualizado.getCpf()))throw new IllegalArgumentException("Já existe outro cliente com esse CPF.");
        boolean possuiHistorico=false;
        for(Contrato contrato:historicoLocacoes)if(contrato.getClienteResponsavel()==atual){possuiHistorico=true;break;}
        if(possuiHistorico&&!cpfOriginal.equalsIgnoreCase(atualizado.getCpf()))throw new IllegalStateException("Não é possível alterar o CPF de um cliente que possui locações no histórico.");
        clienteDAO.atualizar(cpfOriginal,atualizado);
        // Atualiza o próprio objeto para manter as referências dos contratos históricos.
        atual.setNome(atualizado.getNome()); atual.setCpf(atualizado.getCpf()); atual.setTelefone(atualizado.getTelefone());
    }
    private int indiceCliente(String cpf){for(int i=0;i<cadastroClientes.size();i++)if(cadastroClientes.get(i).getCpf().equalsIgnoreCase(cpf))return i;throw new IllegalArgumentException("Cliente não encontrado.");}
    public void excluirCliente(String cpf){for(Contrato c:historicoLocacoes)if(c.getClienteResponsavel().getCpf().equalsIgnoreCase(cpf))throw new IllegalStateException("Não é possível excluir cliente que possui locações no histórico.");clienteDAO.excluir(cpf);cadastroClientes.removeIf(c->c.getCpf().equalsIgnoreCase(cpf));}
    public void atualizarVeiculo(String placaOriginal,Veiculo atualizado){
        if(atualizado==null)throw new IllegalArgumentException("Veículo não informado.");Veiculo atual=buscarVeiculoPorPlaca(placaOriginal);
        if(!atual.isDisponivel())throw new IllegalStateException("Não é possível editar veículo locado.");
        for(Veiculo v:frota)if(!v.getPlaca().equalsIgnoreCase(placaOriginal)&&v.getPlaca().equalsIgnoreCase(atualizado.getPlaca()))throw new IllegalArgumentException("Já existe veículo com essa placa.");
        for(Contrato c:historicoLocacoes)if(c.getVeiculoAlugado().getPlaca().equalsIgnoreCase(placaOriginal))throw new IllegalStateException("Não edite um veículo que já possui locações no histórico.");
        veiculoDAO.atualizar(placaOriginal,atualizado);frota.set(frota.indexOf(atual),atualizado);
    }
    public void excluirVeiculo(String placa){for(Contrato c:historicoLocacoes)if(c.getVeiculoAlugado().getPlaca().equalsIgnoreCase(placa))throw new IllegalStateException("Não é possível excluir veículo que possui locações no histórico.");veiculoDAO.excluir(placa);frota.removeIf(v->v.getPlaca().equalsIgnoreCase(placa));}
}
