package com.michael;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class PopulateTable {
    Connection con;

    public PopulateTable(Connection con) {
        this.con = con;
    }

    public void dropTables() throws SQLException {
        Statement stmt = this.con.createStatement();
        stmt.executeUpdate("DROP TABLE IF EXISTS attendance;");
        stmt.executeUpdate("DROP TABLE IF EXISTS class;");
        stmt.executeUpdate("DROP TABLE IF EXISTS teachers;");
        stmt.executeUpdate("DROP TABLE IF EXISTS students;");
    }

    public void createTables() throws SQLException {
        Statement stmt = this.con.createStatement();
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (id int NOT NULL PRIMARY KEY,name varchar(64),email varchar(64),dateofbirth varchar(20),UNIQUE (id))");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS teachers (id int NOT NULL PRIMARY KEY,name varchar(64),email varchar(64),room varchar(20),UNIQUE (id))");
        //Duration, Date, Name, Description
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS class (id int NOT NULL AUTO_INCREMENT,classname varchar(64),teacherId int,starttime datetime,duration time,room varchar(20),uniquelink varchar(32),UNIQUE (id),PRIMARY KEY(id),FOREIGN KEY (teacherId) REFERENCES teachers(id))");
        //Ip address, Browser Footprint, Various forms of attendance(Remote, in person, others?)(Time pending), Time
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS attendance (classID int,studentId int,attended int,uniquelink varchar(32),data varchar(1000), FOREIGN KEY (ClassID) REFERENCES class(id),FOREIGN KEY (studentId) REFERENCES students(id))");
    }

    public void populateTables(String[] tables) throws SQLException {
        try{
            for(String table : tables){
                Statement stmt = this.con.createStatement();
                File file = new File("src/main/resources/"+table+".txt");
                Scanner fileReader = new Scanner(file);
                while (fileReader.hasNextLine()) {
                    String data = fileReader.nextLine();
                    System.out.println(data);
                    stmt.executeUpdate(data);
                }
                fileReader.close();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}