package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@TableName("work_order_service_mapping")
public class WorkOrderServiceMappingEntity {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;
    /**
     * 工单类型
     */
    @ApiModelProperty("工单类型")
    private Integer workOrderType;
    /**
     * 工单描述
     */
    @NotBlank(message="[工单描述]不能为空")
    @Size(max= 50,message="编码长度不能超过50")
    @ApiModelProperty("工单描述")
    @Length(max= 50,message="编码长度不能超过50")
    private String workOrderDescription;
    /**
     * 服务对象：1-医生，2-患者
     */
    @NotNull(message="[服务对象：1-医生，2-患者]不能为空")
    @ApiModelProperty("服务对象：1-医生，2-患者")
    private Integer serviceObjectives;
    /**
     * 服务提供者：1-BD，2-健管
     */
    @NotNull(message="[服务提供者：1-BD，2-健管]不能为空")
    @ApiModelProperty("服务提供者：1-BD，2-健管")
    private Integer serviceProvider;
    /**
     * 版本号
     */
    @NotNull(message="[版本号]不能为空")
    @ApiModelProperty("版本号")
    private Integer version;
    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @NotNull(message="[逻辑删除位：0-未删除，1-已删除]不能为空")
    @ApiModelProperty("逻辑删除位：0-未删除，1-已删除")
    @TableLogic
    private Integer delFlag;
    /**
     * 创建人
     */
    @NotNull(message="[创建人]不能为空")
    @ApiModelProperty("创建人")
    private Long createdBy;
    /**
     * 创建时间
     */
    @NotNull(message="[创建时间]不能为空")
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
     * 修改人
     */
    @NotNull(message="[修改人]不能为空")
    @ApiModelProperty("修改人")
    private Long changedBy;
    /**
     * 修改时间
     */
    @NotNull(message="[修改时间]不能为空")
    @ApiModelProperty("修改时间")
    private Date changedAt;

}
