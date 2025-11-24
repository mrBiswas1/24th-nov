package com.kodewala.kodekart.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

	private static String URL = "jdbc:mysql://localhost:3306/kodekart";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "8001323291";

	static {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			System.out.println("MySQL jdbc driver registered successfully");
		} catch (ClassNotFoundException e) {
			System.err.println("MySQL jdbc driver not found!");
			e.printStackTrace();
		}
	}

	public static Connection getConnection() {
		try {
			return DriverManager.getConnection(URL, USERNAME, PASSWORD);
		} catch (SQLException e) {

			System.err.println("Faild to connect to database: " + URL);
			e.printStackTrace();
			return null;

		}
	}

	public static void closeConnection(Connection connection) {
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	

}
