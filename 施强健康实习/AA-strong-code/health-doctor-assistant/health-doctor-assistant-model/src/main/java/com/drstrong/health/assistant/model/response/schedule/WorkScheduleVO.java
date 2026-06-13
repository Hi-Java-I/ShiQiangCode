package com.drstrong.health.assistant.model.response.schedule;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author lx
 * @date 2022/8/13 10:29
 */
@Data
@ApiModel("日程列表VO类")
public class WorkScheduleVO {

    /**
     * 主键
     */
    @ApiModelProperty("日程id")
    private Long id;

    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;

    /**
     * 内容
     */
    @ApiModelProperty("内容")
    private String content;

    /**
     * 提醒时间
     */
    @ApiModelProperty("提醒时间")
    private Date remindTime;

    /**
     * 日程拥有者类型,1 医生，0患者，6 bd  7 医助
     */
    @ApiModelProperty("日程拥有者类型,1 医生，0患者，6 bd  7 医助")
    private Integer ownerType;

    /**
     * 日程拥有者id
     */
    @ApiModelProperty("日程拥有者id")
    private Long ownerId;

    /**
     * 日程拥有者用户中心id
     */
    @ApiModelProperty("日程拥有者用户中心id")
    private Long ucOwnerId;

    /**
     * 业务类型：0预约挂号，1在线问诊
     */
    @ApiModelProperty("业务类型：0预约挂号，1在线问诊")
    private Integer businessType;

    /**
     * 业务id：0预约挂号为记录id、1在线问诊为群组id
     */
    @ApiModelProperty("业务id：0预约挂号为记录id、1在线问诊为问诊提醒id")
    private String businessId;

    @ApiModelProperty("备注：1在线问诊时为医患群id")
    private String remark;
}
