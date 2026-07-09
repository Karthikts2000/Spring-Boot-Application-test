package com.ems.payroll.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Externalised, configurable payroll calculation rates.
 *
 * <p>All rates are expressed as decimals (e.g. {@code 0.20} = 20%). Bound from the
 * {@code payroll.*} section of application.yml so percentages are never hard-coded
 * in business logic.</p>
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "payroll")
public class PayrollProperties {

    /** House Rent Allowance rate applied to basic salary. Default 20%. */
    private BigDecimal hraRate = new BigDecimal("0.20");

    /** Additional allowance rate applied to basic salary. Default 10%. */
    private BigDecimal otherAllowanceRate = new BigDecimal("0.10");

    /** Tax rate applied to (basic + allowances + bonus). Default 10%. */
    private BigDecimal taxRate = new BigDecimal("0.10");

    /** Bonus used when the request does not supply one. Default 0. */
    private BigDecimal defaultBonus = BigDecimal.ZERO;
}
