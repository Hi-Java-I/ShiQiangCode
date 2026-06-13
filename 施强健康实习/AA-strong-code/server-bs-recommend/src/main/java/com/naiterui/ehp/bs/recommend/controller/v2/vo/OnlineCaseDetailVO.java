package com.naiterui.ehp.bs.recommend.controller.v2.vo;


import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author zkp
 */
@ApiModel(value = "MedicalRecordsDetailVO", description = "线上病历详情VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineCaseDetailVO implements Serializable   {

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生职称")
    private String title;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String name;

    @ApiModelProperty(value = "患者性别0女1男")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private String age;

    @ApiModelProperty(value = "年龄单位:岁，月，周")
    private String ageUnit;

    @ApiModelProperty(value = "诊断 （，分隔）")
    private String diagnosisNames;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "1-中医 0-西医")
    private Integer chineseMedicine;

    @ApiModelProperty(value = "处方id" )
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号" )
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方名称" )
    private String prescriptionName;

    @ApiModelProperty(value = "处方药品" )
    private String prescriptionDrug;

    @ApiModelProperty(value = "0:联合 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方实例数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;


    /**
     * 带处方病历暂时未用到以下字段
     */
/*    @ApiModelProperty(value = "现病史")
    private String presentDisease;

    @ApiModelProperty(value = "既往史")
    private String pastHistory;

    @ApiModelProperty(value = "体温")
    private String temperature;

    @ApiModelProperty(value = "体重")
    private String weight;

    @ApiModelProperty(value = "心率")
    private Integer heartRete;

    @ApiModelProperty(value = "收缩压")
    private Integer systolic;

    @ApiModelProperty(value = "舒张压")
    private Integer diastole;

    @ApiModelProperty(value = "更多检查结果")
    private String moreExamine;*/

    @ApiModelProperty(value = "父处方编号")
    private String unionPreParentSn;

    @ApiModelProperty(value = "西药药品列表")
    private List<WesternMedicine> westernMedicineList;

    @ApiModelProperty(value = "中药处方信息")
    private ChineseMedicine chineseMedicineInfo;

    @ApiModelProperty(value = "协定方信息")
    private List<ChineseMedicine> protocolPrescriptionInfos;

    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "处方子实例信息")
    private List<ChildPrescriptionInstanceInfo> prescriptionInstanceInfos;

    @ApiModelProperty(value = "问诊id")
    private Long sessionId;

    @ApiModelProperty(value = "诊断列表")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty("开方备注")
    private String remark;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "西药药品信息")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WesternMedicine {

        @ApiModelProperty(value = "药品 skuId")
        private Long skuId;

        @ApiModelProperty(value = "药品 sku 编码")
        private String skuNumber;

        @ApiModelProperty(value = "药品名称")
        private String medicationName;

        @ApiModelProperty(value = "数量")
        private Integer quantity;

        @ApiModelProperty(value = "价格")
        private Integer price;

        @ApiModelProperty(value = "用法用量")
        private String usages;

        @ApiModelProperty(value = "用药周期")
        private Integer dosageCycle;

        @ApiModelProperty(value = "用药周期单位")
        private String dosageCycleUnit;

        @ApiModelProperty(value = "备注")
        private String bakup;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "中药处方信息")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChineseMedicine {

        @ApiModelProperty(value = "处方名称")
        private String prescriptionName;

        @ApiModelProperty(value = "协定方编码")
        private String prescriptionSn;

        @ApiModelProperty(value = "协定方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "协定方实例编号")
        private String serialNumber;

        @ApiModelProperty(value = "1 配方颗粒  2 丸剂")
        private Integer dosageType;

        @ApiModelProperty(value = "药材信息")
        private  List<ChineseMedicineDetail>  medicineDetail;

        @ApiModelProperty(value = "帖数")
        private Integer postsNum;

        @ApiModelProperty(value = "用法用量 字符拼接")
        private String usageDosage;

        @ApiModelProperty(value = "用法用量")
        private Usage usage;

        @ApiModelProperty(value = "服用禁忌")
        private String taboo;

        @ApiModelProperty(value = "医嘱")
        private String advice;

        @ApiModelProperty(value = "药房备注")
        private String pharmacyRemark;

        @ApiModelProperty(value = "小计")
        private Summation summation;


        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Usage{
            @ApiModelProperty(value = "用药方式：内服 外敷")
            private String mode;
            @ApiModelProperty(value = "贴数")
            private Integer postsNum;
            @ApiModelProperty(value = "服用方式")
            private String takeMode;
            @ApiModelProperty(value = "服用时间")
            private String takeTime;
            @ApiModelProperty(value = "用药周期")
            private Double cycle;
            @ApiModelProperty(value = "用药周期单位")
            private String cycleUnit;
        }
    }



    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "小计")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Summation implements Serializable {
        @ApiModelProperty(value = "药品数量")
        private Integer num;
        @ApiModelProperty(value = "药品克数")
        private String grams;
        @ApiModelProperty(value = "药品价格")
        private String prices;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "中药药材详情")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChineseMedicineDetail {
        @ApiModelProperty(value = "药品ID")
        private Long skuId;

        @ApiModelProperty(value = "药品编码")
        private String code;

        @ApiModelProperty(value = "药材名称")
        private String name;
        @ApiModelProperty(value = "克数")
        private Integer gram;
        @ApiModelProperty(value = "价格")
        private Integer price;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "处方实例信息")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChildPrescriptionInstanceInfo {

        @ApiModelProperty(value = "处方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "编码")
        private String serialNumber;

        @ApiModelProperty(value = "处方类型(1西药 2中药 3健康辅助方)")
        private Integer recomType;

        @ApiModelProperty(value = "来源类型:1协定方")
        private Integer sourceType;

    }
}
