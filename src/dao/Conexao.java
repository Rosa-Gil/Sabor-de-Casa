package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

// PERSISTÊNCIA JDBC.
public class Conexao {

    public static Connection conectar() throws SQLException {
        Properties propriedades = new Properties();

        try (FileInputStream arquivo =
                     new FileInputStream("config.properties")) {

            propriedades.load(arquivo);

        } catch (IOException erro) {
            throw new SQLException(
                    "Não foi possível carregar config.properties", erro
            );
        }

        String url = propriedades.getProperty("db.url");
        String usuario = propriedades.getProperty("db.usuario");
        String senha = propriedades.getProperty("db.senha");

        if (url == null || usuario == null || senha == null) {
            throw new SQLException("Configurações do banco incompletas.");
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}
