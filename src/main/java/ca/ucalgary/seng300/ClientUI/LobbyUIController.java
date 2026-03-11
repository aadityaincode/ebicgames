package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;

public class LobbyUIController {

    @FXML
    private MenuButton menuBtn;

    @FXML
    private MenuButton matchmakingBtn;

    @FXML
    void getOptions(ActionEvent event) {
        VBox root = new VBox();
        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut = new MenuItem("sign out");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, signOut, exit);

        root.getChildren().add(menuBtn);

    }

    @FXML
    void getMatches() {

    }

}
