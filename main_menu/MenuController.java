import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class MenuController {

    @FXML
    private void accionJugar(ActionEvent event) {
        System.out.println("Se seleccionó JUGAR");
    }

    @FXML
    private void accionAjustes(ActionEvent event) {
        System.out.println("Se seleccionó AJUSTES");
    }

    @FXML
    private void accionNuevo(ActionEvent event) {
        System.out.println("Se seleccionó la opción Nuevo");
    }

    @FXML
    private void accionSalir(ActionEvent event) {
        Platform.exit();
    }
}