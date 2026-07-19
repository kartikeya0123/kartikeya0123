package Lion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

public class TeacherStudentDashboardApplication {
    private static Map<String, Student> students = new HashMap<>();
    private static Map<String, Teacher> teachers = new HashMap<>();
    
    public static void main(String[] args) {
        initializeData();
        SwingUtilities.invokeLater(() -> createGUI());
    }
    
    private static void createGUI() {
        JFrame frame = new JFrame("Student-Teacher Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        
        JPanel panel = new JPanel();
        panel.setLayout(null);
        frame.add(panel);
        
        JLabel userLabel = new JLabel("User Type:");
        userLabel.setBounds(10, 20, 80, 25);
        panel.add(userLabel);
        
        String[] userTypes = {"Student", "Teacher"};
        JComboBox<String> userTypeList = new JComboBox<>(userTypes);
        userTypeList.setBounds(100, 20, 160, 25);
        panel.add(userTypeList);
        
        JLabel userIdLabel = new JLabel("ID:");
        userIdLabel.setBounds(10, 50, 80, 25);
        panel.add(userIdLabel);
        
        JTextField userIdText = new JTextField(20);
        userIdText.setBounds(100, 50, 160, 25);
        panel.add(userIdText);
        
        JButton loginButton = new JButton("Login");
        loginButton.setBounds(10, 80, 80, 25);
        panel.add(loginButton);
        
        loginButton.addActionListener(e -> {
            String userType = (String) userTypeList.getSelectedItem();
            String userId = userIdText.getText();
            
            if (userType.equals("Student") && students.containsKey(userId)) {
                showStudentDashboard(frame, students.get(userId));
            } else if (userType.equals("Teacher") && teachers.containsKey(userId)) {
                showTeacherDashboard(frame, teachers.get(userId));
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid ID");
            }
        });
        
        frame.setVisible(true);
    }
    
    private static void showStudentDashboard(JFrame frame, Student student) {
        JOptionPane.showMessageDialog(frame, "Welcome " + student.getName() + "\nClass: " + student.getClassName());
    }
    
    private static void showTeacherDashboard(JFrame frame, Teacher teacher) {
        JOptionPane.showMessageDialog(frame, "Welcome " + teacher.getName() + "\nSubjects: " + String.join(", ", teacher.getSubjects()));
    }
    
    private static void initializeData() {
        students.put("S1", new Student("Alice", "S1", "1-A"));
        students.put("S2", new Student("Bob", "S2", "1-B"));
        
        teachers.put("T1", new Teacher("Mr. John", "T1", new String[]{"Math", "Science"}));
        teachers.put("T2", new Teacher("Ms. Smith", "T2", new String[]{"English", "History"}));
    }
}

class Student {
    private String name;
    private String id;
    private String className;

    public Student(String name, String id, String className) {
        this.name = name;
        this.id = id;
        this.className = className;
    }
    
    public String getName() { return name; }
    public String getClassName() { return className; }
}

class Teacher {
    private String name;
    private String id;
    private String[] subjects;
    
    public Teacher(String name, String id, String[] subjects) {
        this.name = name;
        this.id = id;
        this.subjects = subjects;
    }
    
    public String getName() { return name; }
    public String[] getSubjects() { return subjects; }
}