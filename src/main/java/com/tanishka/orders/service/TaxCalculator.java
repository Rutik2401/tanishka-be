package com.tanishka.orders.service;

import com.tanishka.orders.api.dto.OrderTotals;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class TaxCalculator {

    public static record Line(BigDecimal unitPrice, BigDecimal gstRate, int quantity) {
    }

    public OrderTotals compute(List<Line> lines, BigDecimal discount, boolean intraState) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Line line : lines) {
            BigDecimal taxable = line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
            BigDecimal lineTax = taxable.multiply(line.gstRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(taxable);
            taxTotal = taxTotal.add(lineTax);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        taxTotal = taxTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxableValue = subtotal;

        BigDecimal cgst;
        BigDecimal sgst;
        BigDecimal igst;
        if (intraState) {
            cgst = taxTotal.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            sgst = taxTotal.subtract(cgst).setScale(2, RoundingMode.HALF_UP);
            igst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            igst = taxTotal;
            cgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            sgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        discount = discount.setScale(2, RoundingMode.HALF_UP);

        BigDecimal grandPre = subtotal.subtract(discount).add(taxTotal);
        BigDecimal grandTotal = grandPre.setScale(0, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);
        BigDecimal roundOff = grandTotal.subtract(grandPre).setScale(2, RoundingMode.HALF_UP);

        return new OrderTotals(subtotal, discount, taxableValue, cgst, sgst, igst, taxTotal, roundOff, grandTotal);
    }
}
