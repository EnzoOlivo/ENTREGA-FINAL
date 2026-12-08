package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Produto;

public class ProdutoDAO {

    public void inserir(Produto produto) {
        String sql = "INSERT INTO produto (nome, descricao, categoria, valor, quantidade_estoque) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setString(3, produto.getCategoria());
            stmt.setDouble(4, produto.getValor());
            stmt.setInt(5, produto.getQuantidadeEstoque());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Produto cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível cadastrar o produto.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Produto> buscarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produto";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Produto(
                        rs.getInt("id_produto"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getString("categoria"),
                        rs.getDouble("valor"),
                        rs.getInt("quantidade_estoque")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados dos produtos.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void atualizar(Produto produto) {
        String sql = "UPDATE produto SET nome = ?, descricao = ?, categoria = ?, valor = ?, quantidade_estoque = ? WHERE id_produto = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setString(3, produto.getCategoria());
            stmt.setDouble(4, produto.getValor());
            stmt.setInt(5, produto.getQuantidadeEstoque());
            stmt.setInt(6, produto.getIdProduto());

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Produto atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Produto não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível atualizar o produto.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void excluir(int idProduto) {
        String sql = "DELETE FROM produto WHERE id_produto = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Produto excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Produto não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir o produto, pois ainda há movimentações de estoque vinculadas a ele.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}