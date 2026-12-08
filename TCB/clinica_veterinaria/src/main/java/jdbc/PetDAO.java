package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import model.Pet;

public class PetDAO {

    public void inserir(Pet pet) {
        String sql = "INSERT INTO pet (nome, especie, raca, data_nascimento, idade_estimada, unidade_idade, sexo, peso_estimado, id_cliente) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, pet.getNome());
            stmt.setString(2, pet.getEspecie());
            stmt.setString(3, pet.getRaca());
            if (pet.getDataNascimento() != null) {
                stmt.setDate(4, java.sql.Date.valueOf(pet.getDataNascimento()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.setInt(5, pet.getIdadeEstimada());
            stmt.setString(6, pet.getUnidadeIdade());
            stmt.setString(7, pet.getSexo());
            stmt.setDouble(8, pet.getPesoEstimado());
            stmt.setInt(9, pet.getIdCliente());

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Pet cadastrado com sucesso!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível cadastrar o pet. Verifique se o ID do cliente existe.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Pet> buscarTodos() {
        List<Pet> lista = new ArrayList<>();
        String sql = "SELECT * FROM pet";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                java.sql.Date data = rs.getDate("data_nascimento");
                lista.add(new Pet(
                        rs.getInt("id_pet"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getString("raca"),
                        data == null ? null : data.toLocalDate(),
                        rs.getInt("idade_estimada"),
                        rs.getString("unidade_idade"),
                        rs.getString("sexo"),
                        rs.getDouble("peso_estimado"),
                        rs.getInt("id_cliente")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados dos pets.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public void atualizar(Pet pet) {
        String sql = "UPDATE pet SET nome = ?, especie = ?, raca = ?, data_nascimento = ?, idade_estimada = ?, unidade_idade = ?, sexo = ?, peso_estimado = ?, id_cliente = ? WHERE id_pet = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, pet.getNome());
            stmt.setString(2, pet.getEspecie());
            stmt.setString(3, pet.getRaca());
            if (pet.getDataNascimento() != null) {
                stmt.setDate(4, java.sql.Date.valueOf(pet.getDataNascimento()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.setInt(5, pet.getIdadeEstimada());
            stmt.setString(6, pet.getUnidadeIdade());
            stmt.setString(7, pet.getSexo());
            stmt.setDouble(8, pet.getPesoEstimado());
            stmt.setInt(9, pet.getIdCliente());
            stmt.setInt(10, pet.getIdPet());

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Pet atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Pet não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível atualizar os dados do pet. Verifique se o ID do cliente existe.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void excluir(int idPet) {
        String sql = "DELETE FROM pet WHERE id_pet = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idPet);
            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Pet excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Pet não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Não foi possível excluir o pet, pois ainda há consultas vinculadas a ele.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}