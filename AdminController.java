import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Alert.AlertType;

import java.sql.*;
import java.util.*;

public class AdminController {

    @FXML private AnchorPane mainContent;
    @FXML private GridPane requestPane;
    @FXML private VBox viewDetailsBox;
    @FXML private VBox feedbackButtonsBox;
    @FXML private VBox summaryButtonsBox;

    @FXML private TableView<?> sessionDetailsTable;
    @FXML private TableView<?> ratingTable;
    @FXML private TableView<?> feedbackTable;
    @FXML private TableView<?> summaryTable;

    @FXML private ComboBox<String> userTypeBox;
    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    @FXML private TextField contactField;

    // ===== DATABASE =====
    private final String DB_URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private final String DB_USER = "system";
    private final String DB_PASS = "Devendra";

    private List<Request> requests = new ArrayList<>();
    private int currentIndex = 0;

    @FXML
    public void initialize() {

        userTypeBox.getItems().addAll("Faculty", "Student");

        requestPane.setVisible(false);
        viewDetailsBox.setVisible(false);
        sessionDetailsTable.setVisible(false);

        feedbackButtonsBox.setVisible(false);
        summaryButtonsBox.setVisible(false);

        ratingTable.setVisible(false);
        feedbackTable.setVisible(false);
        summaryTable.setVisible(false);
    }

    // ================= SHOW REQUESTS =================
    @FXML
    private void showRequests() {

        requestPane.setVisible(true);
        viewDetailsBox.setVisible(false);
        sessionDetailsTable.setVisible(false);

        feedbackButtonsBox.setVisible(false);
        summaryButtonsBox.setVisible(false);
        ratingTable.setVisible(false);
        feedbackTable.setVisible(false);
        summaryTable.setVisible(false);

        loadRequests();
        currentIndex = 0;
        loadNextRequest();
    }

    // ================= LOAD REQUESTS =================
    private void loadRequests() {

        requests.clear();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            // STUDENT REQUESTS
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM student_login_requests");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                requests.add(new Request(
                        "Student",
                        rs.getInt("request_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("registernumber")
                ));
            }

            // FACULTY REQUESTS
            ps = conn.prepareStatement("SELECT * FROM faculty_login_requests");
            rs = ps.executeQuery();

            while (rs.next()) {
                requests.add(new Request(
                        "Faculty",
                        rs.getInt("request_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("gmail")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("DB Error", e.getMessage());
        }
    }

    // ================= LOAD NEXT =================
    private void loadNextRequest() {

        if (currentIndex >= requests.size()) {
            showAlert("Done", "No more requests");
            clearFields();
            return;
        }

        Request r = requests.get(currentIndex);

        userTypeBox.setValue(r.type);
        usernameField.setText(r.username);
        passwordField.setText(r.password);
        contactField.setText(r.contact);
    }

    // ================= ACCEPT =================
    @FXML
    private void acceptRequest() {

        if (currentIndex >= requests.size()) return;

        Request r = requests.get(currentIndex);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            conn.setAutoCommit(false);

            if (r.type.equals("Student")) {

                // INSERT WITHOUT SEQUENCE ✅
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO student_login (name, registernumber, branch, section, username, password) " +
                        "SELECT name, registernumber, branch, section, username, password " +
                        "FROM student_login_requests WHERE request_id=?");

                ps.setInt(1, r.id);
                ps.executeUpdate();

                ps = conn.prepareStatement("DELETE FROM student_login_requests WHERE request_id=?");
                ps.setInt(1, r.id);
                ps.executeUpdate();

            } else {

                // INSERT WITHOUT SEQUENCE ✅
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO faculty_login (name, username, gmail, password) " +
                        "SELECT name, username, gmail, password " +
                        "FROM faculty_login_requests WHERE request_id=?");

                ps.setInt(1, r.id);
                ps.executeUpdate();

                ps = conn.prepareStatement("DELETE FROM faculty_login_requests WHERE request_id=?");
                ps.setInt(1, r.id);
                ps.executeUpdate();
            }

            conn.commit();

            showAlert("Success", "Account Created Successfully");

            currentIndex++;
            loadNextRequest();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", e.getMessage());
        }
    }

    // ================= REJECT =================
    @FXML
    private void rejectRequest() {

        if (currentIndex >= requests.size()) return;

        Request r = requests.get(currentIndex);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            PreparedStatement ps;

            if (r.type.equals("Student")) {
                ps = conn.prepareStatement("DELETE FROM student_login_requests WHERE request_id=?");
            } else {
                ps = conn.prepareStatement("DELETE FROM faculty_login_requests WHERE request_id=?");
            }

            ps.setInt(1, r.id);
            ps.executeUpdate();

            showAlert("Rejected", "Request Deleted");

            currentIndex++;
            loadNextRequest();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= OTHER UI =================

    @FXML
    private void showSession() {
        requestPane.setVisible(false);
        viewDetailsBox.setVisible(true);
    }

    @FXML
    private void showFeedback() {
        requestPane.setVisible(false);
        feedbackButtonsBox.setVisible(true);
    }

    @FXML
    private void showSummary() {
        requestPane.setVisible(false);
        summaryButtonsBox.setVisible(true);
    }

    @FXML
    private void showSessionDetails() {
        sessionDetailsTable.setVisible(true);
    }

    @FXML
    private void showRatingTable() {
        ratingTable.setVisible(true);
        feedbackTable.setVisible(false);
    }

    @FXML
    private void showFeedbackTable() {
        feedbackTable.setVisible(true);
        ratingTable.setVisible(false);
    }

    @FXML
    private void generateSummary() {
        summaryTable.setVisible(true);
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= UTIL =================

    private void clearFields() {
        userTypeBox.setValue(null);
        usernameField.clear();
        passwordField.clear();
        contactField.clear();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ================= MODEL =================
    static class Request {
        String type;
        int id;
        String username;
        String password;
        String contact;

        Request(String type, int id, String username, String password, String contact) {
            this.type = type;
            this.id = id;
            this.username = username;
            this.password = password;
            this.contact = contact;
        }
    }
}