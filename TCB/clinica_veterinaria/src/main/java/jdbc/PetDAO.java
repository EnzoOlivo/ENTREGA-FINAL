package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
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
            System.out.println("Pet cadastrado com sucesso!");
        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar pet: " + e.getMessage());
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
            System.out.println("Erro ao consultar pets: " + e.getMessage());
        }
        return lista;
    }

    public void listar() {
        for (Pet pet : buscarTodos()) {
            System.out.println("ID: " + pet.getIdPet());
            System.out.println("Nome: " + pet.getNome());
            System.out.println("Espécie: " + pet.getEspecie());
            System.out.println("Raça: " + pet.getRaca());
            System.out.println("Idade estimada: " + pet.getIdadeEstimada() + " " + pet.getUnidadeIdade());
            System.out.println("Sexo: " + pet.getSexo());
            System.out.println("Peso estimado: " + pet.getPesoEstimado());
            System.out.println("ID do cliente: " + pet.getIdCliente());
            System.out.println("--------------------------");
        }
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
                System.out.println("Pet atualizado com sucesso!");
            } else {
                System.out.println("Pet não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar pet: " + e.getMessage());
        }
    }

    public void excluir(int idPet) {
        String sql = "DELETE FROM pet WHERE id_pet = ?";
        try (Connection conexao = Conexao.getInstancia().conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idPet);
            if (stmt.executeUpdate() > 0) {
                System.out.println("Pet excluído com sucesso!");
            } else {
                System.out.println("Pet não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir pet (possui consultas vinculadas): " + e.getMessage());
        }
    }
}