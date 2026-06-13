package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.PatientClaimPrescriptionDTO;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.ReConsultRemindToPatient;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.UniteStatusVO;
import com.drstrong.health.common.vo.cure.PatientClaimPrescriptionVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.dto.ReConsultRemindCreateDTO;
import com.drstrong.health.cure.dto.request.ReservedConfirmRequest;
import com.drstrong.health.cure.entity.CureReConsultRemind;
import com.drstrong.health.cure.entity.CureReConsultRemindItem;
import com.drstrong.health.cure.entity.DrSurvey;
import com.drstrong.health.cure.entity.DrSurveySend;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.RecomFeign;
import com.drstrong.health.cure.feign.ScheduleFeign;
import com.drstrong.health.cure.feign.pro.RecommendFeignPro;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.mapper.CureReConsultRemindMapper;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.handler.PatientProfileHandler;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.cure.util.PatientProfileUtil;
import com.drstrong.health.cure.vo.SimpleRecomDiagnosisVO;
import com.drstrong.health.cure.vo.consult.ReConsultRemindItemVO;
import com.drstrong.health.cure.vo.consult.ReConsultRemindVO;
import com.drstrong.health.cure.vo.consult.UpdateRevisitInfoAndPatientInfoVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.patient.PatientIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * <p>
 * 复诊提醒 服务实现类
 * </p>
 *
 * @author lx
 * @since 2021-12-08
 */
@Service
@Slf4j
public class CureReConsultRemindServiceImpl extends ServiceImpl<CureReConsultRemindMapper, CureReConsultRemind> implements ICureReConsultRemindService {

    @Autowired
    IDrSurveyService iDrSurveyService;

    @Autowired
    ICureReConsultRemindItemService iCureReConsultRemindItemService;

    @Autowired
    PatientFacade patientFacade;

    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    RecomFeign recomFeign;

    @Value(("${ehp.domain.pay}"))
    private String gatewayDomain;

    @Autowired
    ImMessageHandler messageHandler;

    @Autowired
    IDrSurveySendService iDrSurveySendService;

    @Autowired
    ScheduleFeign scheduleFeign;

    @Resource
    private RecommendFeignPro recommendFeignPro;

    @Resource
    private ICureReserveOrderService cureReserveOrderService;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Resource
    private UserFeignPro userFeignPro;

    @Autowired
    ICureReConsultRemindService iCureReConsultRemindService;

    @Value("${patient.claim.retry.delay.seconds:40}")
    private Long patientClaimRetryDelaySeconds;

    @Value("${patient.claim.expire.seconds:7200}")
    private Long patientClaimExpireSeconds;

    public final static int taskType = 20;

    private static final Integer CURE_PATIENT_UPDATE_SOURCE = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> batchInsert(ReConsultRemindCreateDTO dto) {
        List<Long> recomIds = dto.getRecomIds();
        if (CollectionUtils.isEmpty(recomIds)) {
            return CommonResponse.fail("处方id不能为空");
        }
        Long ucDoctorId = UserUtil.getUserId();
//        Long ucDoctorId = 6025709L;
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder().ucDoctorId(ucDoctorId).build());
        if (businessUserIdVOResult == null || !businessUserIdVOResult.isSuccess()) {
            throw new RuntimeException("获取医生id失败");
        }
        Long doctorId = businessUserIdVOResult.getData().getDoctorId();

        Long patientId = dto.getPatientId();
        Long ucPatientId;
        Result<List<PatientIdVO>> listResult = patientFacade.selectUcPatientIdsByPatientIds(Arrays.asList(patientId));
        if (listResult == null || !listResult.isSuccess()) {
            throw new RuntimeException("获取患者用户中心id失败");
        }
        List<PatientIdVO> data = listResult.getData();
        if (!CollectionUtils.isEmpty(data)) {
            ucPatientId = data.get(0).getUcPatientId();
        } else {
            throw new RuntimeException("获取患者用户中心id失败");
        }

        Wrapper<CureReConsultRemind> queryWrapper = Wrappers.<CureReConsultRemind>lambdaQuery()
                .eq(CureReConsultRemind::getTemplateFlag, 0)
                .select(CureReConsultRemind::getRecomId);
        List<CureReConsultRemind> reConsultReminds = this.list(queryWrapper);
        List<Long> existRecomIds = reConsultReminds.stream().map(CureReConsultRemind::getRecomId).collect(Collectors.toList());
        List<Long> collect = recomIds.stream().filter(aLong -> existRecomIds.contains(aLong)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(collect)) {
            return CommonResponse.fail("所选处方已存在问诊提醒");
        }

        Long surveyId = dto.getSurveyId();
        DrSurvey drSurvey = null;
        if (surveyId != null) {
            drSurvey = iDrSurveyService.getById(surveyId);
        }
        DrSurvey finalDrSurvey = drSurvey;
        Long finalUcPatientId = ucPatientId;
        Set<Long> idSet = recomIds.stream().collect(Collectors.toSet());

        Map<Long, MedicationRecomExtendBO> boMap = recommendFeignPro.listRecom(idSet).stream()
                .collect(Collectors.toMap(MedicationRecomExtendBO::getId, bo -> bo));

        recomIds.forEach(recomId -> {
            CureReConsultRemind cureReConsultRemind = new CureReConsultRemind();
            cureReConsultRemind.setRecomId(recomId)
                    .setTemplateId(dto.getTemplateId())
                    .setDoctorId(doctorId)
                    .setUcDoctorId(ucDoctorId)
                    .setPatientId(patientId)
                    .setPatientProfileId(boMap.get(recomId) == null ? 0L : boMap.get(recomId).getPatientProfileId())
                    .setUcPatientId(finalUcPatientId)
                    .setRemindDays(dto.getRemindDays())
                    .setRemindContent(dto.getRemindContent())
                    .setCreatedBy(ucDoctorId)
                    .setChangedBy(ucDoctorId);
            this.save(cureReConsultRemind);

            Long reConsultRemindId = cureReConsultRemind.getId();

            List<CureReConsultRemindItem> items = new ArrayList<>();
            if (finalDrSurvey != null) {
                CureReConsultRemindItem item = new CureReConsultRemindItem();
                item.setReConsultRemindId(reConsultRemindId)
                        .setItemType(BusinessConstant.ReConsultRemindItemType.SURVEY)
                        .setBusinessId(finalDrSurvey.getId())
                        .setBusinessName(finalDrSurvey.getName())
                        .setBusinessExt(finalDrSurvey.getUrl())
                        .setCreatedBy(ucDoctorId)
                        .setChangedBy(ucDoctorId);
                items.add(item);
            }
            if (!CollectionUtils.isEmpty(items)) {
                iCureReConsultRemindItemService.saveBatch(items);
            }
        });
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<ReConsultRemindVO> getReConsultRemindTemplate() {
        Wrapper<CureReConsultRemind> queryWrapper = Wrappers.<CureReConsultRemind>lambdaQuery()
                .eq(CureReConsultRemind::getTemplateFlag, 1)
                .select(CureReConsultRemind::getRemindDays, CureReConsultRemind::getRemindContent, CureReConsultRemind::getId);
        List<CureReConsultRemind> result = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(result)) {
            return CommonResponse.fail("不存在复诊模板");
        }
        ReConsultRemindVO reConsultRemindVO = new ReConsultRemindVO();
        CureReConsultRemind template = result.get(0);
        Long templateId = template.getId();
        reConsultRemindVO.setTemplateId(templateId);
        reConsultRemindVO.setRemindDays(template.getRemindDays());
        reConsultRemindVO.setRemindContent(template.getRemindContent());

        LambdaQueryWrapper<CureReConsultRemindItem> itemLambdaQueryWrapper = Wrappers.<CureReConsultRemindItem>lambdaQuery()
                .eq(CureReConsultRemindItem::getReConsultRemindId, templateId)
                .select(CureReConsultRemindItem::getItemType,
                        CureReConsultRemindItem::getBusinessExt,
                        CureReConsultRemindItem::getBusinessId,
                        CureReConsultRemindItem::getBusinessName);
        List<CureReConsultRemindItem> items = iCureReConsultRemindItemService.list(itemLambdaQueryWrapper);
        ArrayList<ReConsultRemindItemVO> itemVOS = new ArrayList<>();
        if (!CollectionUtils.isEmpty(items)) {
            items.forEach(item -> {
                ReConsultRemindItemVO itemVO = new ReConsultRemindItemVO();
                BeanUtils.copyProperties(item, itemVO);
                itemVOS.add(itemVO);
            });
        }
        reConsultRemindVO.setItems(itemVOS);
        return CommonResponse.success(reConsultRemindVO);
    }

    @Override
    public CommonResponse<ReConsultRemindVO> getReConsultRemindByRecomId(Long recomId) {
        Ensure.that(recomId).isNotNull().orThrowBusinessException("处方id不能为null");
        Wrapper<CureReConsultRemind> queryWrapper = Wrappers.<CureReConsultRemind>lambdaQuery()
                .eq(CureReConsultRemind::getRecomId, recomId);
        List<CureReConsultRemind> result = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(result)) {
            return CommonResponse.fail("该处方没有复诊提醒");
        }
        int size = result.size();
        if (size > 1) {
            log.error("getReConsultRemindByRecomId，recomId:[{}]该处方有[{}]个复诊提醒", recomId, size);
            return CommonResponse.fail("该处方有多个复诊提醒");
        }
        ReConsultRemindVO reConsultRemindVO = new ReConsultRemindVO();
        BeanUtils.copyProperties(result.get(0), reConsultRemindVO);
        return CommonResponse.success(reConsultRemindVO);
    }

    @Override
    public CommonResponse<List<SimpleRecomDiagnosisVO>> getRecomDiagnosisByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        Wrapper<CureReConsultRemind> queryWrapper = Wrappers.<CureReConsultRemind>lambdaQuery()
                .eq(CureReConsultRemind::getTemplateFlag, 0)
                .eq(CureReConsultRemind::getDoctorId, doctorId)
                .eq(CureReConsultRemind::getPatientId, patientId)
                .select(CureReConsultRemind::getRecomId);
        List<CureReConsultRemind> reConsultReminds = this.list(queryWrapper);
        List<Long> recomIds = reConsultReminds.stream().map(CureReConsultRemind::getRecomId).collect(Collectors.toList());
        ResponseVO<SimpleRecomDiagnosisVO> result = recomFeign.getRecomDiagnosisByDoctorIdAndPatientId(doctorId, patientId);
        if (result == null) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<SimpleRecomDiagnosisVO> data = result.getData();
        if (CollectionUtils.isEmpty(data)) {
            return CommonResponse.success(new ArrayList<>());
        }
        if (CollectionUtils.isEmpty(recomIds)) {
            CommonResponse.success(data);
        }
        // 过滤掉已经生成复诊的处方
        List<SimpleRecomDiagnosisVO> resultList = data.stream()
                .filter(simpleRecomDiagnosisVO -> !recomIds.contains(simpleRecomDiagnosisVO.getRecomId()))
                .sorted(Comparator.comparing(SimpleRecomDiagnosisVO::getRecomId).reversed())
                .collect(Collectors.toList());
        return CommonResponse.success(resultList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> createTaskForSignedOrder(Long orderId, Long recomId, Integer recomType) {
        log.info("createTaskForSignedOrder,orderId:[{}],recomId:[{}],recomType:[{}]", orderId, recomId, recomType);
        if (BusinessConstant.RECOM_TYPE_HEALTH == recomType) {
            return CommonResponse.fail("健康复诊方不能添加复诊提醒");
        }
        Wrapper<CureReConsultRemind> queryWrapper = Wrappers.<CureReConsultRemind>lambdaQuery()
                .eq(CureReConsultRemind::getTemplateFlag, 0)
                .eq(CureReConsultRemind::getRecomId, recomId);
        List<CureReConsultRemind> reConsultReminds = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(reConsultReminds)) {
            log.info("createTaskForSignedOrder,该处方recomId:[{}]无复诊提醒", recomId);
            return CommonResponse.fail("该处方医生未设置复诊提醒");
        }
        int size = reConsultReminds.size();
        if (size > 1) {
            log.error("createTaskForSignedOrder,该处方recomId:[{}]有[{}]个复诊提醒", recomId, size);
        }
        CureReConsultRemind cureReConsultRemind = reConsultReminds.get(0);
        if (cureReConsultRemind.getRemindStatus() == BusinessConstant.ReConsultRemindStatus.HAVE_GENERATE_TASK) {
            log.info("createTaskForSignedOrder,该处方recomId:[{}]对应的复诊提醒已生成定时任务", recomId);
            return CommonResponse.fail("该处方对应的复诊提醒已生成定时任务");
        }
        if (cureReConsultRemind.getRemindStatus() == BusinessConstant.ReConsultRemindStatus.HAVE_SEND) {
            log.info("createTaskForSignedOrder,该处方recomId:[{}]对应的复诊提醒已发送给患者", recomId);
            return CommonResponse.fail("该处方对应的复诊提醒已发送给患者");
        }
        Long reConsultRemindId = cureReConsultRemind.getId();
        Integer remindDays = cureReConsultRemind.getRemindDays();

        // 获取定时任务得执行时间
        String execDateCronStr = getExecuteDateCronStr(remindDays);
        // 构建回调参数
        Map<String, String> param = new HashMap<>();
        param.put("reConsultRemindId", reConsultRemindId.toString());
        String paramStr = JacksonUtils.toJsonString(param);
        // 远程创建定时任务
        scheduleFeign.addCustomerTask(execDateCronStr,
                taskType,
                reConsultRemindId.toString(),
                gatewayDomain + BusinessConstant.SCHEDULE_RE_CONSULT_REMIND_CALLBACK,
                paramStr);

        // 更新复诊提醒状态
        LambdaUpdateWrapper<CureReConsultRemind> updateWrapper = Wrappers.<CureReConsultRemind>lambdaUpdate()
                .set(CureReConsultRemind::getRemindStatus, BusinessConstant.ReConsultRemindStatus.HAVE_GENERATE_TASK)
                .eq(CureReConsultRemind::getId, reConsultRemindId);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> handleReConsultRemindCallback(Long reConsultRemindId) {
        log.info("handleReConsultRemindCallback,reConsultRemindId:[{}]", reConsultRemindId);
        CureReConsultRemind reConsultRemind = this.getById(reConsultRemindId);
        if (reConsultRemind == null) {
            return CommonResponse.fail("复诊已不存在");
        }
        Long ucDoctorId = reConsultRemind.getUcDoctorId();
        Long ucPatientId = reConsultRemind.getUcPatientId();
        Integer remindStatus = reConsultRemind.getRemindStatus();
        Date createdAt = reConsultRemind.getCreatedAt();
        if (remindStatus != BusinessConstant.ReConsultRemindStatus.HAVE_GENERATE_TASK) {
            log.error("handleReConsultRemindCallback，复诊提醒定时任务执行时，复诊状态异常，reConsultRemindId:[{}],remindStatus:[{}]", reConsultRemindId, remindStatus);
            return CommonResponse.fail("复诊状态异常");
        }
        // 构造消息内容
        ReConsultRemindToPatient reConsultRemindToPatient = new ReConsultRemindToPatient();
        reConsultRemindToPatient.setItemType(BusinessConstant.ItemType.CONTENT_ONLY);
        reConsultRemindToPatient.setRemindContent(reConsultRemind.getRemindContent() == null ? "" : reConsultRemind.getRemindContent());
        reConsultRemindToPatient.setRemindCreatedAt(DateUtil.formatDate(createdAt, DateUtil.DATE_FORMAT_CN));
        // 查询是否有随访问卷
        Wrapper<CureReConsultRemindItem> itemLambdaQueryWrapper = Wrappers.<CureReConsultRemindItem>lambdaQuery()
                .eq(CureReConsultRemindItem::getReConsultRemindId, reConsultRemindId)
                .select(CureReConsultRemindItem::getId,
                        CureReConsultRemindItem::getItemType,
                        CureReConsultRemindItem::getBusinessExt,
                        CureReConsultRemindItem::getBusinessId,
                        CureReConsultRemindItem::getBusinessName);
        List<CureReConsultRemindItem> items = iCureReConsultRemindItemService.list(itemLambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(items)) {
            List<CureReConsultRemindItem> collect = items.stream()
                    .filter(item -> item.getItemType() == BusinessConstant.ReConsultRemindItemType.SURVEY)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(collect)) {
                // 复诊提醒中有随访问卷
                Long surveyId = collect.get(0).getBusinessId();
                Long reConsultRemindItemId = collect.get(0).getId();
                String surveyName = collect.get(0).getBusinessName();
                String surveyUrl = collect.get(0).getBusinessExt();

                //构造消息内容
                reConsultRemindToPatient.setItemType(BusinessConstant.ItemType.CONTAINS_SURVEY);
                reConsultRemindToPatient.setSurveyId(surveyId);
                reConsultRemindToPatient.setSurveyName(surveyName);
                reConsultRemindToPatient.setSurveyUrl(surveyUrl);
                reConsultRemindToPatient.setReConsultRemindItemId(reConsultRemindItemId);

                // 查询发送方式，不同方式的随访问卷卡片消息显示不同的内容：手动显示分值，自动显示"见随访详情"
                DrSurvey drSurvey = iDrSurveyService.getById(surveyId);
                Integer sendMethod = 1;
                if (drSurvey != null) {
                    Integer method = drSurvey.getSendMethod();
                    // 0手动，非0自动
                    sendMethod = method == 0 ? 0 : 1;
                }

                //保存随访问卷发送内容
                DrSurveySend drSurveySend = DrSurveySend.builder()
                        .remindItemId(reConsultRemindItemId)
                        .surveyId(surveyId)
                        .surveyName(surveyName)
                        .surveyUrl(surveyUrl)
                        .doctorId(reConsultRemind.getDoctorId())
                        .patientId(reConsultRemind.getPatientId())
                        .ucDoctorId(ucDoctorId)
                        .ucPatientId(ucPatientId)
                        .status(DrSurveySend.STATUS_SENDED)
                        .sendMethod(sendMethod)
                        .sendAt(new Date())
                        .createdAt(new Date())
                        .createdBy(ucDoctorId + "")
                        .changedBy(ucDoctorId + "")
                        .build();

                PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfo(ucPatientId, ucDoctorId, PatientProfileBusinessDTO.SORT_TYPE_DEFAULT, reConsultRemind.getPatientId());
                drSurveySend.setPatientProfileId(info.getPatientProfileId());
                iDrSurveySendService.save(drSurveySend);

                reConsultRemindToPatient.setSurveySendId(drSurveySend.getId());
            }
        }
       // 发送消息
        messageHandler.sendMessageWithDoctorIdAndPatientId(UserTypeEnum.DOCTOR,
                String.valueOf(ucDoctorId),
                ucDoctorId,
                ucPatientId,
                MsgTypeEnum.RE_CONSULT_REMIND_TO_PATIENT.getBusinessType(),
                reConsultRemindToPatient);

        // 更新复诊提醒状态
        LambdaUpdateWrapper<CureReConsultRemind> updateWrapper = Wrappers.<CureReConsultRemind>lambdaUpdate()
                .set(CureReConsultRemind::getRemindStatus, BusinessConstant.ReConsultRemindStatus.HAVE_SEND)
                .eq(CureReConsultRemind::getId, reConsultRemindId);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

    @Override
    public String getRemindContentBySurveySendId(Long surveySendId) {
        DrSurveySend drSurveySend = iDrSurveySendService.getById(surveySendId);
        if (drSurveySend == null) {
            return "";
        }
        Long remindItemId = drSurveySend.getRemindItemId();
        if (remindItemId == null || remindItemId == 0L) {
            return "";
        }
        CureReConsultRemindItem reConsultRemindItem = iCureReConsultRemindItemService.getById(remindItemId);
        if (reConsultRemindItem == null) {
            return "";
        }
        Long reConsultRemindId = reConsultRemindItem.getReConsultRemindId();
        CureReConsultRemind reConsultRemind = this.getById(reConsultRemindId);
        if (reConsultRemind == null) {
            return "";
        }
        return reConsultRemind.getRemindContent();
    }

    @Override
    public CommonResponse<Integer> checkExist(Long recomId) {
        return CommonResponse.success(this.count(Wrappers.lambdaQuery(CureReConsultRemind.class).eq(CureReConsultRemind::getRecomId, recomId)));
    }

    /**
     * 获取定时任务执行的cron字符串
     *
     * @param days
     * @return {@link String}
     * @author lx
     * @date 2021/12/14 14:06
     */
    private String getExecuteDateCronStr(Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, days == null ? 0 : days);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.CRON_TIME_FORMAT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateRevisitInfoAndPatientInfoVO updateRevisitInfoAndPatientInfo(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO, Boolean patientConfirm) {
        log.info("用药建议—患者完善信息or修改复诊日期入参 revisitRemindInfoAndPatientInfoDTO:{}", revisitRemindInfoAndPatientInfoDTO);

        // 处理就诊人
        PatientProfileCommonVO profileCommonVO = patientProfileHandler.selectAndGetPatientProfileCommonVO(revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), revisitRemindInfoAndPatientInfoDTO.getPatientProfileId(), null);
        AssertUtils.notTrue(profileCommonVO == null, "Invalid patientProfileId 未查询到患者就诊人信息 患者完善信息失败");
        if (revisitRemindInfoAndPatientInfoDTO.getPatientProfileId() == null || revisitRemindInfoAndPatientInfoDTO.getPatientProfileId() <= 0) {
            revisitRemindInfoAndPatientInfoDTO.setPatientProfileId(profileCommonVO.getPatientProfileId());
        }

        Boolean resultFlag = Boolean.TRUE;
        checkRevisitRemindInfoAndPatientInfoDTO(revisitRemindInfoAndPatientInfoDTO);
        // 通过处方SN查询子处方idList
        String prescriptionSn = revisitRemindInfoAndPatientInfoDTO.getPrescriptionSn();
        // 加锁控制并发
        String key = RedisKeyGenerator.getUpdateRevisitinfoAndPatientinfo(prescriptionSn);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", key);
            throw new BusinessException("当前正在并发处理中，请稍后再试");
        }
        try {
            List<PrescriptionInstanceRelationResponse> prescriptionInstanceRelationList = recommendFeignPro.listByParentSn(Collections.singleton(prescriptionSn));
            if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
                log.error("根据父处方SN查询不到子处方信息error，prescriptionSn:{}", prescriptionSn);
                return UpdateRevisitInfoAndPatientInfoVO.builder().resultFlag(Boolean.FALSE).build();
            }
            CureReserveDTO cureReserveDTO;
            List<String> recomIdList = prescriptionInstanceRelationList.stream().map(p -> String.valueOf(p.getInstanceId())).filter(ObjectUtil::isNotNull).distinct().collect(Collectors.toList());
            if (BooleanUtil.isTrue(revisitRemindInfoAndPatientInfoDTO.getFollowUpDisplay())) {
                // 预保存预约单数据
                recommendFeignPro.preSaveReserveInfoForAdvice(prescriptionSn);
                // 查原先复诊情况（有说明有复诊，无说明无需复诊，不能修改）
                List<CureReserveDTO> cureReserveList = cureReserveOrderService.getCureReserveBySourceIds(2, recomIdList);
                if (CollectionUtil.isNotEmpty(cureReserveList)) {

                    // 更新预约单的就诊人id
                    List<Long> toUpdateIds = cureReserveList.stream().map(CureReserveDTO::getCureReserveId).filter(ObjectUtil::isNotNull).distinct().collect(Collectors.toList());
                    boolean update = cureReserveOrderService.update(Wrappers.<CureReserveOrder>lambdaUpdate()
                            .in(CureReserveOrder::getId, toUpdateIds).set(CureReserveOrder::getPatientProfileId, revisitRemindInfoAndPatientInfoDTO.getPatientProfileId()));
                    log.info("用药建议—患者完善信息 更新预约单的就诊人id结果, update:{}, toUpdateIds:{}", update, toUpdateIds);

                    cureReserveDTO = cureReserveList.iterator().next();
                    // 有复诊
                    if (patientConfirm) {
                        // 患者确认
                        ReservedConfirmRequest reservedConfirmRequest = buildReservedConfirmRequest(cureReserveDTO, revisitRemindInfoAndPatientInfoDTO);
                        cureReserveOrderService.reversedConfirm(reservedConfirmRequest, true);
                    } else {
                        // 非患者确认时 不处理患者确认
                        log.info("用药建议—患者完善信息or修改复诊日期 非患者确认时 不处理患者确认");
                    }
                }
            }
            // 是无需复诊，不会展示
            // 患者完善信息（未完善信息过需要进行完善）
            ImproveInformationRequest improveInformationRequest = buildImproveInformation(revisitRemindInfoAndPatientInfoDTO, profileCommonVO);
            patientFeignPlus.improveInformationNoBirthday(improveInformationRequest);

            // 判断当前患者是否完善信息or实名认证
            revisitRemindInfoAndPatientInfoDTO.setPatientInfoFlag(authenticRealNameToPatient(revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), profileCommonVO));
            // 更新处方数据
            recommendFeignPro.updateDataForPatientImproveInformation(revisitRemindInfoAndPatientInfoDTO);
            return UpdateRevisitInfoAndPatientInfoVO.builder().resultFlag(resultFlag).build();
        } catch (Exception e){
            log.error("用药建议—患者完善信息or修改复诊日期失败 e:", e);
            throw new BusinessException(ServerErrorCodeEnum.MEDICATION_ADVICE_CONFIRMED_INFORMATION);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public PatientClaimPrescriptionVO patientClaimPrescription(PatientClaimPrescriptionDTO request) {
        PatientClaimPrescriptionVO vo = new PatientClaimPrescriptionVO();
        RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO = request.getRevisitRemindInfoAndPatientInfoDTO();
        PatientCommonHandleReq patientCommonHandleReq = request.getPatientCommonHandleReq();

        // 1 基本参数校验  两个接口的参数接口合起来
        doHandlePatientClaimPrescriptionCheck(revisitRemindInfoAndPatientInfoDTO, patientCommonHandleReq);

        // 2 查询处方状态
        UniteStatusVO uniteStatusVO = recommendFeignPro.unitePrescriptionDetailCheck(patientCommonHandleReq.getPrescriptionSn(), patientCommonHandleReq.getSource(), UserUtil.getUserId());
        vo.setUniteStatusVO(uniteStatusVO);

        // 查询设置 是否展示复诊
        Boolean followUpDisplay = recommendFeignPro.getFollowUpDisplay(patientCommonHandleReq.getPrescriptionSn());
        revisitRemindInfoAndPatientInfoDTO.setFollowUpDisplay(followUpDisplay);

        // 如果是已失效  已作废等问题  直接报错 返回  已被认领时  只处理完善信息即可
        if (!Arrays.asList(UniteStatusVO.WAIT_AUDIT, UniteStatusVO.SUCCESS, UniteStatusVO.HAS_BEEN_CLAIMED).contains(uniteStatusVO.getCode())) {
            return vo;
        }
        // 如果被认领了  且不是自己  则报错
        if (Objects.equals(uniteStatusVO.getCode(), UniteStatusVO.HAS_BEEN_CLAIMED) && !Objects.equals(revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), uniteStatusVO.getUcPatientId())) {
            log.info("合并处理认领和完善个人信息 用药建议已被他人认领 ucPatientId={}, uniteStatusVO={}", revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), uniteStatusVO);
            return vo;
        }

        // 设置缓存1
        String paramKey = RedisKeyGenerator.genPatientClaimParamKey(patientCommonHandleReq.getPrescriptionSn());
        String value = JSONUtil.toJsonStr(request);
        redisTemplate.opsForValue().set(paramKey, value, patientClaimExpireSeconds, TimeUnit.SECONDS);

        // 设置缓存2  用于存储状态： key 为 处方编号  value:  1-处方审核未通过  2-处方审核已通过 处理中 3-处方认领及完善信息处理完成  (额外提供接口查询缓存中的处理状态 供前端处理页面跳转逻辑使用)
        String statusKey = RedisKeyGenerator.genPatientClaimStatusKey(patientCommonHandleReq.getPrescriptionSn());
        redisTemplate.opsForValue().set(statusKey, "0", patientClaimExpireSeconds, TimeUnit.SECONDS);

        log.info("合并处理认领和完善个人信息 patientClaimPrescription 缓存处方参数结果, paramKey:{}, statusKey={}, value:{}", paramKey, statusKey, value);

        // 3 如果处方未审核通过  则 将参数存到缓存中   有效期设置为1分钟  可配置 （处方审核通过处 调用该接口 处理业务即可） （完善信息中 预约单逻辑需要调整）
        // 审核未通过时 缓存起来等通过之后处理
        if (Objects.equals(uniteStatusVO.getCode(), UniteStatusVO.WAIT_AUDIT)) {

            redisTemplate.opsForValue().set(statusKey, "1", patientClaimExpireSeconds, TimeUnit.SECONDS);

            // 开启异步现场  40秒（配置）后再处理一次兜底
            this.asynRetryPatientClaimPrescription(revisitRemindInfoAndPatientInfoDTO, patientCommonHandleReq, vo, patientClaimRetryDelaySeconds, null);
            
            return vo;
        }

        // 4 如果处方已审核通过  则 处理处方认领  随后处理完善患者信息
        doHandlePatientClaimPrescription(revisitRemindInfoAndPatientInfoDTO, patientCommonHandleReq, vo);
        return vo;
    }

    private void doHandlePatientClaimPrescription(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO, PatientCommonHandleReq patientCommonHandleReq, PatientClaimPrescriptionVO vo) {
        String statusKey = RedisKeyGenerator.genPatientClaimStatusKey(patientCommonHandleReq.getPrescriptionSn());
        redisTemplate.opsForValue().set(statusKey, "2", patientClaimExpireSeconds, TimeUnit.SECONDS);
        boolean result = true;
        // 判断是否需要认领  1. 医生id没传时 不认领  2. 患者id有大于0的有效值时 不认领
        boolean needClaimRefreshFlag = getNeedClaimRefreshFlag(patientCommonHandleReq, vo);
        if (UniteStatusVO.SUCCESS.equals(vo.getUniteStatusVO().getCode()) && needClaimRefreshFlag) {
            log.info("合并处理认领 doHandlePatientClaimPrescription 开始处理认领 req={}", patientCommonHandleReq);
            result = userFeignPro.patientCommonHandleRefresh(patientCommonHandleReq);
            log.info("合并处理认领 doHandlePatientClaimPrescription 认领结果, patientCommonHandleRefreshResult:{}", result);
        }
        if (!result) {
            log.error("合并处理认领 doHandlePatientClaimPrescription 认领失败 设置缓存状态为处理失败 3");
            redisTemplate.opsForValue().set(statusKey, "3", patientClaimExpireSeconds, TimeUnit.SECONDS);
            return;
        }

        log.info("合并处理完善个人信息 doHandlePatientClaimPrescription 开始处理完善患者信息, revisitRemindInfoAndPatientInfoDTO={}", revisitRemindInfoAndPatientInfoDTO);
        Date reserveDate = revisitRemindInfoAndPatientInfoDTO.getReserveDate();
        Boolean patientConfirmed = reserveDate != null;
        UpdateRevisitInfoAndPatientInfoVO response = iCureReConsultRemindService.updateRevisitInfoAndPatientInfo(revisitRemindInfoAndPatientInfoDTO, patientConfirmed);
        // 成功后 设置缓存状态为处理完成 4
        redisTemplate.opsForValue().set(statusKey, "4", 24 * 3600 * 10, TimeUnit.SECONDS);
        vo.setResultFlag(response.getResultFlag());
        log.info("合并处理完善个人信息 doHandlePatientClaimPrescription 完善患者信息处理完成, response={}", response);

    }

    private boolean getNeedClaimRefreshFlag(PatientCommonHandleReq patientCommonHandleReq, PatientClaimPrescriptionVO vo) {
        boolean refreshFlag = true;
        Long ucPatientId = vo.getUniteStatusVO().getUcPatientId();
        Long doctorUcId = patientCommonHandleReq.getDoctorUcId();
        if (doctorUcId == null || (ucPatientId != null && ucPatientId > 0L)) {
            refreshFlag = false;
        }
        return refreshFlag;
    }

    private void doHandlePatientClaimPrescriptionCheck(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO, PatientCommonHandleReq patientCommonHandleReq) {
        AssertUtils.notTrue(revisitRemindInfoAndPatientInfoDTO == null, "参数错误");
        AssertUtils.notTrue(patientCommonHandleReq == null, "参数错误");
//        AssertUtils.notTrue(patientCommonHandleReq.getSource() == null, "来源不能为空");
//        AssertUtils.notTrue(patientCommonHandleReq.getDoctorUcId() == null, "医生id不能为空");
        AssertUtils.notTrue(StrUtil.isEmpty(patientCommonHandleReq.getPrescriptionSn()), "处方编号不能为空");
        if (patientCommonHandleReq.getSource() == null) {
            // 此处赋值 仅仅为了查询 查看联合处方详情检查 接口（health-recommend/inner/unite/detail/check） 使用  正常来讲不会入库
            patientCommonHandleReq.setSource(30);
        }
    }

    @Override
    public Integer patientClaimPrescriptionStatus(String prescriptionSn) {
        String statusKey = RedisKeyGenerator.genPatientClaimStatusKey(prescriptionSn);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(statusKey))) {
            String status = redisTemplate.opsForValue().get(statusKey);
            if (StrUtil.isNotEmpty(status)) {
                return Integer.parseInt(status);
            }
        }
        return PatientClaimPrescriptionVO.PATIENT_CLAIM_STATUS_NONE;
    }

    @Override
//    @Async("asyncServiceExecutor")
    public void asynRetryPatientClaimPrescription(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO,
                                                  PatientCommonHandleReq patientCommonHandleReq, PatientClaimPrescriptionVO vo,
                                                  Long delaySeconds, String prescriptionSn) {

        if (vo == null) {
            vo = new PatientClaimPrescriptionVO();
        }

        if (StrUtil.isNotEmpty(prescriptionSn) && revisitRemindInfoAndPatientInfoDTO == null) {
            String paramKey = RedisKeyGenerator.genPatientClaimParamKey(prescriptionSn);
            String value = redisTemplate.opsForValue().get(paramKey);
            log.info("合并处理认领及完善个人信息 处方审核通过后 从缓存获取入参 paramKey={}, value={}", paramKey, value);
            if (StrUtil.isEmpty(value)) {
                log.error("合并处理认领及完善个人信息 未获取到缓存参数 paramKey={} 结束处理", paramKey);
                return;
            }
            PatientClaimPrescriptionDTO request = JSONUtil.toBean(value, PatientClaimPrescriptionDTO.class);
            revisitRemindInfoAndPatientInfoDTO = request.getRevisitRemindInfoAndPatientInfoDTO();
            patientCommonHandleReq = request.getPatientCommonHandleReq();
        }
        if (patientCommonHandleReq == null || revisitRemindInfoAndPatientInfoDTO == null) {
            log.error("合并处理认领及完善个人信息 asynRetryPatientClaimPrescription 缺少参数 patientCommonHandleReq");
            return;
        }

        // 开启异步现场  40秒（配置）后再处理一次兜底
        RevisitRemindInfoAndPatientInfoDTO finalRevisitRemindInfoAndPatientInfoDTO = revisitRemindInfoAndPatientInfoDTO;
        PatientCommonHandleReq finalPatientCommonHandleReq = patientCommonHandleReq;
        PatientClaimPrescriptionVO finalVo = vo;
        log.info("合并处理认领及完善个人信息 asynRetryPatientClaimPrescription 开始异步处理");
//        retryPatientClaimPrescription(finalRevisitRemindInfoAndPatientInfoDTO, finalPatientCommonHandleReq, finalVo, delaySeconds);
        Executors.newSingleThreadExecutor().submit(() -> retryPatientClaimPrescription(finalRevisitRemindInfoAndPatientInfoDTO, finalPatientCommonHandleReq, finalVo, delaySeconds));
    }

    @Override
    public String getCache(String key) {
        String s = redisTemplate.opsForValue().get(key);
        log.info("getCache key={}, s={}", key, s);
        return s;
    }

    private void retryPatientClaimPrescription(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO,
                                               PatientCommonHandleReq patientCommonHandleReq, PatientClaimPrescriptionVO vo, Long delaySeconds) {
        try {
            if (delaySeconds > 0) {
                Thread.sleep(1000 * delaySeconds);
            }
            String statusKey = RedisKeyGenerator.genPatientClaimStatusKey(patientCommonHandleReq.getPrescriptionSn());
            String statusCacheValue = redisTemplate.opsForValue().get(statusKey);
            log.info("合并处理认领及完善个人信息 获取缓存状态 statusKey={}, statusCacheValue={}", statusKey, statusCacheValue);
            // 处理中  和 处理成功 时 结束不处理
            if (StrUtil.isNotEmpty(statusCacheValue) && Arrays.asList("2", "4").contains(statusCacheValue)) {
                log.info("合并处理认领及完善个人信息 patientClaimPrescription 当前处理中 或处理完成 跳过处理");
                return;
            }

            UniteStatusVO uniteStatusVO = recommendFeignPro.unitePrescriptionDetailCheck(patientCommonHandleReq.getPrescriptionSn(), patientCommonHandleReq.getSource(), revisitRemindInfoAndPatientInfoDTO.getUcPatientId());
            vo.setUniteStatusVO(uniteStatusVO);
            // 如果是已失效  已作废等问题  直接报错 返回  已被认领时  只处理完善信息即可
            if (!Arrays.asList(UniteStatusVO.WAIT_AUDIT, UniteStatusVO.SUCCESS, UniteStatusVO.HAS_BEEN_CLAIMED).contains(uniteStatusVO.getCode())) {
                if (Objects.equals(uniteStatusVO.getCode(), UniteStatusVO.WAIT_AUDIT)) {
                    log.info("合并处理认领及完善个人信息 处方还在审核中 结束不再处理, prescriptionSn={}, uniteStatusVO={}", patientCommonHandleReq.getPrescriptionSn(), uniteStatusVO);
                } else {
                    log.info("合并处理认领及完善个人信息 已作废或者失效 跳过处理, prescriptionSn={}, uniteStatusVO={}", patientCommonHandleReq.getPrescriptionSn(), uniteStatusVO);
                }
                return;
            }
            // 如果被认领了  且不是自己  则报错
            if (Objects.equals(uniteStatusVO.getCode(), UniteStatusVO.HAS_BEEN_CLAIMED) && !Objects.equals(revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), uniteStatusVO.getUcPatientId())) {
                log.info("合并处理认领和完善个人信息  且用药建议已被他人认领 ucPatientId={}, uniteStatusVO={}", revisitRemindInfoAndPatientInfoDTO.getUcPatientId(), uniteStatusVO);
                return;
            }
            log.info("合并处理认领及完善个人信息 获取处方审核状态 uniteStatusVO={}", JSONUtil.toJsonStr(uniteStatusVO));
            if (Arrays.asList(UniteStatusVO.SUCCESS, UniteStatusVO.HAS_BEEN_CLAIMED).contains(uniteStatusVO.getCode())) {
                log.info("合并处理认领及完善个人信息 审核通过 开始处理 revisitRemindInfoAndPatientInfoDTO={}, patientCommonHandleReq={}", revisitRemindInfoAndPatientInfoDTO, patientCommonHandleReq);
                doHandlePatientClaimPrescription(revisitRemindInfoAndPatientInfoDTO, patientCommonHandleReq, vo);
            }
        } catch (InterruptedException e) {
            log.info("asynRetryPatientClaimPrescription 处理发生异常", e);
            throw new RuntimeException(e);
        }
    }

    private void checkRevisitRemindInfoAndPatientInfoDTO(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        if (ObjectUtil.isNull(revisitRemindInfoAndPatientInfoDTO)) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        String prescriptionSn = revisitRemindInfoAndPatientInfoDTO.getPrescriptionSn();
        if (StrUtil.isEmpty(prescriptionSn) || StrUtil.isEmpty(revisitRemindInfoAndPatientInfoDTO.getPatientName())
                || ObjectUtil.isEmpty(revisitRemindInfoAndPatientInfoDTO.getPatientAge()) || ObjectUtil.isEmpty(revisitRemindInfoAndPatientInfoDTO.getPatientGender())) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        // 校验用药建议是否已经失效or作废
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = recommendFeignPro.unitePrescriptionDetail(prescriptionSn, null, null);
        if (ObjectUtil.isNull(unitePrescriptionDetailVO)) {
            log.error("查询不到该用药建议 prescriptionSn:{}", prescriptionSn);
            throw new BusinessException("查询不到该用药建议");
        }
        if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getInvalid())) {
            log.error("该用药建议已作废，无法认领 prescriptionSn:{}", prescriptionSn);
            throw new BusinessException("该用药建议已作废，无法完善信息");
        }
        if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getExpireStatus())) {
            log.error("该用药建议已失效，无法认领 prescriptionSn:{}", prescriptionSn);
            throw new BusinessException("该用药建议已失效，无法完善信息");
        }
    }

    private Boolean authenticRealNameToPatient(Long ucPatientId, PatientProfileCommonVO profileCommonVO) {
        if (!profileCommonVO.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())) {
            // 处理就诊人  就诊人一定完善了基本信息
            return Boolean.TRUE;
        }

        if (ObjectUtil.isNull(ucPatientId)) {
            return Boolean.FALSE;
        }
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isEmpty(patientVO)) {
            return Boolean.FALSE;
        }
        // 完善信息 or 实名认证
        if (ObjectUtil.equals(YesNoEnum.YES.getValue(), patientVO.getInformationStatus()) || ObjectUtil.equals(PatientStatusEnum.YES.getValue(), patientVO.getStatus())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private static ImproveInformationRequest buildImproveInformation(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO, PatientProfileCommonVO profileCommonVO) {
        ImproveInformationRequest improveInformationRequest = new ImproveInformationRequest();
        improveInformationRequest.setName(revisitRemindInfoAndPatientInfoDTO.getPatientName());
        improveInformationRequest.setGender(revisitRemindInfoAndPatientInfoDTO.getPatientGender());
        improveInformationRequest.setUcPatientId(revisitRemindInfoAndPatientInfoDTO.getUcPatientId());
        improveInformationRequest.setAge(revisitRemindInfoAndPatientInfoDTO.getPatientAge());
        improveInformationRequest.setPatientProfileCommonVO(profileCommonVO);
        return improveInformationRequest;
    }

    private ReservedConfirmRequest buildReservedConfirmRequest(CureReserveDTO cureReserveDTO, RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        ReservedConfirmRequest request = new ReservedConfirmRequest();

        // 处理就诊人 赋值
        request.setPatientProfileId(revisitRemindInfoAndPatientInfoDTO.getPatientProfileId());
        request.setUcPatientId(revisitRemindInfoAndPatientInfoDTO.getUcPatientId());

        request.setModifyReserveDateFlag(1);
        request.setReserveId(cureReserveDTO.getCureReserveId());
        request.setConfirmed(revisitRemindInfoAndPatientInfoDTO.getConfirmed());
        request.setReserveEntry(ReserveEntryEnum.RESERVE_ENTRY_UPDATE_TO_CONFIRM.getValue());
        request.setPatientName(revisitRemindInfoAndPatientInfoDTO.getPatientName());
        request.setPatientAge(revisitRemindInfoAndPatientInfoDTO.getPatientAge());
        request.setPatientGender(revisitRemindInfoAndPatientInfoDTO.getPatientGender());
        request.setIsCancel(Boolean.FALSE);
        if (!revisitRemindInfoAndPatientInfoDTO.getConfirmed() || ObjectUtil.notEqual(cureReserveDTO.getRevisitType(), revisitRemindInfoAndPatientInfoDTO.getRevisitType())
                || ObjectUtil.notEqual(cureReserveDTO.getReserveDate(), revisitRemindInfoAndPatientInfoDTO.getReserveDate())
                || ObjectUtil.notEqual(cureReserveDTO.getReserveDateDetail(), revisitRemindInfoAndPatientInfoDTO.getReserveDateDetail())) {
            // 说明修改过了(无需复诊也算修改)，同步表数据
            request.setEventTraceFlag(Boolean.TRUE);
            request.setSource(CURE_PATIENT_UPDATE_SOURCE);
            request.setReserveEntry(ReserveEntryEnum.RESERVE_ENTRY_UPDATE_PRESCRIPTION.getValue());
            if (revisitRemindInfoAndPatientInfoDTO.getNotNeedReserve()) {
                // 无需复诊
                request.setIsCancel(Boolean.TRUE);
            } else  {
                // 修改复诊日期
                request.setIsCancel(Boolean.FALSE);
                request.setRevisitType(revisitRemindInfoAndPatientInfoDTO.getRevisitType());
                request.setReserveDate(revisitRemindInfoAndPatientInfoDTO.getReserveDate());
                request.setReserveDateDetail(revisitRemindInfoAndPatientInfoDTO.getReserveDateDetail());
            }
        }
        return request;
    }
}
