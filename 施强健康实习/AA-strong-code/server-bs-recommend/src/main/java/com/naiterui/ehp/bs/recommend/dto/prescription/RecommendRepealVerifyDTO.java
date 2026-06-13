package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/9/14 16:34
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecommendRepealVerifyDTO implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    public static final String WESTERN_MESSAGE = "处方作废后无法恢复，请谨慎操作";

    public static final String PART_BUY_INVALID_MESSAGE = "处方作废后无法恢复，请谨慎操作（部分已购买处方无法作废）";

    public static final String PART_INVALID_INVALID_MESSAGE = "处方作废后无法恢复，请谨慎操作（部分已失效处方无法作废）";

    public static final String HEALTH_MESSAGE = "健康辅助方作废后无法恢复，请谨慎操作";

    public static final String MEDICAL_ADVICE_MESSAGE = "用药建议作废后无法恢复，请谨慎操作";

    private List<PrescriptionInstanceRelation> prescriptionInstanceRelationList;

    @ApiModelProperty("给前端的提示信息")
    private String message;
}
