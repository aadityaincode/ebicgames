package ca.ucalgary.seng300.ClientUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.awt.*;
import javafx.scene.control.MenuItem;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.util.Objects;

public class RockPaperScissorsController {


    @FXML
    private AnchorPane background;

    @FXML
    private Button submitButton;

    // set background colour to black
    @FXML
    public void initialize(){
        background.setStyle("-fx-background-color: #0a0a0a;");
    }

}
