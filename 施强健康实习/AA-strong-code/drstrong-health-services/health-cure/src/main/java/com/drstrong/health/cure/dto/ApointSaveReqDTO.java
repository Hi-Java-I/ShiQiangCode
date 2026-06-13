package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wuheng
 * 预约挂号入参
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
public class ApointSaveReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("预约时间")
    private Date reserveDate;
    @ApiModelProperty("科室名称")
    private String departmentName;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    private String amPmId;

}
