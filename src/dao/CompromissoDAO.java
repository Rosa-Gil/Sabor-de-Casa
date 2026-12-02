package dao;

import model.Cliente;
import model.Compromisso;
import model.TipoCompromisso;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

// relaciona a classe Compromisso com a tabela compromissos.
public class CompromissoDAO extends AbstractDAO<Compromisso> {

    private final ClienteDAO clienteDAO;

    public CompromissoDAO() {
        this(new ClienteDAO());
    }

    public CompromissoDAO(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    @Override
    protected String getNomeTabela() {
        return "compromissos";
    }

    @Override
    protected String getSqlInserir() {
        return "INSERT INTO compromissos "
                + "(data_hora, titulo, tipo, cliente_id, concluido) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    protected void preencherInsercao(
            PreparedStatement comando, Compromisso compromisso
    ) throws SQLException {

        comando.setTimestamp(
                1, Timestamp.valueOf(compromisso.getDataHora())
        );

        comando.setString(2, compromisso.getTitulo());
        comando.setString(3, compromisso.getTipo().name());

        if (compromisso.getCliente() == null) {
            comando.setNull(4, Types.INTEGER);
        } else {
            comando.setInt(4, compromisso.getCliente().getId());
        }

        comando.setBoolean(5, compromisso.getConcluido());
    }

    @Override
    protected String getSqlAtualizar() {
        return "UPDATE compromissos SET data_hora = ?, titulo = ?, "
                + "tipo = ?, cliente_id = ?, concluido = ? WHERE id = ?";
    }

    @Override
    protected void preencherAtualizacao(
            PreparedStatement comando, Compromisso compromisso
    ) throws SQLException {

        preencherInsercao(comando, compromisso);
        comando.setInt(6, compromisso.getId());
    }

    // relaciona a classe Compromisso com a tabela compromissos.
    @Override
    protected Compromisso mapear(ResultSet resultado) throws SQLException {

        int clienteId = resultado.getInt("cliente_id");
        Cliente cliente = null;

        if (!resultado.wasNull()) {
            cliente = clienteDAO.buscarPorId(clienteId);

            if (cliente == null) {
                throw new SQLException("Cliente do compromisso não encontrado.");
            }
        }

        Compromisso compromisso = new Compromisso(
                resultado.getTimestamp("data_hora").toLocalDateTime(),
                resultado.getString("titulo"),
                TipoCompromisso.valueOf(resultado.getString("tipo")),
                cliente
        );

        compromisso.setId(resultado.getInt("id"));
        compromisso.setConcluido(resultado.getBoolean("concluido"));

        return compromisso;
    }
}
