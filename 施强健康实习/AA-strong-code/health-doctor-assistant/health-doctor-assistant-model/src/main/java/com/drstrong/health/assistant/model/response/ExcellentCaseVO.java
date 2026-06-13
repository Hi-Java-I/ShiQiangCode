package com.drstrong.health.assistant.model.response;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Data
@ApiModel(description = "优秀案例详情")
public class ExcellentCaseVO implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String DEFAULT_EMPTY = "-";
    public static final String DEFAULT_PATIENT_END = "等患者";


    @ApiModelProperty(value = "优秀案例ID")
    private Long excellentCaseId;

    @ApiModelProperty(value = "优秀案例的用户角色类型")
    private Integer excellentUserRoleType;

    @ApiModelProperty(value = "工单ID")
    private Long workOrderId;

    @ApiModelProperty(value = "工单类型")
    private Integer workOrderType;

    @ApiModelProperty(value = "工单类型")
    private String workOrderTypeName;

    @ApiModelProperty("健管名（ERP）")
    private String daName;

    @ApiModelProperty(value = "医生脱敏姓名（ID）")
    private String doctorName;

    @ApiModelProperty(value = "医生姓名")
    private String realDoctorName;

    @ApiModelProperty(value = "患者名")
    private String patientName;

    @ApiModelProperty(value = "医生对应BD名 BD名（ERP）（快照）")
    private String bdName;

    @ApiModelProperty(value = "BD宣广处（快照）")
    private String dptName;

    @ApiModelProperty(value = "BD分公司（快照）")
    private String branchCompanyName;

    @ApiModelProperty(value = "大区（快照）")
    private String majorAreaName;

    @ApiModelProperty(value = "优秀案例背景")
    private String caseBackground;

    @ApiModelProperty(value = "优秀案例内容")
    private String caseContent;

    @ApiModelProperty(value = "优秀案例结果")
    private String caseResult;

    @ApiModelProperty(value = "优秀案例价值")
    private String caseValue;

    @ApiModelProperty(value = "审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过")
    private String auditStatusValue;

    @ApiModelProperty(value = "审核备注")
    private String auditRemarks;

    @ApiModelProperty(value = "审核时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date auditTime;

    @ApiModelProperty(value = "上传时间-创建时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date createdAt;

    @ApiModelProperty(value = "创建人ID")
    private Long createdBy;

    @ApiModelProperty(value = "上传人-创建人姓名")
    private String createdByName;

    @ApiModelProperty("患者姓名")
    private String ucPatientName;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("优秀案例复制模板")
    private String ExcellentCaseCopyPrint;

    /**
     * 健管名（ERP）
     * @param name
     * @param erpId
     */
    public void setFormatDaName(String name, String erpId) {
        if (erpId == null) {
            erpId = "";
        }
        // 拼接 健管名（ERP）
        if (StrUtil.isNotEmpty(name)) {
            this.daName = name + "（" + erpId + "）";
        } else {
            this.daName = DEFAULT_EMPTY;
        }
    }

    /**
     * BD名（ERP）（快照）
     * @param name
     * @param erpId
     */
    public void setFormatBdName(String name, String erpId) {
        if (erpId == null) {
            erpId = "";
        }
        // 拼接 BD名（ERP）
        if (StrUtil.isNotEmpty(name)) {
            this.bdName = name + "（" + erpId + "）";
        } else {
            this.bdName = DEFAULT_EMPTY;
        }
    }

    /**
     * 医生脱敏姓名（ID）
     * @param name
     * @param doctorId
     */
    public void setFormatDoctorName(String name, Long doctorId) {
        // 拼接 医生脱敏姓名（ID）
        if (StrUtil.isNotEmpty(name) && doctorId != null) {
            // 对 name 进行脱敏处理  取第一个字符，后面的字符替换为**
            name = name.charAt(0) + "**";
            this.doctorName = name + "（" + doctorId + "）";
        } else {
            this.doctorName = DEFAULT_EMPTY;
        }
    }

    public void setDptName(String dptName) {
        this.dptName = dptName;
        if (StrUtil.isEmpty(dptName)) {
            this.dptName = DEFAULT_EMPTY;
        }
    }
    public void setBranchCompanyName(String branchCompanyName) {
        this.branchCompanyName = branchCompanyName;
        if (StrUtil.isEmpty(branchCompanyName)) {
            this.branchCompanyName = DEFAULT_EMPTY;
        }
    }
    public void setMajorAreaName(String majorAreaName) {
        this.majorAreaName = majorAreaName;
        if (StrUtil.isEmpty(majorAreaName)) {
            this.majorAreaName = DEFAULT_EMPTY;
        }
    }

    /**
     * 处理格式化患者名
     * @param patientName
     * @param workOrderType
     */
    public void setFormatPatientName(String patientName, Integer workOrderType) {
        this.patientName = patientName;
        if (StrUtil.isEmpty(patientName)) {
            this.patientName = DEFAULT_EMPTY;
            return;
        }
        if (Objects.equals(workOrderType, WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
            this.patientName = patientName + DEFAULT_PATIENT_END;
        }
    }
}
