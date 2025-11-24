package com.kodewala.kodekart.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.kodewala.kodekart.bean.Order;
import com.kodewala.kodekart.bean.OrderItem;
import com.kodewala.kodekart.bean.Product;
import com.kodewala.kodekart.util.DatabaseConnection;

public class OrderDAO {

	public int createOrder(Order order) {
		String orderQuery = "INSERT INTO orders (user_id, total_amount) VALUES (?, ?)";
		String itemQuery = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

		Connection connection = null;

		try {

			connection = DatabaseConnection.getConnection();
			connection.setAutoCommit(false);

			// create order...

			PreparedStatement orderStatement = connection.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);

			orderStatement.setInt(1, order.getUserId());
			orderStatement.setDouble(2, order.getTotalAmount());
			orderStatement.executeUpdate();

			// get JDBC generated order ID ...

			ResultSet rs = orderStatement.getGeneratedKeys();

			int orderId = 0;
			if (rs.next()) {
				orderId = rs.getInt(1);
			}

			// Add order items...
			PreparedStatement itemStatement = connection.prepareStatement(itemQuery);
			for (OrderItem item : order.getItems()) {
				itemStatement.setInt(1, orderId);
				itemStatement.setInt(2, item.getProductId());
				itemStatement.setInt(3, item.getOrderItemQuantity());
				itemStatement.setDouble(4, item.getOrderItemPrice());

				itemStatement.addBatch();

				// Update product quantity....

				updateProductQuantity(connection, item.getProductId(), item.getOrderItemQuantity());
			}

			itemStatement.executeBatch();
			connection.commit();
			return orderId;

		} catch (SQLException e) {
			if (connection != null) {
				try {
					connection.rollback();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
			e.printStackTrace();
		} finally {
			if (connection != null) {
				try {
					connection.setAutoCommit(true);
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
		return -1;
	}

	private void updateProductQuantity(Connection connection, int productId, int quantity) throws SQLException {
		String query = " UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ? ";

		PreparedStatement statement = connection.prepareStatement(query);

		statement.setInt(1, quantity);
		statement.setInt(2, productId);
		statement.setInt(3, quantity);
		statement.executeUpdate();
	}

	public List<Order> getUserOrders(int userId) {
		List<Order> orders = new ArrayList<>();
		String query = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			statement.setInt(1, userId);

			ResultSet rs = statement.executeQuery();

			while (rs.next()) {
				Order order = new Order();

				order.setoId(rs.getInt("id"));
				order.setUserId(rs.getInt("user_id"));
				order.setOrderDate(rs.getTimestamp("order_date"));
				order.setTotalAmount(rs.getDouble("total_amount"));
				order.setItems(getOrderItems(connection, order.getoId()));
				orders.add(order);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return orders;
	}

	public List<Order> getAllOrders() {
		List<Order> orders = new ArrayList<>();

		String query = "SELECT * FROM orders ORDER BY order_date DESC";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(query)) {

			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {

				Order order = new Order();
				order.setoId(rs.getInt("id"));
				order.setUserId(rs.getInt("user_id"));
				order.setOrderDate(rs.getTimestamp("order_date"));
				order.setTotalAmount(rs.getDouble("total_amount"));
				order.setItems(getOrderItems(conn, order.getoId()));

				orders.add(order);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return orders;

	}

	private List<OrderItem> getOrderItems(Connection conn, int orderId) throws SQLException {

		List<OrderItem> items = new ArrayList<>();
		String query = "SELECT oi.*, p.name FROM order_items oi JOIN products p ON oi.product_id = p.id WHERE oi.order_id = ?";

		PreparedStatement stmt = conn.prepareStatement(query);
		stmt.setInt(1, orderId);
		ResultSet rs = stmt.executeQuery();

		while (rs.next()) {

			OrderItem item = new OrderItem();

			item.setOrderItemId(rs.getInt("id"));
			item.setOrderId(rs.getInt("order_id"));
			item.setProductId(rs.getInt("product_id"));
			item.setOrderItemQuantity(rs.getInt("quantity"));
			item.setOrderItemPrice(rs.getDouble("price"));

			Product product = new Product();

			product.setpId(rs.getInt("product_id"));
			product.setpName(rs.getString("name"));

			item.setProduct(product);

			items.add(item);

		}

		return items;
	}
}
