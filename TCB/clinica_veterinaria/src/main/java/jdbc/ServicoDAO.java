package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Servico;

public class ServicoDAO {

    public void inserir(Servico servico) {
        String sql = "INSERT INTO servico (nome, descricao, valor) VALUES (?, ?, ?)";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, servico.getNome());
            stmt.setString(2, servico.getDescricao());
            stmt.setDouble(3, servico.getValor());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Serviço cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível cadastrar o serviço.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Servico> buscarTodos() {
        List<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM servico";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Servico(
                        rs.getInt("id_servico"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getDouble("valor")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados dos serviços.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void atualizar(Servico servico) {
        String sql = "UPDATE servico SET nome = ?, descricao = ?, valor = ? WHERE id_servico = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, servico.getNome());
            stmt.setString(2, servico.getDescricao());
            stmt.setDouble(3, servico.getValor());
            stmt.setInt(4, servico.getIdServico());

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Serviço atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Serviço não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível atualizar o serviço.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void excluir(int idServico) {
        String sql = "DELETE FROM servico WHERE id_servico = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idServico);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Serviço excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Serviço não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir o serviço.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}