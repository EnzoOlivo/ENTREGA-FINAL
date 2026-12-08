package br.edu.ifpr;

import java.time.LocalDate;
import java.time.LocalTime;
import jdbc.*;
import model.*;

public class Main {

    public static void main(String[] args) {

        ClienteDAO clienteDAO = new ClienteDAO();
        PetDAO petDAO = new PetDAO();
        VeterinarioDAO veterinarioDAO = new VeterinarioDAO();
        ServicoDAO servicoDAO = new ServicoDAO();
        ProdutoDAO produtoDAO = new ProdutoDAO();
        ConsultaDAO consultaDAO = new ConsultaDAO();
        MovimentacaoEstoqueDAO movimentacaoDAO = new MovimentacaoEstoqueDAO();

        clienteDAO.inserir(new Cliente(0, "Maria Oliveira", "12345678900", "45999998888", "maria@email.com", "Rua Paraná, 100"));

        veterinarioDAO.inserir(new Veterinario(0, "Dr. Carlos Souza", "98765432111", "45988887777", "CRMV-PR 4321", "Clínica Geral"));

        servicoDAO.inserir(new Servico(0, "Tosa", "Tosa para animais", 40.00));

        produtoDAO.inserir(new Produto(0, "Ração Premium", "Saco 10kg", "Alimentação", 150.00, 20));

        petDAO.inserir(new Pet(0, "Thor", "Cachorro", "Labrador", LocalDate.of(2021, 3, 15), 3, "anos", "M", 28.5, 1));

        consultaDAO.inserir(new Consulta(0, LocalDate.now(), LocalTime.of(14, 0), "Consulta de rotina", "Animal tranquilo", "Saudável", "Manter vacinação em dia", "Concluída", 1, 1));

        movimentacaoDAO.inserir(new MovimentacaoEstoque(0, "ENTRADA", 10, LocalDate.now(), "Entrada de produtos", 1));

        clienteDAO.atualizar(new Cliente(1, "Maria Oliveira Silva", "12345678900", "45999990000", "maria.silva@email.com", "Rua Paraná, 250"));
        
        servicoDAO.atualizar(new Servico(1, "Tosa Completa", "Tosa higiênica e estética", 55.00));

        System.out.println("\n===== CLIENTES =====");
        clienteDAO.listar();

        System.out.println("\n===== PETS =====");
        petDAO.listar();

        System.out.println("\n===== VETERINÁRIOS =====");
        veterinarioDAO.listar();

        System.out.println("\n===== SERVIÇOS =====");
        servicoDAO.listar();

        System.out.println("\n===== PRODUTOS =====");
        produtoDAO.listar();

        System.out.println("\n===== CONSULTAS =====");
        consultaDAO.listar();

        System.out.println("\n===== MOVIMENTAÇÕES =====");
        movimentacaoDAO.listar();

        // 4. Exclusão (DELETE)
        servicoDAO.excluir(1);
    }
}