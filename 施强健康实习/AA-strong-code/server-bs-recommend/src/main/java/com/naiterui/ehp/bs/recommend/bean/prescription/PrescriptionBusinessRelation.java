package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class PrescriptionBusinessRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务类型 1:协定方，4:推荐处方")
    @TableField("business_type")
    private Integer businessType;

    @ApiModelProperty("业务编码")
    @TableField("business_code")
    private String businessCode;

    @ApiModelProperty("关联业务类型 1:协定方 4:推荐处方 5:健康用品 6:套餐 7:单药品")
    @TableField("relation_business_type")
    private Integer relationBusinessType;

    @ApiModelProperty("关联业务编码")
    @TableField("relation_business_code")
    private String relationBusinessCode;

    @ApiModelProperty("关联数量")
    @TableField("relation_num")
    private Integer relationNum;

    @ApiModelProperty("用法用量")
    @TableField(value = "usage_dosage", typeHandler = JacksonTypeHandler.class)
    private UsageDosage usageDosage;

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

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("用法用量")
    public static class UsageDosage implements Serializable {

        private static final long serialVersionUID = 5377753865963751715L;

        /**
         * 用药频次
         */
        private String medicationFrequency;

        /**
         * 用药频次值
         */
        private Double frequencyValue;

        /**
         * 用药数量
         */
        private Double useQuantity;

        /**
         * 用药数量单位
         */
        private String useQuantityUnit;

        /**
         * 用药数量str
         */
        private String useQuantityStr;

        /**
         * 用药时间
         */
        private String usageTime;

        /**
         * 规格值
         */
        private Double specValue;

        /**
         * 规格单位
         */
        private String specUnit;

        /**
         * 用药周期
         */
        private Double cycle;

        /**
         * 用药周期单位
         */
        private String cycleUnit;
    }


}
