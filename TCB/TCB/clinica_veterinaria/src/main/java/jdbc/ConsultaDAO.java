package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Consulta;

public class ConsultaDAO {

    public void inserir(Consulta consulta) {
        String sql = "INSERT INTO consulta (data, horario, motivo, observacoes, diagnostico, prescricao, status, id_pet, id_veterinario) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(consulta.getData()));
            stmt.setTime(2, java.sql.Time.valueOf(consulta.getHorario()));
            stmt.setString(3, consulta.getMotivo());
            stmt.setString(4, consulta.getObservacoes());
            stmt.setString(5, consulta.getDiagnostico());
            stmt.setString(6, consulta.getPrescricao());
            stmt.setString(7, consulta.getStatus());
            stmt.setInt(8, consulta.getIdPet());
            stmt.setInt(9, consulta.getIdVeterinario());

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Consulta agendada com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível agendar a consulta. Verifique se o ID do pet e do veterinário existem.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Consulta> buscarTodos() {
        List<Consulta> lista = new ArrayList<>();
        String sql = "SELECT * FROM consulta";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Consulta(
                        rs.getInt("id_consulta"),
                        rs.getDate("data").toLocalDate(),
                        rs.getTime("horario").toLocalTime(),
                        rs.getString("motivo"),
                        rs.getString("observacoes"),
                        rs.getString("diagnostico"),
                        rs.getString("prescricao"),
                        rs.getString("status"),
                        rs.getInt("id_pet"),
                        rs.getInt("id_veterinario")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados das consultas.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void atualizar(Consulta consulta) {
        String sql = "UPDATE consulta SET data = ?, horario = ?, motivo = ?, observacoes = ?, diagnostico = ?, prescricao = ?, status = ?, id_pet = ?, id_veterinario = ? WHERE id_consulta = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(consulta.getData()));
            stmt.setTime(2, java.sql.Time.valueOf(consulta.getHorario()));
            stmt.setString(3, consulta.getMotivo());
            stmt.setString(4, consulta.getObservacoes());
            stmt.setString(5, consulta.getDiagnostico());
            stmt.setString(6, consulta.getPrescricao());
            stmt.setString(7, consulta.getStatus());
            stmt.setInt(8, consulta.getIdPet());
            stmt.setInt(9, consulta.getIdVeterinario());
            stmt.setInt(10, consulta.getIdConsulta());

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Consulta atualizada com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Consulta não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível atualizar a consulta. Verifique os dados informados.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cancelar(int idConsulta) {
        String sql = "UPDATE consulta SET status = 'Cancelada' WHERE id_consulta = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Consulta cancelada com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Consulta não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível cancelar a consulta.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void excluir(int idConsulta) {
        String sql = "DELETE FROM consulta WHERE id_consulta = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Consulta excluída com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Consulta não encontrada.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir a consulta.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}