package com.drstrong.health.common.response.cure;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class ReserveStatisticsResponse {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "标题 明日预约复诊")
    private String title;

    @ApiModelProperty(value = "消息文案内容")
    private String content;

    @ApiModelProperty(value = "业务关联ID")
    private String relations;

    @ApiModelProperty(value = "复诊预约时间")
    private Date reserveDate;

    @ApiModelProperty(value = "问诊总人数  按医生患者去重后")
    private Integer revisitTotalCount;

    @ApiModelProperty(value = "线上问诊人数")
    private Integer revisitOnlineCount;

    @ApiModelProperty(value = "线下门诊问诊人数")
    private Integer revisitOfflineCount;

    @ApiModelProperty(value = "统计时间")
    private Date statisticsTime;

    @ApiModelProperty(value = "已读标识：0：未读  1：已读")
    private Integer readFlag;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "未读数")
    private Integer unReadCount;

}
