package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("待办列表VO类")
public class BacklogVO implements Serializable {

    /**
     * 待办id
     */
    @ApiModelProperty("待办id")
    private Long backlogId;

    /**
     * 待办人ucId：医生：ucDoctorId
     */
    @ApiModelProperty("待办人ucId：医生：ucDoctorId")
    private Long ucOwnerId;

    /**
     * 业务类型：0：医生预约挂号  1：医生续方申请  2：正常问诊待接诊提醒  3：提醒绑定银行卡   4：确认结算协议  5：确认亲属卡协议 101：医助的日程
     */
    @ApiModelProperty("业务类型：0：医生预约挂号  1：医生续方申请  2：正常问诊待接诊提醒  3：提醒绑定银行卡   4：确认结算协议 5：确认亲属卡协议 101：医助的日程")
    private Integer businessType;

    /**
     * 过期标识： 0 正常  1 过期
     */
    @ApiModelProperty("过期标识： 0 正常  1 过期")
    private Integer expiredFlag;

    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    /**
     * 待办标题
     */
    @ApiModelProperty("待办标题")
    private String backlogTitle;

    /**
     * 待办子标题
     */
    @ApiModelProperty("待办子标题")
    private String backlogSubTitle;

    /**
     * 待办跳转链接（三方）
     */
    @ApiModelProperty("待办跳转链接（三方）")
    private String backlogUrl;

    /**
     * 待办内容
     */
    @ApiModelProperty("待办内容")
    private String backlogContent;

    /**
     * 待办对象业务id：如果患者则为患者id
     */
    @ApiModelProperty("待办对象业务id：如果患者则为患者id")
    private Long businessId;

    private Integer backlogToIdentity;

    /**
     * 待办对象用户中心id
     */
    @ApiModelProperty("待办对象用户中心id")
    private Long backlogToUserId;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 过期时间
     */
    @ApiModelProperty("过期时间")
    private Date expiredTime;

    @ApiModelProperty("完成时间")
    private Date completeTime;

    /**
     * 提醒时间
     */
    @ApiModelProperty("提醒时间")
    private Date remindTime;

    /**
     * 提醒时间
     */
    @ApiModelProperty("提醒时间 时间戳")
    private Long remindTimestamp;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date changedAt;

    /**
     * 高亮字段集合
     */
    @ApiModelProperty("高亮字段集合")
    List<String> highlightList;

}
