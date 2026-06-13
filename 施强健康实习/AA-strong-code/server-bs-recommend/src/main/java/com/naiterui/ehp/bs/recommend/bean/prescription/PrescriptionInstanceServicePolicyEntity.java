package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.handler.ServicePackageDetailTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
 * 联合处方政策费用表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-01-08
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_instance_service_policy", autoResultMap = true)
public class PrescriptionInstanceServicePolicyEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 联合处方编码
     */
    private String instanceSn;

    /**
     * 服务包编码
     */
    private String servicePackageCode;

    /**
     * 服务包权益明细
     */
    @TableField(value = "service_package_detail", typeHandler = ServicePackageDetailTypeHandler.class)
    private List<ServicePackageDetail> servicePackageDetail;

    /**
     * 服务包费用(分)
     */
    private BigDecimal servicePackageFee;

    /**
     * 新药费(分)
     */
    private BigDecimal medicineFee;

    /**
     * 政策费用(分)
     */
    private BigDecimal policyFee;

    /**
     * 服务取整费用(分)
     */
    private BigDecimal serviceRoundOffFee;

    /**
     * 医生自设费用(分)
     */
    private BigDecimal doctorSelfSetFee;

    /**
     * 治疗方案总价(分)
     */
    private BigDecimal treatmentPlanFee;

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

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("服务权益明细")
    public static class ServicePackageDetail implements Serializable {

        @ApiModelProperty("权益ID")
        private Long id;

        @ApiModelProperty("权益名称")
        private String name;

        @ApiModelProperty("权益类型")
        private Integer equityType;

        @ApiModelProperty("权益值")
        private Integer equityTypeValue;

        @ApiModelProperty("排序")
        private Integer sortNumber;

        @ApiModelProperty("权益说明")
        private String instructions;

    }

}
