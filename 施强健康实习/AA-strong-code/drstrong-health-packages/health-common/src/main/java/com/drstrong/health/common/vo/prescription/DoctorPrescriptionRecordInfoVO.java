package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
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

/**
 * @author huangpeng
 * @description DoctorCureRecordInfoVO1
 * @since 2025/9/3
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端处方记录信息")
public class DoctorPrescriptionRecordInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方笺编号")
    private String serialNumber;

    @ApiModelProperty("是否联合治疗方案")
    @Builder.Default
    private Boolean unitedPrescriptionFlag = Boolean.TRUE;

    @ApiModelProperty("是否健康辅助方(子处方)")
    @Builder.Default
    private Boolean healthPrescriptionFlag = Boolean.FALSE;

    @ApiModelProperty("0-全部,1-已购买,2-已售后,3-未购买,4-已失效,5-已作废,6-智能处方未认领")
    private Integer status;

    @ApiModelProperty("价格(元)")
    private BigDecimal price;

    @ApiModelProperty("患者ucid")
    private Long patientUcId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别")
    private Integer patientGender;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("开方时间")
    private LocalDateTime createTime;

    @ApiModelProperty("处方药品列表")
    private List<MedicineDetailVO> medicineDetailVOList;

    @ApiModelProperty("处方关联的订单ID集合")
    private List<Long> OrderIdList;

    @ApiModelProperty("是否为智能处方")
    private Boolean smartPrescriptionFlag = Boolean.FALSE;

    @ApiModelProperty("智能处方分享方式 1短信 2微信分享 3二维码")
    private Integer shareType;

    @ApiModelProperty("智能处方短信分享手机号")
    private String sharePhone;

    @ApiModelProperty("智能处方分享str")
    private String shareStr;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("是否中药材")
        @Builder.Default
        private Boolean chineseSkuFlag = Boolean.FALSE;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("数量(中药-克)")
        private BigDecimal quantity;
    }

}
