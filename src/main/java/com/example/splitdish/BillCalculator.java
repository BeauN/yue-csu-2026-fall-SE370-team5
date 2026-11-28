package com.example.splitdish;

import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

public class BillCalculator {
    // Calculates the diner's share of the food subtotal. A percentage of 1.0 means the diner has the full item; 0.5 means the diner has half.
    public double calculateDinerSubtotal(Diner diner, Bill bill) {
        double subtotal = 0.0;

        for (OrderShare share : bill.getSharesForDiner(diner)) {
            subtotal += share.getItem().getPrice() * share.getPercentage();
        }

        return subtotal;
    }

    // Allocates the receipt's tax proportionally to the diner's food subtotal.
    public double calculateTaxShare(Diner diner, Bill bill) {
        double receiptSubtotal = bill.getReceipt().getSubtotal();

        if (receiptSubtotal == 0.0) {
            return 0.0;
        }

        double tax = bill.getReceipt().getTax();
        double dinerSubtotal = calculateDinerSubtotal(diner, bill);

        return tax * dinerSubtotal / receiptSubtotal;
    }

    // Allocates the tip proportionally to the diner's food subtotal.
    // Assumes tipPercentage is stored as a fraction (e.g. 0.20 for 20%).
    public double calculateTipShare(Diner diner, Bill bill) {
        return calculateDinerSubtotal(diner, bill) * bill.getTipPercentage();
    }

    // Calculates the diner's subtotal, tax share, and tip share.
    public double calculateDinerTotal(Diner diner, Bill bill) {
        return calculateDinerSubtotal(diner, bill) + calculateTaxShare(diner, bill) + calculateTipShare(diner, bill);
    }

    /**
     * Returns all receipt items that are not fully assigned.
     *
     * @param bill The bill containing the receipt and OrderShares.
     * @return A list of items requiring assignment or reassignment.
     */
    public ArrayList<ReceiptItem> getUnassignedItems(Bill bill) {
        ArrayList<ReceiptItem> unassigned = new ArrayList<>();
        final double epsilon = 1e-9;

        // Examine every item on the receipt.
        for (ReceiptItem item : bill.getReceipt().getItems()) {

            // Reset the assigned percentage for each new item.
            double assignedPercentage = 0.0;

            // Add up all the percentages assigned to this item.
            for (OrderShare share : bill.getSharesForItem(item)) {
                assignedPercentage += share.getPercentage();
            }

            // If the assigned percentages do not add up to 100%,
            // add the item to the unassigned list.
            // Epsilon accounts for small floating-point inaccuracies.
            if (!(Math.abs(assignedPercentage - 1.0) <= epsilon)) {
                unassigned.add(item);
            }
        }

        return unassigned;
    }

    /**
     * Determines whether every receipt item is fully assigned.
     *
     * @param bill The bill being checked.
     * @return True if no items require assignment or reassignment.
     */
    public boolean allItemsFullyAssigned(Bill bill) {
        return getUnassignedItems(bill).isEmpty();
    }

    /**
     * Calculates the final amount owed by each diner and distributes
     * leftover cents so that the combined diner totals match the bill.
     *
     * @param bill The bill containing the receipt, diners, and OrderShares.
     * @return A map associating each diner with their final amount owed.
     * @throws IllegalStateException if the totals cannot be reconciled.
     */
    public Map<Diner, Double> calculateReconciledTotals(Bill bill) {

        // STAGE 1: Calculate whole cents and fractional remainders.

        // Stores each diner's amount rounded down to whole cents.
        Map<Diner, Long> totalsInCents = new LinkedHashMap<>();

        // Stores the fractional cents lost when rounding down.
        Map<Diner, Double> remainders = new LinkedHashMap<>();

        // Tracks the combined amount of whole cents allocated so far.
        long allocatedCents = 0;

        // Calculate the unrounded total for each diner.
        for (Diner diner : bill.getDiners()) {

            // Multiply by 100 to convert dollars into cents.
            double exactCents = calculateDinerTotal(diner, bill) * 100.0;

            // Round down to the nearest whole cent.
            long wholeCents = (long) Math.floor(exactCents);

            // Calculate the fractional cent that was lost.
            double remainder = exactCents - wholeCents;

            // Store both values using the Diner object as the key.
            totalsInCents.put(diner, wholeCents);
            remainders.put(diner, remainder);

            // Keep track of how many cents we have allocated.
            allocatedCents += wholeCents;
        }


        // STAGE 2: Calculate how many pennies are missing.

        // Retrieve the receipt's food subtotal.
        double subtotal = bill.getReceipt().getSubtotal();

        // Calculate the total tip based on the food subtotal.
        double tip = subtotal * bill.getTipPercentage();

        // Calculate the entire bill, including tax and tip.
        double grandTotal = bill.getReceipt().getTotal() + tip;

        // Convert the grand total into whole cents.
        // Round to the nearest cent instead of rounding down.
        long targetCents = Math.round(grandTotal * 100.0);

        // Calculate how many cents still need to be distributed.
        long remainingCents = targetCents - allocatedCents;


        // STAGE 3: Distribute the remaining pennies.

        // Make sure the difference can be resolved through rounding alone.
        /**
         * Each diner can lose less than one penny when we round their total down.
         * Therefore, after rounding the grand total to the nearest cent, the number
         * of missing pennies should never exceed the number of diners.
         */
        if (remainingCents < 0 || remainingCents > totalsInCents.size()) {
            throw new IllegalStateException("Unable to reconcile diner totals.");
        }

        // Continue until all remaining pennies have been distributed.
        while (remainingCents > 0) {

            Diner selectedDiner = null;
            double largestRemainder = -1.0;

            // Find the diner with the largest fractional remainder.
            for (Diner diner : remainders.keySet()) {
                if (remainders.get(diner) > largestRemainder) {
                    largestRemainder = remainders.get(diner);
                    selectedDiner = diner;
                }
            }

            // Retrieve the selected diner's current amount in cents.
            long currentCents = totalsInCents.get(selectedDiner);

            // Add one penny to that diner's total.
            totalsInCents.put(selectedDiner, currentCents + 1);

            // Remove the diner from the remainders Map so they
            // cannot receive another penny during reconciliation.
            remainders.remove(selectedDiner);

            // We now have one fewer penny to distribute.
            remainingCents--;
        }


        // STAGE 4: Convert the reconciled cents back into dollars.

        // Create the Map that will be returned to the calling controller.
        Map<Diner, Double> finalTotals = new LinkedHashMap<>();

        // Examine each diner's reconciled amount.
        for (Diner diner : totalsInCents.keySet()) {

            // Retrieve the diner's amount in whole cents.
            long cents = totalsInCents.get(diner);

            // Divide by 100.0 to convert cents back into dollars.
            double dollars = cents / 100.0;

            // Store the diner and their final dollar amount.
            finalTotals.put(diner, dollars);
        }

        return finalTotals;
    }
}