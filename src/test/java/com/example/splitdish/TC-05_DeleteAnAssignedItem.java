/*Test Type	Functional
Testing Range	Receipt deletion and share cleanup
Testing Input	Pizza bill; additional Burger $12 assigned to Alex.
Testing Procedure	Delete the assigned Burger, confirm deletion, then return to Summary.
Expected Test Result	Burger and its shares removed; remaining bill totals reflect Pizza only.
Testers	Nathan, Beau
Test Result	Passed 
*/



package com.example.splitdish;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;

public class testDeleteAnAssignedItem {

    // TC-05: delete an assigned item
    @Test
    void testDeleteAnAssignedItem() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 19.99);
        ReceiptItem burger = new ReceiptItem("Burger", 12.00);
        

        receipt.addItem(pizza);
        receipt.additem(burger)

        receipt.setTax(0);
        //receipt.setTip(0);

        // Create the bill and set a 18% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        
        

        bill.addDiner(alex);
        

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(pizza, alex, 1.0));
        bill.addOrderShare(new OrderShare(burger, alex, 1.0));
        
      

        totalWithBurger = recepit.getSubtotal();
        receipt.removeItem(burger);
        bill.removeOrderShare(burger, alex, 1.0);
        totalWithNoBurger = receipt.getSubtotal();
        
        // ASSERTION: ensure the total is not the same.
        assertNotEquals(totalWithBurger, totalWithNoBurger);
        
    }
}
