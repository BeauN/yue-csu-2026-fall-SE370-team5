package com.example.splitdish;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TC_06_RemoveDinerWithAssignments {

    // TC-06: remove diner with assignments
    @Test
    void testRemoveDinerWithAssignments() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");
        ReceiptItem pizza = new ReceiptItem("Pizza", 30.00);
        receipt.addItem(pizza);
        receipt.setTax(0);

        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");
        Diner peter = new Diner("Peter");

        bill.addDiner(alex);
        bill.addDiner(bob);
        bill.addDiner(peter);

        double oneThird = 1.0 / 3.0;
        bill.addOrderShare(new OrderShare(pizza, alex, oneThird));
        bill.addOrderShare(new OrderShare(pizza, bob, oneThird));
        bill.addOrderShare(new OrderShare(pizza, peter, oneThird));

        // ACT: Remove Peter
        bill.removeDiner(peter);

        // ASSERT 1: Peter's share is removed and Pizza now needs reassignment
        BillCalculator calculator = new BillCalculator();
        assertEquals(2, bill.getDiners().size());
        assertEquals(2, bill.getOrderShares().size());
        assertFalse(calculator.allItemsFullyAssigned(bill));
        assertTrue(calculator.getUnassignedItems(bill).contains(pizza));

        // REASSIGN: Update Alex and Bob to 1/2 share each
        for (OrderShare share : bill.getSharesForItem(pizza)) {
            bill.removeOrderShare(share);
        }
        bill.addOrderShare(new OrderShare(pizza, alex, 0.5));
        bill.addOrderShare(new OrderShare(pizza, bob, 0.5));

        assertTrue(calculator.allItemsFullyAssigned(bill));

        Map<Diner, Long> totals = calculator.calculateReconciledTotals(bill);
        assertEquals(1500L, totals.get(alex));
        assertEquals(1500L, totals.get(bob));
    }
}
