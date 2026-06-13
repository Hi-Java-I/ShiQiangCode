package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@ApiModel(value = "处方列表")
@Data
public class MedicationRecomNewVO implements java.io.Serializable {


    private static final long serialVersionUID = 8544411228911723758L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "记录ID")
    private Long id;

    /**
     * 处方ID
     */
    @ApiModelProperty(value = "处方ID")
    private Long recomId;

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
    @EncryptField
    @SensitiveMobile
    @ApiModelProperty(value = "医生手机")
    private String doctorPhone;

    /**
     * 执业医院名称
     */
    @ApiModelProperty(value = "执业医院名称")
    private String hospitalName;

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "医生科室")
    private String customDepartment;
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
    @EncryptField
    @SensitiveMobile
    @ApiModelProperty(value = "患者手机")
    private String patientPhone;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /**
     * 患者地域
     */
    @ApiModelProperty(value = "患者地域")
    private String cityName;

    /**
     * 诊断
     */
    @ApiModelProperty(value = "临床诊断")
    private String diagnosis;

    /**
     * 审核状态(0:待审核,1:通过,2:不通过)
     */
    @ApiModelProperty(value = "审核状态(0:待审核,1:通过,2:不通过)")
    private Integer status;

    /**
     * 审核类型(1:系统,2:人工)
     */
    @ApiModelProperty(value = "审核类型(1:系统,2:人工)")
    private Integer auditType;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    /**
     * 修改时间(审核时间)
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间(审核时间)")
    private Date changedAt;

    /**
     * 修改人(审核人)
     */
    @ApiModelProperty(value = "修改人(审核人)")
    private String changedBy;

    @ApiModelProperty(value = "审核药师")
    private String pharmacistName;

    @ApiModelProperty(value = "1 西药处方 2 中药处方")
    private Integer recomType;
    /**
     * 患者性别(0:女, 1:男)
     */
    @ApiModelProperty(value = "患者性别(0:女, 1:男)")
    private Integer patientGender;
    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;
    /**
     * 互联网医院Id
     */
    private Integer agencyId;
    /**
     * 互联网医院地址
     */
    private String agencyName;

    /**
     * 处方状态
     */
    @ApiModelProperty(value = "0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消")
    private Integer recomStatus;

    /**
     * 作废状态
     */
    @ApiModelProperty(value = "0:正常,1:作废")
    private Integer invalid;

    /**
     * 开方入口
     */
    @ApiModelProperty(value = "处方开具入口：1推荐方 2常用方 3历史处方 4新建处方 5续方处方 6续方开方（医生）7续方开方（患者）")
    private Integer recomSource;

    /**
     * 处方来源
     */
    @ApiModelProperty(value = "处方来源：1推荐方 2常用方")
    private Integer prescriptionSource;

    /**
     * 处方来源
     */
    @ApiModelProperty(value = "推荐处方模板是否修改0：否，1：是")
    private Integer isModify;

    /**
     * 来源ID
     */
    @ApiModelProperty(value = "来源ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;

    @ApiModelProperty(value = "签名状态，0:正常、1:异常、2:补签")
    private Integer signStatus;
}
