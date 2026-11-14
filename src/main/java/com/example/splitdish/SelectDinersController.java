package com.example.splitdish;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SelectDinersController {
    private Bill bill;
    private ReceiptItem selectedItem;

    @FXML
    private Label selectedItemLabel;

    @FXML
    private ListView<Diner> dinerListView;

    private final ObservableList<Diner> diners =
            FXCollections.observableArrayList();

    /**
     * Sets up the ListView when JavaFX loads the screen.
     */
    @FXML
    private void initialize() {

        //Tell the ListView to display the diners in our ObservableList.
        dinerListView.setItems(diners);

        //Allow the user to select more than one diner.
        dinerListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    /**
     * Returns to the Item Assignment screen while preserving the existing bill.
     */
    private void returnToAssignment() {
        try {
            //Load the Item Assignment screen.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("item-assignment-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 390, 700);

            //Get the new ItemAssignmentController.
            ItemAssignmentController controller = loader.getController();

            //Pass the existing bill so assignments and diners are preserved.
            controller.setBill(bill);

            //Display the Item Assignment screen.
            Stage stage = (Stage) dinerListView.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable to return to Item Assignment."
            );
        }
    }

    /**
     * Receives the existing Bill and displays its diners.
     *
     * @param bill The Bill being split among diners.
     */
    public void setBill(Bill bill) {
        this.bill = bill;
        diners.clear();
        diners.addAll(bill.getDiners());
    }

    /**
     * Receives the ReceiptItem selected on the previous screen
     * and displays its name and price.
     *
     * @param item The ReceiptItem being assigned to diners.
     */
    public void setSelectedItem(ReceiptItem item) {
        this.selectedItem = item;
        selectedItemLabel.setText(String.format("%s — $%.2f", item.getName(), item.getPrice()));
    }

    @FXML
    private void onSaveClick() {
        //Get all diners selected in listView
        ObservableList<Diner> selectedDiners = dinerListView.getSelectionModel().getSelectedItems();

        //Make sure there is at least one diner selected
        if(selectedDiners.isEmpty()) {
            AlertUtils.showError("No Diners Selected", "Please select at least one diner.");
            return;
        }
        //Remove previous assingments
        for(OrderShare share: bill.getSharesForItem(selectedItem)) {
            bill.removeOrderShare(share);
        }

        //Share equally
        double percentage = 1.0 / selectedDiners.size();

        //Create Ordershare for each selected diner
        for(Diner diner: selectedDiners){
            OrderShare share = new OrderShare(selectedItem, diner, percentage);
            bill.addOrderShare(share);
        }
        //Go back to assignment screen
        returnToAssignment();
    }

    @FXML
    private void onCancelClick() {
        returnToAssignment();
    }
}
