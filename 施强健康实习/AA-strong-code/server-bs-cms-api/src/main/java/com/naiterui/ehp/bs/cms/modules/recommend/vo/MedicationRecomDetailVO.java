package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.enums.DosageTypeEnum;
import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-06-18 17:06
 * @since 1.0.0
 */
@Data
public class MedicationRecomDetailVO {

    private Long id;

    /**
     * 处方编号
     */
    @ApiModelProperty(value = "处方编号")
    private String serialNumber;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 医生手机号
     */
    @ApiModelProperty(value = "医生手机")
    @EncryptField
    // @SensitiveMobile
    private String doctorPhone;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者手机号
     */
    @ApiModelProperty(value = "患者手机")
    @EncryptField
    // @SensitiveMobile
    private String patientPhone;

    /**
     * 患者性别(0:女, 1:男)
     */
    @ApiModelProperty(value = "患者性别(0:女, 1:男)")
    private Integer patientGender;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    /**
     * 诊断
     */
    @ApiModelProperty(value = "诊断All")
    private String diagnosis;

    /**
     * 中医证型
     */
    @ApiModelProperty(value = "中医证型")
    private String chineseDiagnosis;


    /**
     * 临床诊断
     */
    @ApiModelProperty(value = "临床诊断")
    private String westernDiagnosis;

    /**
     * 处方金额
     */
    @ApiModelProperty(value = "处方金额")
    private Double amount;

    /**
     * 推荐用药是否购药
     * 0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消'
     */
    @ApiModelProperty(value = "推荐用药是否购药")
    private String status;

    /**
     * 药品列表
     */
    @ApiModelProperty(value = "药品列表")
    private List<RecomSku> skus;

    @ApiModelProperty(value = "中药材列表")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "剂型")
    private String dosageTypeDesc;
    @ApiModelProperty(value = "剂型")
    private Integer dosageType;
    @ApiModelProperty(value = "用法用量")
    private String usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;
    @ApiModelProperty(value = "1 西药处方 2 中药处方")
    private Integer recomType;
    /**
     * 药品详情 --中药需求添加字段
     */
    private String medicineDetail;
    /**
     * 用法用量 --中药需求添加字段
     */
    private String usageDosage;

    private  String postsNum;
    /**
     * 审核信息
     */
    @ApiModelProperty(value = "审核信息")
    private AuditInfoVO audit;

    /**
     * 处方文件
     */
    @ApiModelProperty(value = "处方文件")
    private List<RecomFile> files;

    @ApiModelProperty(value = "审核人")
    private String pharmacistName;

    /**
     * 作废状态
     */
    @ApiModelProperty(value = "0：正常 1：作废")
    private Integer invalid;

    /**
     * 处方ID
     */
    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    /**
     * 处方来源
     */
    @ApiModelProperty(value = "处方来源：1推荐方 2常用方")
    private Integer prescriptionSource;

    /**
     * 推荐处方模板是否修改
     */
    @ApiModelProperty(value = "0：否 1：是")
    private Integer isModify;

    /**
     * 处方模板ID
     */
    @ApiModelProperty(value = "处方来源ID")
    private Long prescriptionId;

    /**
     * 推荐方/常用方ID
     */
    @ApiModelProperty(value = "推荐方/常用方ID")
    private Long originRecom;


    /**
     * 推荐处方修改明细
     */
    @ApiModelProperty(value = "推荐处方修改明细")
    private DrModifyPrescriptionRecomLogVO modifyRecomLog;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "互联网医院")
    private String agencyName;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "处方强制发送状态")
    private Integer forceStatus;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "数量")
    private Integer num;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "签名记录")
    private List<MedicationRecomSignRecordVO> signRecordList;

    @ApiModelProperty(value = "用药周期")
    private Double drugCycle;

    /**
     * 用药周期单位
     */
    @ApiModelProperty(value = "用药周期单位")
    private String drugCycleUnit;

    @ApiModelProperty(value = "用药周期描述")
    private String drugCycleDesc;

    public String getDosageTypeDesc() {
        return DosageTypeEnum.getNameByType(dosageType);
    }
}
