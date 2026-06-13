package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.product.handler.mybatis.LongListTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 处方主表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription", autoResultMap = true)
public class PrescriptionEntity implements Serializable {


    private static final long serialVersionUID = 111896009439957619L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方编号
     */
    private String prescriptionSn;

    /**
     * 方号
     */
    private String prescriptionNumber;

    /**
     * 处方名称
     */
    private String prescriptionName;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;

    /**
     * 处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方
     */
    private Integer prescriptionType;

    /**
     * 处方业务类型 1:协定方 2:常用方 4:推荐处方
     */
    private Integer prescriptionBusinessType;

    /**
     * 用法用量
     */
    @TableField(value = "usage_dosage", typeHandler = JacksonTypeHandler.class)
    private UsageDosage usageDosage;

    /**
     * 处方来源类型 1:平台 2:医生 3:合作
     */
    private Integer sourceType;

    /**
     * 处方来源人uc_Id
     */
    private Long sourceUcId;

    /**
     * 有效状态，0：无效，1：有效
     */
    private Integer efficientStatus;

    /**
     * 合作协定方产权人是否可见:0-不可见,1-可见
     */
    private Integer oneselfVisibleFlag;

    /**
     * 可见角色
     */
    @TableField(value = "visible_role", typeHandler = LongListTypeHandler.class)
    private List<Long> visibleRole;

    /**
     * 使用次数
     */
    private Integer frequency;

    /**
     * 使用状态：0 未使用 1 使用
     */
    private Integer useState;

    /**
     * 首次使用：0 否 1 是
     */
    private Integer firstUse;

    /**
     * 首次上架使用时间
     */
    private Date firstUseTime;

    /**
     * 最新上架使用时间
     */
    private Date lastUseTime;

    /**
     * 推荐排序权重
     */
    private Integer suggestWeight;

    /**
     * sku是否显示 0：隐藏，1：显示
     */
    private Integer skuShowState;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    // 中宝成品编码
    private String zbProductCode;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 关联业务ID
     */
    private String associatedBusinessId;

    /**
     * 关联自荐医生ID
     */
    @TableField(value = "self_recommend_doctor_info", typeHandler = LongListTypeHandler.class)
    private List<Long> selfRecommendDoctorInfo;

    /**
     * 政策类型：601 平台协定方-有政策  602 平台协定方-无政策  603 合作协定方-有政策  604 合作协定方-无政策
     * @see com.drstrong.health.finance.model.enums.policy.PolicySkuTypeEnum
     */
    @ApiModelProperty("政策类型：601 平台协定方-有政策  602 平台协定方-无政策  603 合作协定方-有政策  604 合作协定方-无政策")
    private Integer policyType;

    /**
     * 前台分类ID
     */
    @TableField(value = "front_category_info", typeHandler = LongListTypeHandler.class)
    private List<Long> frontCategoryInfo;


    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("用法用量")
    public static class UsageDosage implements Serializable {

        private static final long serialVersionUID = 2573568310672744448L;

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
         * 用药周期
         */
        private Double cycle;

        /**
         * 用药周期单位
         */
        private String cycleUnit;

        /**
         * 规格值
         */
        private Double specValue;

        /**
         * 规格单位
         */
        private String specUnit;

        /**
         * 用药方式
         */
        private String usageMethod;

        /**
         * 用药时间
         */
        private String usageTime;

        /**
         * 用药频次备注
         */
        private String medicationFrequencyRemark;

        /***
         * 用药数量备注
         */
        private String useQuantityUnitRemark;

        /**
         * 用药方式备注
         */
        private String usageMethodRemark;

        /**
         * 用药时间备注
         */
        private String usageTimeRemark;
    }
}
