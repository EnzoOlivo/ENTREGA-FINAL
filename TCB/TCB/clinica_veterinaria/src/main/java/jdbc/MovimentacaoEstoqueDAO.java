package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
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
                        JOptionPane.showMessageDialog(null, "Produto não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            int novoEstoque = estoqueAtual;
            if (mov.getTipo().equalsIgnoreCase("ENTRADA")) {
                novoEstoque = estoqueAtual + mov.getQuantidade();
            } else if (mov.getTipo().equalsIgnoreCase("SAIDA") || mov.getTipo().equalsIgnoreCase("SAÍDA")) {
                if (mov.getQuantidade() > estoqueAtual) {
                    JOptionPane.showMessageDialog(null, "Não foi possível registrar a saída. Estoque disponível: " + estoqueAtual + ".", "Erro", JOptionPane.ERROR_MESSAGE);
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

            JOptionPane.showMessageDialog(null, "Movimentação registrada e estoque atualizado com sucesso!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível registrar a movimentação. Verifique se o ID do produto existe.", "Erro", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados das movimentações.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void excluir(int idMovimentacao) {
        String sql = "DELETE FROM movimentacao_estoque WHERE id_movimentacao = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idMovimentacao);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Movimentação excluída com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Movimentação não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir a movimentação de estoque.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}