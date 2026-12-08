package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Veterinario;

public class VeterinarioDAO {

    public void inserir(Veterinario veterinario) {
        String sql = "INSERT INTO veterinario (nome, cpf, telefone, crmv, especialidade) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, veterinario.getNome());
            stmt.setString(2, veterinario.getCpf());
            stmt.setString(3, veterinario.getTelefone());
            stmt.setString(4, veterinario.getCrmv());
            stmt.setString(5, veterinario.getEspecialidade());
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Veterinário cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível cadastrar o veterinário. Verifique se o CPF já está cadastrado.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Veterinario> buscarTodos() {
        List<Veterinario> lista = new ArrayList<>();
        String sql = "SELECT * FROM veterinario";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Veterinario(
                        rs.getInt("id_veterinario"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("telefone"),
                        rs.getString("crmv"),
                        rs.getString("especialidade")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados dos veterinários.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void atualizar(Veterinario veterinario) {
        String sql = "UPDATE veterinario SET nome = ?, cpf = ?, telefone = ?, crmv = ?, especialidade = ? WHERE id_veterinario = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, veterinario.getNome());
            stmt.setString(2, veterinario.getCpf());
            stmt.setString(3, veterinario.getTelefone());
            stmt.setString(4, veterinario.getCrmv());
            stmt.setString(5, veterinario.getEspecialidade());
            stmt.setInt(6, veterinario.getIdVeterinario());

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Veterinário atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Veterinário não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível atualizar os dados do veterinário.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void excluir(int idVeterinario) {
        String sql = "DELETE FROM veterinario WHERE id_veterinario = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idVeterinario);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Veterinário excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Veterinário não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir o veterinário, pois ainda há consultas vinculadas a ele.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}