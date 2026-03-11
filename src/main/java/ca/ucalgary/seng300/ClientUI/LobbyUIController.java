package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.event.ActionEvent;

public class LobbyUIController {

    @FXML
    private MenuButton menuBtn;

    @FXML
    private MenuButton matchmakingBtn;

    @FXML
    public void initialize() {
        menuBtn.getItems().clear();

        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut = new MenuItem("sign out");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, signOut, exit);
    }

    public void getUsername(String username) {
        menuBtn.setText(username);
    }

    @FXML
    void getMatches() {

    }

}
