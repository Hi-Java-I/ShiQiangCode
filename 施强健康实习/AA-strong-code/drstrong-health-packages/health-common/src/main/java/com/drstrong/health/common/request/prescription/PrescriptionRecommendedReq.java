package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description RecommendedList
 * @since 2024/8/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = true)
@ApiModel("【医生端】开方推荐列表请求体")
public class PrescriptionRecommendedReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(min = 1, message = "诊断信息不能为空")
    @ApiModelProperty("开方诊断信息")
    private List<DiagnosisVO> diagnosisVOList;

    @NotNull(message = "医生ID不能为空")
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("推荐处方编号")
    private List<String> recommendPreCodes;

    @ApiModelProperty("是否只返回推荐处方(导入处方-推荐方使用)")
    private Boolean onlyQueryRecommendedPrescription = Boolean.FALSE;

    @ApiModelProperty("医生用户中心ID（BD端兼容）")
    private Long ucDoctorId;

    @ApiModelProperty("科室ID")
    private Long departmentId;

    @ApiModelProperty("关键字")
    private String searchKey;

    @ApiModelProperty("当前登录用户角色")
    private Integer currentRoleId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;
}
