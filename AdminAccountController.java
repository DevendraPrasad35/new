import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AdminAccountController {

    @FXML private TextField mail123, uername123;
    @FXML private PasswordField password123;
    @FXML private TextField passwordVisible;

    private Connection conn;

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
    }

    // EMPTY METHODS
    @FXML private void mail1234() {}
    @FXML private void uername1234() {}
    @FXML private void password1234() {}

    @FXML
    private void togglePassword() {
        if (passwordVisible.isVisible()) {
            password123.setText(passwordVisible.getText());
            passwordVisible.setVisible(false);
            password123.setVisible(true);
        } else {
            passwordVisible.setText(password123.getText());
            passwordVisible.setVisible(true);
            password123.setVisible(false);
        }
    }

    @FXML
    private void submit1234() {
        try {
            String sql = "INSERT INTO admin_login (mail, username, password) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, mail123.getText());
            ps.setString(2, uername123.getText());
            ps.setString(3, password123.getText());

            ps.executeUpdate();

            showAlert("Success", "Admin Created!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
private void back1234() {
    try {
        Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        Stage stage = (Stage) mail123.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    private void showAlert(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setContentText(m);
        a.showAndWait();
    }
}