package com.drstrong.health.order.model.old.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.b2c.mall.HealthPrescriptionVO;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionCartVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/8/25 17:24
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方的公共返回值，包含了中西药处方、健康辅助方")
public class RecommendDetailVO implements Serializable {
    private static final long serialVersionUID = 2661606067171397710L;

    @ApiModelProperty("中西药处方详情")
    private List<MallPrescriptionCartVO> prescriptionVOList;

    @ApiModelProperty("健康辅助方详情")
    private List<HealthPrescriptionVO> healthPrescriptionVOList;
}
