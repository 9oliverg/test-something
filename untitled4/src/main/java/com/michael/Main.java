package com.michael;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.sql.*;

public class Main {
    static void generateDatabase() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        //Docker connection
        //connection = DriverManager.getConnection("jdbc:mysql://db/example?allowPublicKeyRetrieval=true&useSSL=false", "root", "db-vp2lf");
        //Host machine connection
        connection = DriverManager.getConnection("jdbc:mysql://localhost:3306?allowPublicKeyRetrieval=true&useSSL=false", "root", "db-vp2lf");
        Statement stmt = connection.createStatement();
        stmt.executeUpdate("USE test;");
        stmt.executeUpdate("DROP TABLE IF EXISTS students");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (id int NOT NULL PRIMARY KEY,name varchar(64),email varchar(64),dateofbirth varchar(20),UNIQUE (id))");
        System.out.println("Database created successfully");
    }
    static void startWebServer() throws IOException, SQLException, ClassNotFoundException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Create a context for a specific path and set the handler
        server.createContext("/", new MyHandler());

        // Start the server
        server.setExecutor(null); // Use the default executor
        server.start();
    }

    static Connection connection;
    public static void main(String[] args) throws Exception {
        generateDatabase();
        startWebServer();

    }

    static class MyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if(exchange.getRequestURI().toString().contains("/del")){
                System.out.println(exchange.getRequestURI().getQuery());
                try{
                    Statement stmt = connection.createStatement();
                    stmt.executeUpdate("DELETE FROM students where id ="+exchange.getRequestURI().getQuery().split("=")[1]);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            };

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if(exchange.getRequestMethod().equals("GET")) {
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM students");
                    StringBuilder response = new StringBuilder();
                    while (rs.next()) {
                        response.append(rs.getString("name"));
                    }
                    exchange.sendResponseHeaders(200, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.toString().getBytes());
                    os.close();

                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if(exchange.getRequestMethod().equals("POST")) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                int b;
                StringBuilder buf = new StringBuilder();
                while ((b = br.read()) != -1) {
                    buf.append((char) b);
                }
                br.close();
                isr.close();
                System.out.println(buf.toString());
                String[] arr =  buf.toString().split("&");
                int id = 0;
                String name = "";
                String email = "";
                String dateofbirth = "";
                for(int i = 0; i < arr.length; i++){
                    String[] temp = arr[i].split("=");
                    if(temp[0].equals("id")) {
                        id = Integer.parseInt(temp[1]);
                    }
                    else if(temp[0].equals("name")) {
                        name = temp[1];
                    }
                    else if(temp[0].equals("email")) {
                        email = temp[1];
                    }
                    else if(temp[0].equals("dateofbirth")) {
                        dateofbirth = temp[1];
                    }
                }
                try {
                    Statement stmt = connection.createStatement();
                    stmt.executeUpdate("INSERT into students values(" + id + ",'" + name + "','" + email + "','" + dateofbirth + "'" + ")");
                    exchange.sendResponseHeaders(200,0);
                } catch (Exception e) {
                    exchange.sendResponseHeaders(400,0);
                }
            }
        }
    }
}