package com.drstrong.health.common.response.newfivedata;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author andy
 * @CDate 2025/1/21
 */
@Data
public class InnerDoctorCureFeeIncomeResponse {

    private BigDecimal calculateResult;
    private BigDecimal calculateIncome;

}