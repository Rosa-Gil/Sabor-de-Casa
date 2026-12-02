package dao;

import model.CategoriaCusto;
import model.Custo;
import model.UnidadeMedida;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// associa os atributos da classe Custo com as colunas da tabela custos.
public class CustoDAO extends AbstractDAO<Custo> {

    @Override
    protected String getNomeTabela() {
        return "custos";
    }

    @Override
    protected String getSqlInserir() {
        return "INSERT INTO custos "
                + "(produto, quantidade, data_compra, unidade, "
                + "local_compra, valor_unitario, valor_total, categoria) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected void preencherInsercao(
            PreparedStatement comando, Custo custo
    ) throws SQLException {

        comando.setString(1, custo.getProduto());
        comando.setBigDecimal(2, custo.getQuantidade());
        comando.setDate(3, Date.valueOf(custo.getData()));
        comando.setString(4, custo.getUnidade().name());
        comando.setString(5, custo.getLocalCompra());
        comando.setBigDecimal(6, custo.getValorUnitario());
        comando.setBigDecimal(7, custo.getValorTotal());
        comando.setString(8, custo.getCategoria().name());
    }

    @Override
    protected String getSqlAtualizar() {
        return "UPDATE custos SET produto = ?, quantidade = ?, "
                + "data_compra = ?, unidade = ?, local_compra = ?, "
                + "valor_unitario = ?, valor_total = ?, categoria = ? "
                + "WHERE id = ?";
    }

    @Override
    protected void preencherAtualizacao(
            PreparedStatement comando, Custo custo
    ) throws SQLException {

        preencherInsercao(comando, custo);
        comando.setInt(9, custo.getId());
    }

    //recupera os dados e converte datas e enums para seus tipos Java.
    @Override
    protected Custo mapear(ResultSet resultado) throws SQLException {

        Custo custo = new Custo(
                resultado.getString("produto"),
                resultado.getBigDecimal("quantidade"),
                UnidadeMedida.valueOf(resultado.getString("unidade")),
                resultado.getDate("data_compra").toLocalDate(),
                resultado.getString("local_compra"),
                resultado.getBigDecimal("valor_unitario"),
                resultado.getBigDecimal("valor_total"),
                CategoriaCusto.valueOf(resultado.getString("categoria"))
        );

        custo.setId(resultado.getInt("id"));

        return custo;
    }
}
