package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description PrescriptionUnpaidBacklogVO
 * @since 2025/8/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者工作台处方待购待办VO对象")
public class PrescriptionUnpaidBacklogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("待支付的处方代购信息")
    private List<UnpaidPrescriptionDetail> waitPayPrescriptionBacklogList;

    @ApiModelProperty("待下单的处方待购信息")
    private List<UnpaidPrescriptionDetail> waitOrderPrescriptionBacklogList;

    @ApiModelProperty("待完善的处方待购信息")
    private List<UnpaidPrescriptionDetail> waitPerfectPrescriptionBacklogList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方商品详情")
    public static class UnpaidPrescriptionDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("治疗方案编号")
        private String serialNumber;

        @ApiModelProperty("医生姓名")
        private String doctorName;

        @ApiModelProperty("医生ucid")
        private Long ucDoctorId;

        @ApiModelProperty("就诊人姓名")
        private String patientName;

        @ApiModelProperty("患者ucId")
        private Long ucPatientId;

        @ApiModelProperty("patientProfileId 就诊人ID")
        private Long patientProfileId;

        @ApiModelProperty("就诊人详情")
        private PatientProfileCommonVO patientProfileCommonVO;

        @ApiModelProperty("治疗方案药品列表")
        private List<MedicineDetailVO> medicineDetailVOList;

        @ApiModelProperty("购物车ID")
        private List<Long> cartItemIdList;

        @ApiModelProperty("待办创建时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
        private LocalDateTime createTime;

        @ApiModelProperty("待办失效时间")
        private Long expiredRemainSeconds;

        @ApiModelProperty("是否待完善信息")
        @Builder.Default
        private Boolean waitPerfectFlag = Boolean.FALSE;

        @ApiModelProperty("是否待购买")
        @Builder.Default
        private Boolean waitPay = Boolean.FALSE;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方药品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("sku图片")
        private String image;

        @ApiModelProperty("数量(中药-克)")
        private BigDecimal quantity;

        @ApiModelProperty("销售价格(元)")
        private BigDecimal salePrice;
    }

}
