package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p> 包含JPA相关注解的entity
 * 处方业务关联表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("prescription_business_relation")
@ApiModel(value = "PrescriptionBusinessRelation对象", description = "处方业务关联表")
@Table(name = "prescription_business_relation")
@Entity
public class PrescriptionBusinessRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务类型4:推荐处方")
    @TableField("business_type")
    private Boolean businessType;

    @ApiModelProperty("业务编码")
    @TableField("business_code")
    private String businessCode;

    @ApiModelProperty("关联业务类型 1:协定方 4:推荐处方")
    @TableField("relation_business_type")
    private Boolean relationBusinessType;

    @ApiModelProperty("关联业务编码")
    @TableField("relation_business_code")
    private String relationBusinessCode;

    @ApiModelProperty("药品数量")
    @TableField("medicine_num")
    private Integer medicineNum;


    @ApiModelProperty("药品数量")
    @TableField("relation_num")
    private Integer relationNum;

    @ApiModelProperty("创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @ApiModelProperty("创建人")
    @TableField("created_by")
    private Long createdBy;

    @ApiModelProperty("更新时间")
    @TableField("changed_at")
    private LocalDateTime changedAt;

    @ApiModelProperty("更新人")
    @TableField("changed_by")
    private Long changedBy;

    @ApiModelProperty("删除标记  1：已删除  0 ：正常未删除")
    @TableField("del_flag")
    private Boolean delFlag;


}
