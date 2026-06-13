package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author zhangwenshe
 * 合作医院日志
 */
@Data
@Builder
public class CooperationHospitalLogDTO {

    @ApiModelProperty("合作模式 0-医院合作 1-科室合作 2-个人合作 ConfigTypeEnum")
    private Integer configType;

    @ApiModelProperty("操作类型：0-点击编辑 1-点击预览 LogOptTypeEnum")
    private Integer optType;

    @ApiModelProperty("真实医院 id")
    private Long realHospitalId;

    @ApiModelProperty("操作人")
    private Long createdBy;

    @ApiModelProperty("操作数据json")
    private Object optData;
}
