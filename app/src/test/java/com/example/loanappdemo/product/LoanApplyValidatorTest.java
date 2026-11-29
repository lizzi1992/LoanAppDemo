package com.example.loanappdemo.product;

import com.example.loanappdemo.model.LoanApplication;
import com.example.loanappdemo.model.LoanProduct;

import org.junit.Test;

import static org.junit.Assert.*;

public class LoanApplyValidatorTest {

    private LoanProduct createDefaultProduct() {
        LoanProduct product = new LoanProduct();
        product.setProductId("P001");
        product.setProductName("极速贷");
        product.setMinAmount(1000.0);
        product.setMaxAmount(50000.0);
        product.setInterestRate(0.05);
        product.setTerm(12);
        product.setStatus(1);
        return product;
    }

    @Test
    public void testValidateAmount_validAndBoundaries() {
        assertTrue(LoanApplyValidator.validateAmount("10000", 1000, 50000).isValid());
        assertTrue(LoanApplyValidator.validateAmount("1000", 1000, 50000).isValid());
        assertTrue(LoanApplyValidator.validateAmount("50000", 1000, 50000).isValid());
        assertTrue(LoanApplyValidator.validateAmount("1000.50", 1000, 50000).isValid());
    }

    @Test
    public void testValidateAmount_outOfBounds() {
        LoanApplyValidator.ValidationResult belowMin = LoanApplyValidator.validateAmount("999", 1000, 50000);
        assertFalse(belowMin.isValid());
        assertTrue(belowMin.getMessage().contains("1000.00"));

        LoanApplyValidator.ValidationResult aboveMax = LoanApplyValidator.validateAmount("50001", 1000, 50000);
        assertFalse(aboveMax.isValid());
        assertTrue(aboveMax.getMessage().contains("50000.00"));
    }

    @Test
    public void testValidateAmount_illegalInputs() {
        assertFalse(LoanApplyValidator.validateAmount(null, 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("   ", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("abc", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("NaN", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("0", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("-1000", 1000, 50000).isValid());
        assertFalse(LoanApplyValidator.validateAmount("10000", 0, 50000).isValid());
    }

    @Test
    public void testValidateTerm_allBranches() {
        assertTrue(LoanApplyValidator.validateTerm("1", 12).isValid());
        assertTrue(LoanApplyValidator.validateTerm("12", 12).isValid());

        assertFalse(LoanApplyValidator.validateTerm(null, 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("1.5", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("abc", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("0", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("-3", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("13", 12).isValid());
        assertFalse(LoanApplyValidator.validateTerm("6", 0).isValid());
    }

    @Test
    public void testValidateApplyForm_allBranches() {
        LoanProduct product = createDefaultProduct();

        assertTrue(LoanApplyValidator.validateApplyForm("U001", product, "10000", "12").isValid());
        assertFalse(LoanApplyValidator.validateApplyForm("", product, "10000", "12").isValid());
        assertFalse(LoanApplyValidator.validateApplyForm("U001", null, "10000", "12").isValid());

        LoanProduct offlineProduct = createDefaultProduct();
        offlineProduct.setStatus(0);
        assertFalse(LoanApplyValidator.validateApplyForm("U001", offlineProduct, "10000", "12").isValid());

        assertFalse(LoanApplyValidator.validateApplyForm("U001", product, "999", "12").isValid());
        assertFalse(LoanApplyValidator.validateApplyForm("U001", product, "10000", "13").isValid());
    }

    @Test
    public void testBuildApplication() {
        LoanApplication app = LoanApplyValidator.buildApplication("U001", "P001", 10000.0, 12);

        assertNotNull(app.getApplyId());
        assertEquals(32, app.getApplyId().length());
        assertEquals("U001", app.getUserId());
        assertEquals("P001", app.getProductId());
        assertEquals(10000.0, app.getApplyAmount(), 0.001);
        assertEquals(12, app.getApplyTerm());
        assertEquals(LoanApplyValidator.DEFAULT_APPLY_STATUS, app.getStatus());
        assertNotNull(app.getApplyTime());
        assertEquals(19, app.getApplyTime().length());
    }
}
