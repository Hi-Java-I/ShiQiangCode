package com.naiterui.ehp.bs.recommend.bean.ck;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("ads_huihui_effect_result_stat_1")
public class AdsHuihuiEffectResultStatEntity {


    // 业务编码，药品：medicine_code，诊断：diagnosis_id，推荐方：prescription_sn，诊断+药品：diagnosisId_medicineCode，父处方（平台）：parent_sn，父处方（诊断）：parentSn_diagnosisId
    private String businessCode;
    // 业务类型，0-药品，1-西医诊断，2-中医诊断，3-推荐方，4-西医诊断+药品，5-中医诊断+药品，6-父处方（平台），7-父处方（诊断）
    private Integer businessType;
    // 有效率
    private BigDecimal validRate;
    // 治愈率
    private BigDecimal cureRate;
    // 写入时间
    private Date writeTime;
}

