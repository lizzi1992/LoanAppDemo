package com.example.loanappdemo.product;

import com.example.loanappdemo.model.LoanApplication;
import com.example.loanappdemo.model.LoanProduct;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class LoanApplyValidator {

    public static final String DEFAULT_APPLY_STATUS = "待审核";

    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public static ValidationResult ok() {
            return new ValidationResult(true, "");
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }

    public static ValidationResult validateAmount(String amountStr, double minAmount, double maxAmount) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return ValidationResult.fail("请输入借款金额");
        }
        if (minAmount <= 0 || maxAmount < minAmount) {
            return ValidationResult.fail("产品额度配置异常");
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr.trim());
        } catch (NumberFormatException e) {
            return ValidationResult.fail("借款金额格式不正确");
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            return ValidationResult.fail("借款金额格式不正确");
        }
        if (amount <= 0) {
            return ValidationResult.fail("借款金额必须大于0");
        }
        if (amount < minAmount || amount > maxAmount) {
            return ValidationResult.fail(
                    String.format(Locale.CHINA, "借款金额需在 %.2f～%.2f 元之间", minAmount, maxAmount)
            );
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateTerm(String termStr, int maxTerm) {
        if (termStr == null || termStr.trim().isEmpty()) {
            return ValidationResult.fail("请输入借款期限");
        }
        if (maxTerm <= 0) {
            return ValidationResult.fail("产品期限配置异常");
        }

        int term;
        try {
            term = Integer.parseInt(termStr.trim());
        } catch (NumberFormatException e) {
            return ValidationResult.fail("借款期限必须为整数");
        }

        if (term <= 0) {
            return ValidationResult.fail("借款期限必须大于0");
        }
        if (term > maxTerm) {
            return ValidationResult.fail(
                    String.format(Locale.CHINA, "借款期限不能超过 %d 个月", maxTerm)
            );
        }
        return ValidationResult.ok();
    }

    public static ValidationResult validateApplyForm(String userId, LoanProduct product, String amountStr, String termStr) {
        if (userId == null || userId.trim().isEmpty()) {
            return ValidationResult.fail("用户信息缺失，请先登录");
        }
        if (product == null || product.getProductId() == null || product.getProductId().trim().isEmpty()) {
            return ValidationResult.fail("请选择有效的贷款产品");
        }
        if (product.getStatus() != 1) {
            return ValidationResult.fail("该贷款产品已下架，无法申请");
        }

        ValidationResult amountResult = validateAmount(amountStr, product.getMinAmount(), product.getMaxAmount());
        if (!amountResult.isValid()) {
            return amountResult;
        }

        ValidationResult termResult = validateTerm(termStr, product.getTerm());
        if (!termResult.isValid()) {
            return termResult;
        }

        return ValidationResult.ok();
    }

    public static LoanApplication buildApplication(String userId, String productId, double amount, int term) {
        LoanApplication app = new LoanApplication();
        app.setApplyId(UUID.randomUUID().toString().replace("-", ""));
        app.setUserId(userId.trim());
        app.setProductId(productId.trim());
        app.setApplyAmount(amount);
        app.setApplyTerm(term);
        app.setStatus(DEFAULT_APPLY_STATUS);
        app.setApplyTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date()));
        return app;
    }
}
