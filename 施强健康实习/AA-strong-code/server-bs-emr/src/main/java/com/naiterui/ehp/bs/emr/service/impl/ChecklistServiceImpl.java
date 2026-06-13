package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.checklist.SendChecklistDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.utils.*;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.followup.model.request.BindFollowUpAssociationRequest;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupMemberInfoVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.emr.dto.*;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.*;
import com.naiterui.ehp.bs.emr.enums.ChecklistTypeEnum;
import com.naiterui.ehp.bs.emr.enums.PhrTypeEnum;
import com.naiterui.ehp.bs.emr.enums.UploadEnum;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.emr.manage.DataCompleteManage;
import com.naiterui.ehp.bs.emr.mapper.ChecklistClinicalDetailMapper;
import com.naiterui.ehp.bs.emr.mapper.ChecklistMapper;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.remote.FileFeignClient;
import com.naiterui.ehp.bs.emr.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.service.*;
import com.naiterui.ehp.bs.emr.utils.FileNameUtils;
import com.naiterui.ehp.bs.emr.vo.checklist.*;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OfflinePrescriptionSimpleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 检查单主表 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
public class ChecklistServiceImpl extends ServiceImpl<ChecklistMapper, Checklist> implements IChecklistService {

    private static final String HTTP = "http";
    // 按照file服务的命名规则
    private static final String CHECK_LIST_IMG = "chat/user/%s/checklist/%s";

    @Resource
    private ChecklistMapper checklistMapper;

    @Resource
    private IPhrFileService phrFileService;

    @Resource
    private IChecklistItemValueService checklistItemValueService;

    @Resource
    private IChecklistClinicalDetailService checklistClinicalDetailService;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private ChecklistClinicalDetailMapper checklistClinicalDetailMapper;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private PatientFacade patientFacade;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private ILogService logService;

    @Resource
    private DataCompleteManage dataCompleteManage;

    @Resource
    FileFeignClient fileFeignClient;

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    private static final String key = "a";

    @Value("${file.pre.fix}")
    private String filePrefix;

    @Value("${rocketmq.doctor_assistant.topic.topId_doctor_assistant_work_order}")
    private String workOrderTopic;

    @Override
    public ChecklistVO checklistItemInit(Long checklistId) {
        //显示所有检查表单
        ChecklistVO checklistVO = checklistDetail(checklistId, true);
        return checklistVO;
    }

    /**
     * 检查单批量新增
     *
     * @param checklistDTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checklistItemFill(ChecklistDTO checklistDTO) throws BusinessException {
        //无值返回
        if (Objects.isNull(checklistDTO)) {
            return;
        }
        //获取编辑人姓名
        Long userId = UserUtil.getUserId();
        LambdaQueryWrapper<DaDoctorAssistant> eq = Wrappers.
                <DaDoctorAssistant>lambdaQuery().eq(DaDoctorAssistant::getUcUserId, userId)
                .eq(DaDoctorAssistant::getAccountStatus, 1);
        DaDoctorAssistant one = daDoctorAssistantService.getOne(eq);

        //检查单推送id
        Long checklistDTOId = checklistDTO.getId();
        if (Objects.isNull(checklistDTOId)) {
            throw new BusinessException(-1, "检查单推送id不得为null");
        }
        //更新原有答案为失效
        Wrapper<ChecklistItemValue> checklistItemValueWrapper =
                Wrappers.<ChecklistItemValue>lambdaUpdate().set(ChecklistItemValue::getDeleteFlag, 1).
                        eq(ChecklistItemValue::getChecklistId, checklistDTOId)
                        .eq(ChecklistItemValue::getDeleteFlag, 0);
        checklistItemValueService.update(checklistItemValueWrapper);
        //插入新数据
        List<ChecklistItemValue> valueList = new ArrayList<>();
        List<ChecklistDetailDTO> checklistList = checklistDTO.getChecklistList();
        for (ChecklistDetailDTO checklistDetailDTO : checklistList) {
            List<ChecklistItemDTO> items = checklistDetailDTO.getItems();
            for (ChecklistItemDTO item : items) {
                //设置指标单位和值
                //设置类别和值
                ChecklistItemValue checklistItemValue = new ChecklistItemValue();
                checklistItemValue.setChecklistId(checklistDTOId);
                checklistItemValue.setChecklistType(checklistDetailDTO.getChecklistType());
                checklistItemValue.setItemValue(item.getValueDetail());
                checklistItemValue.setItemId(item.getItemId());
                checklistItemValue.setItemSort(item.getValueSort());
                checklistItemValue.setDeleteFlag(false);
                valueList.add(checklistItemValue);
            }

        }
        //批量插入答案表数据
        checklistItemValueService.saveBatch(valueList);
        //更新主表数据更新人和更新时间
        LambdaUpdateWrapper<Checklist> lambdaUpdateWrapper = Wrappers.<Checklist>lambdaUpdate().
                set(Checklist::getChecklistStatus, UploadEnum.ENTER.getCode()).
                set(Checklist::getEditTime, new Date()).
                set(Checklist::getEditName, one.getRealName()).
                eq(Checklist::getId, checklistDTOId);
        this.update(lambdaUpdateWrapper);

        //医助检查表单日志
        Checklist checklist = this.getById(checklistDTOId);
        try {
            logService.pushChecklistLog(checklist, one, HealthLogConstant.ACTION_INPUT + HealthLogConstant.CONTENT_CHECKLIST, HealthArchivesActionTypeEnum.ENTERING.getActionType());
        } catch (Exception e) {
            log.info("医助端检查表单录入日志保存失败:{}", checklist, e);
        }
    }

    @Override
    public List<ChecklistVO> checklistByRecommendNo(String recommendNo, Integer limit) {
        Wrapper<Checklist> checklistWrapper = Wrappers.<Checklist>lambdaQuery().
                eq(Checklist::getSerialNumber, recommendNo).
                eq(Checklist::getDeleteFlag, 0).orderByDesc(Checklist::getUploadTime);
        List<Checklist> list = list(checklistWrapper);
        List<ChecklistVO> checklistVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return checklistVOS;
        }
        //组装数据
        for (Checklist checklist : list) {
            ChecklistVO checklistVO = new ChecklistVO();
            List<String> banner = this.banner(checklist.getId(), limit);
            //返回轮播图及上传时间
            checklistVO.setUrls(banner);
            if (UploadEnum.NOT_UPLOAD.getCode().equals(checklist.getChecklistStatus())) {
                continue;
            }
            checklistVO.setUploadTime(DateUtil.formatDate(checklist.getUploadTime(), DateUtil.DATE_TIME_FORMAT));
            checklistVO.setId(checklist.getId());
            checklistVO.setQuestions(Lists.newArrayList());
            checklistVOS.add(checklistVO);
        }
        return checklistVOS;
    }

    @Override
    public PageResult<ChecklistListVO> checklistList(ChecklistListDTO checklistListDTO) throws BusinessException {
        if (checklistListDTO.getPageIndex() == null || checklistListDTO.getPageSize() == null) {
            throw new BusinessException(-1, "分页参数不得为空");
        }

        // 处理就诊人 搜索
        List<Long> patientProfileIds = patientProfileHandler.getSearchPatientProfileIds(checklistListDTO.getPatientProfileSearchKey(), null, null, checklistListDTO.getPatientId());
        checklistListDTO.setPatientProfileIds(patientProfileIds);
        if (StrUtil.isNotEmpty(checklistListDTO.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
            // 搜索不到就诊人  直接返回
            log.info("搜索不到就诊人  直接返回 patientProfileSearchKey={}", checklistListDTO.getPatientProfileSearchKey());
            return new PageResult<>();
        }


        //时间入参处理
        handleTime(checklistListDTO);
        PageHelper.startPage(checklistListDTO.getPageIndex(), checklistListDTO.getPageSize());
        List<ChecklistListVO> list = checklistMapper.getChecklistListVO(checklistListDTO);
        //枚举处理
        if (CollectionUtils.isNotEmpty(list)) {
            for (ChecklistListVO checklistListVO : list) {
                checklistListVO.setFormStatusString(UploadEnum.getDescriptionByValue(checklistListVO.getFormStatus()));
                if (!UploadEnum.ENTER.getCode().equals(checklistListVO.getFormStatus())) {
                    checklistListVO.setEditTime(null);
                }
            }
        }
        PageInfo<ChecklistListVO> pageInfo = new PageInfo<>(list);

        // 处理就诊人  列表
        List<Long> ucPatientIds = list.stream().map(ChecklistListVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);
        list.forEach(s -> s.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(list, (int) pageInfo.getTotal(), checklistListDTO.getPageSize(), checklistListDTO.getPageIndex());
    }

    @Override
    public Long checklistSend(SendChecklistDTO dto) {
        // 保存主表
        Checklist checklist = new Checklist();
        checklist.setDeleteFlag(false);
        checklist.setChecklistStatus(UploadEnum.NOT_UPLOAD.getCode());
        checklist.setCreatedBy(dto.getUcDoctorId());
        checklist.setSource(dto.getChecklistSource());
        checklist.setPatientId(dto.getPatientId());
        checklist.setPatientName(dto.getPatientName());
        checklist.setUcPatientId(dto.getUcPatientId());
        checklist.setDoctorId(dto.getDoctorId());
        checklist.setUcDoctorId(dto.getUcDoctorId());
        this.save(checklist);

        // 保存关联表
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        checklistClinicalDetail.setChecklistId(checklist.getId());
        checklistClinicalDetail.setDaPlanId(dto.getFuPlanRelationId());
        checklistClinicalDetailService.save(checklistClinicalDetail);

        //发送自定义消息
        sendMessageWithGroupId(checklist.getId(), dto.getGroupId(), Lists.newArrayList(), UserTypeEnum.DOCTOR,
                MsgTypeEnum.CHECKLIST_UPLOAD, new Date(), dto.getFrom());

        // 推送公众号模板消息
        pushToWechatOfficialAccount(dto.getDoctorName(), dto.getGroupId(), checklist);
        return checklist.getId();
    }

    private void pushToWechatOfficialAccount(String doctorName, String groupId, Checklist checklist) {
        //推送患者端模板消息公众号 第一个参数写死2 是 java 方式，第二个参数模板id
        Map<String, Object> map = new HashMap<>();
        map.put("doctorName", doctorName);
        map.put("checklistId", checklist.getId());
        map.put("patientId", checklist.getPatientId());
        map.put("groupId",groupId);
        log.info("推送公众号模板消息参数:{}",map);
        try {
            log.info("推送公众号消息开始：");
            patientFeignClient.patientPush(2, 19, JSON.toJSONString(map));
            log.info("推送公众号消息开始：");
        } catch (Exception e) {
            log.error("推送小程序模板消息失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendChecklistMessage(String serialNumber, Long groupId, String ucDoctorName, String ucPatientName, Long
            ucPatientId, Long ucDoctorId) {
        //根据处方Id获取活动名称 处方戳，随访消息等
        Checklist checklist = new Checklist();
        checklist.setDeleteFlag(false);
        checklist.setChecklistStatus(UploadEnum.NOT_UPLOAD.getCode());
        checklist.setCreatedBy(UserUtil.getUserId());
        checklist.setSerialNumber(serialNumber);
        //通过处方笺获取活动相关信息
        ActivityRecord presActivityRelation = new ActivityRecord();
        checklist.setSource(ChecklistSourceEnum.DOCTOR_ASSISTANT_SOURCE.getCode());
        if (!StringUtils.isEmpty(serialNumber)) {
            presActivityRelation = recommendFeignClient.getPresActivityRelation(serialNumber);
            log.info("处方笺相关活动信息:{}", presActivityRelation);
            //查询线下处方
            OfflinePrescriptionSimpleVO recommendBySerialNumber = recommendFeignClient.getRecommendBySerialNumber(serialNumber);
            if (recommendBySerialNumber != null) {
                checklist.setSource(ChecklistSourceEnum.CASE_HISTORY_SOURCE.getCode());
                checklist.setCaseId(recommendBySerialNumber.getOfflineCaseId());
            }
        }
        if (presActivityRelation.getActivityTemplateId() != null) {
            checklist.setRecommendId(presActivityRelation.getRecommendId());
            checklist.setRecommendType(presActivityRelation.getActivityType());
        }
        //获取旧患者id
        Long patientId = ucUserFacade.ucId2Patient(ucPatientId).getData().get(0).getPatientId();
        //获取医生Id
        UcUserIdDTO ucUserIdDTO = new UcUserIdDTO();
        ucUserIdDTO.setUcDoctorId(ucDoctorId);
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(ucUserIdDTO);
        log.info("旧患者id:{}", patientId);
        checklist.setPatientId(patientId);
        checklist.setPatientName(ucPatientName);
        checklist.setUcPatientId(ucPatientId);
        Long doctorId = Optional.ofNullable(doctorFacade.selectByUcUserId(ucDoctorId).getData())
                .map(DoctorVO::getId)
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("该医生不存在"));
        log.info("检查单医生：{}", doctorId);
        checklist.setDoctorId(doctorId);
        checklist.setUcDoctorId(ucDoctorId);

        // 添加就诊人ID
        checklist.setPatientProfileId(patientProfileHandler.getPatientProfileIdSortDefault(ucDoctorId, patientId, ucPatientId));

        this.save(checklist);
        //插入活动及计划相关消息
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        checklistClinicalDetail.setChecklistId(checklist.getId());
        Long daPlanId = null;
        if (presActivityRelation.getActivityTemplateId() != null) {
            checklistClinicalDetail.setActivityId(presActivityRelation.getActivityTemplateId());
            checklistClinicalDetail.setActivityName(presActivityRelation.getActivityTemplateName());
            checklistClinicalDetail.setActivityType(presActivityRelation.getActivityType());

            daPlanId = presActivityRelation.getDaPlanId();
        }
        //获取随访计划Id.如果活动中不存在则去随访服务获取
        if (daPlanId == null) {
            if (!StringUtils.isEmpty(serialNumber)) {
                CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(serialNumber);
                if (commonResponse.isSuccess() && commonResponse.getData() != null) {
                    daPlanId = commonResponse.getData().getId();
                }
            }
        }
        checklistClinicalDetail.setDaPlanId(daPlanId);
        checklistClinicalDetailService.save(checklistClinicalDetail);
        //发送自定义消息到医生端及患者端,2是患者发送
        Date date = new Date();
        sendMessageWithGroupId(checklist.getId(), groupId.toString(), Lists.newArrayList(), UserTypeEnum.DOCTOR_ASSISTANT, MsgTypeEnum.CHECKLIST_UPLOAD, date, UserUtil.getUserId().toString());
        //获取医生名字
        //推送患者端模板消息公众号 第一个参数写死2 是 java 方式，第二个参数模板id
        Map<String, Object> map = new HashMap<>();
        map.put("doctorName", ucDoctorName);
        map.put("checklistId", checklist.getId());
        map.put("patientId", checklist.getPatientId());
        map.put("groupId", groupId);
        log.info("推送公众号模板消息参数:{}", map);
        try {
            patientFeignClient.patientPush(2, 19, JSON.toJSONString(map));
        } catch (Exception e) {
            log.error("推送小程序模板消息失败");
        }

        if (serialNumber != null && Objects.nonNull(presActivityRelation)) {
            DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.SCALE_TO_COMPLETED)
                    .alternateField(serialNumber)
                    .ucPatientId(ucPatientId)
                    .doctorPatientGroupId(groupId.toString())
                    .doctorId(businessUserIdVOResult.getData().getDoctorId())
                    .businessId("*" + checklist.getId()).build();
            try {
                mqMessageHandler.sendDelyMsg(workOrderTopic, "tagId_scale_to_completed", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                log.info("检查单待填写，提醒健管进行人工回访{}", workOrderMqMsg);
            } catch (Exception e) {
                log.info("检查单待填写，提醒健管进行人工回访发送消息失败 {}", workOrderMqMsg);
            }

            if (AccountTypeEnum.isDoctorAssistant(UserUtil.getRole())) {
                BindFollowUpAssociationRequest follow =  new BindFollowUpAssociationRequest();
                follow.setDoctorId(doctorId);
                follow.setPatientId(patientId);
                FollowupContentInfo followupContentInfo = new FollowupContentInfo();
                followupContentInfo.setBusinessType(4);
                followupContentInfo.setBusinessId(checklist.getId());
                followupContentInfo.setBusinessName("检查检验单");
                followupContentInfo.setCommitFlag(YesNoEnum.NO.getValue());
                follow.setFollowupContentInfo(followupContentInfo);

                CommonResponse<Long> response = followupServiceApi.bindFollowUpAssociation(follow);
                if (response.isSuccess() && response.getData() != null) {
                    // 如果绑定成功 则更新随访类型和子随访ID
                    log.info("绑定子随访成功, 开始更新, checklist={}, 子随访ID={}", checklist.getId(), response.getData());
                    checklist.setSource(6);
                    this.updateById(checklist);
                    checklistClinicalDetail.setDaPlanId(response.getData());
                    checklistClinicalDetail.setChangedAt(new Date());
                    checklistClinicalDetailService.updateById(checklistClinicalDetail);
                }
            }

        }
        return checklist.getId();
    }

    /**
     * 保存检查单相关信息
     */
    private Checklist saveChecklist(String serialNumber, String ucPatientName, Long ucPatientId, Long ucDoctorId) {
        //根据处方Id获取活动名称 处方戳，随访消息等
        Checklist checklist = new Checklist();
        checklist.setDeleteFlag(false);
        checklist.setChecklistStatus(UploadEnum.NOT_UPLOAD.getCode());
        checklist.setSerialNumber(serialNumber);
        //通过处方笺获取活动相关信息
        ActivityRecord presActivityRelation = new ActivityRecord();
        checklist.setSource(ChecklistSourceEnum.DOCTOR_ASSISTANT_SOURCE.getCode());
        if (!StringUtils.isEmpty(serialNumber)) {
            presActivityRelation = recommendFeignClient.getPresActivityRelation(serialNumber);
            log.info("处方笺相关活动信息:{}", presActivityRelation);
            //查询线下处方
            OfflinePrescriptionSimpleVO recommendBySerialNumber = recommendFeignClient.getRecommendBySerialNumber(serialNumber);
            if (recommendBySerialNumber != null) {
                checklist.setSource(ChecklistSourceEnum.CASE_HISTORY_SOURCE.getCode());
                checklist.setCaseId(recommendBySerialNumber.getOfflineCaseId());
            }
        }
        if (presActivityRelation.getActivityTemplateId() != null) {
            checklist.setRecommendId(presActivityRelation.getRecommendId());
            checklist.setRecommendType(presActivityRelation.getActivityType());
        }
        //获取旧患者id
        Long patientId = ucUserFacade.ucId2Patient(ucPatientId).getData().get(0).getPatientId();
        log.info("旧患者id:{}", patientId);
        checklist.setPatientId(patientId);
        checklist.setPatientName(ucPatientName);
        checklist.setUcPatientId(ucPatientId);
        Long doctorId = Optional.ofNullable(doctorFacade.selectByUcUserId(ucDoctorId).getData())
                .map(DoctorVO::getId)
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("该医生不存在"));
        log.info("检查单医生：{}", doctorId);
        checklist.setDoctorId(doctorId);
        checklist.setUcDoctorId(ucDoctorId);
        this.save(checklist);

        //插入活动及计划相关消息
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        checklistClinicalDetail.setChecklistId(checklist.getId());
        Long daPlanId = null;
        if (presActivityRelation.getActivityTemplateId() != null) {
            checklistClinicalDetail.setActivityId(presActivityRelation.getActivityTemplateId());
            checklistClinicalDetail.setActivityName(presActivityRelation.getActivityTemplateName());
            checklistClinicalDetail.setActivityType(presActivityRelation.getActivityType());
            daPlanId = presActivityRelation.getDaPlanId();
        }
        //获取随访计划Id.如果活动中不存在则去随访服务获取
        if (daPlanId == null) {
            if (!StringUtils.isEmpty(serialNumber)) {
                CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(serialNumber);
                if (commonResponse.isSuccess() && commonResponse.getData() != null) {
                    daPlanId = commonResponse.getData().getId();
                }
            }
        }
        checklistClinicalDetail.setDaPlanId(daPlanId);
        checklistClinicalDetailService.save(checklistClinicalDetail);
        return checklist;
    }

    /**
     * 推送患者公众号
     */
    private void pushPatientOfficialAccount(Long groupId, String ucDoctorName, Checklist checklist) {
        //推送患者端模板消息公众号 第一个参数写死2 是 java 方式，第二个参数模板id
        Map<String, Object> map = new HashMap<>();
        map.put("doctorName", ucDoctorName);
        map.put("checklistId", checklist.getId());
        map.put("patientId", checklist.getPatientId());
        map.put("groupId", groupId);
        log.info("推送公众号模板消息参数:{}", map);
        try {
            patientFeignClient.patientPush(2, 19, JSON.toJSONString(map));
        } catch (Exception e) {
            log.error("推送小程序模板消息失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendChecklistMessageByAdmin(String serialNumber, Long groupId, String ucDoctorName, String ucPatientName, Long ucPatientId, Long ucDoctorId) {
        //保存检查单相关信息
        Checklist checklist = this.saveChecklist(serialNumber, ucPatientName, ucPatientId, ucDoctorId);

        //发送自定义消息到医生端及患者端,2是患者发送
        Date date = new Date();
        this.sendChecklistMessageWithGroupIdByAdmin(checklist.getId(), groupId, Lists.newArrayList(), date);

        return checklist.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onlineUploadChecklistFile(Long checklistId, String urls, Integer type, Long groupId, Integer groupType) throws BusinessException {
        //更新文件表
        if (StringUtils.isEmpty(urls)) {
            return;
        }
        String[] list = urls.split(",");
        List<PatientDisease.FileVO> fileVOList = new ArrayList<>();
        for (String url : list) {
            PatientDisease.FileVO fileVO = new PatientDisease.FileVO();
            fileVO.setFilePath(url);
            fileVO.setFileName(FileUtil.getDefaultName(url));
            fileVOList.add(fileVO);
        }

        ChecklistRemindUploadParam checklistRemindUploadParam = ChecklistRemindUploadParam.builder()
                .checklistId(checklistId)
                .groupId(groupId)
                .groupType(groupType)
                .urlList(fileVOList)
                .build();
        log.info("更新检查单文件参数：{}", checklistRemindUploadParam);
        this.checklistRemindAfterUpload(checklistRemindUploadParam);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checklistRemindAfterUpload(ChecklistRemindUploadParam checklistRemindUploadParam) {
        //检查单主表
        Long checklistId = checklistRemindUploadParam.getChecklistId();
        Long groupId = checklistRemindUploadParam.getGroupId();
        Integer groupType = checklistRemindUploadParam.getGroupType();
        Checklist checklist = checklistMapper.selectById(checklistId);
        if (groupId == null) {
            // 没有群组ID时只有患者端的临观和医生随访详情入口，卡片消息发送到医患群即可   通过checklist里面的医患ID查询群组ID
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(checklist.getUcDoctorId(), checklist.getUcPatientId());
            log.info("上传检查单群组ID为空, 调用IM查询医患群组ID, ucDoctorId={}, ucPatientId={}, response={}", checklist.getUcDoctorId(), checklist.getUcPatientId(), response);
            AssertUtils.notTrue(!response.isSuccess() || StrUtil.isEmpty(response.getData()), "上传检查单查询群组ID失败, checklistRemindUploadParam=" + checklistRemindUploadParam);
            groupId = Long.valueOf(response.getData());
            groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
        }
        List<String> list = checklistRemindUploadParam.getUrlList().stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList());
        if (checklist.getChecklistStatus().equals(UploadEnum.NOT_ENTER.getCode()) || checklist.getChecklistStatus().equals(UploadEnum.ENTER.getCode())) {
            throw new BusinessException(-1, "图片已上传");
        }

        //更新文件表
        if (CollUtil.isEmpty(checklistRemindUploadParam.getUrlList())) {
            return;
        }
        List<PhrFile> phrFiles = this.getPhrFileListByFileVO(checklistRemindUploadParam.getUrlList(), filePrefix, checklistId);
        phrFileService.saveBatch(phrFiles);

        //更新检查单状态
        Date date = new Date();
        Checklist checklistUpdate = new Checklist();
        checklistUpdate.setId(checklist.getId());
        checklistUpdate.setChecklistStatus(UploadEnum.NOT_ENTER.getCode());
        checklistUpdate.setUploadTime(date);
        checklistUpdate.setChangedAt(date);
        checklistMapper.updateById(checklistUpdate);

        try {
            // 数据完善度统计
            dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.CHECK_LIAT_COMPLETE, checklist.getUcPatientId(), checklist.getCreatedBy(), Collections.singletonList(checklist), null);
        } catch (Exception e) {
            log.info("数据完善度统计失败(检查单上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}", checklist.getUcPatientId(), checklist.getCreatedBy(), checklist);
        }

        if (Objects.equals(ChecklistSourceEnum.ASSISTANT_SOURCE.getCode(), checklist.getSource())) {
            //BD发送的检查单上传邀请消息
            CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(checklist.getUcPatientId(), checklist.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            String gId = Optional.ofNullable(response).map(CommonResponse::getData).map(PatientGroupChatIdDTO::getGroupId).orElse(null);
            assert response != null;
            if (response.isSuccess() && Objects.nonNull(gId)) {
                groupId = Long.valueOf(gId);
                groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
            }
        }
        //发送自定义消息
        this.sendMessageWithGroupId(checklist.getId(), groupId, list, UserTypeEnum.PATIENT, MsgTypeEnum.CHECKLIST_DETAIL, date, groupType);

        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.SCALE_TO_COMPLETED)
                .ucPatientId(checklist.getUcPatientId())
                .doctorPatientGroupId(groupId.toString())
                .businessId("*" + checklistId).build();
        try {
            mqMessageHandler.sendDelyMsg(workOrderTopic, "tagId_work_order_expire",
                    0, workOrderMqMsg);
            log.info("处方患者24h已经提交随访量表，处理工单作废{}", workOrderMqMsg);
        } catch (Exception e) {
            log.info("上传检查单文件发送mq 失败{}", e);
        }


        ChecklistClinicalDetail checklistClinicalDetail = checklistClinicalDetailService.getOne(Wrappers.<ChecklistClinicalDetail>lambdaQuery().
                eq(ChecklistClinicalDetail::getChecklistId, checklistId));
        // 全病程5.3  关联随访ID取子表id，发送时就已经关联了
//        //获取随访计划Id.如果活动中不存在则去随访服务获取
//        if (checklist.getSerialNumber() != null) {
//            CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(checklist.getSerialNumber());
//            if (commonResponse.isSuccess() && commonResponse.getData() != null) {
//                checklistClinicalDetail.setDaPlanId(commonResponse.getData().getId());
//            }
//        }
        if (Objects.nonNull(checklistClinicalDetail)) {
            checklistClinicalDetail.setChangedAt(null);
            checklistClinicalDetailService.updateById(checklistClinicalDetail);
        }

        //检查表单日志
        checklist = this.getById(checklist.getId());
        try {
            ChecklistClinicalDTO checklistClinicalDTO = new ChecklistClinicalDTO();
            List<String> urlNoPreList = phrFiles.stream().map(PhrFile::getFileUrl).collect(Collectors.toList());
            checklistClinicalDTO.setChecklistUrls(urlNoPreList);
            logService.pushChecklistLog(checklistClinicalDTO, checklist);
        } catch (Exception e) {
            log.error("上传检查单日志失败:{}", checklist, e);
        }

        // 处理更新随访子表
        try {
            handleRelatedFollowupInfo(checklist, checklistClinicalDetail);
        } catch (Exception e) {
            log.error("处理更新随访子表异常, checklistId={}", checklist.getId());
        }
    }

    private void handleRelatedFollowupInfo(Checklist checklist, ChecklistClinicalDetail checklistClinicalDetail) {
        // 来源：1-医助推送 2-病历(处方) 3-BD推送 4-医生推送 5-系统推送 6-平台随访 7-临观随访 8-医生随访
        if (checklist.getSource() > 5 && checklist.getSource() < 9 && checklistClinicalDetail.getDaPlanId() > 0) {
            log.info("开始处理检查单关联随访, checklistId={}, checklistSource={}, fuPlanRelationId={}", checklist.getId(), checklist.getSource(), checklistClinicalDetail.getDaPlanId());

            FollowupContentInfo contentInfo = new FollowupContentInfo()
                    // 设置类型为量表 4
                    .setBusinessType(4).setBusinessName("检查检验单").setBusinessId(checklist.getId())
                    // 根据url获取回答后的url
                    .setCommitFlag(YesNoEnum.YES.getValue()).setCommitTime(new Date()).setResult(checklist.getId().toString())
                    .setCommitAccountType(UserUtil.getRole()).setCommitUserId(UserUtil.getUserId());
            UpdateFollowupResultDTO dto = new UpdateFollowupResultDTO()
                    // 此接口只处理平台随访的量表
                    .setFollowupType(getFollowupTypeBySource(checklist.getSource()))
                    .setFuPlanRelationId(checklistClinicalDetail.getDaPlanId())
                    .setFollowupContentInfo(contentInfo);
            CommonResponse<Void> response = followupServiceApi.updateAllFollowUpResult(dto);
            log.info("处理量表关联随访结果, checklistId={}, result={}", checklist.getId(), response);
            return;
        }
        log.info("没有关联到随访, 不需要处理关联随访关系, checklistId={}, checklistSource={}, fuPlanRelationId={}", checklist.getId(), checklist.getSource(), checklistClinicalDetail.getDaPlanId());
    }

    private Integer getFollowupTypeBySource(Integer source) {
        // source: 6-平台随访 7-临观随访 8-医生随访    followupType: 0-医生随访  1-临观随访 2-平台随访
        switch (source) {
            case 7:
                return 1;
            case 8:
                return 0;
            default:
                return 2;
        }
    }

    public List<PhrFile> getPhrFileListByFileVO(List<PatientDisease.FileVO> fileVOList, String filePrefix, Long checklistId) {
        fileVOList = Optional.ofNullable(fileVOList).orElse(new ArrayList<>());
        List<PhrFile> phrFiles = new ArrayList<>();
        for (PatientDisease.FileVO fileVO : fileVOList) {
            PhrFile phrFile = new PhrFile();
            String filePath = Optional.ofNullable(fileVO.getFilePath()).map(x -> x.replace(filePrefix, ""))
                    .orElse(null);
            phrFile.setFileUrl(filePath);
            phrFile.setRemark(fileVO.getFileName());
            phrFile.setBusinessType(PhrTypeEnum.pic.getCode());
            phrFile.setBusinessId(checklistId);
            phrFiles.add(phrFile);
        }
        return phrFiles;
    }

    @Override
    public List<String> banner(Long checklistId, Integer limit) {
        Wrapper<PhrFile> eq = Wrappers.<PhrFile>lambdaQuery().eq(PhrFile::getBusinessId, checklistId).
                eq(PhrFile::getBusinessType, PhrTypeEnum.pic.getCode());
        List<PhrFile> list = phrFileService.list(eq);
        List<String> urls = new ArrayList<>(10);
        //拼接域名
        if (CollectionUtils.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                urls.add(filePrefix + list.get(i).getFileUrl());
                // 限制前三张图片
                if (limit != null && i >= limit - 1) {
                    break;
                }
            }
        }
        return urls;
    }

    /**
     * 检查单文件信息
     */
    private List<PhrFile> checklistFile(Long checklistId, Integer limit) {
        Wrapper<PhrFile> eq = Wrappers.<PhrFile>lambdaQuery().eq(PhrFile::getBusinessId, checklistId).
                eq(PhrFile::getBusinessType, PhrTypeEnum.pic.getCode());
        List<PhrFile> phrFileList = phrFileService.list(eq);
        //拼接域名
        if (CollectionUtils.isNotEmpty(phrFileList)) {
            for (PhrFile phrFile : phrFileList) {
                phrFile.setFileUrl(filePrefix + phrFile.getFileUrl());
            }
        }
        return Objects.nonNull(limit) && phrFileList.size() > limit ? phrFileList.subList(0, limit) : phrFileList;
    }

    @Override
    public ChecklistVO checklistDetail(Long checklistId, Boolean flag) {
        ChecklistVO checklistVO = new ChecklistVO();
        checklistVO.setId(checklistId);
        checklistVO.setQuestions(Lists.newArrayList());
        //获取检查单图片
        List<String> banner = this.banner(checklistId, null);
        checklistVO.setUrls(banner);

        //设置检查单图片信息
        List<PhrFile> phrFileList = this.checklistFile(checklistId, null);
        checklistVO.setUrlFileList(FileNameUtils.getUrlFileListByPhrFileList(phrFileList));

        Set<Integer> set;
        //获取全部或有录入的检查单类别
        if (flag) {
            set = checklistMapper.selectAllType();
        } else {
            set = checklistMapper.getChecklistId(checklistId);
        }
        Checklist checklist = checklistMapper.selectById(checklistId);
        if (!Objects.isNull(checklist)) {
            if (checklist.getUploadTime() != null) {
                checklistVO.setUploadTime(DateUtil.formatDate(checklist.getUploadTime(), DateUtil.DATE_TIME));
            }
            if (checklist.getCreatedAt() != null) {
                checklistVO.setSendTime(DateUtil.formatDate(checklist.getCreatedAt(), DateUtil.DATE_TIME));
            }
            if (checklist.getEditTime() != null) {
                checklistVO.setEditTime(DateUtil.formatDate(checklist.getEditTime(), DateUtil.DATE_TIME));
            }
            checklistVO.setChecklistStatus(checklist.getChecklistStatus());
            if (CollectionUtils.isEmpty(set)) {
                return checklistVO;
            }
        } else {
            return checklistVO;
        }
        //获取有值检查单
        List<ChecklistDetailVO> checklistItemInit = checklistMapper.checklistItemInit(set);
        //获取检查单的值
        LambdaQueryWrapper<ChecklistItemValue> valueLambdaQueryWrapper = Wrappers.<ChecklistItemValue>lambdaQuery().
                eq(ChecklistItemValue::getChecklistId, checklistId)
                .eq(ChecklistItemValue::getDeleteFlag, 0);
        List<ChecklistItemValue> checklistItemValues = checklistItemValueService.list(valueLambdaQueryWrapper);
        //增加a字符串值作为key，避免重复
        Map<String, ChecklistItemValue> collect = checklistItemValues.stream().collect(Collectors.toMap(e ->
                e.getChecklistType() + key + e.getItemId(), Function.identity()));
        //双重循环 设置值 及下标
        for (ChecklistDetailVO checklistDetailVO : checklistItemInit) {
            List<ChecklistItemVO> items = checklistDetailVO.getItems();
            for (ChecklistItemVO item : items) {
                String mapKey = checklistDetailVO.getChecklistType() + key + item.getItemId();
                if (collect.get(mapKey) != null) {
                    ChecklistItemValue checklistItemValue = collect.get(mapKey);
                    item.setValueSort(checklistItemValue.getItemSort());
                    item.setValueDetail(checklistItemValue.getItemValue());
                    if (!StringUtils.isEmpty(checklistItemValue.getItemValue())) {
                        item.setValueDetailUnit(checklistItemValue.getItemValue() + item.getItemUnit());
                    }

                }
            }
            //设置检查单名称
            checklistDetailVO.setChecklistName(ChecklistTypeEnum.getDescriptionByValue(checklistDetailVO.getChecklistType()));
        }
        checklistVO.setQuestions(checklistItemInit);

        //获取随访计划id
        Wrapper<ChecklistClinicalDetail> eq = Wrappers.<ChecklistClinicalDetail>lambdaQuery().eq(ChecklistClinicalDetail::getChecklistId, checklistId);
        ChecklistClinicalDetail checklistClinicalDetail = checklistClinicalDetailService.getOne(eq);
        if (checklistClinicalDetail != null) {
            checklistVO.setAdPlanId(checklistClinicalDetail.getDaPlanId());
        }
        if (Objects.nonNull(checklist) && UploadEnum.NOT_UPLOAD.getCode().equals(checklist.getChecklistStatus())) {
            checklistVO.setUploadTime(null);
        }
        return checklistVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean offlineUploadChecklistFile(ChecklistClinicalDTO dto) {
        if (CollectionUtils.isEmpty(dto.getChecklistUrls())) {
            log.error("检查单列表不能为空");
            return false;
        }
        //插入主表数据
        Checklist checklist = BeanMapper.map(dto, Checklist.class);
        checklist.setChecklistStatus(1);
        checklist.setChangedBy(dto.getUpdateId());
        this.save(checklist);
        try {
            if (dto.getUpdateType() == 4) {
                // 数据完善度统计
                dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.CHECK_LIAT_COMPLETE, checklist.getUcPatientId(), dto.getUpdateId(), Collections.singletonList(checklist), null);
            }
        } catch (Exception e) {
            log.info("数据完善度统计失败(检查单上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}", checklist.getUcPatientId(), checklist.getCreatedBy(), checklist);
        }
        //插入子表数据
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        checklistClinicalDetail.setActivityId(dto.getActivityId());
        checklistClinicalDetail.setActivityName(dto.getActivityName());
        checklistClinicalDetail.setActivityType(dto.getActivityType());
        checklistClinicalDetail.setDaPlanId(dto.getDaPlanId());
        checklistClinicalDetail.setChecklistId(checklist.getId());
        checklistClinicalDetailService.save(checklistClinicalDetail);

        // 保存检查单文件图片表
        List<PhrFile> files = new ArrayList<>();
        for (String checklistUrl : dto.getChecklistUrls()) {
            PhrFile phrFile = new PhrFile();
            phrFile.setFileUrl(checklistUrl.replace(filePrefix, ""));
            phrFile.setBusinessId(checklist.getId());
            files.add(phrFile);
        }
        phrFileService.saveBatch(files);

        Checklist result = this.getById(checklist.getId());
        try {
            logService.pushChecklistLog(dto, result);
        } catch (Exception e) {
            log.info("上传检查单日志失败:{}", result, e);
        }
        return true;
    }

    /**
     * 图片路径转图片文件
     */
    private void fillFileDTOByChecklistUrlList(List<FileDTO> list, List<String> checklistUrls) {
        for (String url : checklistUrls) {
            String[] pathSplit = url.split("/");
            String defaultName = pathSplit.length == 0 ? "" : pathSplit[pathSplit.length - 1];
            defaultName = CharSequenceUtil.isEmpty(defaultName) ? defaultName : defaultName.split("\\.")[0];
            FileDTO fileDTO = FileDTO.builder()
                    .filePath(url)
                    .fileName(defaultName).build();
            list.add(fileDTO);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChecklistClinicalDTO offlineUploadChecklistFileWithGet(ChecklistClinicalDTO dto) {
        List<String> checklistUrls = Optional.ofNullable(dto.getChecklistUrls()).orElse(new ArrayList<>());
        List<FileDTO> list = Optional.ofNullable(dto.getChecklistUrlList()).orElse(new ArrayList<>());
        this.fillFileDTOByChecklistUrlList(list, checklistUrls);
        dto.setChecklistUrlList(list);

        if (CollectionUtils.isEmpty(list)) {
            log.error("检查单列表不能为空");
            return null;
        }

        //插入主表数据
        Checklist checklist = BeanMapper.map(dto, Checklist.class);
        checklist.setChecklistStatus(1);
        checklist.setChangedBy(dto.getUpdateId());
        log.info("检查单主表数据：{}", checklist);
        this.save(checklist);
        try {
            // 数据完善度统计
            if (dto.getUpdateType() == 4) {
                dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.CHECK_LIAT_COMPLETE, checklist.getUcPatientId(), dto.getUpdateId(), Collections.singletonList(checklist), null);
            }
        } catch (Exception e) {
            log.info("数据完善度统计失败(检查单上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}", checklist.getUcPatientId(), checklist.getCreatedBy(), checklist);
        }
        //插入子表数据
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        checklistClinicalDetail.setActivityId(dto.getActivityId());
        checklistClinicalDetail.setActivityName(dto.getActivityName());
        checklistClinicalDetail.setActivityType(dto.getActivityType());
        checklistClinicalDetail.setDaPlanId(dto.getDaPlanId());
        checklistClinicalDetail.setChecklistId(checklist.getId());
        log.info("检查单子表数据：{}", checklistClinicalDetail);
        checklistClinicalDetailService.save(checklistClinicalDetail);

        // 保存检查单文件图片表
        List<PhrFile> files = new ArrayList<>();
        for (FileDTO checklistFile : dto.getChecklistUrlList()) {
            String filePath = Optional.ofNullable(checklistFile.getFilePath())
                    .map(x -> x.replace(filePrefix, ""))
                    .orElse(null);
            PhrFile phrFile = new PhrFile();
            phrFile.setFileUrl(filePath);
            phrFile.setRemark(checklistFile.getFileName());
            phrFile.setBusinessId(checklist.getId());
            files.add(phrFile);
        }
        log.info("检查单文件数据：{}", files);
        phrFileService.saveBatch(files);

        //回传检查单图片id
        Map<String, PhrFile> phrFileMap = files.stream().collect(Collectors.toMap(PhrFile::getFileUrl, Function.identity(), (x, y) -> x));
        for (FileDTO fileDTO : list) {
            Long prescriptionFileId = Optional.ofNullable(phrFileMap.get(fileDTO.getFilePath()))
                    .map(PhrFile::getId).orElse(null);
            fileDTO.setBusinessId(prescriptionFileId);
        }

        Checklist result = this.getById(checklist.getId());
        try {
            logService.pushChecklistLog(dto, result);
        } catch (Exception e) {
            log.info("上传检查单日志失败:{}", result, e);
        }
        return dto;
    }

    @Override
    public List<ChecklistSimpleVO> getCheckListInfoByPresSerialNumber(String serialNumber) {
        List<Checklist> list = this.list(Wrappers.<Checklist>lambdaQuery()
                .eq(Checklist::getSerialNumber, serialNumber).eq(Checklist::getDeleteFlag, 0)
                .orderByDesc(Checklist::getCreatedAt));

        return getChecklistSimpleVOSFromChecklist(list);
    }

    /**
     * 时间入参处理
     *
     * @param checklistListDTO
     */
    private void handleTime(ChecklistListDTO checklistListDTO) {
        //时间参数处理
        if (CollectionUtils.isNotEmpty(checklistListDTO.getEditTime())) {
            List<String> editTime = checklistListDTO.getEditTime();
            checklistListDTO.setEditStartTime(editTime.get(0).substring(0, 10));
            checklistListDTO.setEditEndTime(editTime.get(1).substring(0, 10));
        }
        if (CollectionUtils.isNotEmpty(checklistListDTO.getUploadTime())) {
            List<String> uploadTime = checklistListDTO.getUploadTime();
            checklistListDTO.setUploadStartTime(uploadTime.get(0).substring(0, 10));
            checklistListDTO.setUploadEndTime(uploadTime.get(1).substring(0, 10));
        }
    }

    /**
     * 根据groupId 转发 至对应的医患群
     *
     * @param checklistId
     * @param groupId
     * @param type
     * @param checklistUpload
     */
    public void sendMessageWithGroupId(Long checklistId, Long groupId, List<String> list, UserTypeEnum type, MsgTypeEnum checklistUpload,Date date,Integer groupType) {
        if (groupType == null || groupType != 2){
            sendMessageWithGroupId(checklistId,groupId.toString(),list,type,checklistUpload,date, UserUtil.getUserId().toString());
            return;
        }
        // 获取私聊群信息
        CommonResponse<PrivateGroupMemberInfoVO> privateResponse = imServiceApi.getPrivateChatGroupMemberInfo(String.valueOf(groupId));
        if (privateResponse == null || !privateResponse.isSuccess() || privateResponse.getData() == null) {
            log.error("开始推送检查单上传消息失败:checklistId{},groupId {}", checklistId, groupId);
            throw new com.drstrong.health.common.exception.BusinessException("上传检查单失败");
        }
        PrivateGroupMemberInfoVO privateInfo = privateResponse.getData();

        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        messageDTO.setFromType(type);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(checklistUpload.getBusinessType());
        messageDTO.setFrom(UserUtil.getUserId().toString());
        messageDTO.setPatientId(privateInfo.getOwner());
        messageDTO.setDoctorId(Long.valueOf(privateInfo.getGroupBusinessId()));
        //设置消息内容体
        Map<String, Object> map = new HashMap<>();
        map.put("sendTime", DateUtil.formatDate(new Date(), DateUtil.DATE_TIME));
        map.put("uploadTime", DateUtil.formatDate(date, DateUtil.DATE_TIME));
        map.put("checklistId", checklistId);
        map.put("urls", JSON.toJSONString(list));
        messageDTO.setData(map);

        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
        if (response != null && response.isSuccess()) {
            log.info("开始推送检查单上传消息成功:CustomMessagePatientDoctorDTO{}", messageDTO);
        } else {
            log.error("开始推送检查单上传消息失败:CustomMessagePatientDoctorDTO{}", messageDTO);
            throw new com.drstrong.health.common.exception.BusinessException("发送im消息失败");
        }
    }

    /**
     * 根据groupId发送消息到im服务
     *
     * @param checklistId
     * @param groupId
     * @param type
     * @param checklistUpload
     */
    public void sendMessageWithGroupId(Long checklistId, String groupId, List<String> list, UserTypeEnum type, MsgTypeEnum checklistUpload,Date date, String from) {
        log.info("开始推送检查单上传消息到各端群聊:checklistId{},groupId {}", checklistId, groupId);
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(type);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(checklistUpload.getBusinessType());
        messageDTO.setFrom(from);
        messageDTO.setTo(groupId.toString());
        //设置消息内容体
        Map<String, Object> map = new HashMap<>();
        map.put("sendTime", DateUtil.formatDate(new Date(), DateUtil.DATE_TIME));
        map.put("uploadTime", DateUtil.formatDate(date, DateUtil.DATE_TIME));
        map.put("checklistId", checklistId);
        map.put("urls", JSON.toJSONString(list));
        messageDTO.setData(map);
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        if (response != null && response.isSuccess()) {
            log.info("开始推送检查单上传消息成功:checklistId{},groupId {}", checklistId, groupId);
        } else {
            log.error("开始推送检查单上传消息失败:checklistId{},groupId {}", checklistId, groupId);
            throw new com.drstrong.health.common.exception.BusinessException("发送im消息失败");
        }
    }

    /**
     * 系统根据groupId发送消息到im服务
     */
    public void sendChecklistMessageWithGroupIdByAdmin(Long checklistId, Long groupId, List<String> list, Date date) {
        log.info("开始推送检查单上传消息到各端群聊:checklistId{},groupId {}", checklistId, groupId);
        //设置消息内容体
        Map<String, Object> map = new HashMap<>();
        map.put("sendTime", DateUtil.formatDate(new Date(), DateUtil.DATE_TIME));
        map.put("uploadTime", DateUtil.formatDate(date, DateUtil.DATE_TIME));
        map.put("checklistId", checklistId);
        map.put("urls", JSON.toJSONString(list));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByDoctorAssistant(String.valueOf(groupId), MsgTypeEnum.CHECKLIST_UPLOAD.getBusinessType().toString(), map);
        if (response != null && response.isSuccess()) {
            log.info("开始推送检查单上传消息成功:checklistId{},groupId {}", checklistId, groupId);
        } else {
            log.error("开始推送检查单上传消息失败:checklistId{},groupId {}", checklistId, groupId);
            throw new com.drstrong.health.common.exception.BusinessException("发送im消息失败");
        }
    }

    @Override
    public Integer getCheckListIfUpload(String serialNumber) {
        Integer result = 0;
        Wrapper<Checklist> checklistWrapper = Wrappers.<Checklist>lambdaQuery()
                .eq(Checklist::getSerialNumber, serialNumber)
                .ne(Checklist::getChecklistStatus, UploadEnum.NOT_UPLOAD.getCode())
                .eq(Checklist::getDeleteFlag, 0);
        result = this.baseMapper.selectCount(checklistWrapper);
        return result;
    }

    @Override
    public List<ChecklistVO> getChecklistCount(List<Long> recomIds, Integer recommendType) {
        Wrapper<Checklist> checklistWrapper = Wrappers.<Checklist>lambdaQuery()
                .in(Checklist::getRecommendId, recomIds)
                .eq(Checklist::getRecommendType, recommendType)
                .ne(Checklist::getChecklistStatus, UploadEnum.NOT_UPLOAD.getCode());
        List<ChecklistVO> checklistVOs = new ArrayList<>();
        List<Checklist> checklistList = this.baseMapper.selectList(checklistWrapper);
        if (CollectionUtils.isNotEmpty(checklistList)) {
            checklistList.stream().forEach(s -> {
                checklistVOs.add(BeanMapper.map(s, ChecklistVO.class));
            });
        }
        return checklistVOs;
    }

    @Override
    public Boolean getCheckInfo(Long checkId) {
        Wrapper<Checklist> checklistWrapper = Wrappers.<Checklist>lambdaQuery()
                .eq(Checklist::getId, checkId)
                .eq(Checklist::getChecklistStatus, UploadEnum.NOT_UPLOAD.getCode());
        List<Checklist> checklistList = this.baseMapper.selectList(checklistWrapper);
        return checklistList.size() > 0;
    }

    @Override
    public PageResult<ChecklistCommonVO> getChecklistPage(HealthArchivesParam param) {
        Assert.isTrue(param != null && param.getUcPatientId() != null, ResultStatus.PARAM_ERROR.getMessage());
        //设置上传类型
        param.checkChecklistParam();
        //分页获取检查单
        PageMethod.startPage(param.getPageNo(), param.getPageSize());
        List<ChecklistCommonVO> checklistCommonVoList = this.baseMapper.getChecklistPage(param);
        PageMethod.clearPage();
        if (CollUtil.isNotEmpty(checklistCommonVoList)) {
            List<Long> checklistIdList = checklistCommonVoList.stream().map(ChecklistCommonVO::getId).collect(Collectors.toList());
            List<PhrFile> phrFileList = phrFileService.list(Wrappers.<PhrFile>lambdaQuery().eq(PhrFile::getDeleteFlag, YesNoEnum.NO.getValue())
                    .in(PhrFile::getBusinessId, checklistIdList));
            //检查单转换属性
            this.checkListTransfer(checklistCommonVoList, param.getLimitPicture(), phrFileList);
        }
        PageInfo<ChecklistCommonVO> pageInfo = new PageInfo<>(checklistCommonVoList);

        // 处理就诊人  列表
        List<Long> ucPatientIds = checklistCommonVoList.stream().map(ChecklistCommonVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);
        checklistCommonVoList.forEach(s -> s.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(checklistCommonVoList, (int) pageInfo.getTotal(), param.getPageSize(), param.getPageNo());
    }

    /**
     * 检查单转换属性
     */
    private void checkListTransfer(List<ChecklistCommonVO> checklistCommonVoList, Integer limitPicture, List<PhrFile> phrFileList) {
        Map<Long, List<PhrFile>> phrFileMap = phrFileList.stream().collect(Collectors.groupingBy(PhrFile::getBusinessId));

        for (ChecklistCommonVO checklistCommonVo : checklistCommonVoList) {
            //设置姓名前缀
            if (CharSequenceUtil.isNotEmpty(checklistCommonVo.getEditName())) {
                checklistCommonVo.setEditName(AccountTypeEnum.getDesAndName(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), checklistCommonVo.getEditName()));
            }
            List<PhrFile> phrFileCommonList = Optional.ofNullable(phrFileMap.get(checklistCommonVo.getId())).orElse(new ArrayList<>());
            Stream<PhrFile> phrFileStream = phrFileCommonList.stream();
            phrFileStream = limitPicture == null ? phrFileStream : phrFileStream.limit(limitPicture);
            phrFileCommonList = phrFileStream.collect(Collectors.toList());

            //检查单文件处理
            List<PatientDisease.FileVO> fileVOList = new ArrayList<>();
            for (PhrFile phrFile : phrFileCommonList) {
                PatientDisease.FileVO fileVO = new PatientDisease.FileVO();
                String filePath = Optional.ofNullable(phrFile.getFileUrl())
                        .map(s -> s.contains(SymbolEnum.PATH.getSymbol()) ? s : filePrefix + s).orElse("");
                String remark = CharSequenceUtil.isNotBlank(phrFile.getRemark()) ? phrFile.getRemark() : FileUtil.getDefaultName(filePath);
                fileVO.setBusinessId(phrFile.getBusinessId());
                fileVO.setFilePath(filePath);
                fileVO.setFileName(remark);
                fileVOList.add(fileVO);
            }
            checklistCommonVo.setUrlList(fileVOList);

            //转换检查单图片，兼容老逻辑
            List<String> urlList = Optional.ofNullable(checklistCommonVo.getUrlList())
                    .map(list -> list.stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList()))
                    .orElse(new ArrayList<>());
            checklistCommonVo.setUrls(urlList);
        }
    }

    @Override
    public void removeCheckList(Long presOfflineId) throws BusinessException {
        Assert.notNull(presOfflineId, "线下处方id不能为空");
        LambdaQueryWrapper<Checklist> queryWrapper = Wrappers.<Checklist>lambdaQuery().eq(Checklist::getRecommendId, presOfflineId)
                .eq(Checklist::getRecommendType, 1);
        Checklist checklist = this.getOne(queryWrapper);
        if (Objects.isNull(checklist)) {
            log.info("根据线下处方id未查询到检查单信息,无需更新：presOfflineId = {}", presOfflineId);
            return;
        }
        //主表
        this.remove(Wrappers.<Checklist>lambdaQuery().eq(Checklist::getRecommendId, presOfflineId));

        //子表
        checklistClinicalDetailService.remove(Wrappers.<ChecklistClinicalDetail>lambdaQuery().eq(ChecklistClinicalDetail::getChecklistId, checklist.getId()));

        //文件表
        phrFileService.remove(Wrappers.<PhrFile>lambdaQuery().eq(PhrFile::getBusinessId, checklist.getId()));
        log.info("检查单信息清除完成，线下处方Id:{}, 检查单id：{}", presOfflineId, checklist.getId());
    }

    @Override
    public void removeCheckListByCaseId(String caseId) throws BusinessException {
        Assert.isTrue(CharSequenceUtil.isNotBlank(caseId) && !Objects.equals(caseId, "0"), "线下病历id不能为空");
        LambdaQueryWrapper<Checklist> queryWrapper = Wrappers.<Checklist>lambdaQuery().eq(Checklist::getCaseId, caseId);
        List<Checklist> checklistList = this.baseMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(checklistList)) {
            log.info("根据线下病历id未查询到检查单信息,无需更新：caseId = {}", caseId);
            return;
        }
        //主表
        this.remove(Wrappers.<Checklist>lambdaQuery().eq(Checklist::getCaseId, caseId));

        //子表
        List<Long> chelistIdList = checklistList.stream().map(Checklist::getId).collect(Collectors.toList());
        checklistClinicalDetailService.remove(Wrappers.<ChecklistClinicalDetail>lambdaQuery().in(ChecklistClinicalDetail::getChecklistId, chelistIdList));

        //文件表
        phrFileService.remove(Wrappers.<PhrFile>lambdaQuery().in(PhrFile::getBusinessId, chelistIdList));
        log.info("检查单信息清除完成，线下病历Id:{}, 检查单id：{}", caseId, chelistIdList);
    }

    @Override
    public List<ChecklistSimpleVO> getCheckListInfoByPresSerialNumbers(List<String> serialNumber) {
        List<Checklist> list = this.list(Wrappers.<Checklist>lambdaQuery()
                .in(Checklist::getSerialNumber, serialNumber).eq(Checklist::getDeleteFlag, 0)
                .orderByDesc(Checklist::getCreatedAt));

        return getChecklistSimpleVOSFromChecklist(list);
    }

    @Override
    public List<ChecklistSimpleVO> getAllCheckListInfoBetween(Long patientId, Long beginTime, Long endTime) {
//        Date beginDate = new Date(beginTime);
//        Date endDate = new Date(endTime);
//        List<Checklist> list = this.list(Wrappers.<Checklist>lambdaQuery()
//                .eq(Checklist::getPatientId, patientId)
//                .eq(Checklist::getDeleteFlag, 0)
//                // 检查单发送时间或者上传时间 between
//                .or(qw -> qw.between(Checklist::getCreatedAt, beginDate, endDate)
//                        .between(Checklist::getUploadTime, beginDate, endDate))
//                .orderByDesc(Checklist::getCreatedAt));

        log.info("getAllCheckListInfoBetween patientId={}, beginTime={}, endTime={}", patientId, beginTime, endTime);
        List<Checklist> list;
        // 上面的写法有问题
        if (beginTime != null && endTime != null) {
            Date beginDate = new Date(beginTime);
            Date endDate = new Date(endTime);
            list = this.list(Wrappers.<Checklist>lambdaQuery()
                    .eq(Checklist::getPatientId, patientId)
                    .eq(Checklist::getDeleteFlag, 0)
                    // 检查单发送时间或者上传时间 between
                    .nested(qw ->
                            qw.between(Checklist::getCreatedAt, beginDate, endTime)
                                    .or()
                                    .between(Checklist::getUploadTime, beginDate, endDate))
                    .orderByDesc(Checklist::getCreatedAt));
        } else {
            list = this.list(Wrappers.<Checklist>lambdaQuery()
                    .eq(Checklist::getPatientId, patientId)
                    .eq(Checklist::getDeleteFlag, 0)
                    .orderByDesc(Checklist::getCreatedAt));
        }
        log.info("getAllCheckListInfoBetween selected list.size={}, list={}", list.size(), list);
        return getChecklistSimpleVOSFromChecklist(list);
    }

    private List<ChecklistSimpleVO> getChecklistSimpleVOSFromChecklist(List<Checklist> list) {
        List<ChecklistSimpleVO> checklistVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return checklistVOS;
        }
        //组装数据
        for (Checklist checklist : list) {
            ChecklistSimpleVO checklistVO = new ChecklistSimpleVO();
            List<String> urls = this.banner(checklist.getId(), null);
            List<PhrFile> phrFileList = this.checklistFile(checklist.getId(), null);
            List<PatientDisease.FileVO> fileVoList = FileNameUtils.getUrlFileListByPhrFileList(phrFileList);
            //返回轮播图及上传时间
            checklistVO.setChecklistUrls(urls);
            checklistVO.setPictureFileList(CollUtil.isNotEmpty(fileVoList) ? BeanUtil.copyToList(fileVoList, FileDTO.class) : null);
            checklistVO.setId(checklist.getId());
            checklistVO.setChecklistStatus(checklist.getChecklistStatus());
            checklistVO.setUploadTime(checklist.getUploadTime());
            checklistVO.setSendTime(checklist.getCreatedAt());
            checklistVO.setEditTime(checklist.getEditTime());
            if (UploadEnum.NOT_UPLOAD.getCode().equals(checklistVO.getChecklistStatus())) {
                checklistVO.setUploadTime(null);
            }
            if (!UploadEnum.ENTER.getCode().equals(checklistVO.getChecklistStatus())) {
                checklistVO.setEditTime(null);
            }
            checklistVOS.add(checklistVO);
        }
        return checklistVOS;
    }

    /**
     * 校验并修改图片url
     * <p/>因为健管端聊天的过程中，实时消息是环境的url地址，如果直接保存到数据库中，会导致后面出现一系列问题，所以需要进行处理
     * <p/>处理方式：如果url不是file域名开头的，先上传到七牛云，在保存到数据库中
     *
     * @author liuqiuyi
     * @date 2024/2/22 16:09
     */
    private void checkAndReplaceFileUrl(UploadChecklistDTO dto) {
        // 筛选出不是file域名开头的url,上传七牛云
        List<String> newPictureUrlList = Optional.ofNullable(dto.getUrls()).orElse(new ArrayList<>()).stream()
                .filter(paramUrl -> !paramUrl.startsWith(filePrefix) && paramUrl.startsWith(HTTP))
                .map(paramUrl -> {
                    String newFileUrl = String.format(CHECK_LIST_IMG, ObjectUtil.defaultIfNull(dto.getUcPatientId(), 0), IdUtil.simpleUUID());
                    CommonResponse commonResponse = fileFeignClient.uploadWithUrl(paramUrl, newFileUrl);
                    if (ObjectUtil.isNull(commonResponse) || !commonResponse.isSuccess()) {
                        throw new BusinessException(ExceptionCodes.FILE_UPLOAD_LOST);
                    }
                    String uploadUrl = filePrefix + newFileUrl;
                    log.info("原始url链接为：{}，上传七牛云后的链接地址为：{}", paramUrl, uploadUrl);
                    return uploadUrl;
                }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(newPictureUrlList)) {
            dto.setUrls(newPictureUrlList);
        }

        List<PatientDisease.FileVO> fileDTOList = Optional.ofNullable(dto.getUrlList()).orElse(new ArrayList<>()).stream()
                .filter(paramFile -> ObjectUtil.isNotNull(paramFile) && !paramFile.getFilePath().startsWith(filePrefix) && paramFile.getFilePath().startsWith(HTTP))
                .map(paramFile -> {
                    // 上传七牛云
                    String newFileUrl = String.format(CHECK_LIST_IMG, ObjectUtil.defaultIfNull(dto.getUcPatientId(), 0), IdUtil.simpleUUID());
                    CommonResponse commonResponse = fileFeignClient.uploadWithUrl(paramFile.getFilePath(), newFileUrl);
                    if (ObjectUtil.isNull(commonResponse) || !commonResponse.isSuccess()) {
                        throw new BusinessException(ExceptionCodes.FILE_UPLOAD_LOST);
                    }
                    String uploadUrl = filePrefix + newFileUrl;
                    // 重新拼接对象返回
                    PatientDisease.FileVO fileDTO = BeanUtil.copyProperties(paramFile, PatientDisease.FileVO.class);
                    fileDTO.setFilePath(uploadUrl);
                    log.info("原始url链接为：{}，上传七牛云后的链接地址为：{}", paramFile.getFilePath(), uploadUrl);
                    return fileDTO;
                }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(fileDTOList)) {
            dto.setUrlList(fileDTOList);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadChecklistFile(UploadChecklistDTO dto) throws BusinessException {
        // 校验图片链接
        checkAndReplaceFileUrl(dto);
        dto.dealUrl(filePrefix);

        if (CollectionUtils.isEmpty(dto.getUrlList()) || Objects.isNull(dto.getSource())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Checklist checklist = buildCheckList(dto.getUcPatientId(), dto.getUcDoctorId(), UploadEnum.NOT_ENTER.getCode(), dto.getSource());
        this.save(checklist);

        List<PhrFile> phrFiles = new ArrayList<>();
        for (PatientDisease.FileVO fileVO : dto.getUrlList()) {
            PhrFile phrFile = new PhrFile();
            phrFile.setFileUrl(fileVO.getFilePath());
            phrFile.setRemark(fileVO.getFileName());
            phrFile.setBusinessType(PhrTypeEnum.pic.getCode());
            phrFile.setBusinessId(checklist.getId());
            phrFiles.add(phrFile);
        }
        phrFileService.saveBatch(phrFiles);
        //发送自定义消息到医生端及患者端,2是患者发送
        UserTypeEnum userType = null;
        Integer source = dto.getSource();
        if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR;
        } else if (Objects.equals(source, ChecklistSourceEnum.ASSISTANT_SOURCE.getCode())) {
            userType = UserTypeEnum.ASSISTANT;
        } else if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_ASSISTANT_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR_ASSISTANT;
        } else if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_HELPER_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR_HELPER;
        }

        // 4.3 去除
//        if (Objects.nonNull(dto.getGroupId())) {
//            sendMessageWithGroupId(checklist.getId(), Long.valueOf(dto.getGroupId()), dto.getUrls(), userType, MsgTypeEnum.CHECKLIST_DETAIL, DateUtil.getCurrentDate());
//        }

        try {
            Checklist check = this.getById(checklist.getId());
            ChecklistClinicalDTO checklistClinicalDTO = new ChecklistClinicalDTO();
            List<String> urlNoPreList = phrFiles.stream().map(PhrFile::getFileUrl).collect(Collectors.toList());
            checklistClinicalDTO.setChecklistUrls(urlNoPreList);
            checklistClinicalDTO.setUpdateId(UserUtil.getUserId());
            checklistClinicalDTO.setUpdateType(UserUtil.getRole());
            logService.pushChecklistLog(checklistClinicalDTO, check);
        } catch (Exception e) {
            log.info("上传检查单日志失败:{}", checklist, e);
        }
        try {
            // 数据完善度统计
            dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.CHECK_LIAT_COMPLETE, checklist.getUcPatientId(), checklist.getCreatedBy(), Collections.singletonList(checklist), null);
        } catch (Exception e) {
            log.info("数据完善度统计失败(检查单上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}", checklist.getUcPatientId(), checklist.getCreatedBy(), checklist);
        }
    }

    @Override
    public void checklistUploadInviteMessage(UploadChecklistDTO dto) throws BusinessException {
        Assert.isTrue(Objects.nonNull(dto.getUcDoctorId()) && Objects.nonNull(dto.getUcPatientId()), ResultStatus.PARAM_ERROR.getMessage());
        if (!ChecklistSourceEnum.contains(dto.getSource())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Checklist checklist = buildCheckList(dto.getUcPatientId(), dto.getUcDoctorId(), UploadEnum.NOT_UPLOAD.getCode(), dto.getSource());
        this.save(checklist);
        String groupId = dto.getGroupId();
//        if(Objects.equals(dto.getSource(), ChecklistSourceEnum.ASSISTANT_SOURCE.getCode())){
//            CommonResponse<PatientGroupChatIdDTO> commonResponse = imServiceApi.getPatientGroupChatIdByGroupType(
//                    dto.getUcPatientId(), dto.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()
//            );
//            groupId = Optional.ofNullable(commonResponse.getData()).map(s -> s.getPrivateGroupId()).orElse(org.apache.commons.lang3.StringUtils.EMPTY);
//        }
        Integer source = dto.getSource();
        UserTypeEnum userType = null;
        if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR;
        } else if (Objects.equals(source, ChecklistSourceEnum.ASSISTANT_SOURCE.getCode())) {
            userType = UserTypeEnum.ASSISTANT;
        } else if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_ASSISTANT_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR_ASSISTANT;
        } else if (Objects.equals(source, ChecklistSourceEnum.DOCTOR_HELPER_SOURCE.getCode())) {
            userType = UserTypeEnum.DOCTOR_HELPER;
        }

        if (Objects.nonNull(groupId) && !StringUtils.isEmpty(groupId)) {
            log.info("邀请患者上传检查单消息,groupId:{}", groupId);
            sendMessageWithGroupId(checklist.getId(), groupId, Lists.newArrayList(), userType, MsgTypeEnum.CHECKLIST_UPLOAD, DateUtil.getCurrentDate(), UserUtil.getUserId().toString());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveChecklistPicture(PictureChecklistSendDTO sendDTO) throws BusinessException {
        //检查单重命名兼容
        List<String> pictureUrlList = Optional.ofNullable(sendDTO.getPictureUrlList()).orElse(new ArrayList<>());
        List<FileDTO> fileDTOList = Optional.ofNullable(sendDTO.getPictureFileList()).orElse(new ArrayList<>());
        this.fillFileDTOByChecklistUrlList(fileDTOList, pictureUrlList);
        sendDTO.setPictureFileList(fileDTOList);

        String serialNumber = sendDTO.getSerialNumber();
        //上传检查单
        Checklist checklist = buildCheckList(sendDTO.getUcPatientId(), sendDTO.getUcDoctorId(), UploadEnum.NOT_ENTER.getCode(), sendDTO.getSource());
        checklist.setSerialNumber(serialNumber);
        //插入活动及计划相关消息
        ActivityRecord activityRecord = new ActivityRecord();
        ChecklistClinicalDetail checklistClinicalDetail = new ChecklistClinicalDetail();
        if (!StringUtils.isEmpty(serialNumber)) {
            activityRecord = recommendFeignClient.getPresActivityRelation(serialNumber);
            log.info("处方笺相关活动信息:{}", activityRecord);
        }
        checklist.setRecommendId(activityRecord.getRecommendId());
        checklist.setRecommendType(activityRecord.getActivityType());
        this.save(checklist);
        Long checklistId = checklist.getId();
        checklistClinicalDetail.setChecklistId(checklistId);
        Long daPlanId = null;
        if (activityRecord.getActivityTemplateId() != null) {
            checklistClinicalDetail.setActivityId(activityRecord.getId());
            checklistClinicalDetail.setActivityName(activityRecord.getActivityTemplateName());
            checklistClinicalDetail.setActivityType(activityRecord.getActivityType());
            daPlanId = activityRecord.getDaPlanId();
        }
        //获取随访计划Id.如果活动中不存在则去随访服务获取
        if (daPlanId == null) {
            if (!StringUtils.isEmpty(serialNumber)) {
                CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(serialNumber);
                if (commonResponse.isSuccess() && commonResponse.getData() != null) {
                    daPlanId = commonResponse.getData().getId();
                }
            }
        }
        checklistClinicalDetail.setDaPlanId(daPlanId);
        if (Objects.nonNull(activityRecord) && Objects.nonNull(activityRecord.getId())) {
            checklistClinicalDetailService.save(checklistClinicalDetail);
        }
        if (CollectionUtils.isNotEmpty(sendDTO.getPictureFileList())) {
            savePhrFile(checklistId, sendDTO.getPictureFileList());
        }

        if  (sendDTO.getFollowUpPlanFlowId() != null) {
            //关联子随访
            BindFollowUpAssociationRequest bindFollowUpAssociationRequest = new BindFollowUpAssociationRequest();
            bindFollowUpAssociationRequest.setFollowUpFlowId(sendDTO.getFollowUpPlanFlowId());
            FollowupContentInfo followupContentInfo = new FollowupContentInfo();
            followupContentInfo.setBusinessType(4);
            followupContentInfo.setBusinessId(checklistId);
            followupContentInfo.setBusinessName("检查单");
            followupContentInfo.setResult(checklistId.toString());
            followupContentInfo.setCommitFlag(YesNoEnum.YES.getValue());
            followupContentInfo.setCommitTime(new Date());
            followupContentInfo.setExtra("检查检验单");
            bindFollowUpAssociationRequest.setFollowupContentInfo(followupContentInfo);
            followupServiceApi.bindFollowUpAssociation(bindFollowUpAssociationRequest);
        }

    }

    private Checklist buildCheckList(Long ucPatientId, Long ucDoctorId, Integer checkListStatus, Integer source) {
        Checklist checklist = new Checklist();
        checklist.setChecklistStatus(checkListStatus);
        checklist.setCreatedBy(UserUtil.getUserId());
        checklist.setSource(source);
        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(ucPatientId);
        if (!patientVOResult.isSuccess() || Objects.isNull(patientVOResult.getData())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PatientVO patientVO = patientVOResult.getData();
        checklist.setPatientId(patientVO.getId());
        checklist.setPatientName(StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
        checklist.setUcPatientId(ucPatientId);
        Long doctorId = Optional.ofNullable(doctorFacade.selectByUcUserId(ucDoctorId).getData())
                .map(DoctorVO::getId)
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("该医生不存在"));
        checklist.setDoctorId(doctorId);
        checklist.setUcDoctorId(ucDoctorId);
        if (Objects.equals(UploadEnum.NOT_ENTER.getCode(), checkListStatus)) {
            if (Objects.equals(ChecklistSourceEnum.DOCTOR_ASSISTANT_SOURCE.getCode(), source)) {
                checklist.setUploadType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
            } else if (Objects.equals(ChecklistSourceEnum.ASSISTANT_SOURCE.getCode(), source)) {
                checklist.setUploadType(AccountTypeEnum.ASSISTANT.getValue());
            } else if (Objects.equals(ChecklistSourceEnum.DOCTOR_HELPER_SOURCE.getCode(), source)) {
                checklist.setUploadType(AccountTypeEnum.DOCTOR_HELPER.getValue());
            }
        }

        // 处理就诊人
        Long patientProfileId = patientProfileHandler.getPatientProfileId(checklist.getUcDoctorId(), checklist.getPatientId(), checklist.getUcPatientId());
        checklist.setPatientProfileId(patientProfileId);

        return checklist;
    }

    private void savePhrFile(Long checkListId, List<FileDTO> fileDTOList) {
        // 保存检查单文件图片表
        if (Objects.isNull(checkListId) || CollectionUtils.isEmpty(fileDTOList)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<PhrFile> files = new ArrayList<>();
        for (FileDTO fileDTO : fileDTOList) {
            PhrFile phrFile = new PhrFile();
            phrFile.setFileUrl(fileDTO.getFilePath().replace(filePrefix, ""));
            phrFile.setRemark(fileDTO.getFileName());
            phrFile.setBusinessId(checkListId);
            files.add(phrFile);
        }
        phrFileService.saveBatch(files);
    }

    @Override
    public void saveChecklistInfo(PatientDisease save) {
        List<PatientDisease.FileVO> checklistUrlList = Optional.ofNullable(save.getChecklistFileList()).orElse(new ArrayList<>());
        log.info("检查单图片url：{}", checklistUrlList);

        if (CollectionUtils.isEmpty(checklistUrlList)) {
            log.info("未上传检查单, 直接跳过");
            return;
        }

        ChecklistClinicalDTO checklistDto = new ChecklistClinicalDTO();
        // 此时没有随访计划  设置0
        checklistDto.setDaPlanId(0L);
        checklistDto.setPatientId(save.getPatientId());
        checklistDto.setPatientName(save.getPatientName());
        checklistDto.setUcPatientId(save.getUcPatientId());
        checklistDto.setUploadType(save.getUploaderType());
        checklistDto.setUploadTime(new Date());
        checklistDto.setUpdateType(save.getUploaderType());
        checklistDto.setUpdateId(save.getUploaderId());
        checklistDto.setDoctorId(save.getDoctorId());
        checklistDto.setUcDoctorId(save.getUcDoctorId());
        checklistDto.setSource(ChecklistSourceEnum.CASE_HISTORY_SOURCE.getCode());
        checklistDto.setCaseId(save.getId());

        List<FileDTO> fileDTOList = BeanUtil.copyToList(save.getChecklistFileList(), FileDTO.class);
        checklistDto.setChecklistUrlList(fileDTOList);
        log.info("更新检查单参数: checklistDto{}", checklistDto);
        ChecklistClinicalDTO checklistClinicalDTO = this.offlineUploadChecklistFileWithGet(checklistDto);
        log.info("检查单结果：{}", checklistClinicalDTO);
        AssertUtils.notNull(checklistClinicalDTO, "保存检查单失败");

        fileDTOList = checklistClinicalDTO.getChecklistUrlList();
        checklistUrlList = BeanUtil.copyToList(fileDTOList, PatientDisease.FileVO.class);
        save.setChecklistFileList(checklistUrlList);
        log.info("回传检查单图片id：{}", JsonUtils.toJSONString(save));
    }

    @Override
    public ChecklistSimpleVO uploadMedicalConsultationChecklist(ChecklistClinicalDTO dto) {
        List<String> checklistUrls = Optional.ofNullable(dto.getChecklistUrls()).orElse(new ArrayList<>());
        List<FileDTO> list = Optional.ofNullable(dto.getChecklistUrlList()).orElse(new ArrayList<>());
        this.fillFileDTOByChecklistUrlList(list, checklistUrls);
        dto.setChecklistUrlList(list);

        if (CollectionUtils.isEmpty(list)) {
            log.error("检查单列表不能为空");
            return null;
        }
        //插入主表数据
        Checklist checklist = BeanMapper.map(dto, Checklist.class);
        checklist.setChecklistStatus(2);
        checklist.setChangedBy(dto.getUpdateId());

        // 处理就诊人
        Long patientProfileId = patientProfileHandler.getPatientProfileId(checklist.getUcDoctorId(), checklist.getPatientId(), checklist.getUcPatientId());
        checklist.setPatientProfileId(patientProfileId);

        log.info("检查单主表数据：{}", checklist);
        this.save(checklist);
        // 保存检查单文件图片表
        List<PhrFile> files = new ArrayList<>();
        for (FileDTO checklistFile : dto.getChecklistUrlList()) {
            String filePath = Optional.ofNullable(checklistFile.getFilePath())
                    .map(x -> x.replace(filePrefix, ""))
                    .orElse(null);
            PhrFile phrFile = new PhrFile();
            phrFile.setFileUrl(filePath);
            phrFile.setRemark(checklistFile.getFileName());
            phrFile.setBusinessId(checklist.getId());
            files.add(phrFile);
        }
        log.info("检查单文件数据：{}", files);
        phrFileService.saveBatch(files);

        //回传检查单图片id
        Map<String, PhrFile> phrFileMap = files.stream().collect(Collectors.toMap(PhrFile::getFileUrl, Function.identity(), (x, y) -> x));
        for (FileDTO fileDTO : list) {
            Long prescriptionFileId = Optional.ofNullable(phrFileMap.get(fileDTO.getFilePath()))
                    .map(PhrFile::getId).orElse(null);
            fileDTO.setBusinessId(prescriptionFileId);
        }
        Checklist result = this.getById(checklist.getId());
        try {
            logService.pushChecklistLog(dto, result);
        } catch (Exception e) {
            log.info("上传检查单日志失败:{}", result, e);
        }
        return ChecklistSimpleVO.builder().id(checklist.getId()).build();
    }
}
