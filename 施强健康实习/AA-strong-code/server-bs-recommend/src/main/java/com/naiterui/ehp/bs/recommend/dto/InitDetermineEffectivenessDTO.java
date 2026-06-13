package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 判定处方
 * @author: xushaohua
 * @date: 2023-9-5
 */
@Data
public class InitDetermineEffectivenessDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "处方创建开始时间", required = false)
    private Date createdAtBeginTime;

    @ApiModelProperty(value = "处方创建开始时间", required = false)
    private Date createdAtEndTime;

    @ApiModelProperty(value = "处方笺编号", required = false)
    private List<String> serialNumbers;

    @ApiModelProperty(value = "是否处理保存数据", required = false)
    private boolean handleFlag = false;

    @ApiModelProperty(value = "一次最大处理量", required = false)
    private int batchHandleCount = 2000;

    @ApiModelProperty(value = "处理合并数据标识", required = false)
    private boolean handleMerge = false;

}
