/*Test Type	Accuracy
Test Type	Accuracy
Testing Range	Three-way split with tax and tip
Testing Input	Pizza $19.99; tax $1.65; tip 18%; Alex, Bob, Charlie.
Testing Procedure	Assign Pizza to all three diners; open Summary.
Expected Test Result	Total $25.24; Alex $8.42, Bob and Charlie $8.41 each.
Testers	Nathan, Beau
Test Result	Passed — amounts confirmed correct.

 */


package com.example.splitdish;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;

public class TC_03_RoundingWithTaxAndTip{

    // TC-03: rounding with tax and tip
    @Test
    void testRoundingWithTaxAndTip() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 19.99);
        

        receipt.addItem(pizza);

        receipt.setTax(1.65);
        //receipt.setTip(0);

        // Create the bill and set a 18% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.18);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");
        Diner charlie = new Diner("Charlie");

        bill.addDiner(alex);
        bill.addDiner(bob);
        bill.addDiner(charlie);

        // Assign items to diners.
        double oneThird = 1.0/3.0;
        bill.addOrderShare(new OrderShare(pizza, alex, oneThird));
        bill.addOrderShare(new OrderShare(pizza, bob, oneThird));
        bill.addOrderShare(new OrderShare(pizza, charlie, oneThird));
    

        // CALL: Calculate the final amounts.
        BillCalculator calculator = new BillCalculator();

        Map<Diner, Long> totals =
                calculator.calculateReconciledTotals(bill);

        long alexTotal = totals.get(alex);
        long bobTotal = totals.get(bob);
        long charlieTotal = totals.get(charlie);

        // ASSERTION: ensure diners pay the amount expected
        assertEquals(842L, alexTotal);
        assertEquals(841L, bobTotal);
        assertEquals(841L, charlieTotal);
    }
}
