package Three_Tier;

import database.JDBCUtil;
import dto.Student;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class Server {
    private static Vector<ObjectOutputStream> clientOutputs = new Vector<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(1234)) {
            System.out.println("✅ Server started on port 1234...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("📌 Client connected: " + socket);

                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                clientOutputs.add(out);

                new Thread(() -> handleClient(in, out)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(ObjectInputStream in, ObjectOutputStream out) {
        try {
            while (true) {
                String command = in.readUTF();
                if (command.equals("LOAD")) {
                    sendAllClients(loadStudents());
                } else if (command.equals("INSERT")) {
                    Student st = (Student) in.readObject();
                    insertStudent(st);
                    sendAllClients(loadStudents());
                } else if (command.equals("EDIT")) {
                    Student st = (Student) in.readObject();
                    updateStudent(st);
                    sendAllClients(loadStudents());
                } else if (command.equals("DELETE")) {
                    String id = in.readUTF();
                    deleteStudent(id);
                    sendAllClients(loadStudents());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Client disconnected");
        }
    }

    private static Vector<Vector<String>> loadStudents() {
        Vector<Vector<String>> data = new Vector<>();
        try (Connection conn = JDBCUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM student")) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("class"));
                row.add(rs.getString("email"));
                row.add(rs.getString("hometown"));
                data.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    private static void insertStudent(Student st) throws SQLException {
        try (Connection conn = JDBCUtil.getConnection()) {
            String sql = "INSERT INTO student(id,name,class,email,hometown) VALUES(?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, st.getId());
            ps.setString(2, st.getName());
            ps.setString(3, st.getClassName());
            ps.setString(4, st.getEmail());
            ps.setString(5, st.getHometown());
            ps.executeUpdate();
        }
    }

    private static void updateStudent(Student st) throws SQLException {
        try (Connection conn = JDBCUtil.getConnection()) {
            String sql = "UPDATE student SET name=?, class=?, email=?, hometown=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, st.getName());
            ps.setString(2, st.getClassName());
            ps.setString(3, st.getEmail());
            ps.setString(4, st.getHometown());
            ps.setString(5, st.getId());
            ps.executeUpdate();
        }
    }

    private static void deleteStudent(String id) throws SQLException {
        try (Connection conn = JDBCUtil.getConnection()) {
            String sql = "DELETE FROM student WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    private static void sendAllClients(Vector<Vector<String>> data) {
        for (ObjectOutputStream out : clientOutputs) {
            try {
                out.reset(); // clear cache để tránh gửi dữ liệu cũ
                out.writeObject(data);
                out.flush();
            } catch (IOException e) {
                System.out.println("⚠️ Một client không nhận được dữ liệu");
            }
        }
    }
}

