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
@TableName("message_operation_stats")
@ApiModel("消息操作统计实体")
public class MessageOperationStats {

    /**
     * 操作类型枚举
     */
    public static final int OPERATION_TYPE_NONE = 0;
    public static final int OPERATION_TYPE_LIKE = 1;
    public static final int OPERATION_TYPE_DISLIKE = 2;
    public static final int OPERATION_TYPE_RECALL = 3;
    
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("消息唯一ID")
    private Long msgId;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("患者UCID")
    private Long ucPatientId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("消息内容概要")
    private String messageSummary;

    @ApiModelProperty("消息发送时间")
    private Date messageTime;

    @ApiModelProperty("总点赞用户数")
    private Integer totalLikeCount;

    @ApiModelProperty("总点踩用户数")
    private Integer totalDislikeCount;

    @ApiModelProperty("总撤回用户数")
    private Integer totalRecallCount;

    @ApiModelProperty("最后操作时间")
    private Date lastOperationTime;

    @ApiModelProperty("最后操作类型：0-无操作，1-点赞，2-点踩，3-撤回")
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