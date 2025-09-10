package Three_Tier;

import dto.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.util.Vector;

public class Client extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtId, txtName, txtClass, txtEmail, txtHometown;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public Client() {
        setTitle("Student Manager - Client");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Class", "Email", "Hometown"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        txtId = new JTextField();
        txtName = new JTextField();
        txtClass = new JTextField();
        txtEmail = new JTextField();
        txtHometown = new JTextField();

        formPanel.add(new JLabel("ID:")); formPanel.add(txtId);
        formPanel.add(new JLabel("Name:")); formPanel.add(txtName);
        formPanel.add(new JLabel("Class:")); formPanel.add(txtClass);
        formPanel.add(new JLabel("Email:")); formPanel.add(txtEmail);
        formPanel.add(new JLabel("Hometown:")); formPanel.add(txtHometown);

        JPanel buttonPanel = new JPanel();
        JButton btnInsert = new JButton("Insert");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");

        buttonPanel.add(btnInsert); buttonPanel.add(btnEdit); buttonPanel.add(btnDelete);

        add(scrollPane, BorderLayout.CENTER);
        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        connectServerAndListen();

        btnInsert.addActionListener(e -> insertStudent());
        btnEdit.addActionListener(e -> editStudent());
        btnDelete.addActionListener(e -> deleteStudent());


        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(model.getValueAt(row, 0).toString());
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtClass.setText(model.getValueAt(row, 2).toString());
                    txtEmail.setText(model.getValueAt(row, 3).toString());
                    txtHometown.setText(model.getValueAt(row, 4).toString());
                }
            }
        });
    }

    private void connectServerAndListen() {
        try {
            socket = new Socket("localhost", 1234);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            new Thread(() -> {
                try {
                    while (true) {
                        Object obj = in.readObject();
                        if (obj instanceof Vector) {
                            @SuppressWarnings("unchecked")
                            Vector<Vector<String>> data = (Vector<Vector<String>>) obj;
                            SwingUtilities.invokeLater(() -> {
                                model.setRowCount(0);
                                for (Vector<String> r : data) model.addRow(r);
                            });
                        }
                    }
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Mất kết nối tới server");
                        System.exit(0);
                    });
                }
            }).start();

            out.writeUTF("LOAD"); out.flush();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không kết nối server: " + e.getMessage());
            System.exit(0);
        }
    }

    private void insertStudent() {
        try {
            out.writeUTF("INSERT"); out.flush();
            Student st = new Student(txtId.getText(), txtName.getText(), txtClass.getText(),
                    txtEmail.getText(), txtHometown.getText());
            out.writeObject(st); out.flush();

            // clear textfields after insert
            txtId.setText(""); txtName.setText(""); txtClass.setText(""); txtEmail.setText(""); txtHometown.setText("");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void editStudent() {
        try {
            out.writeUTF("EDIT"); out.flush();
            Student st = new Student(txtId.getText(), txtName.getText(), txtClass.getText(),
                    txtEmail.getText(), txtHometown.getText());
            out.writeObject(st); out.flush();

            // clear textfields after edit
            txtId.setText(""); txtName.setText(""); txtClass.setText(""); txtEmail.setText(""); txtHometown.setText("");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void deleteStudent() {
        try {
            out.writeUTF("DELETE"); out.flush();
            out.writeUTF(txtId.getText()); out.flush();
            // clear id (optionally)
            txtId.setText("");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}
