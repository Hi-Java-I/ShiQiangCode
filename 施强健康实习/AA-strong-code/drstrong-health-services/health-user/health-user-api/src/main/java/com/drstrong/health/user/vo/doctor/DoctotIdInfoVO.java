package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DoctotIdInfo
 * @since 2024/8/1
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctotIdInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UCID")
    private Long doctorUcId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生所属BD的erpId")
    private String erpId;

    @ApiModelProperty("医生所属BD的姓名")
    private String bsUserName;

}
