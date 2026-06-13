package com.drstrong.health.assistant.entity;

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

/**
 * <p>
 * 待办日程表
 * </p>
 *
 * @author xushaohua
 * @since 2024-05-23
 */
@Data
@Accessors(chain = true)
@TableName("operation_record")
public class OperationRecord {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "操作的业务ID")
    private Long operationBusinessId;

    @ApiModelProperty(value = "操作记录业务类型：1-医助操作工单记录")
    private Integer operationType;

    @ApiModelProperty(value = "操作人角色")
    private Integer operationRole;

    @ApiModelProperty(value = "操作人ucUserId")
    private Long operationUserId;

    @ApiModelProperty(value = "操作人姓名")
    private String operationName;

    @ApiModelProperty(value = "操作描述")
    private String operationDesc;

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
