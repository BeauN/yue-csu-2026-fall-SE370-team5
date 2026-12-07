/*Test Type	Functional
Testing Range	Receipt deletion and share cleanup
Testing Input	Pizza bill; additional Burger $12 assigned to Alex.
Testing Procedure	Delete the assigned Burger, confirm deletion, then return to Summary.
Expected Test Result	Burger and its shares removed; remaining bill totals reflect Pizza only.
Testers	Nathan, Beau
Test Result	Passed 
*/



package com.example.splitdish;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TC_05_DeleteAnAssignedItem {

    // TC-05: delete an assigned item
    @Test
    void testDeleteAnAssignedItem() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 19.99);
        ReceiptItem burger = new ReceiptItem("Burger", 12.00);

        receipt.addItem(pizza);
        receipt.addItem(burger);
        receipt.setTax(0);

        // Create the bill 
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        bill.addDiner(alex);

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(pizza, alex, 1.0));
        bill.addOrderShare(new OrderShare(burger, alex, 1.0));


        //make calculator
        BillCalculator calculator = new BillCalculator();

        double beforeBurgerGoneTotal = bill.getReceipt().getSubtotal();
        //calc what alex owes
        double alexShareBefore;
        alexShareBefore=calculator.calculateDinerSubtotal(alex, bill);
       
        // Remove burger shares and item
        for (OrderShare share : bill.getSharesForItem(burger)) {
            bill.removeOrderShare(share);
        }
        receipt.removeItem(burger);

        
        double afterBurgerGoneTotal = bill.getReceipt().getSubtotal();

        double alexShareAfter = calculator.calculateDinerSubtotal(alex, bill);
        // ASSERTION: ensure there are no shares for burger
        assertTrue(bill.getSharesForItem(burger).isEmpty());
        assertNotEquals(alexShareBefore, alexShareAfter);
        assertNotEquals(beforeBurgerGoneTotal, afterBurgerGoneTotal);
        assertEquals(19.99, afterBurgerGoneTotal);
    }
}
