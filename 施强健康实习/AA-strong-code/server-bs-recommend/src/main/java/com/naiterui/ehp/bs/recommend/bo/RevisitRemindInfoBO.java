package com.naiterui.ehp.bs.recommend.bo;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 复诊提醒相关数据信息
 */
@Data
public class RevisitRemindInfoBO {

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "无需复诊 原因: 1-治愈 0-其他")
    private Integer noNeedRemind;

    @ApiModelProperty(value = "无需复诊原因")
    private String noNeedRemindReason;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

}
