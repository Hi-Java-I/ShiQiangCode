package com.naiterui.ehp.bs.recommend.dto;

import com.naiterui.ehp.bs.recommend.util.RateAdjustUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Objects;

@Data
@Component
public class EffectiveResultDTO {

    private static RateAdjustUtil rateAdjustUtil;

    @Autowired
    public void setRateAdjustUtil(RateAdjustUtil rateAdjustUtil) {
        EffectiveResultDTO.rateAdjustUtil = rateAdjustUtil;
    }

    /**
     * 诊断ID
     */
    private Long diagnosisId;
    /**
     * 诊断类型，1-诊断，2-中医证型
     */
    private Integer diagnosisType;

    /**
     * 诊断名称
     */
    private String diagnosisName;
    /**
     * 业务类型，0-药品，1-西医诊断，2-中医诊断，3-推荐方，4-西医诊断+药品，5-中医诊断+药品，6-父处方（平台），7-父处方（诊断）
     */
    private Integer businessType;
    /**
     * 业务编码，药品：medicine_code，诊断：diagnosis_id，推荐方：prescription_sn，诊断+药品：diagnosisId_medicineCode，父处方（平台）：parent_sn，父处方（诊断）：parentSn_diagnosisId
     */
    private String businessCode;
    /**
     * 有效数
     */
    private Long effectiveCnt;
    /**
     * 治愈数
     */
    private Long cureCnt;
    /**
     * 无效数
     */
    private Long invalidCnt;
    /**
     * 失联数
     */
    private Long lossCnt;
    /**
     * 未判定数
     */
    private Long noJudgeCnt;
    /**
     * 有效率
     */
    private BigDecimal validRate;
    /**
     * 治愈率
     */
    private BigDecimal cureRate;

    /**
     * 调整有效率
     */
    private BigDecimal validAdjustRate;

    /**
     * 调整治愈率
     */
    private BigDecimal cureAdjustRate;

    /**
     * 有效率百分比str
     */
    private String validAdjustRateStr;

    /**
     * 调整治愈率百分比str
     */
    private String cureAdjustRateStr;

    /**
     * 有效率百分比str
     */
    private String validRateStr;

    /**
     * 治愈率百分比str
     */
    private String cureRateStr;

    public void setValidRate(BigDecimal validRate) {
        this.validRate = validRate;
        this.validAdjustRate = rateAdjustUtil.calculateValidRateAdjust(validRate);
        DecimalFormat percentFormat = new DecimalFormat("#%");
        this.validAdjustRateStr = percentFormat.format(validAdjustRate);
        if (Objects.nonNull(validRate)){
            this.validRateStr = percentFormat.format(validRate);
        }
    }

    public void setCureRate(BigDecimal cureRate) {
        this.cureRate = cureRate;
        this.cureAdjustRate = rateAdjustUtil.calculateCureRateAdjust(cureRate);
        DecimalFormat percentFormat = new DecimalFormat("#%");
        this.cureAdjustRateStr = percentFormat.format(cureAdjustRate);
        if (Objects.nonNull(cureRate)){
            this.cureRateStr = percentFormat.format(cureRate);
        }
    }

}
