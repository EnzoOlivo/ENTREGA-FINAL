package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
            System.out.println("Serviço cadastrado com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar serviço: " + e.getMessage());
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
            System.out.println("Erro ao consultar serviços: " + e.getMessage());
        }
        return lista;
    }

    public void listar() {
        for (Servico s : buscarTodos()) {
            System.out.println("ID: " + s.getIdServico());
            System.out.println("Nome: " + s.getNome());
            System.out.println("Descrição: " + s.getDescricao());
            System.out.println("Valor: " + s.getValor());
            System.out.println("--------------------------");
        }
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
                System.out.println("Serviço atualizado com sucesso!");
            } else {
                System.out.println("Serviço não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar serviço: " + e.getMessage());
        }
    }

    public void excluir(int idServico) {
        String sql = "DELETE FROM servico WHERE id_servico = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idServico);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Serviço excluído com sucesso!");
            } else {
                System.out.println("Serviço não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir serviço: " + e.getMessage());
        }
    }
}