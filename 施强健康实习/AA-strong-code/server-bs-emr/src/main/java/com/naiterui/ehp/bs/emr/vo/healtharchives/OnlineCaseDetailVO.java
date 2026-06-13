package com.naiterui.ehp.bs.emr.vo.healtharchives;


import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.entity.mongo.ImgFile;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.emr.vo.ImgFileVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zkp
 */
@ApiModel(value = "MedicalRecordsDetailVO", description = "线上病历详情VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineCaseDetailVO extends OnlineCaseVO implements Serializable   {


    @ApiModelProperty(value = "现病史")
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
    private String moreExamine;

    @ApiModelProperty(value = "和本人关系:0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员 ")
    private Integer member;

    @ApiModelProperty(value = "图片列表")
    private List<ImgFile> imgList;

    @ApiModelProperty(value = "医院公章图片地址")
    private String hospitalSealUrl;

    @ApiModelProperty(value = "西药药品列表")
    private List<WesternMedicine> westernMedicineList;

    @ApiModelProperty(value = "中药处方信息")
    private ChineseMedicine chineseMedicineInfo;

    @ApiModelProperty(value = "协定方信息")
    private List<MedicalRecord.ChineseMedicine> protocolPrescriptionInfos;

    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "处方子实例信息")
    private List<MedicalRecord.ChildPrescriptionInstanceInfo> prescriptionInstanceInfos;

    @ApiModelProperty(value = "父处方编号")
    private String unionPreParentSn;

    @ApiModelProperty(value = "问诊id")
    private Long sessionId;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "医嘱")
    private String remark;

    @ApiModelProperty(value = "作废状态:0正常 1作废")
    private Integer invalid;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "西药药品信息")
    public static class WesternMedicine{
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
    public static class ChineseMedicine {

        @ApiModelProperty(value = "1 颗粒剂量  2 饮片剂量")
        private Integer dosageType;

        @ApiModelProperty(value = "剂量类型名称")
        private String dosageTypeStr;

        @ApiModelProperty(value = "处方名称")
        private String prescriptionName;

        @ApiModelProperty(value = "药材信息")
        private  List<ChineseMedicineDetail>  medicineDetail;

        @ApiModelProperty(value = "帖数")
        private Integer postsNum;

        @ApiModelProperty(value = "用法用量 字符串")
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

        @ApiModelProperty(value = "协定方编码")
        private String prescriptionSn;

        @ApiModelProperty(value = "协定方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "协定方实例编号")
        private String serialNumber;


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
    public static class ChineseMedicineDetail{
        @ApiModelProperty(value = "药品ID")
        private Long skuId;
        @ApiModelProperty(value = "药品编码")
        private String code;
        @ApiModelProperty(value = "药材名称")
        private String name;
        @ApiModelProperty(value = "克数")
        private String gram;
        @ApiModelProperty(value = "价格")
        private String price;
    }


}
