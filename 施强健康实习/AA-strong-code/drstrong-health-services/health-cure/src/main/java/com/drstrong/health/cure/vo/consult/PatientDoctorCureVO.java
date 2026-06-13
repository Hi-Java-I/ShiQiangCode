package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liping
 * @since 2022/8/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class PatientDoctorCureVO {

    @ApiModelProperty("问诊id")
    private Long id;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生id（用户中心id）")
    private Long ucDoctorId;

    @ApiModelProperty("患者id（用户中心id）")
    private Long ucPatientId;

    @ApiModelProperty("问诊开始时间")
    private Date startTime;

    @ApiModelProperty("问诊结束时间")
    private Date endTime;

    @ApiModelProperty("问诊状态")
    private Integer consultStatus;

    @ApiModelProperty("是否免费：0是、1否")
    private Integer freeType;
}
