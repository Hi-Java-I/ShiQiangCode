package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.naiterui.ehp.bs.cms.modules.oms.entity.EfEvaluation;
import com.naiterui.ehp.bs.cms.modules.oms.enums.EvaluateAuditStatusEnum;
import com.naiterui.ehp.bs.cms.modules.oms.enums.EvaluateChosenStatusEnum;
import com.naiterui.ehp.bs.cms.modules.oms.enums.EvaluateStatusEnum;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EvaluationAuditExcelVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EvaluationChosenExcelVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Data
@ApiModel
public class EvaluationConsultVO {

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long businessId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("老id")
    private Long doctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("分值")
    private BigDecimal score;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("所属互联网医院id")
    private Integer agencyId;

    @ApiModelProperty("评价内容")
    private String content;

    @ApiModelProperty("审核状态：0待审核，1审核通过，2审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private String auditTime;

    @ApiModelProperty("审核人")
    private Long auditId;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty("精选人id")
    private Long chosenId;

    @ApiModelProperty("精选时间")
    private String chosenTime;

    @ApiModelProperty("评价人类型 0 系统评价 1 患者  2 医助")
    private Integer evaluatorType;

    @ApiModelProperty("评价人id")
    private Long evaluatorId;

    @ApiModelProperty("评价时间")
    private String evaluateTime;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("改变时间")
    private String changedAt;

    @ApiModelProperty("所属互联网医院")
    private String agencyName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("评价人姓名")
    private String evaluatorName;

    @ApiModelProperty("头像url")
    private String patientHeadUrl;

    /**
     * 转换成审核评价
     */
    public EvaluationAuditExcelVO transformEvaluationAuditExcelVO() {
        EvaluationAuditExcelVO evaluationAuditExcelVO = BeanMapper.map(this, EvaluationAuditExcelVO.class);
        // 设置评价状态
        evaluationAuditExcelVO.setEvaluateStatusStr(EvaluateStatusEnum.getDesByCode(this.getEvaluateStatus()));
        //设置审核状态
        evaluationAuditExcelVO.setAuditStatusString(EvaluateAuditStatusEnum.getDesByCode(this.getAuditStatus()));
        return evaluationAuditExcelVO;
    }

    /**
     * 转换成精选或发布评价
     */
    public EvaluationChosenExcelVO transformEvaluationChosenExcelVO() {
        EvaluationChosenExcelVO evaluationChosenExcelVO = BeanMapper.map(this, EvaluationChosenExcelVO.class);
        //设置评价状态
        evaluationChosenExcelVO.setEvaluateStatusStr(EvaluateStatusEnum.getDesByCode(this.getEvaluateStatus()));
        //设置精选状态
        evaluationChosenExcelVO.setChosenStatusString(EvaluateChosenStatusEnum.getDesByCode(this.getChosenStatus()));
        return evaluationChosenExcelVO;
    }

    public static void transformVO(List<EvaluationConsultVO> resultList, List<EfEvaluation> records) {
        for (EfEvaluation efEvaluation : records) {
            EvaluationConsultVO evaluationVO = new EvaluationConsultVO();
            BeanUtils.copyProperties(efEvaluation, evaluationVO);
            evaluationVO.setAgencyName(AgencyTypeEnum.getDescriptionByValue(efEvaluation.getAgencyId()));
            //时间处理
            evaluationVO.dealCmsTime(efEvaluation);
            resultList.add(evaluationVO);
        }
    }

    /**
     * 处理时间，未进行的默认时间处理为null
     */
    public void dealCmsTime(EfEvaluation efEvaluation) {
        if (efEvaluation != null) {
            this.setAuditTime(Objects.equals(YesNoEnum.NO.getValue(), auditStatus) ? null : DateUtil.formatDateTime(efEvaluation.getAuditTime()));
            this.setEvaluateTime(Objects.equals(YesNoEnum.NO.getValue(), evaluateStatus) ? null : DateUtil.formatDateTime(efEvaluation.getEvaluateTime()));
            this.setChosenTime(Objects.equals(YesNoEnum.NO.getValue(), chosenStatus) ? null : DateUtil.formatDateTime(efEvaluation.getChosenTime()));
            this.setCreatedAt(DateUtil.formatDateTime(efEvaluation.getCreatedAt()));
            this.setChangedAt(DateUtil.formatDateTime(efEvaluation.getChangedAt()));
        }
    }

}
