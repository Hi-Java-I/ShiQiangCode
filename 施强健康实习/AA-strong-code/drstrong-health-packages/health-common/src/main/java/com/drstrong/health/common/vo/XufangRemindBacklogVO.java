package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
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
import java.util.Set;

/**
 * @author huangpeng
 * @description XufangRemindBacklogVO
 * @since 2025/8/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者工作台续方提醒待办VO对象")
public class XufangRemindBacklogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("治疗方案编号")
    private String serialNumber;

    @ApiModelProperty("续方提醒文案")
    private String reminderMsg;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("是否是单个健康用品")
    private Boolean singleHealthPrescriptionFlag;

    @ApiModelProperty("展示按钮")
    private List<Integer> showButtons;

    @ApiModelProperty("西医诊断")
    private Set<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private Set<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("治疗方案药品列表")
    private List<MedicineDetailVO> medicineDetailVOList;

    @ApiModelProperty("治疗方案药品名称列表")
    private List<String> skuNameList;

    @ApiModelProperty("开方时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方药品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("数量")
        private BigDecimal quantity;
    }

}
