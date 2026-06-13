package com.drstrong.health.common.response.prescription;

import com.drstrong.health.common.vo.prescription.MallPrescriptionInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description MallPrescriptionResponse
 * @since 2024/8/30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MallPrescriptionResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Deprecated
    @ApiModelProperty("联合处方是否一起购买")
    @Builder.Default
    private Boolean uniteFlag = Boolean.TRUE;

    @Deprecated
    @ApiModelProperty("子处方实例详情【新处方架构】")
    private List<MallPrescriptionInfoVO> mallPrescriptionInfoVOList;

    @ApiModelProperty("治疗方案信息")
    private List<TreatmentPlanInfoVO> treatmentPlanInfoVOList;

}
