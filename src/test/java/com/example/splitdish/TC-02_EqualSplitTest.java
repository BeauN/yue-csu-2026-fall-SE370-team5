/*Test Type	Accuracy
Testing Range	Equal three-way split
Testing Input	Pizza $10; tax $0; tip 0%; Alex, Bob, Charlie.
Testing Procedure	Assign Pizza to all three diners. Open Summary.
Expected Test Result	Alex $3.34, Bob $3.33, Charlie $3.33; total $10.00.
Testers	Skye Valdez, Beau
Test Result	Passed — amounts confirmed correct.
 */


package com.example.splitdish;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;

public class TC_02_EqualSplitTest {

    // TC-02: Equal Split Test
    @Test
    void testequalSplit() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 10.00);
        

        receipt.addItem(pizza);

        receipt.setTax(0);
        //receipt.setTip(0);

        // Create the bill and set a 0% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");
        Diner gilg = new Diner("Gilgamesh the king of Babylon");

        bill.addDiner(alex);
        bill.addDiner(bob);
        bill.addDiner(gilg);

        // Assign items to diners.
        double oneThird = 1.0/3.0;
        bill.addOrderShare(new OrderShare(pizza, alex, oneThird));
        bill.addOrderShare(new OrderShare(pizza, bob, oneThird));
        bill.addOrderShare(new OrderShare(pizza, gilg, oneThird));
    

        // CALL: Calculate the final amounts.
        BillCalculator calculator = new BillCalculator();

        Map<Diner, Long> totals =
                calculator.calculateReconciledTotals(bill);

        long alexTotal = totals.get(alex);
        long bobTotal = totals.get(bob);
        long gilgTotal = totals.get(gilg);

        // ASSERTION: ensure diners pay the amount expected
        assertEquals(334L, alexTotal);
        assertEquals(333L, bobTotal);
        assertEquals(333L, gilgTotal);
    }
}
