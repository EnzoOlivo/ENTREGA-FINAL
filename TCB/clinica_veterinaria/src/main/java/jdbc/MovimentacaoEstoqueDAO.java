package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.MovimentacaoEstoque;

public class MovimentacaoEstoqueDAO {

    public void inserir(MovimentacaoEstoque mov) {
        String sqlEstoque = "SELECT quantidade_estoque FROM produto WHERE id_produto = ?";
        String sqlInsert = "INSERT INTO movimentacao_estoque (tipo, quantidade, data, descricao, id_produto) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateProduto = "UPDATE produto SET quantidade_estoque = ? WHERE id_produto = ?";

        try (Connection conexao = Conexao.getInstancia().conectar()) {
            int estoqueAtual = 0;
            try (PreparedStatement stmtBusca = conexao.prepareStatement(sqlEstoque)) {
                stmtBusca.setInt(1, mov.getIdProduto());
                try (ResultSet rs = stmtBusca.executeQuery()) {
                    if (rs.next()) {
                        estoqueAtual = rs.getInt("quantidade_estoque");
                    } else {
                        System.out.println("Erro: Produto não encontrado!");
                        return;
                    }
                }
            }

            int novoEstoque = estoqueAtual;
            if (mov.getTipo().equalsIgnoreCase("ENTRADA")) {
                novoEstoque = estoqueAtual + mov.getQuantidade();
            } else if (mov.getTipo().equalsIgnoreCase("SAIDA") || mov.getTipo().equalsIgnoreCase("SAÍDA")) {
                if (mov.getQuantidade() > estoqueAtual) {
                    System.out.println("Erro: Quantidade de saída (" + mov.getQuantidade()
                            + ") é maior que o estoque disponível (" + estoqueAtual + ")!");
                    return;
                }
                novoEstoque = estoqueAtual - mov.getQuantidade();
            }

            try (PreparedStatement stmtInsert = conexao.prepareStatement(sqlInsert)) {
                stmtInsert.setString(1, mov.getTipo().toUpperCase());
                stmtInsert.setInt(2, mov.getQuantidade());
                stmtInsert.setDate(3, java.sql.Date.valueOf(mov.getData()));
                stmtInsert.setString(4, mov.getDescricao());
                stmtInsert.setInt(5, mov.getIdProduto());
                stmtInsert.executeUpdate();
            }

            try (PreparedStatement stmtUpdate = conexao.prepareStatement(sqlUpdateProduto)) {
                stmtUpdate.setInt(1, novoEstoque);
                stmtUpdate.setInt(2, mov.getIdProduto());
                stmtUpdate.executeUpdate();
            }

            System.out.println("Movimentação registrada e estoque atualizado com sucesso!");

        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar movimentação: " + e.getMessage());
        }
    }

    public List<MovimentacaoEstoque> buscarTodos() {
        List<MovimentacaoEstoque> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimentacao_estoque";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new MovimentacaoEstoque(
                        rs.getInt("id_movimentacao"),
                        rs.getString("tipo"),
                        rs.getInt("quantidade"),
                        rs.getDate("data").toLocalDate(),
                        rs.getString("descricao"),
                        rs.getInt("id_produto")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao consultar movimentações: " + e.getMessage());
        }
        return lista;
    }

    public void listar() {
        for (MovimentacaoEstoque m : buscarTodos()) {
            System.out.println("ID: " + m.getIdMovimentacao());
            System.out.println("Tipo: " + m.getTipo());
            System.out.println("Quantidade: " + m.getQuantidade());
            System.out.println("Data: " + m.getData());
            System.out.println("Descrição: " + m.getDescricao());
            System.out.println("ID do produto: " + m.getIdProduto());
            System.out.println("--------------------------");
        }
    }

    public void atualizar(MovimentacaoEstoque mov) {
        String sql = "UPDATE movimentacao_estoque SET tipo = ?, quantidade = ?, data = ?, descricao = ?, id_produto = ? WHERE id_movimentacao = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, mov.getTipo());
            stmt.setInt(2, mov.getQuantidade());
            stmt.setDate(3, java.sql.Date.valueOf(mov.getData()));
            stmt.setString(4, mov.getDescricao());
            stmt.setInt(5, mov.getIdProduto());
            stmt.setInt(6, mov.getIdMovimentacao());

            if (stmt.executeUpdate() > 0) {
                System.out.println("Movimentação atualizada com sucesso!");
            } else {
                System.out.println("Movimentação não encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar movimentação: " + e.getMessage());
        }
    }

    public void excluir(int idMovimentacao) {
        String sql = "DELETE FROM movimentacao_estoque WHERE id_movimentacao = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idMovimentacao);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Movimentação excluída com sucesso!");
            } else {
                System.out.println("Movimentação não encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir movimentação: " + e.getMessage());
        }
    }
}