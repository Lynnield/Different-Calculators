package com.example.differentcalculator;

import org.junit.Test;
import java.math.BigDecimal;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }
    
    @Test
    public void testMultiplicationWithNegativeNumber() throws Exception {
        BasicCalculatorFragment calculator = new BasicCalculatorFragment();
        
        // Test 1.25 * -125 = -156.25
        BigDecimal result = calculator.evaluateExpression("1.25*-125");
        assertEquals(new BigDecimal("-156.25"), result);
        
        // Test 2 * -3 = -6
        result = calculator.evaluateExpression("2*-3");
        assertEquals(new BigDecimal("-6"), result);
        
        // Test 10 / -2 = -5
        result = calculator.evaluateExpression("10/-2");
        assertEquals(new BigDecimal("-5"), result);
    }
    
    @Test
    public void testUnaryMinusStillWorks() throws Exception {
        BasicCalculatorFragment calculator = new BasicCalculatorFragment();
        
        // Test -5 = -5
        BigDecimal result = calculator.evaluateExpression("-5");
        assertEquals(new BigDecimal("-5"), result);
        
        // Test (-3) = -3
        result = calculator.evaluateExpression("(-3)");
        assertEquals(new BigDecimal("-3"), result);
        
        // Test 5 + -3 = 2
        result = calculator.evaluateExpression("5+-3");
        assertEquals(new BigDecimal("2"), result);
    }
    
    @Test
    public void testTypingFlowWithMinusAfterMultiply() throws Exception {
        BasicCalculatorFragment calculator = new BasicCalculatorFragment();
        
        // Test 1.25 * -1.25 = -1.5625
        try {
            BigDecimal result = calculator.evaluateExpression("1.25*-1.25");
            System.out.println("1.25*-1.25 = " + result);
            assertEquals(new BigDecimal("-1.5625"), result);
        } catch (Exception e) {
            System.out.println("Error with 1.25*-1.25: " + e.getMessage());
            throw e;
        }
        
        // Test 10 / -2.5 = -4
        try {
            BigDecimal result = calculator.evaluateExpression("10/-2.5");
            System.out.println("10/-2.5 = " + result);
            assertEquals(new BigDecimal("-4"), result);
        } catch (Exception e) {
            System.out.println("Error with 10/-2.5: " + e.getMessage());
            throw e;
        }
        
        // Test 2 * -3.14 = -6.28
        try {
            BigDecimal result = calculator.evaluateExpression("2*-3.14");
            System.out.println("2*-3.14 = " + result);
            assertEquals(new BigDecimal("-6.28"), result);
        } catch (Exception e) {
            System.out.println("Error with 2*-3.14: " + e.getMessage());
            throw e;
        }
    }
    
    @Test
    public void testSpecificFailingExpression() throws Exception {
        BasicCalculatorFragment calculator = new BasicCalculatorFragment();
        
        // Test the specific expression that was failing: 1.25*-(1.25)
        try {
            // First test the preprocessing step
            String preprocessed = calculator.insertZeroForUnaryMinus("1.25*-(1.25)");
            System.out.println("Preprocessed: " + preprocessed);
            
            BigDecimal result = calculator.evaluateExpression("1.25*-(1.25)");
            System.out.println("1.25*-(1.25) = " + result);
            assertEquals(new BigDecimal("-1.5625"), result);
        } catch (Exception e) {
            System.out.println("Error with 1.25*-(1.25): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}