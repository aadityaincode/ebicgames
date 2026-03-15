package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseEvent;

public class TicTacToeUIController {

    @FXML
    private MenuButton menuBtn;

    @FXML
    void getOptions(MouseEvent event) {
        MenuItem viewProfile = new MenuItem("view profile");
        MenuItem signOut = new MenuItem("sign out");
        MenuItem exit = new MenuItem("exit");

        menuBtn.getItems().addAll(viewProfile, signOut, exit);
    }

}
