package com.michael;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    static Connection connection;
    static void connectToDatabase() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        //Docker connection
        //connection = DriverManager.getConnection("jdbc:mysql://db/example?allowPublicKeyRetrieval=true&useSSL=false", "root", "db-vp2lf");
        //Host machine connection
        connection = DriverManager.getConnection("jdbc:mysql://localhost:3306?allowPublicKeyRetrieval=true&useSSL=false", "root", "db-vp2lf");
        Statement stmt = connection.createStatement();
        stmt.executeUpdate("USE test;");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (id int NOT NULL PRIMARY KEY,name varchar(64),email varchar(64),dateofbirth varchar(20),UNIQUE (id))");
        System.out.println("Database created successfully");
    }
    public static void main(String[] args) throws Exception {
        connectToDatabase();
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
            if(exchange.getRequestURI().toString().contains("/teacher")){
                System.out.println(exchange.getRequestURI().getQuery());
                try{
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM students where id ="+exchange.getRequestURI().getQuery().split("=")[1]);
                    while(rs.next()){
                        System.out.println(rs.getInt("name"));
                    }
                    exchange.sendResponseHeaders(200, 0);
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
                    ArrayList<String> output = new ArrayList<String>();
                    while (rs.next()) {
                        StringBuilder line = new StringBuilder();
                        line.append(rs.getString("id"));
                        line.append(","+rs.getString("name"));
                        line.append(","+rs.getString("email"));
                        line.append(","+rs.getString("dateofbirth"));
                        output.add(line.toString());
                    }
                    StringBuilder response = new StringBuilder();
                    for (String s:output){
                        response.append(s);
                        response.append("\n");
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
            if(exchange.getRequestMethod().equals("PUT")){
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                int b;
                StringBuilder buf = new StringBuilder();
                while ((b = br.read()) != -1) {
                    buf.append((char) b);
                }
                br.close();
                isr.close();
                System.out.println(URLDecoder.decode(buf.toString(), "UTF-8"));
                String[] a =  URLDecoder.decode(buf.toString(), "UTF-8").split("&");
                String name = "";
                String email = "";
                String dateofbirth = "";
                String stringId = exchange.getRequestURI().getQuery().split("=")[1];
                try{
                    double d =  Double.parseDouble(stringId);
                }
                catch (NumberFormatException e){
                    System.out.println("test");
                    String response = "Error with ID";
                    exchange.sendResponseHeaders(400, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
                int id =  Integer.parseInt(stringId);
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("Select from students where id=" + id);
                    while(rs.next()){
                        name =  rs.getString("name");
                        email =  rs.getString("email");
                        dateofbirth =  rs.getString("dateofbirth");
                    }
                }
                catch (SQLException e) {
                    System.out.println("test");
                    String response = "Error with ID";
                    exchange.sendResponseHeaders(400, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
                for(int i=0;i<a.length;i++){
                    if(a[i].split("=")[0].compareTo("name") == 0){
                        name =  a[i].split("=")[1];
                    }
                    if(a[i].split("=")[0].compareTo("email") == 0){
                        email =  a[i].split("=")[1];
                    }
                    if(a[i].split("=")[0].compareTo("dateofbirth") == 0){
                        dateofbirth =  a[i].split("=")[1];
                    }
                }
                try{
                    System.out.println("Update students set name='"+name+"',email='"+email+"',dateofbirth='"+dateofbirth+"' where id="+id+"");
                    Statement stmt = connection.createStatement();
                    stmt.executeUpdate("Update students set name='"+name+"',email='"+email+"',dateofbirth='"+dateofbirth+"' where id="+id+"");
                }
                catch (SQLException e) {
                    exchange.sendResponseHeaders(400, 0);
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
                String[] data =  buf.toString().split("=");
                String[] lines =  data[1].split("%0A");

                for(int i = 0;i<lines.length;i++){
                    String[] sqlData = lines[i].split("%2C");
                    for(int j = 0;j<sqlData.length;j++){
                        System.out.println(sqlData[j]);
                    }

                    try {
                        Statement stmt = connection.createStatement();
                        System.out.println("insert into students values("+sqlData[0]+",'"+sqlData[1]+"','"+sqlData[2]+"','"+sqlData[3]+"');");
                        stmt.executeUpdate("insert into students values("+sqlData[0]+",'"+sqlData[1]+"','"+sqlData[2]+"','"+sqlData[3]+"');");
                    } catch (SQLException e) {
                        e.printStackTrace();
                        exchange.sendResponseHeaders(400,0);
                    }
                }
                exchange.sendResponseHeaders(200,0);
            }
        }
    }
    static void startWebServer() throws IOException, SQLException, ClassNotFoundException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Create a context for a specific path and set the handler
        server.createContext("/", new MyHandler());

        // Start the server
        server.setExecutor(null); // Use the default executor
        server.start();
    }
}