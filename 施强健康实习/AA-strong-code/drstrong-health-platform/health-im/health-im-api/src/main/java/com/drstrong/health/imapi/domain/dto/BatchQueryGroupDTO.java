package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @desc 批量查询群
 *
 * @author zzw
 * @date 2022-10-9
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class BatchQueryGroupDTO {

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id",required = true)
    private Long ucDoctorId;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id",required = true)
    private Long ucPatientId;

    /**
     * 群类型
     */
    @ApiModelProperty(value = "群类型,0医患群、1医生团队群、2私聊群、3导诊群",required = true)
    private Integer groupType;
}
