package application;

import javafx.application.Application;
import java.sql.Connection;
import java.sql.Statement;

public class Main {
	public static void main(String[] args) {
		System.out.println("Initializing Food System...");

		try (Connection conn = DatabaseHandler.getConnection()) {
			String createTable = "CREATE TABLE IF NOT EXISTS users (" + "id INT AUTO_INCREMENT PRIMARY KEY, "
					+ "full_name VARCHAR(100), " + "email VARCHAR(100) UNIQUE, " + "password VARCHAR(100), "
					+ "role VARCHAR(20))";
			Statement stmt = conn.createStatement();
			stmt.execute(createTable);
			System.out.println("✅ Database Ready.");
		} catch (Exception e) {
			System.err.println("❌ Initialization Failed: " + e.getMessage());
		}

		Application.launch(LoginApp.class, args);
	}
}