package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/7/7
 */
@Data
@ApiModel("医生出诊时间及预约数据接口")
public class ReserveDateCountVO {

    @ApiModelProperty(value = "出诊时间")
    private Date reserveDate;

    @ApiModelProperty(value = "出诊时间（字符串）")
    private String reserveDateStr;

    @ApiModelProperty(value = "已预约数")
    private Integer count;

    @ApiModelProperty(value = "预约阈值")
    private Integer registerLimit;

    @ApiModelProperty(value = "是否已满")
    private Boolean isFull;

}
