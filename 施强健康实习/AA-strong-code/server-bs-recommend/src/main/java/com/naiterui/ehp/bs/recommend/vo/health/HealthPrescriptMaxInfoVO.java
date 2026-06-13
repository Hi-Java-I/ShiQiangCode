package com.naiterui.ehp.bs.recommend.vo.health;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * @author wuheng
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "健康辅助方最大记录")
public class HealthPrescriptMaxInfoVO {

    @ApiModelProperty(value = "健康辅助方ID")
    private Long id;

    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者 id")
    private Long ucPatientId;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
}
