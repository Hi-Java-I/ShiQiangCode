package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.enums.RequireReminderEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
public class ApplicationRecordVO {
    private Long id;

    @ApiModelProperty(value = "联合处方编号")
    private String parentSn;
    @ApiModelProperty(value = "暂停情况的备注")
    private String remark;
    @ApiModelProperty(value = "判断是否没有数据")
    private Boolean empty;
    @ApiModelProperty(value = "处方实例编号")
    private String instanceSn;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "返回申请结果")
    private String applyResult;
    @ApiModelProperty(value = "结果图标")
    private Integer imageStatus;
    private Integer applyStatus;
    @ApiModelProperty(value = "中医证型")
    private List<String> chineseDiagnosis;



    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方 ")
    private Integer recomType;

    private Integer instanceBusinessType;
    private String prescriptionSn;

    @ApiModelProperty(value = "西医诊断")
    private List<String> westernDiagnosis;

    @ApiModelProperty(value = "处方的药品名称，西药取sku名称，中药不在里面，协定方取协定方名称")
    private List<MedicineItem> skuNameList;

    @ApiModelProperty(value="是否中医证型情况")
    private Boolean chineseMedicine;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者头像")
    private String patientHeadUrl;

    @ApiModelProperty(value = "申请时间")
    private Date applyTime;

    @ApiModelProperty(value = "续方状态")
    private Integer applySubStatus;

    @ApiModelProperty("提醒文案code RequireReminderEnum")
    private Integer reminderCode;

    @ApiModelProperty("提醒文案 RequireReminderEnum")
    private String reminderMsg;

    @ApiModelProperty("新联合处方编码")
    private String newInstanceSn;

    @ApiModelProperty("续方id")
    private Long requireId;

    @ApiModelProperty("治疗方案是否仅健康辅助方")
    private Boolean singleHealthPrescriptionFlag = false;

    @ApiModelProperty("按钮展示")
    private Set<Integer> showButtons;


    public void setReminderCode(Integer reminderCode) {
        this.reminderCode = reminderCode;
        this.reminderMsg = RequireReminderEnum.getMessageByCode(reminderCode);
    }

    @Data
    public static class MedicineItem {
        private String skuName;
        private Integer quantity;
    }


}