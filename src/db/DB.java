package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DB {

	private static Connection conn = null;
	
	public static Connection getConnection() {
		if (conn == null) {
			try {
				Properties props = loadProperties();
				String url = props.getProperty("dburl");
				conn = DriverManager.getConnection(url, props);
			}
			catch (SQLException e) {
				throw new DbException(e.getMessage());
			}
		}
		return conn;
	}
	
	public static void closeConnection() {
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException e) {
				throw new DbException(e.getMessage());
			}
		}
	}
	
	public static void closeStatement(Statement st) {
		if (st != null) {
			try {
				st.close();
			} catch (SQLException e) {
				throw new DbException(e.getMessage());
			}
		}
	}
	
	public static void closeResultSet(ResultSet rs) {
		if (rs != null) {
			try {
				rs.close();
			} catch (SQLException e) {
				throw new DbException(e.getMessage());
			}
		}
	}
	
	private static Properties loadProperties() {
		try {
			Properties props = new Properties();
			// Tenta carregar do classpath primeiro (funciona no IntelliJ quando está em src)
			java.io.InputStream inputStream = DB.class.getClassLoader().getResourceAsStream("db.properties");
			if (inputStream != null) {
				props.load(inputStream);
				inputStream.close();
				return props;
			}
			// Se não encontrar no classpath, tenta do diretório raiz do projeto
			java.io.File file = new java.io.File("db.properties");
			if (file.exists()) {
				try (FileInputStream fs = new FileInputStream(file)) {
					props.load(fs);
					return props;
				}
			}
			throw new DbException("Arquivo db.properties não encontrado. Procurei no classpath e no diretório raiz do projeto.");
		}
		catch (IOException e) {
			throw new DbException("Erro ao carregar arquivo db.properties: " + e.getMessage());
		}
	}
}
