package prooject305;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;

// importing the exceptions 
import prooject305.CustomExceptions.CourseAlreadyRegisteredException;
import prooject305.CustomExceptions.MaxCreditHoursExceededException;
import prooject305.CustomExceptions.CourseNotFoundException;

// importing the thread
import prooject305.AppThreads.ActivityTracker;
import prooject305.AppThreads.BooleanTracker;
import prooject305.AppThreads;

public class Prooject305 {

    public static void main(String[] args) {
        new WelcomeDashboardGUI();
    }
}

// =================== COURSE CLASS ===================
class Course {

    String code;
    String name;
    int creditHours;

    public Course(String code, String name, int creditHours) {
        this.code = code;
        this.name = name;
        this.creditHours = creditHours;
    }

    @Override
    public String toString() {
        return code + " - " + name + " (" + creditHours + " hrs)";
    }
}

// =================== STUDENT CLASS ===================
class Student {

    String name;
    int id;

    ArrayList<Course> registeredCourses = new ArrayList<>();
    HashMap<Course, Integer> grades = new HashMap<>();

    private static final int MAX_CREDIT_HOURS = 18;

    public Student(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public void registerCourse(Course c)
            throws CourseAlreadyRegisteredException, MaxCreditHoursExceededException {

        if (registeredCourses.contains(c)) {
            throw new CourseAlreadyRegisteredException("You already registered this course: " + c.code);
        }

        int current = calculateTotalHours();
        if (current + c.creditHours > MAX_CREDIT_HOURS) {
            throw new MaxCreditHoursExceededException(
                    "You cannot exceed " + MAX_CREDIT_HOURS + " credit hours!");
        }

        registeredCourses.add(c);
    }

    public void dropCourse(Course c) throws CourseNotFoundException {
        if (!registeredCourses.contains(c)) {
            throw new CourseNotFoundException("This course is not in your schedule: " + c.code);
        }
        registeredCourses.remove(c);
        grades.remove(c);
    }

    public String viewRegisteredCourses() {
        if (registeredCourses.isEmpty()) {
            return "No courses registered yet.";
        } else {
            StringBuilder sb = new StringBuilder();
            for (Course c : registeredCourses) {
                sb.append("- ").append(c.toString()).append("\n");
            }
            return sb.toString();
        }
    }

    public int calculateTotalHours() {
        int total = 0;
        for (Course c : registeredCourses) {
            total += c.creditHours;
        }
        return total;
    }

    public int generateRandomGrade() {
        return 55 + (int)(Math.random() * 41 );

    }

    public String getLetter(int g) {
        if (g >= 95) {
            return "A+";
        }
        if (g >= 90) {
            return "A";
        }
        if (g >= 85) {
            return "B+";
        }
        if (g >= 80) {
            return "B";
        }
        if (g >= 75) {
            return "C+";
        }
        if (g >= 70) {
            return "C";
        }
        if (g >= 65) {
            return "D+";
        }
        if (g >= 60) {
            return "D";
        }
        return "F";
    }

    public double getPoints(String letter) {
        switch (letter) {
            case "A+":
                return 4.0;
            case "A":
                return 3.7;
            case "B+":
                return 3.3;
            case "B":
                return 3.0;
            case "C+":
                return 2.5;
            case "C":
                return 2.0;
            case "D+":
                return 1.5;
            case "D":
                return 1.0;
            default:
                return 0.0;
        }
    }

    public synchronized double calculateGPA() {
        if (grades.isEmpty()) {
            return 0;
        }

        double totalPoints = 0;
        int totalHours = 0;

        for (Course c : grades.keySet()) {
            int numeric = grades.get(c);
            String letter = getLetter(numeric);
            double points = getPoints(letter);

            totalPoints += points * c.creditHours;
            totalHours += c.creditHours;
        }

        if (totalHours == 0) {
            return 0;
        }

        return totalPoints / totalHours;
    }

    public void exportGradesToFile() {
        try {
            File file = new File("Grades_" + id + ".txt");
            PrintWriter pw = new PrintWriter(new FileWriter(file));

            pw.println("Student Name: " + name);
            pw.println("Student ID: " + id);
            pw.println("\n=== Grades ===");

            for (Course c : grades.keySet()) {
                int g = grades.get(c);
                String letter = getLetter(g);
                pw.println(c.code + " - " + c.name + ": " + g + " (" + letter + ")");
            }

            pw.println("\nGPA: " + String.format("%.2f", calculateGPA()));
            pw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// =================== LOADING SCREEN ===================
class LoadingScreen extends JFrame {

    JLabel loadingLabel;
    Color beige = new Color(245, 245, 230);
    Color darkGreen = new Color(26, 95, 46);

    public LoadingScreen(Student s) {

        setTitle("Loading...");
        setSize(380, 180);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(beige);

        loadingLabel = new JLabel("Loading.", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        loadingLabel.setForeground(darkGreen);

        bg.add(loadingLabel, BorderLayout.CENTER);
        add(bg);

        setVisible(true);

        new Thread(() -> {
            String[] frames = {"Loading.", "Loading..", "Loading...", "Loading...."};
            int i = 0;
            long start = System.currentTimeMillis();

            while (System.currentTimeMillis() - start < 3000) {
                loadingLabel.setText(frames[i % frames.length]);
                i++;

                try {
                    Thread.sleep(300);
                } catch (InterruptedException ignored) {
                }
            }

            SwingUtilities.invokeLater(() -> {
                dispose();
                new WelcomeScreen(s);
            });

        }).start();
    }
}

// =================== WELCOME SCREEN ===================
class WelcomeScreen extends JFrame {

    Color beige = new Color(245, 245, 230);
    Color darkGreen = new Color(26, 95, 46);

    public WelcomeScreen(Student s) {

        setTitle("Welcome");
        setSize(420, 200);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(beige);

        JLabel msg = new JLabel("Welcome, " + s.name + "!", SwingConstants.CENTER);
        msg.setFont(new Font("SansSerif", Font.BOLD, 26));
        msg.setForeground(darkGreen);

        bg.add(msg, BorderLayout.CENTER);
        add(bg);

        setVisible(true);

        Timer t = new Timer(2000, e -> {
            ((Timer) e.getSource()).stop();
            dispose();
            new CourseRegistrationDashboardGUI(s);
        });
        t.setRepeats(false);
        t.start();
    }
}

// =================== MAIN DASHBOARD ===================
class CourseRegistrationDashboardGUI extends JFrame implements ActionListener {

    Student student;
    ArrayList<Course> availableCourses = new ArrayList<>();
    JTextArea displayArea;
    JComboBox<String> courseList;

    Color beige = new Color(245, 245, 230);
    Color darkGreen = new Color(26, 95, 46);
    Color lightGreen = new Color(46, 139, 87);

    ActivityTracker activityTracker = new ActivityTracker();
    BooleanTracker addedTracker = new BooleanTracker();

    private static final long IDLE_LIMIT = 90_000;
    private static final long WARNING_EXTRA = 7_000;

    public CourseRegistrationDashboardGUI(Student s) {
        this.student = s;

        availableCourses.add(new Course("CPIT305", "Advanced Programming", 3));
        availableCourses.add(new Course("CPIT455", "Software Testing", 3));
        availableCourses.add(new Course("CPIT260", "Operating Systems", 4));
        availableCourses.add(new Course("CPIT252", "Design Patterns", 3));

        availableCourses.add(new Course("CPIT340", "Database", 3));
        availableCourses.add(new Course("CPIT440", "Data Mining and Warehousing", 3));
        availableCourses.add(new Course("CPIT375", "Data Networking Design and Evaluation", 3));
        availableCourses.add(new Course("CPIT475", "Wireless Data Networks", 3));

        setTitle("Dashboard - Course Registration System");
        setSize(800, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ==== Sidebar ====
        JPanel sidebar = new JPanel();
        sidebar.setBackground(darkGreen);
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setLayout(new GridLayout(10, 1, 10, 10));

        JLabel title = new JLabel("<html><center><br>Course<br>Registration</center></html>",
                SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton registerBtn = new JButton("Register Course");
        JButton dropBtn = new JButton("Drop Course");
        JButton viewBtn = new JButton("View Courses");
        JButton totalBtn = new JButton("Total Hours");
        JButton showGradesBtn = new JButton("Show Grades");
        JButton exportBtn = new JButton("Export Grades");
        JButton exportScheduleBtn = new JButton("Export Schedule");

        JButton announcementBtn = new JButton("Get Announcement");

        JButton exitBtn = new JButton("Logout");

        JButton[] buttons = {
            registerBtn, dropBtn, viewBtn, totalBtn,
            showGradesBtn, exportBtn, exportScheduleBtn,
            announcementBtn, exitBtn
        };

        for (JButton btn : buttons) {
            btn.setBackground(lightGreen);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.BOLD, 13));
            btn.addActionListener(this);
        }

        sidebar.add(title);
        for (JButton btn : buttons) {
            sidebar.add(btn);
        }

        // ==== Main panel ====
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(beige);

        JLabel header = new JLabel("Welcome, " + s.name + " (" + s.id + ")");
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.setForeground(darkGreen);

        String[] courseNames = availableCourses.stream()
                .map(Course::toString)
                .toArray(String[]::new);

        courseList = new JComboBox<>(courseNames);
        courseList.addActionListener(e -> {
            activityTracker.lastActivity = System.currentTimeMillis();
            activityTracker.warningShown = false;
        });

        JPanel topPanel = new JPanel();
        topPanel.setBackground(beige);
        topPanel.add(new JLabel("Select Course: "));
        topPanel.add(courseList);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(displayArea);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(topPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

// Make the frame visible BEFORE starting any threads
        setVisible(true);   // Important: frame must be displayable first

// Reset activity state when dashboard opens
        activityTracker.lastActivity = System.currentTimeMillis();
        activityTracker.warningShown = false;   // Reset warning flag on window open

// === Starting the threads AFTER the frame is visible ===
        AppThreads.startIdleThread(
                this,
                () -> {
                    dispose();
                    new WelcomeDashboardGUI();
                },
                IDLE_LIMIT,
                WARNING_EXTRA,
                activityTracker
        );

        AppThreads.startReminderThread(
                this,
                () -> JOptionPane.showMessageDialog(
                        this,
                        "Please register at least one course to start!",
                        "Reminder",
                        JOptionPane.INFORMATION_MESSAGE
                ),
                25_000,
                addedTracker
        );

    }

    // =================== Starting the NETWORK part ===================
    private String getAnnouncementFromServer() {
        try {
            return Client.getAnnouncement();
        } catch (Exception e) {
            return "Error: Could not connect to Server.";
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        activityTracker.lastActivity = System.currentTimeMillis();
        activityTracker.warningShown = false;

        String cmd = e.getActionCommand();
        int index = courseList.getSelectedIndex();
        Course selectedCourse = availableCourses.get(index);

        switch (cmd) {

            case "Register Course":
                try {
                    student.registerCourse(selectedCourse);
                    addedTracker.value = true;
                    JOptionPane.showMessageDialog(this, "Registered successfully: " + selectedCourse);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
                break;

            case "Drop Course":
                try {
                    student.dropCourse(selectedCourse);
                    JOptionPane.showMessageDialog(this, "Course dropped: " + selectedCourse);
                } catch (CourseNotFoundException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
                break;

            case "View Courses":
                displayArea.setText(student.viewRegisteredCourses());
                break;

            case "Total Hours":
                displayArea.setText("Total registered credit hours: " + student.calculateTotalHours());
                break;

            case "Show Grades":
                showGrades();
                break;

            case "Export Grades":
                student.exportGradesToFile();
                JOptionPane.showMessageDialog(this, "Grades exported!");
                break;

            case "Export Schedule":
                exportSchedule();
                JOptionPane.showMessageDialog(this, "Schedule exported!");
                break;

            case "Get Announcement":
                String ann = getAnnouncementFromServer();
                displayArea.setText("University Announcement:\n\n" + ann);
                break;

            case "Logout":
                dispose();
                new WelcomeDashboardGUI();
                break;
        }
    }

    private void showGrades() {
        if (student.registeredCourses.isEmpty()) {
            displayArea.setText("No courses registered.");
            return;
        }

        StringBuilder sb = new StringBuilder("=== Grades ===\n");

        for (Course c : student.registeredCourses) {

            int grade;

            if (!student.grades.containsKey(c)) {
                grade = student.generateRandomGrade();
                student.grades.put(c, grade);
            } else {
                grade = student.grades.get(c);
            }

            String letter = student.getLetter(grade);

            sb.append(c.code).append(" - ").append(c.name)
                    .append(": ").append(grade)
                    .append(" (").append(letter).append(")\n");
        }

        sb.append("\nGPA: ").append(String.format("%.2f", student.calculateGPA()));
        displayArea.setText(sb.toString());
    }

    private void exportSchedule() {

        try {

            File file = new File("Schedule_" + student.id + ".txt");
            PrintWriter pw = new PrintWriter(new FileWriter(file));

            pw.println("              King Abdulaziz University");
            pw.println("          Faculty of Computing & IT (FCIT)");
            pw.println("               Weekly Schedule Report");
            pw.println("====================================================");
            pw.println("Student Name: " + student.name);
            pw.println("Student ID  : " + student.id);
            pw.println("====================================================\n");

            String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};
            String[] times = {
                "08:00 - 10:00",
                "10:00 - 12:00",
                "12:00 - 14:00",};

            int index = 0;

            for (Course c : student.registeredCourses) {

                String day = days[index % days.length];
                String time = times[index % times.length];
                String room = "Room " + (200 + index);
                String instructor = "TBD";

                pw.println("Course: " + c.code + " - " + c.name);
                pw.println("Day       : " + day);
                pw.println("Time      : " + time);
                pw.println("Room      : " + room);
                pw.println("Instructor: " + instructor);
                pw.println("----------------------------------------------------\n");

                index++;
            }

            pw.println("Total Courses: " + student.registeredCourses.size());
            pw.println("====================================================");

            pw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// =================== LOGIN SCREEN ===================
class WelcomeDashboardGUI extends JFrame implements ActionListener {

    JTextField nameField, idField;

    Color beige = new Color(245, 245, 230);
    Color darkGreen = new Color(26, 95, 46);
    Color lightGreen = new Color(46, 139, 87);

    public WelcomeDashboardGUI() {

        setTitle("Login - Course Registration System");
        setSize(450, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(beige);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel header = new JLabel("Course Registration Login");
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.setForeground(darkGreen);

        JLabel nameLabel = new JLabel("Student Name:");
        JLabel idLabel = new JLabel("Student ID:");

        nameField = new JTextField(15);
        idField = new JTextField(15);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(lightGreen);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.addActionListener(this);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(header, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        add(nameLabel, gbc);
        gbc.gridx = 1;
        add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        add(idLabel, gbc);
        gbc.gridx = 1;
        add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        add(loginBtn, gbc);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        String name = nameField.getText();
        String idText = idField.getText();

        if (name.isEmpty() || idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both name and ID!");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "ID must be a number!");
            return;
        }

        Student s = new Student(name, id);

        dispose();
        new LoadingScreen(s);
    }
}
