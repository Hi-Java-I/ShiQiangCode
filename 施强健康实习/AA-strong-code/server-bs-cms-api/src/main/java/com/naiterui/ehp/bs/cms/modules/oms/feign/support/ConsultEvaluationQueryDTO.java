package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.AssertUtils;
import com.naiterui.ehp.bs.cms.modules.oms.entity.EfEvaluation;
import com.naiterui.ehp.bs.cms.modules.oms.enums.EvaluationScoreEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * @author lx
 * @date 2022/4/2 10:50
 */

@Data
@ApiModel
@Valid
public class ConsultEvaluationQueryDTO {

    @ApiModelProperty(value = "当前页面", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小", required = true)
    private Integer pageSize;

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("问诊id")
    private Long businessId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("茴茴用户中心id 老id")
    private Long doctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("老id")
    private Long patientId;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("评价开始时间")
    private String evaluateStartTime;

    @ApiModelProperty("评价结束时间")
    private String evaluateEndTime;

    @ApiModelProperty("创建开始时间")
    private String createdStartTime;

    @ApiModelProperty("创建结束时间")
    private String createdEndTime;

    @ApiModelProperty("排序方式,asc升序、desc降序")
    private String orderBy;

    @ApiModelProperty("排序字段")
    private String orderByField;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("好评分：取值1、2、3、4、5")
    private Integer star;

    @ApiModelProperty("审核状态 0 待审核 1 审核 通过 2 审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("审核开始时间")
    private String auditStartTime;

    @ApiModelProperty("审核结束时间")
    private String auditEndTime;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty("精选开始时间")
    private String chosenStartTime;

    @ApiModelProperty("精选结束时间")
    private String chosenEndTime;

    @ApiModelProperty("请求类型：1 审核 2 精选")
    @NotNull
    private Integer requestType;

    public void checkParam() {
        AssertUtils.notNull(requestType, ResultStatus.PARAM_ERROR.getMessage());
        //精选列表默认展示审核通过的评价
        if (!YesNoEnum.isYes(requestType)) {
            this.setAuditStatus(YesNoEnum.YES.getValue());
        }
    }


    public Wrapper<EfEvaluation> buildEvaluationQueryWrapper(ConsultEvaluationQueryDTO queryDTO) {
        EvaluationScoreEnum evaluationScoreEnum = EvaluationScoreEnum.getEvaluationScoreEnumByStar(queryDTO.getStar());

        LambdaQueryWrapper<EfEvaluation> wrapper = Wrappers.lambdaQuery();
        //精选评价列表需要去掉系统评价类型
        if (!YesNoEnum.isYes(queryDTO.getRequestType())) {
            wrapper.ne(EfEvaluation::getEvaluatorType, YesNoEnum.YES.getValue());
            wrapper.ne(EfEvaluation::getContent,"");
        }

        wrapper.eq(queryDTO.getAgencyId() != null, EfEvaluation::getAgencyId, queryDTO.getAgencyId())
                .eq(queryDTO.getDoctorId() != null, EfEvaluation::getDoctorId, queryDTO.getDoctorId())
                .likeRight(CharSequenceUtil.isNotBlank(queryDTO.getDoctorName()), EfEvaluation::getDoctorName, queryDTO.getDoctorName())
                .eq(queryDTO.getUcPatientId() != null, EfEvaluation::getUcPatientId, queryDTO.getUcPatientId())
                .likeRight(CharSequenceUtil.isNotBlank(queryDTO.getPatientName()), EfEvaluation::getPatientName, queryDTO.getPatientName())
                .eq(queryDTO.getBusinessId() != null, EfEvaluation::getBusinessId, queryDTO.getBusinessId())
                .eq(queryDTO.getId() != null, EfEvaluation::getId, queryDTO.getId())
                //患者评价状态
                .eq(queryDTO.getEvaluateStatus() != null, EfEvaluation::getEvaluateStatus, queryDTO.getEvaluateStatus())
                //审核状态
                .eq(queryDTO.getAuditStatus() != null, EfEvaluation::getAuditStatus, queryDTO.getAuditStatus())
                //发布状态或精选状态
                .eq(queryDTO.getChosenStatus() != null, EfEvaluation::getChosenStatus, queryDTO.getChosenStatus())
                //创建时间
                .ge(!StringUtils.isEmpty(queryDTO.getCreatedStartTime()), EfEvaluation::getCreatedAt, queryDTO.getCreatedStartTime())
                .le(!StringUtils.isEmpty(queryDTO.getCreatedEndTime()), EfEvaluation::getCreatedAt, queryDTO.getCreatedEndTime())
                //患者评价时间范围
                .ge(!StringUtils.isEmpty(queryDTO.getEvaluateStartTime()), EfEvaluation::getEvaluateTime, queryDTO.getEvaluateStartTime())
                .le(!StringUtils.isEmpty(queryDTO.getEvaluateEndTime()), EfEvaluation::getEvaluateTime, queryDTO.getEvaluateEndTime())
                //审核时间范围
                .ge(!StringUtils.isEmpty(queryDTO.getAuditStartTime()), EfEvaluation::getAuditTime, queryDTO.getAuditStartTime())
                .le(!StringUtils.isEmpty(queryDTO.getAuditEndTime()), EfEvaluation::getAuditTime, queryDTO.getAuditEndTime())
                //精选或发布评价时间范围
                .ge(!StringUtils.isEmpty(queryDTO.getChosenStartTime()), EfEvaluation::getChosenTime, queryDTO.getChosenStartTime())
                .le(!StringUtils.isEmpty(queryDTO.getChosenEndTime()), EfEvaluation::getChosenTime, queryDTO.getChosenEndTime());
        if (Objects.nonNull(evaluationScoreEnum)) {
            //根据星级规定评价分范围
            wrapper.ge(queryDTO.getStar() != null, EfEvaluation::getScore, evaluationScoreEnum.getDownStar())
                    .lt(queryDTO.getStar() != null && evaluationScoreEnum.getUpStar() != null, EfEvaluation::getScore, evaluationScoreEnum.getUpStar());
        }
        wrapper.orderByDesc(EfEvaluation::getCreatedAt, EfEvaluation::getEvaluateTime, EfEvaluation::getAuditTime);
        return wrapper;
    }

}

