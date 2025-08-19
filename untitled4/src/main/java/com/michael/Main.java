package com.michael;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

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

        System.out.println("Database created successfully");
    }
    public static void main(String[] args) throws Exception {
        connectToDatabase();
        PopulateTable pT = new PopulateTable(connection);

        /*
        pT.dropTables();
        pT.createTables();
        pT.populateTables(new String[]{"students", "teachers", "class", "attendance"});

         */
        startWebServer();


    }

    static class MyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
  


            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            //Create a new class
            if(exchange.getRequestURI().toString().substring(0,16).compareTo("/classSubmission") == 0){
                ArrayList<String> body = new ArrayList<>(Arrays.asList(getBody(exchange).split("&")));
                HashMap<String,String> a = new HashMap<String,String>();
                for(String s : body){
                    String[] temp = s.split("=");
                    a.put(temp[0],temp[1]);
                }
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("select * from class");
                    ArrayList<String> links = new ArrayList<>();
                    while (rs.next()) {
                        links.add(rs.getString("uniquelink"));
                        System.out.println(rs.getString("uniquelink"));
                    }
                    rs.close();
                    String link = generateRandomLink(32);
                    while(links.contains(link)){
                        link = generateRandomLink(32);
                    }
                    System.out.println(link);
                }
                catch (SQLException e){
                    sendResult(exchange,"Error",400);
                }
            }

            //Submit attendance for students with unique link
            else if(exchange.getRequestURI().toString().substring(0,7).compareTo("/signin") == 0){
                Headers a = exchange.getRequestHeaders();
                StringBuilder forensics =  new StringBuilder();
                for (String key : a.keySet()) {
                    forensics.append(key + ": " + a.get(key)+",");
                }
                System.out.println(forensics.toString());
                String uniquelink = exchange.getRequestURI().toString().substring(8,40);
                System.out.println(uniquelink);
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("select * from attendance where uniquelink='"+uniquelink+"'");
                    while(rs.next()){
                        System.out.println(rs.getString("studentId"));
                    }
                    stmt.executeUpdate("update attendance set attended=1,data='"+forensics.toString()+"' where uniquelink='"+uniquelink+"'");
                    sendResult(exchange,"Congratulations",200);
                }
                catch (SQLException e){
                    sendResult(exchange,"Error",400);
                }
            }
            //View class with unique link
            else if(exchange.getRequestURI().toString().substring(0,10).compareTo("/viewClass") == 0){
                String uniquelink = exchange.getRequestURI().toString().substring(11,43);
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("Select * from class");
                    while(rs.next()){
                        if(rs.getString("uniquelink").equals(uniquelink)){
                            System.out.println("Success");
                            System.out.println(rs.getString("id"));
                            int id = rs.getInt("id");
                            String classname = rs.getString("classname");
                            StringBuilder students = new StringBuilder();
                            students.append(classname).append("\n");
                            ResultSet rs2 =  stmt.executeQuery("Select * from attendance inner join students where attendance.studentId = students.id and attendance.classId="+id);
                            while(rs2.next()){
                                if (rs2.getInt("classId") == id){
                                    students.append(rs2.getString("name") + "\n");
                                }
                            }
                            sendResult(exchange,students.toString(),200);
                        }
                    }

                } catch (SQLException e) {
                    sendResult(exchange,"Issue",400);
                }

            }

            //Sign into class with unique link
            else if(exchange.getRequestURI().toString().substring(0,12).compareTo("/signInClass") == 0){
                System.out.println(exchange.getRequestURI().toString().substring(13,45));
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("Select * from class where uniquelink='"+exchange.getRequestURI().toString().substring(13,45)+"'");
                    HashMap<Integer,String> names = new HashMap<>();
                    int id = 0;
                    while(rs.next()){
                        id = rs.getInt("id");
                    }
                    ResultSet rs2 = stmt.executeQuery("select * from attendance inner join students where students.id = attendance.studentId and classId="+id);
                    while(rs2.next()){
                        names.put(rs2.getInt("id"),rs2.getString("name"));
                    }
                    System.out.println(names);
                    String name = exchange.getRequestURI().getQuery().split("=")[1].replaceAll("\"","");
                    System.out.println(name);
                    for(Integer key : names.keySet()){
                        if(names.get(key).equalsIgnoreCase(name)){
                            System.out.println(key);
                        }
                    }
                } catch (SQLException e) {
                    System.out.println("Error");
                    System.out.println(e.getMessage());
                    throw new RuntimeException(e);
                }

            }
            //Delete all students
            else if(exchange.getRequestMethod().equals("DELETE"))
            {
                System.out.println("To Check");
                try {
                    Statement stmt = connection.createStatement();
    
                  stmt.executeUpdate("Delete from attendance;"); // This one ? 
                  stmt.executeUpdate("Delete from students;");

                    
                } catch (Exception e) {
                    // TODO: handle exception
                }

            }


            //Used localhost:8080/submitAttendance?classId={classId}&studentId={studentId}
            //Use 2 fields, student ID and one other
            //Could potentially email out unique links for submitting attendance
            else if(exchange.getRequestURI().getPath().equals("/submitAttendance")) {
                String[] params = exchange.getRequestURI().getQuery().split("&");
                try{
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("Select * from attendance where classId="+params[0].split("=")[1]+" AND studentId="+params[1].split("=")[1]);
                    if(!rs.next()){
                        sendResult(exchange, "Does not exsist", 400);
                    }
                    else{
                        stmt.executeUpdate("UPDATE attendance set attended=1 where classId="+params[0].split("=")[1]+" AND studentId="+params[1].split("=")[1]);
                        sendResult(exchange, "Complete", 200);
                    }
                }
                catch(SQLException e){
                    sendResult(exchange, "Error updating DB", 400);
                }
            }
            //Used localhost:8080/getAttendance?classId={classId}
            else if(exchange.getRequestURI().getPath().equals("/getAttendance")) {
                String[] params = exchange.getRequestURI().getQuery().split("&");
                try {
                    Statement stmt = connection.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT a.name, b.attended FROM students a, attendance b WHERE a.id = b.studentId AND b.classID = "+params[0].split("=")[1]+";");
                    ArrayList<String> attended = new ArrayList<String>();
                    ArrayList<String> notAttended = new ArrayList<String>();
                    while (rs.next()) {
                        String name = rs.getString("name");
                        if(Integer.parseInt(rs.getString("attended")) == 1){
                            attended.add(name);
                        }
                        else{
                            notAttended.add(name);
                        }
                    }
                    StringBuilder builder = new StringBuilder();
                    builder.append("Did Attend-\n");
                    for(String s:attended){
                        builder.append(s+"\n");
                    }
                    builder.append("Did Not Attend-\n");
                    for(String s:notAttended){
                        builder.append(s+"\n");
                    }
                    sendResult(exchange, builder.toString(), 200);
                } catch (SQLException e) {
                    sendResult(exchange, "Error SQL", 400);
                }
            }
            else if (exchange.getRequestMethod().equals("GET")) {
                //Get Student by ID
                if(exchange.getRequestURI().toString().contains("id")) {
                    try{
                        Statement stmt = connection.createStatement();
                        ResultSet rs = stmt.executeQuery("SELECT * FROM students where id="+exchange.getRequestURI().getQuery().split("=")[1]);
                        StringBuffer output = new StringBuffer();
                        while (rs.next()) {
                            StringBuilder line = new StringBuilder();
                            line.append(rs.getString("id"));
                            line.append("," + rs.getString("name"));
                            line.append("," + rs.getString("email"));
                            line.append("," + rs.getString("dateofbirth"));
                            output.append(line.toString());
                        }
                        sendResult(exchange,output.toString(),200);
                    }
                    catch (SQLException e){
                        sendResult(exchange, "Error returning Students", 400);
                    }
                }
                else{
                    try {
                        Statement stmt = connection.createStatement();
                        ResultSet rs = stmt.executeQuery("SELECT * FROM students");
                        ArrayList<String> output = new ArrayList<String>();
                        while (rs.next()) {
                            String line = rs.getString("id") +
                                    "," + rs.getString("name") +
                                    "," + rs.getString("email") +
                                    "," + rs.getString("dateofbirth");
                            output.add(line);
                        }
                        StringBuilder response = new StringBuilder();
                        for (String s : output) {
                            response.append(s);
                            response.append("\n");
                        }
                        sendResult(exchange, response.toString(), 200);

                    } catch (SQLException e) {
                        sendResult(exchange, "Error returning Students", 400);
                    }
                }
            }
            if (exchange.getRequestMethod().equals("POST")) {
                //CREATE MULTIPLE STUDENTS
                if(exchange.getRequestURI().getPath().contains("/multiple")) {
                    String body = URLDecoder.decode(getBody(exchange), StandardCharsets.UTF_8);
                    String parsed = body.substring(5);
                    String[] splitByLine = parsed.split("\n");
                    for(String s : splitByLine) {
                        Student newStudent = Student.parseStudentCsv(s);
                        System.out.println(newStudent.id);
                        try {
                            Statement stmt = connection.createStatement();
                            stmt.executeUpdate("insert into students values(" + Integer.parseInt(newStudent.id) + ",'" + newStudent.name + "','" + newStudent.email + "','" + newStudent.dateofbirth + "');");
                        } catch (SQLException e) {
                            sendResult(exchange, "Error returning Students", 400);
                        }
                    }
                    sendResult(exchange,"Successfully added Students",200);
                }
                //CREATE NEW STUDENT
                else {
                    String body = URLDecoder.decode(getBody(exchange), StandardCharsets.UTF_8);
                    Student newStudent = Student.parseStudent(body);
                    if (checkifInt(newStudent.id)) {
                        try {
                            Statement stmt = connection.createStatement();
                            System.out.println("insert into students values(" + Integer.parseInt(newStudent.id) + ",'" + newStudent.name + "','" + newStudent.email + "','" + newStudent.dateofbirth + "');");
                            stmt.executeUpdate("insert into students values(" + Integer.parseInt(newStudent.id) + ",'" + newStudent.name + "','" + newStudent.email + "','" + newStudent.dateofbirth + "');");
                            sendResult(exchange, "Inserted successfully", 200);
                        } catch (SQLException e) {
                            e.printStackTrace();
                            sendResult(exchange, "Error with Parameters", 400);
                        }
                    } else {
                        sendResult(exchange, "Error with ID", 400);
                    }
                }
            }
            //Update Student
            if (exchange.getRequestMethod().equals("PUT")) {
                String response = getBody(exchange);
                Student updateStudent = Student.parseStudent(response);
                System.out.println(updateStudent.generateUpdate());
                String stringId = exchange.getRequestURI().getQuery().split("=")[1];
                if(checkifInt(stringId)){
                    try{
                        Statement stmt = connection.createStatement();
                        System.out.println("update students "+updateStudent.generateUpdate()+ "where id="+Integer.parseInt(stringId));
                        stmt.executeUpdate("update students "+updateStudent.generateUpdate()+ " where id="+Integer.parseInt(stringId));
                        sendResult(exchange, "Updated successfully", 200);
                    } catch (SQLException e) {
                        sendResult(exchange, "Error with Params", 400);
                    }
                }
                else{
                    sendResult(exchange, "Error with ID", 400);
                }
            }
            //DELETE BY ID
            if (exchange.getRequestURI().toString().contains("/del")) {
                String stringId = exchange.getRequestURI().getQuery().split("=")[1];
                if (checkifInt(stringId)) {
                    try {
                        Statement stmt = connection.createStatement();
                        stmt.executeUpdate("DELETE FROM students where id =" + exchange.getRequestURI().getQuery().split("=")[1]);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    sendResult(exchange, "Error with ID", 400);
                }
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
    static boolean checkifInt(String s){
        if(s == null || s.isEmpty()){
            return false;
        }
        try{
            double d =  Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }
    static void sendResult(HttpExchange exchange,String s,int code) throws IOException{
        exchange.sendResponseHeaders(code, s.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(s.getBytes());
        os.close();
    }
    static String getBody(HttpExchange exchange) throws IOException{
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
        BufferedReader br = new BufferedReader(isr);
        int b;
        StringBuilder buf = new StringBuilder();
        while ((b = br.read()) != -1) {
            buf.append((char) b);
        }
        br.close();
        isr.close();
        return URLDecoder.decode(buf.toString(), StandardCharsets.UTF_8);
    }
    static String generateRandomLink(int length){
        String Chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < length; i++){
            sb.append(Chars.charAt((int) (Math.random()*Chars.length())));
        }
        return sb.toString();
    }
}
class Student{
    public String id;
    public String name;
    public String email;
    public String dateofbirth;
    public Student(String id, String name, String email, String dateofbirth) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.dateofbirth = dateofbirth;
    }
    static Student parseStudent(String s){
        String[] data = s.split("&");
        String stringId = "";
        String name = "";
        String email = "";
        String dateofbirth = "";

        for (int i = 0; i < data.length; i++) {
            System.out.println(data[i]);
            if (data[i].split("=")[0].compareTo("id") == 0) {
                stringId = data[i].split("=")[1];
            }
            if (data[i].split("=")[0].compareTo("name") == 0) {
                name = data[i].split("=")[1];
            }
            if (data[i].split("=")[0].compareTo("email") == 0) {
                email = data[i].split("=")[1];
            }
            if (data[i].split("=")[0].compareTo("dateofbirth") == 0) {
                dateofbirth = data[i].split("=")[1];
            }
        }
        return new Student(stringId,name,email,dateofbirth);
    }
    static Student parseStudentCsv(String s) {
        String[] data = s.split(",");
        return new Student(data[0],data[1],data[2],data[3]);
    }
    public String generateUpdate(){
        String res = "set ";
        if(!(this.name == null || this.name.isEmpty())){
            res += "name='"+this.name+"',";
        }
        if(!(this.email == null || this.email.isEmpty())){
            res += "email='"+this.email+"',";
        }
        if(!(this.dateofbirth == null || this.dateofbirth.isEmpty())){
            res += "dateofbirth='"+this.dateofbirth+"',";
        }
        return res.substring(0,res.length()-1);
    }
}