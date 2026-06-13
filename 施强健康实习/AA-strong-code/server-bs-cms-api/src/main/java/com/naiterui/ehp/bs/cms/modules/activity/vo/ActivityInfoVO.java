package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ActivityInfoVO {

    @ApiModelProperty(value = "活动主键ID")
    private Long id;

    @ApiModelProperty(value = "处方id")
    private Long recommendId;

    @ApiModelProperty(value = "推荐处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "推荐处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "活动模板名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "关联诊断")
    private List<String> diagnosisList;

    @ApiModelProperty(value = "药品spu列表")
    private List<String> medicineList;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "互联网医院")
    private Integer agencyId;

    @ApiModelProperty(value = "治疗状态")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态")
    private Integer accountStatus;

    @ApiModelProperty(value = "购买时间")
    private String purchaseTime;

    @ApiModelProperty(value = "判定治疗时间", required = true)
    private Date assertCureTime;

    @ApiModelProperty(value = "判定结算时间", required = true)
    private Date assertAccountTime;

    @ApiModelProperty(value = "观察量表 0:未上传,1:已上传")
    private Integer observeScale;

    @ApiModelProperty(value = "检查单 0:未上传,1:已上传")
    private Integer observeCheckList;

    @ApiModelProperty(value = "检查单表单 0:未上传,1:已上传")
    private Integer observeCheckListItem;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "活动状态")
    private Integer activityStatus;

    @ApiModelProperty(value = "患者在组状态：0-正常，1-到期退组，2-医生移除组，3-下架退组，4-发起售后退组，5-医助移除组，6-运营人员移除组")
    private Integer groupStatus;
}
