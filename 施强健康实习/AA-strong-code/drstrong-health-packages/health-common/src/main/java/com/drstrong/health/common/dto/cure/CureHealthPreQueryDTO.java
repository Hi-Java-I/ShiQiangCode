package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuheng
 * 预约单信息查询入参
 */
@Data
@ApiModel(value = "CureHealthPreQueryDTO对象", description = "预约单信息查询入参")
public class CureHealthPreQueryDTO implements Serializable {

    private static final long serialVersionUID = -7679759845405050483L;

    @ApiModelProperty(value = "开始日期")
    private Date startDate;

    @ApiModelProperty(value = "结束日期")
    private Date endDate;

    @ApiModelProperty(value = "用户中心患者ID")
    private List<Long> ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private List<Long> ucDoctorId;

    @ApiModelProperty("预约状态")
    private List<Integer> reserveStateList;

}