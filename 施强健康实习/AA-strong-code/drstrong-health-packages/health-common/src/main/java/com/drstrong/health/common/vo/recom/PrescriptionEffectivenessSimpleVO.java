package com.drstrong.health.common.vo.recom;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel(value = "处方有效性VO")
@Accessors(chain = true)
public class PrescriptionEffectivenessSimpleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 0-不展示  1-展示
     */
    public static final int BUTTON_SHOW = 1;
    public static final int BUTTON_HIDE = 0;
    public static final int STATUS_HIDE = -1;
    public static final String SYSTEM_DETERMINE = "系统";

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "判定状态：-1 不展示 0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer effectivenessResult = 0;

    @ApiModelProperty(value = "判定按钮：0-不展示  1-展示")
    private Integer determineFlag = 0;

    @ApiModelProperty(value = "修改按钮：0-不展示  1-展示")
    private Integer determineUpdateFlag = 0;

    @ApiModelProperty(value = "判定时间：取判定时间，如果有修改取修改时间")
    private Date determineTime;

    @ApiModelProperty(value = "判定人-健管姓名")
    private String determineName;
}
