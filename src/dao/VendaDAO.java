package dao;

import model.Cliente;
import model.Venda;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import dto.VendaDTO;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

// relaciona a classe Venda com a tabela vendas e seu cliente associado.
public class VendaDAO extends AbstractDAO<Venda> {

    private final ClienteDAO clienteDAO;

    public VendaDAO() {
        this(new ClienteDAO());
    }

    public VendaDAO(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    @Override
    protected String getNomeTabela() {
        return "vendas";
    }

    @Override
    protected String getSqlInserir() {
        return "INSERT INTO vendas "
                + "(data_venda, cliente_id, produto, quantidade, "
                + "valor_unitario, valor_total) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected void preencherInsercao(
            PreparedStatement comando, Venda venda
    ) throws SQLException {

        comando.setDate(1, Date.valueOf(venda.getData()));
        comando.setInt(2, venda.getCliente().getId());
        comando.setString(3, venda.getProduto());
        comando.setBigDecimal(4, venda.getQuantidade());
        comando.setBigDecimal(5, venda.getValorUnitario());
        comando.setBigDecimal(6, venda.getValorTotal());
    }

    @Override
    protected String getSqlAtualizar() {
        return "UPDATE vendas SET data_venda = ?, cliente_id = ?, "
                + "produto = ?, quantidade = ?, valor_unitario = ?, "
                + "valor_total = ? WHERE id = ?";
    }

    @Override
    protected void preencherAtualizacao(
            PreparedStatement comando, Venda venda
    ) throws SQLException {

        preencherInsercao(comando, venda);
        comando.setInt(7, venda.getId());
    }

    // recupera a venda e reconstrói o relacionamento com Cliente.
    @Override
    protected Venda mapear(ResultSet resultado) throws SQLException {

        Integer clienteId = resultado.getInt("cliente_id");

        Cliente cliente = clienteDAO.buscarPorId(clienteId);

        if (cliente == null) {
            throw new SQLException("Cliente da venda não encontrado.");
        }

        Venda venda = new Venda(
                resultado.getDate("data_venda").toLocalDate(),
                cliente,
                resultado.getString("produto"),
                resultado.getBigDecimal("quantidade"),
                resultado.getBigDecimal("valor_unitario"),
                resultado.getBigDecimal("valor_total")
        );

        venda.setId(resultado.getInt("id"));

        return venda;
    }

    // DTO: consulta as vendas e os clientes e transforma os resultados em objetos VendaDTO.
    public List<VendaDTO> listarDTOs() {

        List<VendaDTO> lista = new ArrayList<>();

        String sql = "SELECT v.id, v.data_venda, c.nome AS nome_cliente, "
                + "v.produto, v.quantidade, v.valor_unitario, v.valor_total "
                + "FROM vendas v "
                + "INNER JOIN clientes c ON c.id = v.cliente_id "
                + "ORDER BY v.id";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {

                VendaDTO venda = new VendaDTO(
                        resultado.getInt("id"),
                        resultado.getDate("data_venda").toLocalDate(),
                        resultado.getString("nome_cliente"),
                        resultado.getString("produto"),
                        resultado.getBigDecimal("quantidade"),
                        resultado.getBigDecimal("valor_unitario"),
                        resultado.getBigDecimal("valor_total")
                );

                lista.add(venda);
            }

            return lista;

        } catch (SQLException erro) {
            throw new IllegalStateException(
                    "Erro ao listar vendas para relatório: "
                            + erro.getMessage(), erro
            );
        }
    }
}
