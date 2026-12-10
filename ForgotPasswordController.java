import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.sql.*;

public class ForgotPasswordController {

    @FXML private TextField gmail123;

    @FXML private PasswordField newpass123;
    @FXML private TextField newpassVisible;

    @FXML private PasswordField confirm123;
    @FXML private TextField confirmVisible;

    @FXML private Label errorLabel;

    @FXML private Button submit123, back123;

    private Connection conn;

    // 🔥 ROLE FROM LOGIN
    private String userType;

    // ✅ SET USER TYPE FROM LOGIN CONTROLLER
    public void setUserType(String type) {
        this.userType = type;
    }

    // ===== DB CONNECTION =====
    @FXML
    public void initialize() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe",
                "system",
                "Devendra"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Hide visible fields initially
        newpassVisible.setVisible(false);
        newpassVisible.setManaged(false);

        confirmVisible.setVisible(false);
        confirmVisible.setManaged(false);
    }

    // ===== EMPTY METHODS FOR FXML =====
    @FXML private void gmail1234() {}
    @FXML private void newpass1234() {}
    @FXML private void confirm1234() {}

    // ===== TOGGLE PASSWORD VISIBILITY =====
    @FXML
    private void toggleNewPass() {
        if (newpassVisible.isVisible()) {
            newpass123.setText(newpassVisible.getText());
            newpassVisible.setVisible(false);
            newpassVisible.setManaged(false);

            newpass123.setVisible(true);
            newpass123.setManaged(true);
        } else {
            newpassVisible.setText(newpass123.getText());
            newpassVisible.setVisible(true);
            newpassVisible.setManaged(true);

            newpass123.setVisible(false);
            newpass123.setManaged(false);
        }
    }

    @FXML
    private void toggleConfirmPass() {
        if (confirmVisible.isVisible()) {
            confirm123.setText(confirmVisible.getText());
            confirmVisible.setVisible(false);
            confirmVisible.setManaged(false);

            confirm123.setVisible(true);
            confirm123.setManaged(true);
        } else {
            confirmVisible.setText(confirm123.getText());
            confirmVisible.setVisible(true);
            confirmVisible.setManaged(true);

            confirm123.setVisible(false);
            confirm123.setManaged(false);
        }
    }

    // ===== SUBMIT BUTTON =====
    @FXML
    private void submit1234() {

        String userInput = gmail123.getText().trim();
        String pass = newpass123.isVisible() ? newpass123.getText() : newpassVisible.getText();
        String confirm = confirm123.isVisible() ? confirm123.getText() : confirmVisible.getText();

        errorLabel.setText("");

        // 🔴 CHECK USER TYPE
        if (userType == null) {
            errorLabel.setText("User type not set. Please go back and try again.");
            return;
        }

        // 🔴 VALIDATIONS
        if (userInput.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            errorLabel.setText("All fields are required");
            return;
        }

        if (!pass.equals(confirm)) {
            errorLabel.setText("Passwords do not match");
            return;
        }

        try {
            int updated = 0;

            // 🔥 ROLE BASED UPDATE
            if (userType.equals("Student")) {

                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE student_login SET password=? WHERE registernumber=?"
                );
                ps.setString(1, pass);
                ps.setString(2, userInput);
                updated = ps.executeUpdate();

            } else if (userType.equals("Faculty")) {

                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE faculty_login SET password=? WHERE gmail=?"
                );
                ps.setString(1, pass);
                ps.setString(2, userInput);
                updated = ps.executeUpdate();

            } else if (userType.equals("Admin")) {

                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE admin_login SET password=? WHERE mail=?"
                );
                ps.setString(1, pass);
                ps.setString(2, userInput);
                updated = ps.executeUpdate();
            }

            // ✅ RESULT CHECK
            if (updated > 0) {
                showAlert("Success", "Password Updated Successfully");
                goBack();
            } else {
                errorLabel.setText("Account does not exist");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Database Error");
        }
    }

    // ===== BACK BUTTON =====
    @FXML
    private void back1234() {
        goBack();
    }

    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Stage stage = (Stage) back123.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== ALERT =====
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}