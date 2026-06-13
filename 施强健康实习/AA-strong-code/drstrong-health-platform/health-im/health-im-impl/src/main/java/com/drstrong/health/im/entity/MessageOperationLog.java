package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
@TableName("message_operation_log")
@ApiModel("用户消息操作记录实体")
public class MessageOperationLog {

    /**
     * 反馈状态枚举
     */
    public static final int FEEDBACK_STATUS_NONE = 0;
    public static final int FEEDBACK_STATUS_LIKE = 1;
    public static final int FEEDBACK_STATUS_DISLIKE = 2;

    /**
     * 撤回状态枚举
     */
    public static final int RECALL_STATUS_NO = 0;
    public static final int RECALL_STATUS_YES = 1;
    
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("消息唯一ID")
    private Long msgId;

    @ApiModelProperty("操作人ID")
    private Long operatorId;

    @ApiModelProperty("操作人角色")
    private Integer operatorRole;

    @ApiModelProperty("反馈状态：0-未操作，1-已点赞，2-已点踩")
    private Integer feedbackStatus;

    @ApiModelProperty("撤回状态：0-未撤回，1-已撤回")
    private Integer recallStatus;

    @ApiModelProperty("最后操作时间")
    private Date lastOperationTime;

    @ApiModelProperty("最后操作类型")
    private Integer lastOperationType;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @TableLogic
    @ApiModelProperty("是否删除（0：未删除，1：删除）")
    private Integer delFlag;
}