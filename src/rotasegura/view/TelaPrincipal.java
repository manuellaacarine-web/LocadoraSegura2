package rotasegura.view;

import rotasegura.documentos.RelatorioFechamento;
import rotasegura.modelo.*;
import rotasegura.servico.SistemaLocacao;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Interface Swing da Locadora Rota Segura. Nesta primeira versão os dados ficam em memória. */
public class TelaPrincipal extends JFrame {
    private final SistemaLocacao sistema = new SistemaLocacao();
    private final DefaultTableModel clientesModel = model("Nome", "CPF", "Telefone");
    private final DefaultTableModel veiculosModel = model("Categoria", "Marca", "Modelo", "Ano", "Cor", "Placa", "Status");
    private final DefaultTableModel locacoesModel = model("Cliente", "CPF", "Veículo", "Placa", "Início", "Fim", "Total", "Status");
    private final JTable clientesTable = new JTable(clientesModel);
    private final JTable veiculosTable = new JTable(veiculosModel);
    private final JTable locacoesTable = new JTable(locacoesModel);
    private final JLabel totalClientes = contador();
    private final JLabel totalVeiculos = contador();
    private final JLabel totalLocacoesAbertas = contador();

    public TelaPrincipal() {
        super("Rota Segura | Gestão de Locadora");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 251));
        setLayout(new BorderLayout());
        add(cabecalho(), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Visão geral", painelInicio());
        tabs.addTab("Clientes", painelClientes());
        tabs.addTab("Veículos", painelVeiculos());
        tabs.addTab("Locações e devoluções", painelLocacoes());
        add(tabs, BorderLayout.CENTER);
        atualizarTudo();
    }

    private JPanel cabecalho() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(31, 48, 74));
        p.setBorder(new EmptyBorder(18, 24, 18, 24));
        JLabel titulo = new JLabel("ROTA SEGURA");
        titulo.setForeground(Color.WHITE); titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel subtitulo = new JLabel("Sistema de gerenciamento de locação de veículos");
        subtitulo.setForeground(new Color(210, 220, 235));
        JPanel textos = new JPanel(new GridLayout(2,1)); textos.setOpaque(false);
        textos.add(titulo); textos.add(subtitulo); p.add(textos, BorderLayout.WEST);
        return p;
    }

    private JPanel painelInicio() {
        JPanel p = new JPanel(new BorderLayout(15,15)); p.setBorder(new EmptyBorder(25,25,25,25));
        p.setBackground(new Color(245,247,251));
        JLabel boasVindas = new JLabel("Bem-vindo(a) à Rota Segura");
        boasVindas.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel instrucao = new JLabel("Utilize as abas para gerenciar clientes, frota e contratos.");
        instrucao.setForeground(new Color(90,100,115));
        JPanel top = new JPanel(new GridLayout(2,1,4,4)); top.setOpaque(false); top.add(boasVindas); top.add(instrucao);
        JPanel cards = new JPanel(new GridLayout(1,3,15,15)); cards.setOpaque(false);
        cards.add(card("CLIENTES", totalClientes));
        cards.add(card("VEÍCULOS", totalVeiculos));
        cards.add(card("LOCAÇÕES ABERTAS", totalLocacoesAbertas));
        p.add(top,BorderLayout.NORTH); p.add(cards,BorderLayout.CENTER); return p;
    }
    private JLabel contador() {
        JLabel valor = new JLabel("0");
        valor.setFont(new Font("SansSerif", Font.BOLD, 30));
        valor.setForeground(new Color(31,48,74));
        return valor;
    }
    private JPanel card(String nome, JLabel valor) {
        JPanel p = new JPanel(new GridLayout(2,1,5,5)); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,230,238)),new EmptyBorder(18,18,18,18)));
        JLabel n = new JLabel(nome); n.setForeground(new Color(90,100,115));
        p.add(n); p.add(valor); return p;
    }

    private JPanel painelClientes() {
        JPanel p = painelBase(clientesTable);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(botao("Novo cliente", this::novoCliente)); b.add(botao("Editar selecionado", this::editarCliente)); b.add(botao("Excluir selecionado", this::excluirCliente)); b.add(botao("Atualizar", this::atualizarClientes));
        p.add(b,BorderLayout.NORTH); return p;
    }
    private JPanel painelVeiculos() {
        JPanel p = painelBase(veiculosTable); JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(botao("Novo veículo", this::novoVeiculo)); b.add(botao("Editar selecionado", this::editarVeiculo)); b.add(botao("Excluir selecionado", this::excluirVeiculo)); b.add(botao("Atualizar", this::atualizarVeiculos));
        p.add(b,BorderLayout.NORTH); return p;
    }
    private JPanel painelLocacoes() {
        JPanel p = painelBase(locacoesTable); JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(botao("Nova locação", this::novaLocacao)); b.add(botao("Fechar locação selecionada", this::fecharLocacao)); b.add(botao("Atualizar", this::atualizarLocacoes));
        p.add(b,BorderLayout.NORTH); return p;
    }
    private JPanel painelBase(JTable tabela) {
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBorder(new EmptyBorder(15,15,15,15));
        tabela.setRowHeight(27); tabela.setFillsViewportHeight(true); tabela.setAutoCreateRowSorter(true);
        p.add(new JScrollPane(tabela),BorderLayout.CENTER); return p;
    }
    private JButton botao(String texto, Runnable acao) {
        JButton b = new JButton(texto); b.setFocusPainted(false); b.setBackground(new Color(42,75,112)); b.setForeground(Color.WHITE); b.setBorder(new EmptyBorder(9,14,9,14));
        b.addActionListener(e -> executar(acao)); return b;
    }
    private void executar(Runnable acao) { try { acao.run(); } catch (Exception ex) { erro(ex.getMessage()==null?"Não foi possível concluir a operação.":ex.getMessage()); } }
    private void erro(String msg) { JOptionPane.showMessageDialog(this,msg,"Atenção",JOptionPane.WARNING_MESSAGE); }
    private void sucesso(String msg) { JOptionPane.showMessageDialog(this,msg,"Rota Segura",JOptionPane.INFORMATION_MESSAGE); }
    private static DefaultTableModel model(String... colunas) { return new DefaultTableModel(colunas,0) { public boolean isCellEditable(int r,int c){return false;} }; }

    private void novoCliente() { formularioCliente(null); }
    private void editarCliente() {
        int r=clientesTable.getSelectedRow(); if(r<0){erro("Selecione um cliente.");return;} String cpf=clientesModel.getValueAt(clientesTable.convertRowIndexToModel(r),1).toString();
        Cliente c=sistema.buscarClientePorCpf(cpf); formularioCliente(c);
    }
    private void formularioCliente(Cliente original) {
        JTextField nome=new JTextField(original==null?"":original.getNome()); JTextField cpf=new JTextField(original==null?"":original.getCpf()); JTextField tel=new JTextField(original==null?"":original.getTelefone());
        JPanel f=formulario(new String[]{"Nome:","CPF:","Telefone:"},new JComponent[]{nome,cpf,tel});
        if(JOptionPane.showConfirmDialog(this,f,original==null?"Cadastrar cliente":"Editar cliente",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            Cliente c=new Cliente(obrigatorio(nome,"Nome"),obrigatorio(cpf,"CPF"),obrigatorio(tel,"Telefone"));
            if(original==null)sistema.cadastroCliente(c);else sistema.atualizarCliente(original.getCpf(),c); atualizarClientes(); sucesso("Cliente salvo com sucesso.");
        }
    }
    private void excluirCliente(){int r=clientesTable.getSelectedRow();if(r<0){erro("Selecione um cliente.");return;}String cpf=clientesModel.getValueAt(clientesTable.convertRowIndexToModel(r),1).toString();if(confirmar("Deseja excluir o cliente selecionado?")){sistema.excluirCliente(cpf);atualizarClientes();}}

    private void novoVeiculo(){formularioVeiculo(null);}
    private void editarVeiculo(){int r=veiculosTable.getSelectedRow();if(r<0){erro("Selecione um veículo.");return;}String placa=veiculosModel.getValueAt(veiculosTable.convertRowIndexToModel(r),5).toString();Veiculo v=sistema.buscarVeiculoPorPlaca(placa);formularioVeiculo(v);}
    private void formularioVeiculo(Veiculo original){
        JComboBox<String> tipo=new JComboBox<>(new String[]{"Popular","Sedan","SUV"}); if(original instanceof Sedan)tipo.setSelectedItem("Sedan");else if(original instanceof Suv)tipo.setSelectedItem("SUV");
        JTextField marca=new JTextField(original==null?"":original.getMarca()),modelo=new JTextField(original==null?"":original.getModelo()),ano=new JTextField(original==null?"":String.valueOf(original.getAno())),cor=new JTextField(original==null?"":original.getCor()),placa=new JTextField(original==null?"":original.getPlaca());
        JPanel f=formulario(new String[]{"Categoria:","Marca:","Modelo:","Ano:","Cor:","Placa:"},new JComponent[]{tipo,marca,modelo,ano,cor,placa});
        if(JOptionPane.showConfirmDialog(this,f,original==null?"Cadastrar veículo":"Editar veículo",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            String t=tipo.getSelectedItem().toString();String ma=obrigatorio(marca,"Marca"),mo=obrigatorio(modelo,"Modelo"),co=obrigatorio(cor,"Cor"),pl=obrigatorio(placa,"Placa");int a=Integer.parseInt(obrigatorio(ano,"Ano"));
            Veiculo v=criarVeiculo(t,ma,mo,a,co,pl);if(original==null)sistema.cadastrarVeiculo(v);else sistema.atualizarVeiculo(original.getPlaca(),v);atualizarVeiculos();sucesso("Veículo salvo com sucesso.");
        }
    }
    private Veiculo criarVeiculo(String t,String ma,String mo,int a,String co,String pl){switch(t){case "Sedan":return new Sedan(ma,mo,a,co,pl);case "SUV":return new Suv(ma,mo,a,co,pl);default:return new Popular(ma,mo,a,co,pl);}}
    private void excluirVeiculo(){int r=veiculosTable.getSelectedRow();if(r<0){erro("Selecione um veículo.");return;}String placa=veiculosModel.getValueAt(veiculosTable.convertRowIndexToModel(r),5).toString();if(confirmar("Deseja excluir o veículo selecionado?")){sistema.excluirVeiculo(placa);atualizarVeiculos();}}

    private void novaLocacao(){
        if(sistema.listarClientes().isEmpty()||sistema.listarVeiculos().isEmpty()){erro("Cadastre pelo menos um cliente e um veículo antes de abrir uma locação.");return;}
        JTextField cpf=new JTextField(),placa=new JTextField(),inicio=new JTextField(LocalDate.now().toString()),fim=new JTextField(LocalDate.now().plusDays(1).toString());
        JPanel f=formulario(new String[]{"CPF do cliente:","Placa do veículo:","Data inicial (AAAA-MM-DD):","Data final (AAAA-MM-DD):"},new JComponent[]{cpf,placa,inicio,fim});
        if(JOptionPane.showConfirmDialog(this,f,"Nova locação",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            Cliente c=sistema.buscarClientePorCpf(obrigatorio(cpf,"CPF"));Veiculo v=sistema.buscarVeiculoPorPlaca(obrigatorio(placa,"Placa"));
            Contrato contrato=new Contrato(c,v,LocalDate.parse(obrigatorio(inicio,"Data inicial")),LocalDate.parse(obrigatorio(fim,"Data final")));
            sistema.registrarLocacao(contrato);atualizarTudo();sucesso("Locação registrada com sucesso.\nValor previsto: "+moeda(contrato.calcularValorTotal()));
        }
    }
    private void fecharLocacao(){int r=locacoesTable.getSelectedRow();if(r<0){erro("Selecione uma locação.");return;}int mr=locacoesTable.convertRowIndexToModel(r);if("ENCERRADA".equals(locacoesModel.getValueAt(mr,7).toString())){erro("Esta locação já está encerrada.");return;}
        String cpf=locacoesModel.getValueAt(mr,1).toString(),placa=locacoesModel.getValueAt(mr,3).toString();Contrato alvo=null;
        for(Contrato c:sistema.listarHistoricoLocacoes())if(c.getClienteResponsavel().getCpf().equals(cpf)&&c.getVeiculoAlugado().getPlaca().equals(placa)&&!c.isEncerrada()){alvo=c;break;}
        if(alvo==null){erro("Contrato não encontrado.");return;}
        if(confirmar("Encerrar a locação?\nValor calculado: "+moeda(alvo.calcularValorTotal()))){sistema.fecharLocacao(alvo);RelatorioFechamento rel=new RelatorioFechamento(alvo);atualizarTudo();JTextArea area=new JTextArea(rel.gerar());area.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(area),"Relatório de fechamento",JOptionPane.INFORMATION_MESSAGE);}
    }
    private boolean confirmar(String msg){return JOptionPane.showConfirmDialog(this,msg,"Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    private JPanel formulario(String[] labels,JComponent[] campos){JPanel p=new JPanel(new GridLayout(labels.length,2,8,8));p.setBorder(new EmptyBorder(12,12,12,12));for(int i=0;i<labels.length;i++){p.add(new JLabel(labels[i]));p.add(campos[i]);}return p;}
    private String obrigatorio(JTextField f,String campo){String v=f.getText().trim();if(v.isEmpty())throw new IllegalArgumentException("Informe "+campo+".");return v;}

    private void atualizarTudo(){atualizarClientes();atualizarVeiculos();atualizarLocacoes();}
    private void atualizarClientes(){
        clientesModel.setRowCount(0);
        List<Cliente> clientes = sistema.listarClientes();
        for(Cliente c:clientes)clientesModel.addRow(new Object[]{c.getNome(),c.getCpf(),c.getTelefone()});
        totalClientes.setText(String.valueOf(clientes.size()));
    }
    private void atualizarVeiculos(){
        veiculosModel.setRowCount(0);
        List<Veiculo> veiculos = sistema.listarVeiculos();
        for(Veiculo v:veiculos)veiculosModel.addRow(new Object[]{categoria(v),v.getMarca(),v.getModelo(),v.getAno(),v.getCor(),v.getPlaca(),v.isDisponivel()?"DISPONÍVEL":"LOCADO"});
        totalVeiculos.setText(String.valueOf(veiculos.size()));
    }
    private String categoria(Veiculo v){if(v instanceof Sedan)return "Sedan";if(v instanceof Suv)return "SUV";return "Popular";}
    private void atualizarLocacoes(){
        locacoesModel.setRowCount(0);
        List<Contrato> locacoes = sistema.listarHistoricoLocacoes();
        for(Contrato c:locacoes)locacoesModel.addRow(new Object[]{c.getClienteResponsavel().getNome(),c.getClienteResponsavel().getCpf(),c.getVeiculoAlugado().getModelo(),c.getVeiculoAlugado().getPlaca(),c.getDataInicio(),c.getDataFim(),moeda(c.calcularValorTotal()),c.isEncerrada()?"ENCERRADA":"ABERTA"});
        totalLocacoesAbertas.setText(String.valueOf(sistema.listarLocacoesAbertas().size()));
    }
    private String moeda(double valor){return String.format("R$ %.2f",valor);}
}
