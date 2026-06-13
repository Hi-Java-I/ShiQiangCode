package com.drstrong.health.common.response.bd;

import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientPrescriptionInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("父处方编号")
    private String parentSn;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UCID")
    private Long ucPatientId;

    @ApiModelProperty("患者ID")
    private Long doctorId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    /**
     * 1 - 西药联合, 2 - 中药
     */
    @ApiModelProperty("处方类型")
    private Integer prescriptionType;

    @ApiModelProperty("处方类型,中文")
    private List<String> prescriptionTypeList;

    @ApiModelProperty("诊断信息")
    private List<DiagnosisInfoVO> diagnosisInfoVOList;

    @ApiModelProperty("药品信息")
    private List<MedicineInfoVO> medicineInfoVOList;

    @ApiModelProperty("处方创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date createTime;

    @ApiModelProperty("处方过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date expireAt;

    @ApiModelProperty("作废状态：0:正常 1:作废")
    private Integer invalid;

    @ApiModelProperty("购买状态 0:未购 1:部分购买 2:全部购买")
    private Integer buyState;

    @ApiModelProperty(value = "过期状态，0：未过期，1：已过期，2-部分过期")
    private Integer expireStatus;

    @ApiModelProperty("处方复诊信息")
    private RevisitInfoVO revisitInfoVO;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("诊断信息")
    public static class DiagnosisInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("诊断id")
        private Long diagnosisId;

        @ApiModelProperty("诊断名称")
        private String diagnosisName;

        @ApiModelProperty("诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)")
        private Integer diagnosisType;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("药品信息")
    public static class MedicineInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("药品id")
        private Long skuId;

        @ApiModelProperty("药品编码")
        private String skuCode;

        @ApiModelProperty("药品名称")
        private String skuName;

        @ApiModelProperty("药品数量")
        private BigDecimal quantity;

        @ApiModelProperty("sku标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoList;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方复诊详情")
    public static class RevisitInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
        private Integer revisitType;

        @ApiModelProperty(value = "复诊日期")
        @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date reserveDate;

        @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
        private Integer reserveDateDetail;

        @ApiModelProperty(value = "是否无需复诊，默认false")
        private Boolean notNeedReserve = Boolean.FALSE;

        @ApiModelProperty(value = "时间格式xx月xx日 周x")
        private String reserveDateStr;

        @ApiModelProperty("复诊时间")
        private String revisitTime;

    }

}
