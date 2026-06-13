package com.drstrong.health.cure.dto.ef;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import com.drstrong.health.cure.enums.EvaluationStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author zws
 * 医生、销售端患者列表
 */
@Data
@ApiModel
@Valid
@Accessors(chain = true)
@Slf4j
public class EvaluationQueryDTO {

    @ApiModelProperty(value = "当前页面", required = true)
    @NotNull
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小", required = true)
    @NotNull
    private Integer pageSize;

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("问诊id")
    private Long businessId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("审核状态：0待审核，1审核通过，2审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;


    @ApiModelProperty("评价开始时间")
    private String evaluateStartTime;

    @ApiModelProperty("评价结束时间")
    private String evaluateEndTime;


    @ApiModelProperty("评价状态：全部null（默认） 0:待审核 1:审核通过 2:审核不通过 3:精选")
    private Integer status;

    @ApiModelProperty("医生id列表")
    private List<Long> doctorIds;

    public void setStatus(Integer status) {
        this.status = status;
        //属性转换
        this.setAuditStatus(EvaluationStatusEnum.getAuditStatusCode(this.getStatus()));
        this.setChosenStatus(EvaluationStatusEnum.getChosenStatusCode(this.getStatus()));
    }

    @ApiModelProperty("评价类型：全部null（默认） 1:系统自填 2:患者填写 3:医助代填 ")
    private Integer evaluatorType;

    @ApiModelProperty("评价时间类型：0:近3个月（默认） 1:近6个月 2:累积")
    private Integer evaluateTimeType;

    public void setEvaluateTimeType(Integer timeType) {
        this.evaluateTimeType = timeType;
        Date date = new Date();
        if (Objects.equals(this.getEvaluateTimeType(), 0)) {
            //近三个月
            this.setEvaluateEndTime(DateUtil.formatDateTime(date));
            DateTime dateTime = DateUtil.offsetMonth(date, -3);
            this.setEvaluateStartTime(DateUtil.formatDateTime(dateTime));
        } else if (Objects.equals(this.getEvaluateTimeType(), 1)) {
            //近6个月
            this.setEvaluateEndTime(DateUtil.formatDateTime(date));
            DateTime dateTime = DateUtil.offsetMonth(date, -6);
            this.setEvaluateStartTime(DateUtil.formatDateTime(dateTime));
        } else {
            this.setEvaluateEndTime(null);
            this.setEvaluateStartTime(null);
        }
    }

    /**
     * 参数校验
     */
    public Integer checkParam(Integer role) {
        Ensure.that(this.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (role != null) {
            //患者端精选评价+患者本人填写的评价
            log.info("患者端评价列表");
            this.setUcPatientId(this.ucPatientId)
                    .setAuditStatus(YesNoEnum.YES.getValue())
                    .setChosenStatus(YesNoEnum.YES.getValue());
            return role;
        }
        role = UserUtil.getRole();
        //医生端评价审核通过就要展示，非精选也要展示，但是精选置顶
        if (AccountTypeEnum.isDoctor(role)) {
            log.info("医生端评价列表");
            this.setAuditStatus(YesNoEnum.YES.getValue())
                    .setEvaluatorType(null);
        } else if (AccountTypeEnum.isAssistant(role)) {
            //销售端检验时间
            log.info("销售端评价列表");
            Ensure.that(this.getEvaluateTimeType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        } else if (AccountTypeEnum.isDoctorHelper(role)) {
            //医生辅助账号检验时间
            log.info("医生辅助账号评价列表");
            Ensure.that(this.getEvaluateTimeType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        } else if (AccountTypeEnum.isPatient(role)) {
            //患者端精选评价+患者本人填写的评价
            log.info("患者端评价列表");
            this.setUcPatientId(this.ucPatientId)
                    .setAuditStatus(YesNoEnum.YES.getValue())
                    .setChosenStatus(YesNoEnum.YES.getValue());
        }
        return role;
    }

    /**
     * 获取分页wrapper
     */
    public Wrapper<EfEvaluation> getEvaluationQueryWrapper(Integer role) {
        if(Objects.isNull(role)){
            role = UserUtil.getRole();
        }
        LambdaQueryWrapper<EfEvaluation> wrapper = Wrappers.<EfEvaluation>lambdaQuery()
                .eq(this.getAgencyId() != null, EfEvaluation::getAgencyId, this.getAgencyId())
                .eq(EfEvaluation::getUcDoctorId, this.getUcDoctorId())
                .eq(this.getBusinessId() != null, EfEvaluation::getBusinessId, this.getBusinessId())
                .eq(this.getId() != null, EfEvaluation::getId, this.getId())
                .eq(EfEvaluation::getEvaluateStatus, YesNoEnum.YES.getValue())
                .eq(this.getEvaluatorType() != null, EfEvaluation::getEvaluatorType, this.getEvaluatorType());

        //医生端评价审核通过就要展示，非精选也要展示，但是精选置顶
        if (AccountTypeEnum.isDoctor(role)) {
            wrapper.eq(EfEvaluation::getAuditStatus, this.getAuditStatus())
                    .eq(this.getChosenStatus() != null, EfEvaluation::getChosenStatus, this.getChosenStatus())
                    .orderByDesc(EfEvaluation::getChosenTime, EfEvaluation::getEvaluateTime);
        } else if (AccountTypeEnum.isAssistant(role) || AccountTypeEnum.isDoctorHelper(role)) {
            //销售端发布时间排序
            wrapper.eq(this.getAuditStatus() != null, EfEvaluation::getAuditStatus, this.getAuditStatus())
                    .eq(this.getChosenStatus() != null, EfEvaluation::getChosenStatus, this.getChosenStatus())
                    .ge(!StringUtils.isEmpty(this.getEvaluateStartTime()), EfEvaluation::getEvaluateTime, this.getEvaluateStartTime())
                    .le(!StringUtils.isEmpty(this.getEvaluateEndTime()), EfEvaluation::getEvaluateTime, this.getEvaluateEndTime())
                    .orderByDesc(EfEvaluation::getEvaluateTime);
        } else if (AccountTypeEnum.isPatient(role)) {
            //患者端精选评价+患者本人填写的评价，配置白名单，如果没有用户信息，则不查询患者本人评价
            if (Objects.nonNull(this.getUcPatientId())) {
                wrapper.and(x -> x.eq(EfEvaluation::getAuditStatus, this.getAuditStatus())
                                .eq(EfEvaluation::getChosenStatus, this.getChosenStatus())
                                .or()
                                .eq(EfEvaluation::getUcPatientId, this.getUcPatientId()))
                        .orderByDesc(EfEvaluation::getEvaluateTime);
            } else {
                wrapper.eq(EfEvaluation::getAuditStatus, this.getAuditStatus())
                        .eq(EfEvaluation::getChosenStatus, this.getChosenStatus())
                        .orderByDesc(EfEvaluation::getEvaluateTime);
            }
        }
        log.info("查询条件：" + wrapper.getCustomSqlSegment());
        log.info("查询参数：" + wrapper.getParamNameValuePairs());
        return wrapper;
    }

}
