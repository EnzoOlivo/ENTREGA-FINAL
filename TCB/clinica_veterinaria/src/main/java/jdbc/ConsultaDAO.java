package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
            System.out.println("Consulta cadastrada com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar consulta: " + e.getMessage());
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
            System.out.println("Erro ao consultar consultas: " + e.getMessage());
        }
        return lista;
    }

    public List<Consulta> buscarPorPet(int idPet) {
        List<Consulta> lista = new ArrayList<>();
        String sql = "SELECT * FROM consulta WHERE id_pet = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idPet);
            try (ResultSet rs = stmt.executeQuery()) {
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
            }
        } catch (SQLException e) {
            System.out.println("Erro ao consultar histórico do pet: " + e.getMessage());
        }
        return lista;
    }

    public void listar() {
        for (Consulta consulta : buscarTodos()) {
            System.out.println("ID: " + consulta.getIdConsulta());
            System.out.println("Data: " + consulta.getData());
            System.out.println("Horário: " + consulta.getHorario());
            System.out.println("Motivo: " + consulta.getMotivo());
            System.out.println("Status: " + consulta.getStatus());
            System.out.println("ID do pet: " + consulta.getIdPet());
            System.out.println("ID do veterinário: " + consulta.getIdVeterinario());
            System.out.println("--------------------------");
        }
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
                System.out.println("Consulta atualizada com sucesso!");
            } else {
                System.out.println("Consulta não encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar consulta: " + e.getMessage());
        }
    }

    public void cancelar(int idConsulta) {
        String sql = "UPDATE consulta SET status = 'Cancelada' WHERE id_consulta = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Consulta cancelada com sucesso!");
            } else {
                System.out.println("Consulta não encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao cancelar consulta: " + e.getMessage());
        }
    }

    public void excluir(int idConsulta) {
        String sql = "DELETE FROM consulta WHERE id_consulta = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idConsulta);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Consulta excluída com sucesso!");
            } else {
                System.out.println("Consulta não encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir consulta: " + e.getMessage());
        }
    }
}