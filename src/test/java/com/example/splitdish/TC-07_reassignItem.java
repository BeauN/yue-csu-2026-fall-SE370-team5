/*Functional / accuracy
Replace existing shares
Pizza $30; tax $1.65; tip 18%; Alex and Bob.
Assign Pizza to both remaining diners and return to Summary.
Assigned to 2 diner(s); Alex $18.53, Bob $18.52; total $37.05.
Nathan, beau
Passed 
*/





package com.example.splitdish;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class TC_07_reassignItem {

    // TC-07: reassign item
    
    @Test
    void  testRemoveDinderWithAssignments() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 30.00);
        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");
        
        

        receipt.addItem(pizza);
       
        receipt.setTax(1.65);
        //receipt.setTip(0);

        // Create the bill and set a 18% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.18);
        bill.addDiner(alex);
        bill.addDiner(bob);
    
        

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(pizza, alex, 0.5));
        bill.addOrderShare(new OrderShare(pizza, bob, 0.5));
        
        // CALL: Calculate the final amounts.
        BillCalculator calculator = new BillCalculator();

        Map<Diner, Long> totals =
                calculator.calculateReconciledTotals(bill);

        long alexTotal = totals.get(alex);
        long bobTotal = totals.get(bob);

        // ASSERTION: Check the results in cents.
        assertEquals(1853L, alexTotal);
        assertEquals(1852L, bobTotal);
        


        
    }
}
