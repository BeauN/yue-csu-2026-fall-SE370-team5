
package com.example.splitdish;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;


public class TC_01_BasicBillCalculation {

    // TC-01: Basic Bill Calculation
    @Test
    void testBasicBillCalculation() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem burger = new ReceiptItem("Burger", 12.00);
        ReceiptItem pasta = new ReceiptItem("Pasta", 18.00);
        ReceiptItem fries = new ReceiptItem("Fries", 6.00);

        receipt.addItem(burger);
        receipt.addItem(pasta);
        receipt.addItem(fries);

        receipt.setTax(3.60);

        // Create the bill and set a 20% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.20);

        // Create and add diners.
        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");

        bill.addDiner(alex);
        bill.addDiner(bob);

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(burger, alex, 1.0));
        bill.addOrderShare(new OrderShare(pasta, bob, 1.0));
        bill.addOrderShare(new OrderShare(fries, alex, 0.5));
        bill.addOrderShare(new OrderShare(fries, bob, 0.5));

        // CALL: Calculate the final amounts.
        BillCalculator calculator = new BillCalculator();

        Map<Diner, Long> totals =
                calculator.calculateReconciledTotals(bill);

        long alexTotal = totals.get(alex);
        long bobTotal = totals.get(bob);

        // ASSERTION: Check the results in cents.
        assertEquals(1950L, alexTotal);
        assertEquals(2730L, bobTotal);
        assertEquals(4680L, alexTotal + bobTotal);
    }
}
