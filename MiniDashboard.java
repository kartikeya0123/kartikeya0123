package Lion;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

public class MiniDashboard {
    private static Map<String, Student> students = new HashMap<>();
    private static Map<String, Teacher> teachers = new HashMap<>();

    static {
        // Initialize student data
        String[][] studentData = {
            {"Alice", "S1", "1234567890", "alice@example.com", "85,92,78,88,76,80,90,70,85,88", "90", "History", "1-A", "Ms. Smith"},
            {"Bob", "S2", "2345678901", "bob@example.com", "78,85,80,83,72,75,88,60,77,82", "85", "Geography", "1-A", "Ms. Smith"},
            {"Charlie", "S3", "3456789012", "charlie@example.com", "92,88,95,90,87,80,85,78,88,90", "95", "Art", "1-B", "Mr. John"},
            {"Dave", "S4", "4567890123", "dave@example.com", "80,85,88,90,70,78,82,75,85,88", "88", "Physics", "1-C", "Mr. Brown"},
            // Continue adding the other 21 students similarly...
        };

        for (String[] student : studentData) {
            students.put(student[1], new Student(
                student[0], student[1], student[2], student[3], 
                Arrays.stream(student[4].split(",")).mapToInt(Integer::parseInt).toArray(), 
                Integer.parseInt(student[5]), student[6], student[7], student[8]
            ));
        }

        // Initialize teacher data
        String[][] teacherData = {
            {"Mr. John", "T1", "123 Main St", "0987654321", "john@example.com", "Math,Science"},
            {"Ms. Smith", "T2", "456 Elm St", "1234567890", "smith@example.com", "English,History"},
            {"Mr. Brown", "T3", "789 Pine St", "2345678901", "brown@example.com", "Geography,Art"},            
        };

        for (String[] teacher : teacherData) {
            teachers.put(teacher[1], new Teacher(
                teacher[0], teacher[1], teacher[2], teacher[3], teacher[4], teacher[5].split(",")
            ));
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Student-Teacher Dashboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            JPanel panel = new JPanel();
            frame.add(panel);
            placeComponents(panel);

            frame.setVisible(true);
        });
    }

    private static void placeComponents(JPanel panel) {
        panel.setLayout(null);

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

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(10, 80, 80, 25);
        panel.add(emailLabel);

        JTextField emailText = new JTextField(20);
        emailText.setBounds(100, 80, 160, 25);
        panel.add(emailText);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(10, 110, 80, 25);
        loginButton.setBackground(Color.GREEN);
        loginButton.setForeground(Color.BLACK);
        panel.add(loginButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String userType = (String) userTypeList.getSelectedItem();
                String userId = userIdText.getText();
                String email = emailText.getText();
                if (userType.equals("Student")) {
                    if (students.containsKey(userId)) {
                        Student student = students.get(userId);
                        showStudentDashboard(panel, student);
                    } else {
                        JOptionPane.showMessageDialog(panel, "Invalid Student ID");
                    }
                } else if (userType.equals("Teacher")) {
                    if (teachers.containsKey(userId) && teachers.get(userId).getEmail().equals(email)) {
                        Teacher teacher = teachers.get(userId);
                        showTeacherDashboard(panel, teacher);
                    } else {
                        JOptionPane.showMessageDialog(panel, "Invalid Teacher ID or Email");
                    }
                }
            }
        });
    }

    private static void showStudentDashboard(JPanel panel, Student student) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();

        JLabel welcomeLabel = new JLabel("Welcome, " + student.getName());
        welcomeLabel.setBounds(10, 20, 200, 25);
        panel.add(welcomeLabel);

        JLabel classLabel = new JLabel("Class: " + student.getClassName() + " - Class Teacher: " + student.getClassTeacher());
        classLabel.setBounds(10, 50, 300, 25);
        panel.add(classLabel);

        JLabel subjectsLabel = new JLabel("Subjects and respective teachers:");
        subjectsLabel.setBounds(10, 80, 300, 25);
        panel.add(subjectsLabel);

        int yPosition = 110;
        for (String subject : student.getSubjects()) {
            JLabel subjectLabel = new JLabel("Subject: " + subject + " - Teacher: " + getTeacherName(subject));
            subjectLabel.setBounds(10, yPosition, 300, 25);
            panel.add(subjectLabel);
            yPosition += 30;
        }

        JButton performanceButton = new JButton("Show Performance");
        performanceButton.setBounds(10, yPosition, 160, 25);
        performanceButton.setBackground(Color.BLUE);
        performanceButton.setForeground(Color.WHITE);
        panel.add(performanceButton);

        performanceButton.addActionListener(e -> showPerformanceDetails(panel, student));

        panel.revalidate();
        panel.repaint();
    }

    private static void showTeacherDashboard(JPanel panel, Teacher teacher) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();

        JLabel welcomeLabel = new JLabel("Welcome, " + teacher.getName());
        welcomeLabel.setBounds(10, 20, 200, 25);
        panel.add(welcomeLabel);

        JLabel subjectsLabel = new JLabel("Opted Subjects: " + String.join(", ", teacher.getSubjects()));
        subjectsLabel.setBounds(10, 50, 300, 25);
        panel.add(subjectsLabel);

        JLabel classStrengthLabel = new JLabel("Class Strength: " + getClassStrength(teacher));
        classStrengthLabel.setBounds(10, 80, 200, 25);
        panel.add(classStrengthLabel);

        JButton viewStudentButton = new JButton("View Student Performance");
        viewStudentButton.setBounds(10, 110, 200, 25);
        viewStudentButton.setBackground(Color.BLUE);
        viewStudentButton.setForeground(Color.WHITE);
        panel.add(viewStudentButton);

        viewStudentButton.addActionListener(e -> {
            String studentId = JOptionPane.showInputDialog("Enter student roll number:");
            if (students.containsKey(studentId)) {
                Student student = students.get(studentId);
                showStudentDetails(panel, student);
            } else {
                JOptionPane.showMessageDialog(panel, "Invalid Student Roll Number");
            }
        });

        JButton viewSortedStudentsButton = new JButton("View Sorted Students");
        viewSortedStudentsButton.setBounds(10, 140, 200, 25);
        viewSortedStudentsButton.setBackground(Color.BLUE);
        viewSortedStudentsButton.setForeground(Color.WHITE);
        panel.add(viewSortedStudentsButton);

        viewSortedStudentsButton.addActionListener(e -> showSortedStudents(panel));

        panel.revalidate();
        panel.repaint();
    }

    private static void showStudentDetails(JPanel panel, Student student) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();

        JLabel studentLabel = new JLabel("Student: " + student.getName());
        studentLabel.setBounds(10, 20, 200, 25);
        panel.add(studentLabel);

        JLabel percentageLabel = new JLabel("Percentage: " + student.getPercentage() + "%");
        percentageLabel.setBounds(10, 50, 200, 25);
        panel.add(percentageLabel);

        if (student.getPercentage() > 90) {
            JLabel outstandingLabel = new JLabel("Outstanding performance!");
            outstandingLabel.setBounds(10, 80, 200, 25);
            outstandingLabel.setForeground(Color.RED);
            panel.add(outstandingLabel);
        }

        JButton performanceButton = new JButton("Show Performance");
        performanceButton.setBounds(10, 110, 160, 25);
        performanceButton.setBackground(Color.BLUE);
        performanceButton.setForeground(Color.WHITE);
        panel.add(performanceButton);

        performanceButton.addActionListener(e -> showPerformanceDetails(panel, student));

        panel.revalidate();
        panel.repaint();
    }

    private static void showPerformanceDetails(JPanel panel, Student student) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();

        JLabel performanceLabel = new JLabel("Performance Details for " + student.getName());
        performanceLabel.setBounds(10, 20, 300, 25);
        panel.add(performanceLabel);

        int yPosition = 50;
        String[] subjects = {"Math", "Science", "English", "History", "Geography", "Art", "Music", "Physical Education", "Computer Science", "Economics"};
        int[] marks = student.getMarks();

        for (int i = 0; i < subjects.length; i++) {
            JLabel subjectLabel = new JLabel(subjects[i] + ": " + marks[i] + " marks");
            subjectLabel.setBounds(10, yPosition, 200, 25);
            panel.add(subjectLabel);
            yPosition += 30;
        }

        panel.revalidate();
        panel.repaint();
    }

    private static void showSortedStudents(JPanel panel) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();

        JLabel sortedLabel = new JLabel("Sorted Students by Performance");
        sortedLabel.setBounds(10, 20, 300, 25);
        panel.add(sortedLabel);

        List<Student> sortedStudents = new ArrayList<>(students.values());
        sortedStudents.sort(Comparator.comparingDouble(Student::getPercentage).reversed());

        int yPosition = 50;
        for (Student student : sortedStudents) {
            JLabel studentLabel = new JLabel(student.getName() + " - " + student.getPercentage() + "%");
            studentLabel.setBounds(10, yPosition, 300, 25);
            panel.add(studentLabel);
            yPosition += 30;
        }

        panel.revalidate();
        panel.repaint();
    }

    private static String getTeacherName(String subject) {
        for (Teacher teacher : teachers.values()) {
            for (String teacherSubject : teacher.getSubjects()) {
                if (teacherSubject.equals(subject)) {
                    return teacher.getName();
                }
            }
        }
        return "Not Assigned";
    }

    private static int getClassStrength(Teacher teacher) {
        int strength = 0;
        for (Student student : students.values()) {
            if (student.getClassTeacher().equals(teacher.getName())) {
                strength++;
            }
        }
        return strength;
    }

    static class Student {
        private String name;
        private String rollNumber;
        private String phoneNumber;
        private String email;
        private int[] marks;
        private int attendance;
        private String improvementArea;
        private String className;
        private String classTeacher;

        public Student(String name, String rollNumber, String phoneNumber, String email, int[] marks, int attendance, String improvementArea, String className, String classTeacher) {
            this.name = name;
            this.rollNumber = rollNumber;
            this.phoneNumber = phoneNumber;
            this.email = email;
            this.marks = marks;
            this.attendance = attendance;
            this.improvementArea = improvementArea;
            this.className = className;
            this.classTeacher = classTeacher;
        }

        public String getName() {
            return name;
        }

        public String getRollNumber() {
            return rollNumber;
        }

        public double getPercentage() {
            int sum = 0;
            for (int mark : marks) {
                sum += mark;
            }
            return sum / (double) marks.length;
        }

        public String[] getSubjects() {
            return new String[]{"Math", "Science", "English", "History", "Geography", "Art", "Music", "Physical Education", "Computer Science", "Economics"};
        }

        public int[] getMarks() {
            return marks;
        }

        public String getClassName() {
            return className;
        }

        public String getClassTeacher() {
            return classTeacher;
        }
    }

    static class Teacher {
        private String name;
        private String teacherId;
        private String address;
        private String phoneNumber;
        private String email;
        private String[] subjects;

        public Teacher(String name, String teacherId, String address, String phoneNumber, String email, String[] subjects) {
            this.name = name;
            this.teacherId = teacherId;
            this.address = address;
            this.phoneNumber = phoneNumber;
            this.email = email;
            this.subjects = subjects;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String[] getSubjects() {
            return subjects;
        }
    }
}
