package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
            System.out.println("Veterinário cadastrado com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar veterinário: " + e.getMessage());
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
            System.out.println("Erro ao consultar veterinários: " + e.getMessage());
        }
        return lista;
    }

    public void listar() {
        for (Veterinario v : buscarTodos()) {
            System.out.println("ID: " + v.getIdVeterinario());
            System.out.println("Nome: " + v.getNome());
            System.out.println("CPF: " + v.getCpf());
            System.out.println("Telefone: " + v.getTelefone());
            System.out.println("CRMV: " + v.getCrmv());
            System.out.println("Especialidade: " + v.getEspecialidade());
            System.out.println("--------------------------");
        }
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
                System.out.println("Veterinário atualizado com sucesso!");
            } else {
                System.out.println("Veterinário não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar veterinário: " + e.getMessage());
        }
    }

    public void excluir(int idVeterinario) {
        String sql = "DELETE FROM veterinario WHERE id_veterinario = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idVeterinario);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Veterinário excluído com sucesso!");
            } else {
                System.out.println("Veterinário não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir veterinário (possui consultas vinculadas): " + e.getMessage());
        }
    }
}