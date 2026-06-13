package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author lx
 * @date 2021/11/2 9:48
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class GroupNoticeVO implements Serializable {
    private static final long serialVersionUID = -2971216743276442409L;
    /**
     * 通知id
     */
    @ApiModelProperty("通知id")
    private Long id;
    /**
     * 群组操作记录id
     */
    @ApiModelProperty("群组操作记录id")
    private Long operateRecordId;

    /**
     * 环信群组id
     */
    @ApiModelProperty("环信群组id")
    private String groupId;

    /**
     * 事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群
     */
    @ApiModelProperty("事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群")
    private Integer eventType;

    /**
     * 通知来源：1成员，2管理员或群主
     */
    @ApiModelProperty("通知来源：1成员，2管理员或群主")
    private Integer source;

    /**
     * 发起人类型：0患者，1医生，6医助
     */
    @ApiModelProperty("发起人类型：0患者，1医生，6医助")
    private Integer fromType;

    /**
     * 发起人id
     */
    @ApiModelProperty("发起人id")
    private Long fromId;

    /**
     * 发起人用户中心id
     */
    @ApiModelProperty("发起人用户中心id")
    private Long fromUcId;

    /**
     * 发起人姓名
     */
    @ApiModelProperty("发起人姓名")
    private String fromName;

    /**
     * 发起人头像url，即通知头像url
     */
    @ApiModelProperty("发起人头像url，即通知头像url")
    private String fromHeadUrl;

    /**
     * 接收人类型：0患者，1医生，6医助
     */
    @ApiModelProperty("接收人类型：0患者，1医生，6医助")
    private Integer toType;

    /**
     * 接收人id
     */
    @ApiModelProperty("接收人id")
    private Long toId;

    /**
     * 接收人用户中心id
     */
    @ApiModelProperty("接收人用户中心id")
    private Long toUcId;

    /**
     * 接收人姓名
     */
    @ApiModelProperty("接收人姓名")
    private String toName;

    /**
     * 通知内容
     */
    @ApiModelProperty("通知内容")
    private String content;

    /**
     * 通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消
     */
    @ApiModelProperty("通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消")
    private Integer noticeStatus;

    /**
     * 是否已读：0未读，1已读
     */
    @ApiModelProperty("是否已读：0未读，1已读")
    private Integer readFlag;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Long createdTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;


    @ApiModelProperty("超时未处理时间")
    private String overTime = "240";


    @ApiModelProperty("超时未处理话术")
    private String overTimeDesc = "7天后该申请自动失效";
}
