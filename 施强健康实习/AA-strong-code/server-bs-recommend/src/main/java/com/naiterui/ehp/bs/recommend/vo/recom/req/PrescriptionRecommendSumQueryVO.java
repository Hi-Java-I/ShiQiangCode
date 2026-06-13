package com.naiterui.ehp.bs.recommend.vo.recom.req;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 处方列表总查询VO
 */
@Data
@Accessors(chain = true)
public class PrescriptionRecommendSumQueryVO implements Serializable {
    private static final long serialVersionUID = 8264281453743278472L;

    @ApiModelProperty(value = "医生ID", required = true)
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @ApiModelProperty(value = "患者ID", required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;
    @ApiModelProperty(value = "诊断", required = true)
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "医生用户中心id", required = true)
    private Long ucDoctorId;

    @ApiModelProperty(value = "自荐推荐方数量")
    private Integer selfRecommendationNum;

    @ApiModelProperty(value = "平台推荐方数量")
    private Integer platformNum;

    @ApiModelProperty(value = "推广推荐方数量")
    private Integer promotionNum;

}
