package com.naiterui.ehp.bs.emr.vo.healtharchives;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.log.vo.HealthLogDatePageQueryVO;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogQueryVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.enums.HealthArchivesOperateTypeVoEnum;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author zkp
 */
@Data
@Accessors(chain = true)
@ApiModel("健康档案统一请求参数")
@JsonIgnoreProperties(ignoreUnknown = true)
@Slf4j
public class HealthArchivesParam {

    @ApiModelProperty("患者 ID")
    private Long ucPatientId;

    public void setUcPatientId(String ucPatientId) {
        this.ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientId);
    }

    @ApiModelProperty("医生 ID")
    private Long ucDoctorId;


    private Long patientId;

    private Long doctorId;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;



    private Integer role;
    private Long userId;

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 10;

    @ApiModelProperty("图片数量")
    private Integer limitPicture = 4;

    @ApiModelProperty("上传人类型")
    private Integer uploadType = 1;

    @ApiModelProperty("服务类型")
    private List<Integer> logTypeList;

    @ApiModelProperty("服务月份")
    private Date month;

    @ApiModelProperty("是否存在快照")
    private Boolean snapshot;

    @ApiModelProperty("关联处方")
    private Boolean associatedPrescription = false;

    public Integer getRole() {
        return UserUtil.getRole();
    }

    public Long getUserId() {
        return UserUtil.getUserId();
    }

    @ApiModelProperty("开始时间")
    private Date begin;
    @ApiModelProperty("结束时间")
    private Date end;

    @ApiModelProperty("类型：为空旧版本，不为空新版本各端可传2，1-医生端分享病历过滤his病历")
    private Integer type;

    /**
     * 权限状态列表
     */
    private List<Integer> permissionStatusList;

    /**
     * 检查单列表 全病程4.1要求放开
     */
    public void checkChecklistParam() {
        this.setUploadType(null);
//        if (AccountTypeEnum.isPatient(this.getRole())) {
//            this.setUploadType(AccountTypeEnum.PATIENT.getValue());
//        } else {
//            // 查询全部检查单，包括不关联处方的检查单
//            this.associatedPrescription = true;
//        }
        this.associatedPrescription = true;
    }


    /**
     * 查询病历列表参数校验
     *
     * @param param
     * @throws BusinessException
     */
    public static void checkCaseListParam(HealthArchivesParam param) throws BusinessException {
        int role = param.getRole();
        Long userId = param.getUserId();

        AssertUtils.notNull(param.getPageNo(), BusinessExceptionEnum.CASE_PARAM_CASE_PAGE_EMPTY.getValue());
        AssertUtils.notNull(param.getPageSize(), BusinessExceptionEnum.CASE_PARAM_CASE_PAGE_EMPTY.getValue());
        switch (role) {
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                param.setUcDoctorId(userId);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                param.setUcPatientId(String.valueOf(userId));
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(param.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(param.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            default:
        }
    }

    public static void checkInitCaseParam(HealthArchivesParam param) throws BusinessException {
        int role = param.getRole();
        Long userId = param.getUserId();
        switch (role) {
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                param.setUcDoctorId(userId);
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_PATIENT:
                AssertUtils.notNull(param.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                param.setUcPatientId(String.valueOf(userId));
                break;
            case HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT:
            case HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT:
                AssertUtils.notNull(param.getUcPatientId(), BusinessExceptionEnum.CASE_PARAM_UC_PATIENT_NOT_EXIT.getValue());
                AssertUtils.notNull(param.getUcDoctorId(), BusinessExceptionEnum.CASE_PARAM_UC_DOCTOR_NOT_EXIT.getValue());
                break;
            default:
        }
    }


    /**
     * 构建日期分组查询条件，健管端
     */
    public HealthLogDatePageQueryVO buildHealthLogDatePageQueryVO() {
        //1.构建查询条件
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        end = Objects.nonNull(this.getMonth()) ? DateUtil.endOfMonth(this.getMonth()) : new Date();
        begin = DateUtil.offsetMonth(end, -1);
        HealthLogDatePageQueryVO healthLogDatePageQueryVO = new HealthLogDatePageQueryVO();
        healthLogDatePageQueryVO.setPage(this.getPageNo())
                .setPageSize(this.getPageSize())
                .setIsCount(true)
                .setSource(HealthLogConstant.HEALTH_ARCHIVES)
                .setObjectId(String.valueOf(this.getUcPatientId()))
                .setCreatedAt(begin)
                .setCreatedAtEnd(end)
                .setSnapshot(true)
                .setUcDoctorId(Objects.nonNull(ucDoctorId) ? ucDoctorId.toString() : null)
                .setOrder(HealthLogQueryVO.Sort.DESC);
        return healthLogDatePageQueryVO;
    }

    /**
     * 构建查询条件
     */
    public HealthLogPageQueryVO buildHealthLogPageQueryVO() {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(this.getRole());
        switch (accountTypeEnum) {
            case DOCTOR:
                //构建医生端参数
                this.buildByDoctor();
                break;
            case ASSISTANT:
                //构建销售端参数
                this.buildByAssistant();
                break;
            case DOCTOR_ASSISTANT:
                //构建健管端参数
                this.buildByDoctorAssistant();
                break;
            default:
        }

        //1.构建查询条件
        HealthLogPageQueryVO healthLogPageQueryVO = new HealthLogPageQueryVO();

        healthLogPageQueryVO.setPage(this.getPageNo())
                .setPageSize(this.getPageSize())
                .setIsCount(true)
                .setSource(HealthLogConstant.HEALTH_ARCHIVES)
                .setObjectId(String.valueOf(ucPatientId))
                .setUcDoctorId(Objects.nonNull(ucDoctorId) ? ucDoctorId.toString() : null)
                .setCreatedAt(begin)
                .setCreatedAtEnd(end)
                .setLogTypeList(logTypeList)
                .setOrder(HealthLogQueryVO.Sort.DESC)
                .setSnapshot(this.getSnapshot());
        return healthLogPageQueryVO;
    }

    /**
     * 构建健管端参数
     */
    private void buildByDoctorAssistant() {
        //一个月内
        end = new Date();
        begin = DateUtil.offsetMonth(end, -1);
        //上线后的数据
        this.setSnapshot(true);
    }

    /**
     * 构建销售端参数
     */
    private void buildByAssistant() {
        //上线后的数据
        this.setSnapshot(true);

        //一个月内或指定
        if (Objects.nonNull(this.getMonth())) {
            begin = DateUtil.beginOfMonth(this.getMonth());
            end = DateUtil.beginOfMonth(DateUtil.offsetMonth(this.getMonth(), 1));
        }

        //转化为日志类型
        List<Integer> operateTypeList = null;
        if (CollUtil.isNotEmpty(this.getLogTypeList())) {
            operateTypeList = logTypeList.stream().map(HealthArchivesOperateTypeVoEnum::getByValue)
                    .map(HealthArchivesOperateTypeVoEnum::getOperateTypeList)
                    .flatMap(Collection::stream).collect(Collectors.toList());
        } else {
            operateTypeList = Arrays.stream(HealthArchivesOperateTypeVoEnum.values())
                    .map(HealthArchivesOperateTypeVoEnum::getOperateTypeList)
                    .flatMap(Collection::stream).collect(Collectors.toList());
        }
        this.setLogTypeList(operateTypeList);
        log.info("日志类型:{}", operateTypeList);
    }

    /**
     * 构建医生端参数
     */
    private void buildByDoctor() {
        //半年时间内
        begin = DateUtil.offsetMonth(new Date(), -6);

        //日志类型
        List<Integer> collect = HealthArchivesOperateTypeEnum.getDefaultHealthArchivesOperateTypeEnumList().stream()
                .map(HealthArchivesOperateTypeEnum::getLogType).collect(Collectors.toList());
        this.setLogTypeList(collect);
    }
}
