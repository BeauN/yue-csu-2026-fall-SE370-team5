/*Test Type	Functional / accuracy
Testing Range	Edit Receipt and recalculate
Testing Input	Previous Pizza bill; change price from $19.99 to $30.00.
Testing Procedure	From Summary, edit Pizza; continue through the existing bill to Summary.
Expected Test Result	Existing shares retained; total $37.05.
Testers	Nathan, Beau
Test Result	Passed — revised total confirmed.
 */



package com.example.splitdish;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class TC_04_EditAssignedItemPrice{

    // TC-04: edit assigneditem
    @Test
    void testEditAssignedItemPrice() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 19.99);
        

        receipt.addItem(pizza);

        receipt.setTax(0);
        //receipt.setTip(0);

        // Create the bill 
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        

        bill.addDiner(alex);
        

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(pizza, alex, 1.0));
        
        pizza.setPrice(30.00);
        receipt.recalculateTotal();
        
        // CALL: Calculate the final amounts.
        BillCalculator calculator = new BillCalculator();

        Map<Diner, Long> totals =
                calculator.calculateReconciledTotals(bill);
        
        long pizzaTotal = totals.get(alex);
        

        // ASSERTION: ensure total is correct
        assertEquals(3000L, pizzaTotal);
        
    }
}
