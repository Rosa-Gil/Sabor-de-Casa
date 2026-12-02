package dao;

import model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// relaciona os atributos da classe Cliente com a tabela clientes.
public class ClienteDAO extends AbstractDAO<Cliente> {

    @Override
    protected String getNomeTabela() {
        return "clientes";
    }

    @Override
    protected String getSqlInserir() {
        return "INSERT INTO clientes (nome, telefone) VALUES (?, ?)";
    }

    @Override
    protected void preencherInsercao(
            PreparedStatement comando, Cliente cliente
    ) throws SQLException {

        comando.setString(1, cliente.getNome());
        comando.setString(2, cliente.getTelefone());
    }

    @Override
    protected String getSqlAtualizar() {
        return "UPDATE clientes SET nome = ?, telefone = ? WHERE id = ?";
    }

    @Override
    protected void preencherAtualizacao(
            PreparedStatement comando, Cliente cliente
    ) throws SQLException {

        comando.setString(1, cliente.getNome());
        comando.setString(2, cliente.getTelefone());
        comando.setInt(3, cliente.getId());
    }

    // transforma um registro do banco em um objeto Cliente.
    @Override
    protected Cliente mapear(ResultSet resultado) throws SQLException {

        Cliente cliente = new Cliente(
                resultado.getString("nome"),
                resultado.getString("telefone")
        );

        cliente.setId(resultado.getInt("id"));

        return cliente;
    }
}
