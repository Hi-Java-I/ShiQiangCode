package com.naiterui.ehp.bs.recommend.bean.prescription;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.common.enums.MedicationPolicyBusinessTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 处方实例药品政策表
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-08-28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_instance_medication_policy", autoResultMap = true)
public class PrescriptionInstanceMedicationPolicy implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方实例类型 1:西医处方 2:中医处方 3:健康辅助方
     */
    private Integer instanceType;

    /**
     * 处方实例id(处方实例表(dr_medication_recom)id)
     */
    private Long instanceId;

    /**
     * 处方实例编号(处方实例表(dr_medication_recom)serial_number)
     */
    private String instanceSn;

    /**
     * detail表关联skuId(存在新旧skuId)
     */
    private Long skuId;

    /**
     * sku编码 商品-P开头,药品-M开头,中药-Z开头,协定方-X开头,健康用品-H开头
     */
    private String skuCode;

    /**
     * sku名称
     */
    private String skuName;

    /**
     * sku数量
     */
    private Integer skuNum;

    /**
     * 份额(套餐存在小数情况)
     */
    private BigDecimal quantity;

    /**
     * 关联业务类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品
     *
     * @see MedicationPolicyBusinessTypeEnum
     */
    private Integer businessType;

    /**
     * 关联业务code(协定方code、推荐处方code、套餐code、skuCode)
     */
    private String businessCode;

    /**
     * 政策ID
     */
    private Long policyId;

    /**
     * 用法用量
     */
    @TableField(value = "usage_dosage_info", typeHandler = JacksonTypeHandler.class)
    private UsageDosageInfo usageDosageInfo;

//    @TableField(value = "policy_value_info", typeHandler = JacksonTypeHandler.class)
//    private PolicyValueInfosEntity policyValueInfos;

    /**
     * 新版政策值
     */
    // @TableField(value = "policy_value_info")
    private String policyValueInfo;

    /**
     * 政策值额外信息 存科室医院等信息示例：
     * {
     * "departmentId":123,
     * "hospitalId":567
     * }
     */
    // @TableField(value = "policy_extend_info")
    private String policyExtendInfo;

    /**
     * 销售费用明细
     */
    @TableField(value = "sale_fee_info", typeHandler = JacksonTypeHandler.class)
    private SaleFeeInfo saleFeeInfo;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    private Boolean delFlag;

    /**
     * 版本号
     */
    private Integer version;

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("用法用量")
    public static class UsageDosageInfo implements Serializable {

        /**
         * 用法用量
         */
        private String usage;

        /**
         * 用药备注
         */
        private String backup;

        /**
         * 用量周期(每[2]日1次,有0.5的情况)
         */
        private Double dosageCycle;

        /**
         * 用量周期单位(每2[日]1次)
         */
        private String dosageCycleUnit;

        /**
         * 用量次数(每2日[1]次,有若干次的情况)
         */
        private String dosageCount;

        /**
         * 每次用量(每次[3]片,有适量的情况)
         */
        private String eachDosageCount;

        /**
         * 每次用量单位(每次3[片])
         */
        private String eachDoseUnit;

        /**
         * 用药周期([2]周)
         */
        private Double drugCycle;

        /**
         * 用药周期单位(2[周])
         */
        private String drugCycleUnit;

        /**
         * 推荐数量单位(2[盒])
         */
        private String quantityUnit;

        /**
         * 服用方法(饭前[口服])
         */
        private String usageMethod;

        /**
         * 服用时间([饭前]口服)
         */
        private String usageTime;

        /**
         * 用法用量全名
         */
        private String usageFullName;

        public String getUsage() {
            if (StrUtil.isEmpty(this.usage)) {
                return CharSequenceUtil.EMPTY;
            }
            return usage.replace("周期", "疗程");
        }

    }

    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("销售费用明细")
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaleFeeInfo implements Serializable {

        /**
         * 商品/协定方店铺最新单价格(优惠前)
         */
        private BigDecimal storeLatestPrice = BigDecimal.ZERO;

        /**
         * 商品店铺最终单价(优惠后)
         */
        private BigDecimal storeFinalPrice = BigDecimal.ZERO;

        /**
         * 商品店铺最终总价(优惠后)
         */
        private BigDecimal storeFinalTotalPrice = BigDecimal.ZERO;

        /**
         * 单个新药费
         */
        private BigDecimal singleMedicineFee = BigDecimal.ZERO;

        /**
         * 新药费
         */
        private BigDecimal medicineFee = BigDecimal.ZERO;

        /**
         * 政策费用
         */
        private BigDecimal policyFee = BigDecimal.ZERO;

        /**
         * 服务取整费用
         */
        private BigDecimal serviceRoundOffFee = BigDecimal.ZERO;

        /**
         * 医生自设费用
         */
        private BigDecimal doctorSelfSetFee = BigDecimal.ZERO;

        /**
         * 产权费
         */
        private BigDecimal propertyFee = BigDecimal.ZERO;

        /**
         * 政策优惠费用
         */
        private BigDecimal policyPreferentialFee = BigDecimal.ZERO;

        /**
         * 结算政策
         */
        private List<Long> policyInfoOwnerIds = CollUtil.newArrayList();

        /**
         * 产权收益人ID
         */
        private Long propertyOwnerId = 0L;

        /**
         * 销售受益人ID
         */
        private Long ucDoctorId = 0L;

        /**
         * 医院ID
         */
        private Long hospitalId = 0L;

        /**
         * 科室ID
         */
        private Long departmentId = 0L;

        /**
         * 医生团队ID
         */
        private Long doctorTeamId = 0L;

        /**
         * 结算政策指标
         */
        private String calculationDimensions = StrUtil.EMPTY;

        /**
         * 平摊比例 * 数量 （BigDecimal类型）
         */
        private BigDecimal recommendPackageQuantity = BigDecimal.ZERO;
    }

}
