package com.drstrong.health.common.im;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.support.ImMessage;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 处方实例IM消息（处方统一）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionInstanceMessage implements ImMessage, Serializable {

    private static final long serialVersionUID = 7518359950024408740L;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "处方实例ID")
    private Long instanceId;

    @ApiModelProperty(value = "处方实例编号")
    private String instanceSn;

    @ApiModelProperty(value = "父处方实例编码，对应处方实例关联表：prescription_instance_relation表instance_sn，instance_id = -1")
    private String parentInstanceSn;

    @ApiModelProperty(value = "父处方的过期时间(yyyy-MM-dd HH:mm:ss)")
    private String expireAt = CharSequenceUtil.EMPTY;

    @ApiModelProperty(value = "过期状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "子实例信息")
    private List<ChildPrescriptionInstanceInfo> childPrescriptionInstanceInfos;

    @ApiModelProperty(value = "处方实例类型0:联合处方 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceType;

    @ApiModelProperty(value = "复诊预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方 5 待患者确认")
    private Integer reserveState;

    @ApiModelProperty(value = "医生确认结果：0-未确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-未确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "复诊日期(yyyy-MM-dd HH:mm:ss)")
    private String reserveDate = CharSequenceUtil.EMPTY;

    @ApiModelProperty(value = "复诊日期 字符串 格式 yyyy-MM-dd")
    private String reserveDateStr = CharSequenceUtil.EMPTY;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "患者是否购买标识 0-未购买 1-已购买")
    private Integer buyFlag;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "药方名：协定方")
    private List<String> prescriptionNames;

    @ApiModelProperty(value = "无效标识(0正常 1 处方作废)")
    private Integer invalid;

    @ApiModelProperty(value = "西医诊断")
    private List<DiagnosisVO> westernDiagnosis;

    @ApiModelProperty(value = "药品列表")
    private List<PrescriptionInstanceSku> skuList;

    @ApiModelProperty(value = "健康用品")
    private List<PrescriptionInstanceSku> healthProducts;

    @ApiModelProperty(value = "预病历ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "确认复诊content")
    private String confirmRevisitContent;


    //===================================================中药使用==========================================================

    @ApiModelProperty(value = "小计")
    private String summation;

    @ApiModelProperty(value = "用法用量")
    private String usage;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "合计")
    private String prescriptionAmount;

    @ApiModelProperty(value = "中药材明细")
    private List<PrescriptionInstanceSku> chineseMedicationItems;

    @ApiModelProperty(value = "中医诊断")
    private List<DiagnosisVO> chineseDiagnosis;

    @ApiModelProperty(value = "中药默认图片")
    private String chineseDefaultImage;

    @ApiModelProperty(value = "治疗方案审核状态")
    private Integer auditStatus;

    @ApiModelProperty(value = "消息展示类型")
    private Integer msgShowType;

    //===================================================中药使用==========================================================


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrescriptionInstanceSku {

        @ApiModelProperty("1-药品，2-中药,3-协定方,4-健康用品")
        private Integer skuType;

        @ApiModelProperty(value = "skuId")
        private Long skuId;

        @ApiModelProperty(value = "skuCODE")
        private String skuCode;

        @ApiModelProperty(value = "sku名称")
        private String skuName;

        @ApiModelProperty(value = "sku数量(西药、健康用品数量, 中药克)")
        private BigDecimal skuNum;

    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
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

    public String getChildPrescriptionInstanceInfos() {
        if (CollUtil.isEmpty(childPrescriptionInstanceInfos)) {
            childPrescriptionInstanceInfos = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(childPrescriptionInstanceInfos);
    }

    public String getPrescriptionNames() {
        if (CollUtil.isEmpty(prescriptionNames)) {
            prescriptionNames = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(prescriptionNames);
    }

    public String getWesternDiagnosis() {
        if (CollUtil.isEmpty(westernDiagnosis)) {
            westernDiagnosis = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(westernDiagnosis);
    }

    public String getSkuList() {
        if (CollUtil.isEmpty(skuList)) {
            skuList = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(skuList);
    }

    public String getHealthProducts() {
        if (CollUtil.isEmpty(healthProducts)) {
            healthProducts = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(healthProducts);
    }

    public String getChineseMedicationItems() {
        if (CollUtil.isEmpty(chineseMedicationItems)) {
            chineseMedicationItems = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(chineseMedicationItems);
    }

    public String getChineseDiagnosis() {
        if (CollUtil.isEmpty(chineseDiagnosis)) {
            chineseDiagnosis = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(chineseDiagnosis);
    }
}
