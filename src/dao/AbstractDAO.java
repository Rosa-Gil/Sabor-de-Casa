package dao;

import model.Entidade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// DAO GENÉRICO: implementa as operações CRUD utilizando JDBC e SQL.
// GENERICS: permite reutilizar o DAO para diferentes tipos de entidades, sem duplicar código.
// PATTERN COMPORTAMENTAL
public abstract class AbstractDAO<T extends Entidade> implements IDao<T> {

    protected abstract String getNomeTabela();

    protected abstract String getSqlInserir();

    protected abstract void preencherInsercao(
            PreparedStatement comando, T objeto
    ) throws SQLException;

    protected abstract String getSqlAtualizar();

    protected abstract void preencherAtualizacao(
            PreparedStatement comando, T objeto
    ) throws SQLException;

    protected abstract T mapear(ResultSet resultado) throws SQLException;

    @Override
    public void salvar(T objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("Objeto não pode ser nulo.");
        }

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(
                     getSqlInserir(), Statement.RETURN_GENERATED_KEYS)) {

            preencherInsercao(comando, objeto);
            comando.executeUpdate();

            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    objeto.setId(chaves.getInt(1));
                } else {
                    throw new SQLException("ID não foi gerado.");
                }
            }

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao salvar em " + getNomeTabela()
                            + ": " + erro.getMessage(), erro
            );
        }
    }

    @Override
    public void atualizar(T objeto) {
        if (objeto == null || objeto.getId() == null) {
            throw new IllegalArgumentException(
                    "Informe um objeto com ID para atualizar."
            );
        }

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                     conexao.prepareStatement(getSqlAtualizar())) {

            preencherAtualizacao(comando, objeto);

            int linhas = comando.executeUpdate();

            if (linhas == 0) {
                throw new IllegalArgumentException(
                        "Registro não encontrado em " + getNomeTabela()
                );
            }

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao atualizar: " + erro.getMessage(), erro
            );
        }
    }

    @Override
    public void excluir(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Informe o ID.");
        }

        String sql = "DELETE FROM " + getNomeTabela() + " WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            comando.executeUpdate();

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao excluir: " + erro.getMessage(), erro
            );
        }
    }

    @Override
    public T buscarPorId(Integer id) {
        if (id == null) {
            return null;
        }

        String sql = "SELECT * FROM " + getNomeTabela() + " WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return mapear(resultado);
                }
            }

            return null;

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao buscar: " + erro.getMessage(), erro
            );
        }
    }

    @Override
    public List<T> listarTodos() {
        List<T> lista = new ArrayList<>();

        String sql = "SELECT * FROM " + getNomeTabela() + " ORDER BY id";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapear(resultado));
            }

            return lista;

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao listar: " + erro.getMessage(), erro
            );
        }
    }
}
