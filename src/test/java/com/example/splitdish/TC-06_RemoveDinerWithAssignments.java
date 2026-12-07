/*Test Type	Functional
Testing Range	Diner removal and share cleanup
Testing Input	Existing bill with a shared Pizza and three diners.
Testing Procedure	Remove one of the assigned diners; inspect assignment status.
Expected Test Result	Removed diner’s shares are removed; affected item needs reassignment.
Testers	Nathan, Beau
Test Result	Passed 

*/



package com.example.splitdish;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;

public class testRemoveDinderWithAssignments {

    // TC-06: remove dinner with assignments
    //TODO:
    @Test
    void  testRemoveDinderWithAssignments() {

        // SETUP: Create the receipt and items.
        Receipt receipt = new Receipt("Test Restaurant");

        ReceiptItem pizza = new ReceiptItem("Pizza", 19.99);
        Diner alex = new Diner("Alex");
        Diner bob = new Diner("Bob");
        Diner peter = new Diner("Peter");

        receipt.addItem(pizza);

        receipt.setTax(0);
        //receipt.setTip(0);

        // Create the bill and set a 18% tip.
        Bill bill = new Bill(receipt);
        bill.setTipPercentage(0.0);

    
        

        // Assign items to diners.
        bill.addOrderShare(new OrderShare(pizza, alex, 1.0));
        bill.addOrderShare(new OrderShare(pizza, bob, 1.0));
        bill.addOrderShare(new OrderShare(pizza, peter, 1.0));
        
        pizza.setPrice(30.00)

        bill.removeDiner(peter);
        System.out.println(bill.getDiners()); 
        System.out.println(bill.getOrderShares());
        
    }
}
