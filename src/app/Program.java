package app;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import db.DB;
import entities.Order;
import entities.OrderStatus;
import entities.Product;

public class Program {

	public static void main(String[] args) throws SQLException {
		
		Connection conn = null;
		Statement st = null;
		ResultSet rs = null;
		
		try {
			conn = DB.getConnection();
			st = conn.createStatement();
			rs = st.executeQuery("SELECT * FROM tb_order\n" +
					"INNER JOIN tb_order_product ON tb_order.id = tb_order_product.order_id\n" +
					"INNER JOIN tb_product ON tb_product.id = tb_order_product.product_id");

			Map<Long, Order> map = new HashMap<>();
			Map<Long, Product> prods = new HashMap<>();
			while (rs.next()) {
				Long orderId = rs.getLong("order_id");
				if(map.get(orderId) == null) {
					Order order = new Order();
					map.put(orderId, order);
				}

				Long productId = rs.getLong("product_id");
				if(prods.get(productId) == null) {
					Product product = new Product();
					prods.put(productId, product);
				}
				map.get(orderId).getProducts().add(prods.get(productId));
			}
			for(Long orderId : map.keySet()) {
				System.out.println(map.get(orderId));
				for(Product p : map.get(orderId).getProducts()) {
					System.out.println(p);
				}
				System.out.println();
			}
		}
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.closeResultSet(rs);
			DB.closeStatement(st);
			DB.closeConnection();
		}
	}
}
