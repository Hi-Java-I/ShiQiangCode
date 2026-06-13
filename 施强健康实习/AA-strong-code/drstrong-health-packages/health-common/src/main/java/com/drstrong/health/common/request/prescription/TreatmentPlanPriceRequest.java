package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.websocket.server.ServerEndpoint;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangzhenwu
 * @date 2025/01/08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class TreatmentPlanPriceRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("药品列表")
    private List<RpMedicationInfo> medicationInfos;

    @ApiModelProperty("续方编号")
    private String lastParentSn;

    @ApiModelProperty("医生用户中心id（兼容）")
    private Long ucDoctorId;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RpMedicationInfo implements Serializable {

        private static final long serialVersionUID = -416461258901312281L;

        @ApiModelProperty("1：西药、2：中药材、4：健康用品、5：中成药、 7：协定方、8：推荐处方")
        private Integer rpType;

        @ApiModelProperty("编码:西药/中药材/协定方/健康用品 skuCode")
        private String rpCode;

        @ApiModelProperty("skuId")
        private Long rpSkuId;

        @ApiModelProperty("数量（中药克）")
        private BigDecimal rpNum;
    }

}
