package br.edu.ifpr;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import jdbc.*;
import model.*;

public class TelaPrincipal extends JFrame {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VeterinarioDAO veterinarioDAO = new VeterinarioDAO();
    private final ServicoDAO servicoDAO = new ServicoDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final PetDAO petDAO = new PetDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final MovimentacaoEstoqueDAO movDAO = new MovimentacaoEstoqueDAO();

    private DefaultTableModel modeloProdutos; // Guardado para atualizar o estoque na tela automaticamente

    public TelaPrincipal() {
        setTitle("Sistema Clínica Veterinária");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", criarAbaClientes());
        abas.addTab("Veterinários", criarAbaVeterinarios());
        abas.addTab("Serviços", criarAbaServicos());
        abas.addTab("Produtos", criarAbaProdutos());
        abas.addTab("Pets", criarAbaPets());
        abas.addTab("Consultas", criarAbaConsultas());
        abas.addTab("Estoque", criarAbaMovimentacoes());

        add(abas);
    }

    // ==================== 1. ABA CLIENTES ====================
    private JPanel criarAbaClientes() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtNome = new JTextField();
        JTextField txtCpf = new JTextField();
        JTextField txtTelefone = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtEndereco = new JTextField();

        form.add(new JLabel("ID (automático):")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("CPF (apenas 11 números):")); form.add(txtCpf);
        form.add(new JLabel("Telefone:")); form.add(txtTelefone);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Endereço:")); form.add(txtEndereco);

        DefaultTableModel modelo = criarModeloTabela("ID", "Nome", "CPF", "Telefone", "Email", "Endereço");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (Cliente c : clienteDAO.buscarTodos()) {
                modelo.addRow(new Object[]{c.getIdCliente(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail(), c.getEndereco()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                txtNome.setText(modelo.getValueAt(row, 1).toString());
                txtCpf.setText(modelo.getValueAt(row, 2).toString());
                txtTelefone.setText(modelo.getValueAt(row, 3).toString());
                txtEmail.setText(modelo.getValueAt(row, 4).toString());
                txtEndereco.setText(modelo.getValueAt(row, 5) != null ? modelo.getValueAt(row, 5).toString() : "");
            }
        });

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            if (campoVazio(txtNome, txtCpf, txtTelefone, txtEmail)) return;
            if (txtCpf.getText().trim().length() > 11) {
                erro("O CPF deve ter no máximo 11 dígitos (apenas números).");
                return;
            }
            clienteDAO.inserir(new Cliente(0, txtNome.getText().trim(), txtCpf.getText().trim(),
                    txtTelefone.getText().trim(), txtEmail.getText().trim(), txtEndereco.getText().trim()));
            aviso("Cliente cadastrado!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco);
        });

        btnAtualizar.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um cliente na tabela para atualizar."); return; }
            if (campoVazio(txtNome, txtCpf, txtTelefone, txtEmail)) return;
            clienteDAO.atualizar(new Cliente(Integer.parseInt(txtId.getText()), txtNome.getText().trim(), txtCpf.getText().trim(),
                    txtTelefone.getText().trim(), txtEmail.getText().trim(), txtEndereco.getText().trim()));
            aviso("Cliente atualizado!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco);
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um cliente na tabela para excluir."); return; }
            clienteDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Operação de exclusão executada!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== 2. ABA VETERINÁRIOS ====================
    private JPanel criarAbaVeterinarios() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtNome = new JTextField();
        JTextField txtCpf = new JTextField();
        JTextField txtTelefone = new JTextField();
        JTextField txtCrmv = new JTextField();
        JTextField txtEsp = new JTextField();

        form.add(new JLabel("ID (automático):")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("CPF (apenas 11 números):")); form.add(txtCpf);
        form.add(new JLabel("Telefone:")); form.add(txtTelefone);
        form.add(new JLabel("CRMV:")); form.add(txtCrmv);
        form.add(new JLabel("Especialidade:")); form.add(txtEsp);

        DefaultTableModel modelo = criarModeloTabela("ID", "Nome", "CPF", "Telefone", "CRMV", "Especialidade");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (Veterinario v : veterinarioDAO.buscarTodos()) {
                modelo.addRow(new Object[]{v.getIdVeterinario(), v.getNome(), v.getCpf(), v.getTelefone(), v.getCrmv(), v.getEspecialidade()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                txtNome.setText(modelo.getValueAt(row, 1).toString());
                txtCpf.setText(modelo.getValueAt(row, 2).toString());
                txtTelefone.setText(modelo.getValueAt(row, 3).toString());
                txtCrmv.setText(modelo.getValueAt(row, 4).toString());
                txtEsp.setText(modelo.getValueAt(row, 5) != null ? modelo.getValueAt(row, 5).toString() : "");
            }
        });

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            if (campoVazio(txtNome, txtCpf, txtTelefone, txtCrmv)) return;
            if (txtCpf.getText().trim().length() > 11) { erro("CPF deve ter no máximo 11 dígitos."); return; }
            veterinarioDAO.inserir(new Veterinario(0, txtNome.getText().trim(), txtCpf.getText().trim(),
                    txtTelefone.getText().trim(), txtCrmv.getText().trim(), txtEsp.getText().trim()));
            aviso("Veterinário cadastrado!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtCrmv, txtEsp);
        });

        btnAtualizar.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um veterinário na tabela."); return; }
            if (campoVazio(txtNome, txtCpf, txtTelefone, txtCrmv)) return;
            veterinarioDAO.atualizar(new Veterinario(Integer.parseInt(txtId.getText()), txtNome.getText().trim(), txtCpf.getText().trim(),
                    txtTelefone.getText().trim(), txtCrmv.getText().trim(), txtEsp.getText().trim()));
            aviso("Veterinário atualizado!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtCrmv, txtEsp);
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um veterinário na tabela."); return; }
            veterinarioDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Operação de exclusão executada!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtCrmv, txtEsp);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtNome, txtCpf, txtTelefone, txtCrmv, txtEsp));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== 3. ABA SERVIÇOS ====================
    private JPanel criarAbaServicos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtNome = new JTextField();
        JTextField txtDesc = new JTextField();
        JTextField txtValor = new JTextField();

        form.add(new JLabel("ID (automático):")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("Descrição:")); form.add(txtDesc);
        form.add(new JLabel("Valor (ex: 50.00):")); form.add(txtValor);

        DefaultTableModel modelo = criarModeloTabela("ID", "Nome", "Descrição", "Valor");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (Servico s : servicoDAO.buscarTodos()) {
                modelo.addRow(new Object[]{s.getIdServico(), s.getNome(), s.getDescricao(), s.getValor()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                txtNome.setText(modelo.getValueAt(row, 1).toString());
                txtDesc.setText(modelo.getValueAt(row, 2) != null ? modelo.getValueAt(row, 2).toString() : "");
                txtValor.setText(modelo.getValueAt(row, 3).toString());
            }
        });

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            try {
                if (campoVazio(txtNome, txtValor)) return;
                double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
                servicoDAO.inserir(new Servico(0, txtNome.getText().trim(), txtDesc.getText().trim(), valor));
                aviso("Serviço cadastrado!");
                atualizarTabela.run();
                limparCampos(txtId, txtNome, txtDesc, txtValor);
            } catch (NumberFormatException ex) {
                erro("Digite um valor numérico válido (ex: 45.50).");
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) { erro("Selecione um serviço na tabela."); return; }
                double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
                servicoDAO.atualizar(new Servico(Integer.parseInt(txtId.getText()), txtNome.getText().trim(), txtDesc.getText().trim(), valor));
                aviso("Serviço atualizado!");
                atualizarTabela.run();
                limparCampos(txtId, txtNome, txtDesc, txtValor);
            } catch (NumberFormatException ex) {
                erro("Digite um valor numérico válido.");
            }
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um serviço na tabela."); return; }
            servicoDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Serviço excluído!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtDesc, txtValor);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtNome, txtDesc, txtValor));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== 4. ABA PRODUTOS ====================
    private JPanel criarAbaProdutos() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtNome = new JTextField();
        JTextField txtDesc = new JTextField();
        JTextField txtCat = new JTextField();
        JTextField txtValor = new JTextField();
        JTextField txtQtd = new JTextField();

        form.add(new JLabel("ID (automático):")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("Descrição:")); form.add(txtDesc);
        form.add(new JLabel("Categoria:")); form.add(txtCat);
        form.add(new JLabel("Valor (ex: 120.00):")); form.add(txtValor);
        form.add(new JLabel("Quantidade em Estoque:")); form.add(txtQtd);

        modeloProdutos = criarModeloTabela("ID", "Nome", "Descrição", "Categoria", "Valor", "Estoque");
        JTable tabela = new JTable(modeloProdutos);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modeloProdutos.getValueAt(row, 0).toString());
                txtNome.setText(modeloProdutos.getValueAt(row, 1).toString());
                txtDesc.setText(modeloProdutos.getValueAt(row, 2) != null ? modeloProdutos.getValueAt(row, 2).toString() : "");
                txtCat.setText(modeloProdutos.getValueAt(row, 3) != null ? modeloProdutos.getValueAt(row, 3).toString() : "");
                txtValor.setText(modeloProdutos.getValueAt(row, 4).toString());
                txtQtd.setText(modeloProdutos.getValueAt(row, 5).toString());
            }
        });

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            try {
                if (campoVazio(txtNome, txtValor, txtQtd)) return;
                double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
                int qtd = Integer.parseInt(txtQtd.getText().trim());
                produtoDAO.inserir(new Produto(0, txtNome.getText().trim(), txtDesc.getText().trim(), txtCat.getText().trim(), valor, qtd));
                aviso("Produto cadastrado!");
                atualizarTabelaProdutos();
                limparCampos(txtId, txtNome, txtDesc, txtCat, txtValor, txtQtd);
            } catch (NumberFormatException ex) {
                erro("Valor ou quantidade inválidos.");
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) { erro("Selecione um produto na tabela."); return; }
                double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
                int qtd = Integer.parseInt(txtQtd.getText().trim());
                produtoDAO.atualizar(new Produto(Integer.parseInt(txtId.getText()), txtNome.getText().trim(), txtDesc.getText().trim(), txtCat.getText().trim(), valor, qtd));
                aviso("Produto atualizado!");
                atualizarTabelaProdutos();
                limparCampos(txtId, txtNome, txtDesc, txtCat, txtValor, txtQtd);
            } catch (NumberFormatException ex) {
                erro("Valor ou quantidade inválidos.");
            }
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um produto na tabela."); return; }
            produtoDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Operação de exclusão executada!");
            atualizarTabelaProdutos();
            limparCampos(txtId, txtNome, txtDesc, txtCat, txtValor, txtQtd);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtNome, txtDesc, txtCat, txtValor, txtQtd));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabelaProdutos();
        return painel;
    }

    private void atualizarTabelaProdutos() {
        if (modeloProdutos == null) return;
        modeloProdutos.setRowCount(0);
        for (Produto p : produtoDAO.buscarTodos()) {
            modeloProdutos.addRow(new Object[]{p.getIdProduto(), p.getNome(), p.getDescricao(), p.getCategoria(), p.getValor(), p.getQuantidadeEstoque()});
        }
    }

    // ==================== 5. ABA PETS ====================
    private JPanel criarAbaPets() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(5, 4, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtNome = new JTextField();
        JTextField txtEspecie = new JTextField();
        JTextField txtRaca = new JTextField();
        JTextField txtDataNasc = new JTextField();
        JTextField txtIdade = new JTextField();
        JTextField txtUnidade = new JTextField("anos");
        JTextField txtSexo = new JTextField();
        JTextField txtPeso = new JTextField();
        JTextField txtIdCliente = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("Espécie:")); form.add(txtEspecie);
        form.add(new JLabel("Raça:")); form.add(txtRaca);
        form.add(new JLabel("Nasc. (AAAA-MM-DD):")); form.add(txtDataNasc);
        form.add(new JLabel("Idade Estimada:")); form.add(txtIdade);
        form.add(new JLabel("Unidade (anos/meses):")); form.add(txtUnidade);
        form.add(new JLabel("Sexo (M/F):")); form.add(txtSexo);
        form.add(new JLabel("Peso Estimado:")); form.add(txtPeso);
        form.add(new JLabel("ID do Cliente Dono:")); form.add(txtIdCliente);

        DefaultTableModel modelo = criarModeloTabela("ID", "Nome", "Espécie", "Raça", "Nascimento", "Idade", "Unid.", "Sexo", "Peso", "ID Cliente");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (Pet p : petDAO.buscarTodos()) {
                modelo.addRow(new Object[]{p.getIdPet(), p.getNome(), p.getEspecie(), p.getRaca(),
                        p.getDataNascimento(), p.getIdadeEstimada(), p.getUnidadeIdade(), p.getSexo(), p.getPesoEstimado(), p.getIdCliente()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                txtNome.setText(modelo.getValueAt(row, 1).toString());
                txtEspecie.setText(modelo.getValueAt(row, 2).toString());
                txtRaca.setText(modelo.getValueAt(row, 3) != null ? modelo.getValueAt(row, 3).toString() : "");
                txtDataNasc.setText(modelo.getValueAt(row, 4) != null ? modelo.getValueAt(row, 4).toString() : "");
                txtIdade.setText(modelo.getValueAt(row, 5).toString());
                txtUnidade.setText(modelo.getValueAt(row, 6).toString());
                txtSexo.setText(modelo.getValueAt(row, 7).toString());
                txtPeso.setText(modelo.getValueAt(row, 8).toString());
                txtIdCliente.setText(modelo.getValueAt(row, 9).toString());
            }
        });

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            try {
                if (campoVazio(txtNome, txtEspecie, txtIdade, txtUnidade, txtSexo, txtPeso, txtIdCliente)) return;
                LocalDate nasc = txtDataNasc.getText().trim().isEmpty() ? null : LocalDate.parse(txtDataNasc.getText().trim());
                Pet pet = new Pet(0, txtNome.getText().trim(), txtEspecie.getText().trim(), txtRaca.getText().trim(),
                        nasc, Integer.parseInt(txtIdade.getText().trim()), txtUnidade.getText().trim(),
                        txtSexo.getText().trim(), Double.parseDouble(txtPeso.getText().trim().replace(",", ".")),
                        Integer.parseInt(txtIdCliente.getText().trim()));
                petDAO.inserir(pet);
                aviso("Pet cadastrado!");
                atualizarTabela.run();
                limparCampos(txtId, txtNome, txtEspecie, txtRaca, txtDataNasc, txtIdade, txtSexo, txtPeso, txtIdCliente);
            } catch (DateTimeParseException ex) {
                erro("Data inválida! Use o formato AAAA-MM-DD (ex: 2022-05-10) ou deixe em branco.");
            } catch (NumberFormatException ex) {
                erro("Idade, Peso ou ID do Cliente devem ser números válidos.");
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) { erro("Selecione um pet na tabela."); return; }
                LocalDate nasc = txtDataNasc.getText().trim().isEmpty() ? null : LocalDate.parse(txtDataNasc.getText().trim());
                Pet pet = new Pet(Integer.parseInt(txtId.getText()), txtNome.getText().trim(), txtEspecie.getText().trim(), txtRaca.getText().trim(),
                        nasc, Integer.parseInt(txtIdade.getText().trim()), txtUnidade.getText().trim(),
                        txtSexo.getText().trim(), Double.parseDouble(txtPeso.getText().trim().replace(",", ".")),
                        Integer.parseInt(txtIdCliente.getText().trim()));
                petDAO.atualizar(pet);
                aviso("Pet atualizado!");
                atualizarTabela.run();
                limparCampos(txtId, txtNome, txtEspecie, txtRaca, txtDataNasc, txtIdade, txtSexo, txtPeso, txtIdCliente);
            } catch (Exception ex) {
                erro("Verifique os formatos de data (AAAA-MM-DD) e números.");
            }
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione um pet na tabela."); return; }
            petDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Operação de exclusão executada!");
            atualizarTabela.run();
            limparCampos(txtId, txtNome, txtEspecie, txtRaca, txtDataNasc, txtIdade, txtSexo, txtPeso, txtIdCliente);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtNome, txtEspecie, txtRaca, txtDataNasc, txtIdade, txtSexo, txtPeso, txtIdCliente));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== 6. ABA CONSULTAS ====================
    private JPanel criarAbaConsultas() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(5, 4, 5, 5));

        JTextField txtId = criarCampoId();
        JTextField txtData = new JTextField(LocalDate.now().toString());
        JTextField txtHora = new JTextField("14:00");
        JTextField txtMotivo = new JTextField();
        JTextField txtObs = new JTextField();
        JTextField txtDiag = new JTextField();
        JTextField txtPresc = new JTextField();
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Agendada", "Concluída", "Cancelada"});
        JTextField txtIdPet = new JTextField();
        JTextField txtIdVet = new JTextField();

        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Data (AAAA-MM-DD):")); form.add(txtData);
        form.add(new JLabel("Horário (HH:MM):")); form.add(txtHora);
        form.add(new JLabel("Motivo:")); form.add(txtMotivo);
        form.add(new JLabel("Observações:")); form.add(txtObs);
        form.add(new JLabel("Diagnóstico:")); form.add(txtDiag);
        form.add(new JLabel("Prescrição:")); form.add(txtPresc);
        form.add(new JLabel("Status:")); form.add(cbStatus);
        form.add(new JLabel("ID do Pet:")); form.add(txtIdPet);
        form.add(new JLabel("ID do Veterinário:")); form.add(txtIdVet);

        DefaultTableModel modelo = criarModeloTabela("ID", "Data", "Horário", "Motivo", "Obs", "Diagnóstico", "Prescrição", "Status", "ID Pet", "ID Vet");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (Consulta c : consultaDAO.buscarTodos()) {
                modelo.addRow(new Object[]{c.getIdConsulta(), c.getData(), c.getHorario(), c.getMotivo(),
                        c.getObservacoes(), c.getDiagnostico(), c.getPrescricao(), c.getStatus(), c.getIdPet(), c.getIdVeterinario()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                txtData.setText(modelo.getValueAt(row, 1).toString());
                txtHora.setText(modelo.getValueAt(row, 2).toString().substring(0, 5));
                txtMotivo.setText(modelo.getValueAt(row, 3) != null ? modelo.getValueAt(row, 3).toString() : "");
                txtObs.setText(modelo.getValueAt(row, 4) != null ? modelo.getValueAt(row, 4).toString() : "");
                txtDiag.setText(modelo.getValueAt(row, 5) != null ? modelo.getValueAt(row, 5).toString() : "");
                txtPresc.setText(modelo.getValueAt(row, 6) != null ? modelo.getValueAt(row, 6).toString() : "");
                cbStatus.setSelectedItem(modelo.getValueAt(row, 7).toString());
                txtIdPet.setText(modelo.getValueAt(row, 8).toString());
                txtIdVet.setText(modelo.getValueAt(row, 9).toString());
            }
        });

        JButton btnCadastrar = new JButton("Agendar");
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnCancelar = new JButton("Cancelar Consulta");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            try {
                if (campoVazio(txtData, txtHora, txtIdPet, txtIdVet)) return;
                Consulta c = new Consulta(0, LocalDate.parse(txtData.getText().trim()), LocalTime.parse(txtHora.getText().trim()),
                        txtMotivo.getText().trim(), txtObs.getText().trim(), txtDiag.getText().trim(),
                        txtPresc.getText().trim(), cbStatus.getSelectedItem().toString(),
                        Integer.parseInt(txtIdPet.getText().trim()), Integer.parseInt(txtIdVet.getText().trim()));
                consultaDAO.inserir(c);
                aviso("Consulta agendada!");
                atualizarTabela.run();
                limparCampos(txtId, txtMotivo, txtObs, txtDiag, txtPresc, txtIdPet, txtIdVet);
            } catch (DateTimeParseException ex) {
                erro("Data (AAAA-MM-DD) ou Horário (HH:MM) inválidos.");
            } catch (NumberFormatException ex) {
                erro("ID do Pet e ID do Veterinário devem ser números inteiros.");
            }
        });

        btnAtualizar.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty()) { erro("Selecione uma consulta na tabela."); return; }
                Consulta c = new Consulta(Integer.parseInt(txtId.getText()), LocalDate.parse(txtData.getText().trim()), LocalTime.parse(txtHora.getText().trim()),
                        txtMotivo.getText().trim(), txtObs.getText().trim(), txtDiag.getText().trim(),
                        txtPresc.getText().trim(), cbStatus.getSelectedItem().toString(),
                        Integer.parseInt(txtIdPet.getText().trim()), Integer.parseInt(txtIdVet.getText().trim()));
                consultaDAO.atualizar(c);
                aviso("Consulta atualizada!");
                atualizarTabela.run();
            } catch (Exception ex) {
                erro("Verifique os campos de data, horário e IDs.");
            }
        });

        btnCancelar.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione uma consulta na tabela para cancelar."); return; }
            consultaDAO.cancelar(Integer.parseInt(txtId.getText()));
            aviso("Consulta marcada como Cancelada!");
            atualizarTabela.run();
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione uma consulta na tabela."); return; }
            consultaDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Consulta excluída!");
            atualizarTabela.run();
            limparCampos(txtId, txtMotivo, txtObs, txtDiag, txtPresc, txtIdPet, txtIdVet);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtMotivo, txtObs, txtDiag, txtPresc, txtIdPet, txtIdVet));

        painel.add(montarTopo(form, btnCadastrar, btnAtualizar, btnCancelar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== 7. ABA MOVIMENTAÇÃO DE ESTOQUE ====================
    private JPanel criarAbaMovimentacoes() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField txtId = criarCampoId();
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"ENTRADA", "SAIDA"});
        JTextField txtQtd = new JTextField();
        JTextField txtData = new JTextField(LocalDate.now().toString());
        JTextField txtDesc = new JTextField();
        JTextField txtIdProd = new JTextField();

        form.add(new JLabel("ID (automático):")); form.add(txtId);
        form.add(new JLabel("Tipo:")); form.add(cbTipo);
        form.add(new JLabel("Quantidade:")); form.add(txtQtd);
        form.add(new JLabel("Data (AAAA-MM-DD):")); form.add(txtData);
        form.add(new JLabel("Descrição:")); form.add(txtDesc);
        form.add(new JLabel("ID do Produto:")); form.add(txtIdProd);

        DefaultTableModel modelo = criarModeloTabela("ID", "Tipo", "Quantidade", "Data", "Descrição", "ID Produto");
        JTable tabela = new JTable(modelo);

        Runnable atualizarTabela = () -> {
            modelo.setRowCount(0);
            for (MovimentacaoEstoque m : movDAO.buscarTodos()) {
                modelo.addRow(new Object[]{m.getIdMovimentacao(), m.getTipo(), m.getQuantidade(), m.getData(), m.getDescricao(), m.getIdProduto()});
            }
        };

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                txtId.setText(modelo.getValueAt(row, 0).toString());
                cbTipo.setSelectedItem(modelo.getValueAt(row, 1).toString());
                txtQtd.setText(modelo.getValueAt(row, 2).toString());
                txtData.setText(modelo.getValueAt(row, 3).toString());
                txtDesc.setText(modelo.getValueAt(row, 4) != null ? modelo.getValueAt(row, 4).toString() : "");
                txtIdProd.setText(modelo.getValueAt(row, 5).toString());
            }
        });

        JButton btnCadastrar = new JButton("Registrar Movimentação");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnCadastrar.addActionListener(e -> {
            try {
                if (campoVazio(txtQtd, txtData, txtIdProd)) return;
                int qtd = Integer.parseInt(txtQtd.getText().trim());
                if (qtd <= 0) { erro("A quantidade deve ser maior que zero."); return; }
                MovimentacaoEstoque m = new MovimentacaoEstoque(0, cbTipo.getSelectedItem().toString(),
                        qtd, LocalDate.parse(txtData.getText().trim()), txtDesc.getText().trim(),
                        Integer.parseInt(txtIdProd.getText().trim()));
                movDAO.inserir(m);
                aviso("Movimentação processada! Verifique a aba Produtos para ver o estoque atualizado.");
                atualizarTabela.run();
                atualizarTabelaProdutos();
                limparCampos(txtId, txtQtd, txtDesc, txtIdProd);
            } catch (DateTimeParseException ex) {
                erro("Data inválida! Use o formato AAAA-MM-DD.");
            } catch (NumberFormatException ex) {
                erro("Quantidade e ID do Produto devem ser números inteiros.");
            }
        });

        btnExcluir.addActionListener(e -> {
            if (txtId.getText().isEmpty()) { erro("Selecione uma movimentação na tabela."); return; }
            movDAO.excluir(Integer.parseInt(txtId.getText()));
            aviso("Movimentação excluída!");
            atualizarTabela.run();
            limparCampos(txtId, txtQtd, txtDesc, txtIdProd);
        });

        btnLimpar.addActionListener(e -> limparCampos(txtId, txtQtd, txtDesc, txtIdProd));

        painel.add(montarTopo(form, btnCadastrar, btnExcluir, btnLimpar), BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela.run();
        return painel;
    }

    // ==================== MÉTODOS AUXILIARES ====================
    private JTextField criarCampoId() {
        JTextField txt = new JTextField();
        txt.setEditable(false);
        txt.setBackground(new Color(235, 235, 235));
        return txt;
    }

    private DefaultTableModel criarModeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel montarTopo(JPanel form, JButton... botoes) {
        JPanel topo = new JPanel(new BorderLayout(5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        for (JButton b : botoes) painelBotoes.add(b);
        topo.add(form, BorderLayout.CENTER);
        topo.add(painelBotoes, BorderLayout.SOUTH);
        return topo;
    }

    private boolean campoVazio(JTextField... campos) {
        for (JTextField c : campos) {
            if (c.getText().trim().isEmpty()) {
                erro("Preencha todos os campos obrigatórios!");
                return true;
            }
        }
        return false;
    }

    private void limparCampos(JTextField... campos) {
        for (JTextField c : campos) c.setText("");
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    private void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}