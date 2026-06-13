package com.drstrong.health.common.response.newfivedata;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author andy
 * @CDate 2025/1/21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InnerNewIncomeResponse {

    private InnerDoctorCureFeeIncomeResponse innerDoctorCureFeeIncome;
    private InnerPatientEffectScanInfoResponse innerPatientEffectScanInfo;

}