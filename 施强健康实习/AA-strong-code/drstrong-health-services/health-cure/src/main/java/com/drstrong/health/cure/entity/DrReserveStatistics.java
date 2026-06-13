package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Accessors(chain = true)
@TableName("dr_reserve_statistics")
public class DrReserveStatistics {

    private static final long serialVersionUID = 1L;

    public static final String TITLE = "明日预约复诊";
    public static final String CONTENT = "明日预约复诊";
    public static final int READ = 1;
    public static final int UNREAD = 0;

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

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    private String changedBy;

    @TableLogic
    private Integer deleteFlag;
}
