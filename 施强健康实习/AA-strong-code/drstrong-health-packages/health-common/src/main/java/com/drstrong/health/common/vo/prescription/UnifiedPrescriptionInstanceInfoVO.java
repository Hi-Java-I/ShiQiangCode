package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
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

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "统一处方实例信息VO", description = "统一处方实例信息VO")
public class UnifiedPrescriptionInstanceInfoVO implements Serializable {

    private static final long serialVersionUID = 7410561322292094341L;

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "处方实例id")
    private Long prescriptionInstanceId;

    @ApiModelProperty(value = "处方实例类型,1西药 2中药 3健康辅助方 5线下处方")
    private Integer prescriptionInstanceType;

    @ApiModelProperty(value = "父处方实例编号")
    private String parentInstanceSn;

    @ApiModelProperty(value = "处方实例编号")
    private String serialNumber;

    @ApiModelProperty("处方编码")
    private String prescriptionSn;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "处方实例价格，单位：元")
    private BigDecimal price;

    @ApiModelProperty(value = "开方数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "门诊诊断")
    private List<String> outpatientDiagnosis;

    @ApiModelProperty(value = "中医证型")
    private List<String> chineseDiagnosis;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("是否已购买 ：0，否；1，是 2：失效")
    private Integer buyStatus;

    @ApiModelProperty(value = "是否已作废：0，未作废；1，已作废")
    private Integer invalidStatus;

    @ApiModelProperty(value = "失效状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款")
    private Integer refundStatus;

    @ApiModelProperty(value = "药品列表")
    private List<UnifiedSkuVO> medicineDetailList;

    @ApiModelProperty(value = "关联处方")
    private List<PrescriptionSimpleVO> relationPrescriptionList;

    @ApiModelProperty(value = "临观处方")
    private Integer clinicalPrescriptionFlag;

    @ApiModelProperty(value = "治疗状态")
    private Integer treatmentResult;

    @ApiModelProperty(value = "开具时间")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT, iso = DateTimeFormat.ISO.DATE_TIME)
    private Date createdAt;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "用法用量")
    private String usageDosage;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

}
