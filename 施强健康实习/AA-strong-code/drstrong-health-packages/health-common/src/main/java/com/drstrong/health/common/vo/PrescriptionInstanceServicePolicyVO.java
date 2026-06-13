package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrescriptionInstanceServicePolicyVO implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 主键
         */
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
