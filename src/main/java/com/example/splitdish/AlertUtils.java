package com.example.splitdish;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public final class AlertUtils {
    private AlertUtils() {

    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        //Optional is a Javaobject that might contain a valur or be empty.
        //Because JavaFX cannot guarantee that the dialog will return a button.
        //E.G, the dialog might be closed without a button being selected.
        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Displays a warning dialog to the user.
     *
     * @param title The title of the warning dialog.
     * @param message The warning message displayed to the user.
     */
    public static void showWarning(String title, String message) {

        // Create a JavaFX warning dialog.
        Alert alert = new Alert(Alert.AlertType.WARNING);

        // Set the title of the dialog window.
        alert.setTitle(title);

        // Remove the default header.
        alert.setHeaderText(null);

        // Set the warning message.
        alert.setContentText(message);

        // Display the dialog and wait for the user to dismiss it.
        alert.showAndWait();
    }


}
