package com.naiterui.ehp.bs.emr.vo.healtharchives;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.enums.HealthArchivesOperateTypeVoEnum;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author zkp
 * @Date 2022/6/10 15:09
 **/

@Slf4j
@ApiModel(value = "OperationLogVO", description = "操作日志 VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OperationLogVO {

    @ApiModelProperty(value = "日志表 id")
    private String id;

    @ApiModelProperty(value = "业务 id（如 病历 id、患者档案 id、检查单 id 等）")
    private String businessId;

    @ApiModelProperty(value = "操作人 Id")
    private String createdById;

    @ApiModelProperty(value = "操作人角色 1-患者 2-医生 3-销售 4-医生助手")
    private Integer uploaderType;

    @ApiModelProperty(value = "操作人姓名")
    private String createdName;

    @ApiModelProperty(value = "操作时间")
    private Date createdAt;

    @ApiModelProperty(value = "操作对象 id 本期为患者id")
    private String objectId;


    /**
     * 以下为 map 内容
     */


    @ApiModelProperty(value = "日志类型标识： 1, 健康信息 2,  线上病历 3,  线下病历   4,  西药处方   5,  中药处方   6,  健康辅助方   7,  随访量表 8,  检查表单 9,  沟通小结 ...")
    private Integer logType;
    private static final String LOG_TYPE_NAME = "logType";

    @ApiModelProperty(value = "客户端日志类型")
    private Integer logTypeMap;

    @ApiModelProperty(value = "日志类型标识描述")
    private String logTypeDes;

    @ApiModelProperty(value = "操作人动作")
    private String operation;
    private static final String OPERATION_NAME = "operation";

    @ApiModelProperty(value = "操作人动作类型")
    private Integer operationType;
    private static final String OPERATION_TYPE_NAME = "operationType";

    @ApiModelProperty(value = "状态")
    private Boolean operationTypeStatus;

    @ApiModelProperty(value = "前端状态映射显示")
    private String operationTypeMap;

    @ApiModelProperty(value = "操作人动作类型描述")
    private String operationTypeDes;

    @ApiModelProperty(value = "医生用户中心id")
    private String ucDoctorId;
    private static final String UC_DOCTOR_ID_NAME = "ucDoctorId";

    @ApiModelProperty(value = "处方类型")
    private Integer recommendType;
    private static final String RECOMMEND_TYPE_NAME = "recommendType";

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;
    private static final String MAIN_COMPLAINT_NAME = "mainComplaint";

    @ApiModelProperty(value = "病历图片")
    private List<String> caseImgUrls;
    private static final String CASE_IMG_URLS = "caseImgUrls";

    @ApiModelProperty(value = "检查单图片")
    private List<String> checklistUrls;
    private static final String CHECKLIST_URLS = "checklistUrls";

    @ApiModelProperty(value = "诊断 （，分隔）")
    private String diagnosisName;
    private static final String DIAGNOSIS_NAME_NAME = "diagnosisName";

    @ApiModelProperty(value = "小结内容")
    private String content;
    private static final String CONTENT = "content";

    @ApiModelProperty(value = "额外信息")
    private Map<String, Object> snapshot;
    private static final String SNAPSHOT = "snapshot";

    @ApiModelProperty(value = "1协定方")
    private Integer instanceBusinessType;
    private static final String INSTANCE_BUSINESS_TYPE = "instanceBusinessType";

    @ApiModelProperty(value = "中医诊断")
    private List<String> chineseDiagnosisName;
    private static final String CHINESE_DIAGNOSIS_NAME = "chineseDiagnosisName";

    @ApiModelProperty(value = "西药诊断")
    private List<String> westernDiagnosisName;
    private static final String WESTERN_DIAGNOSIS_NAME = "westernDiagnosisName";

    /**
     * 通过healthLogVO构建对象
     */
    public static OperationLogVO buildByHealthLogVO(HealthLogVO healthLogVO, String checkFilePre, String emrFilePre) {
        Map<String, String> contentMap = Optional.ofNullable(healthLogVO.getContentMaps()).orElse(new HashMap<>());
        //图片格式转换
        String caseImgUrls = contentMap.get(CASE_IMG_URLS);
        String checklistUrls = contentMap.get(CHECKLIST_URLS);
        String recommendType = contentMap.get(RECOMMEND_TYPE_NAME);
        String instanceBusinessType = contentMap.getOrDefault(INSTANCE_BUSINESS_TYPE, StrUtil.EMPTY);
        List<String> caseImgUrlList = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(caseImgUrls)) {
            caseImgUrlList = Arrays.stream(caseImgUrls.split(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)).map(x -> emrFilePre + x).collect(Collectors.toList());
        }
        List<String> checklistUrlList = new ArrayList<>();
        if (CharSequenceUtil.isNotBlank(checklistUrls)) {
            checklistUrlList = Arrays.stream(checklistUrls.split(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)).map(x -> checkFilePre + x).collect(Collectors.toList());
        }

        //日志类型
        Integer logTypeValue = Optional.ofNullable(contentMap.get(LOG_TYPE_NAME)).map(Integer::new).orElse(null);

        OperationLogVO operationLogVO = OperationLogVO.builder()
                .id(healthLogVO.getId())
                .businessId(healthLogVO.getBusinessId())
                .createdById(healthLogVO.getCreatedById())
                .uploaderType(healthLogVO.getUploaderType())
                .createdAt(healthLogVO.getCreatedAt())
                .objectId(healthLogVO.getObjectId())
                .logType(logTypeValue)
                .logTypeDes(Objects.nonNull(logTypeValue) ? HealthArchivesOperateTypeEnum.getByValue(logTypeValue).getOperation() : null)
                .operation(contentMap.get(OPERATION_NAME))
                .diagnosisName(contentMap.get(DIAGNOSIS_NAME_NAME))
                .ucDoctorId(contentMap.get(UC_DOCTOR_ID_NAME))
                .recommendType(Objects.nonNull(recommendType) ? Integer.valueOf(recommendType) : null)
                .mainComplaint(contentMap.get(MAIN_COMPLAINT_NAME))
                .content(contentMap.get(CONTENT))
                .caseImgUrls(caseImgUrlList)
                .checklistUrls(checklistUrlList)
                .westernDiagnosisName(Optional.ofNullable(contentMap.get(WESTERN_DIAGNOSIS_NAME))
                        .map(str -> JSONUtil.toList(str, String.class)).orElse(Collections.emptyList()))
                .chineseDiagnosisName(Optional.ofNullable(contentMap.get(CHINESE_DIAGNOSIS_NAME))
                        .map(str -> JSONUtil.toList(str, String.class)).orElse(Collections.emptyList()))
                .build();
        if (StrUtil.isNotEmpty(instanceBusinessType) && ObjectUtil.equals(Integer.valueOf(instanceBusinessType), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            operationLogVO.setInstanceBusinessType(Integer.valueOf(instanceBusinessType));
        }

        AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(UserUtil.getRole());
        switch (accountTypeEnum) {
            case DOCTOR:
                //上传人类型处理，销售和医助统一为医助 [仅医生端做此处理]
                Integer uploaderType = healthLogVO.getUploaderType();
                if (AccountTypeEnum.isAssistant(uploaderType) || AccountTypeEnum.isDoctorAssistant(uploaderType)) {
                    operationLogVO.setUploaderType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
                }
                break;
            case ASSISTANT:
            case DOCTOR_ASSISTANT:
                //填充新增的日志动作相关
                fillOperationLogVoByOperationType(operationLogVO, contentMap);
                break;
            default:
                break;
        }

        return operationLogVO;
    }

    /**
     * 填充新增的日志动作相关
     */
    public static void fillOperationLogVoByOperationType(OperationLogVO operationLogVO, Map<String, String> contentMap) {
        //日志类型
        Integer logTypeValue = operationLogVO.getLogType();

        Integer logTypeMap = null;
        if (AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            //销售端日志类型单独处理
            logTypeMap = Optional.ofNullable(logTypeValue).map(HealthArchivesOperateTypeVoEnum::getByOperateType)
                    .map(HealthArchivesOperateTypeVoEnum::getLogType).orElse(null);
        }

        //操作动作
        Integer operationTypeValue = Optional.ofNullable(contentMap.get(OPERATION_TYPE_NAME))
                .map(Integer::new).orElse(null);

        //状态赋值
        //工单只需显示状态
        List<Integer> statusList = HealthArchivesActionTypeEnum.getStatusList().stream()
                .map(HealthArchivesActionTypeEnum::getActionType).collect(Collectors.toList());
        Boolean status = statusList.contains(operationTypeValue);
        //问诊和预约需显示为操作人
        List<Integer> actionList = HealthArchivesActionTypeEnum.getOperateList().stream()
                .map(HealthArchivesActionTypeEnum::getActionType).collect(Collectors.toList());
        String statusTypeMap = actionList.contains(operationTypeValue) ? "操作人" : HealthArchivesActionTypeEnum.getByValue(operationTypeValue).getDes() + "人";
        statusTypeMap = Boolean.TRUE.equals(status) ? HealthArchivesActionTypeEnum.getByValue(operationTypeValue).getDes() : statusTypeMap;

        //快照
        Map<String, Object> snapshotValue = Optional.ofNullable(contentMap.get(SNAPSHOT)).map(x -> JSON.parseObject(x, new TypeReference<Map<String, Object>>() {
        })).orElse(null);
        //量表分值统一为string类型
        if (Objects.equals(logTypeValue, HealthArchivesOperateTypeEnum.SURVEY.getLogType()) && Objects.nonNull(snapshotValue)) {
            Object surveyScore = snapshotValue.get("surveyScore");
            snapshotValue.put("surveyScore", Objects.nonNull(surveyScore) ? surveyScore.toString() : null);
        }

        //诊费处理
        if (Objects.nonNull(snapshotValue) && Objects.nonNull(snapshotValue.get("price"))) {
            Integer price = (Integer) snapshotValue.get("price");
            snapshotValue.put("price", price > 0 ? price / 100 : price);
        }

        //线下病历不可编辑
        if (Objects.equals(logTypeValue, HealthArchivesOperateTypeEnum.OFFLINE_CASE.getLogType()) && Objects.nonNull(snapshotValue)) {
            snapshotValue.put("audit", YesNoEnum.NO.getValue());
            log.info("线下病历-{}-{}", logTypeValue, snapshotValue);
        }

        operationLogVO.setLogTypeMap(logTypeMap);
        operationLogVO.setOperationType(operationTypeValue);
        operationLogVO.setOperationTypeDes(Objects.nonNull(operationTypeValue) ? HealthArchivesActionTypeEnum.getByValue(operationTypeValue).getDes() : null);
        operationLogVO.setOperationTypeStatus(status);
        operationLogVO.setOperationTypeMap(statusTypeMap);
        operationLogVO.setSnapshot(snapshotValue);
    }

    /**
     * 填充通过SimpleUcUserVO
     */
    public void fillBySimpleUcUserVO(SimpleUcUserVO simpleUcUserVO) {
        if (CharSequenceUtil.isNotBlank(simpleUcUserVO.getRealName())) {
            this.setCreatedName(simpleUcUserVO.getRealName());
        } else {
            this.setCreatedName(CharSequenceUtil.isNotBlank(simpleUcUserVO.getNickname()) ? simpleUcUserVO.getNickname() :
                    Objects.nonNull(simpleUcUserVO.getId()) ? simpleUcUserVO.getId().toString() : "系统");
        }
    }

    /**
     * HealthLogVO分页转化为OperationLogVO分页
     */
    public static PageResult<OperationLogVO> buildPageResultByPageResultHealthLogVO(PageResult<HealthLogVO> healthLogVoPageResult, String checkFilePre, String emrFilePre, Boolean sunshineSettlementWorkOrderSwitch) {
        List<HealthLogVO> healthLogVOList = healthLogVoPageResult.getList();
        List<OperationLogVO> operationLogVOList = healthLogVOList.stream().map(x -> buildByHealthLogVO(x, checkFilePre, emrFilePre)).collect(Collectors.toList());
        if (!sunshineSettlementWorkOrderSwitch) {
            operationLogVOList = operationLogVOList.stream().filter(s -> !(HealthArchivesOperateTypeEnum.ONLINE_CASE.getLogType().equals(s.getLogType()) && s.getRecommendType() == 2)).collect(Collectors.toList());
        }
        return new PageResult<>(operationLogVOList, healthLogVoPageResult.getTotalCount(), healthLogVoPageResult.getPageSize(), healthLogVoPageResult.getCurrPage());
    }
}
