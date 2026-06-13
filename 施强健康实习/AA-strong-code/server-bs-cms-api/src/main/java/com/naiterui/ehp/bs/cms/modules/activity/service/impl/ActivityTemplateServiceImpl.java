package com.naiterui.ehp.bs.cms.modules.activity.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.request.product.ActivityPackageListReq;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.activity.*;
import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.HandleExpiredExitGroupRequest;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.activity.constants.ActivityConstants;
import com.naiterui.ehp.bs.cms.modules.activity.dto.*;
import com.naiterui.ehp.bs.cms.modules.activity.enums.ActivityStatusEnum;
import com.naiterui.ehp.bs.cms.modules.activity.enums.ActivityTypeEnum;
import com.naiterui.ehp.bs.cms.modules.activity.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.activity.feign.IEmrFeignClient;
import com.naiterui.ehp.bs.cms.modules.activity.feign.IRecommendFeignClient;
import com.naiterui.ehp.bs.cms.modules.activity.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.cms.modules.activity.mapper.ActivityTemplateRelationMapper;
import com.naiterui.ehp.bs.cms.modules.activity.request.ActivityTemplateRequest;
import com.naiterui.ehp.bs.cms.modules.activity.service.*;
import com.naiterui.ehp.bs.cms.modules.activity.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.RecomAuditLogMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.survey.entity.Survey;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySend;
import com.naiterui.ehp.bs.cms.modules.survey.mapper.SurveyMapper;
import com.naiterui.ehp.bs.cms.modules.survey.service.ISurveyService;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@DS(DsName.EHP)
@Slf4j
public class ActivityTemplateServiceImpl extends ServiceImpl<ActivityTemplateMapper, ActivityTemplate> implements ActivityTemplateService {

    @Autowired
    private ActivityTemplateMapper activityTemplateMapper;

    @Autowired
    private ActivityTemplateRelationMapper activityTemplateRelationMapper;

    @Autowired
    private ActivityTemplateRelationService activityTemplateRelationService;

    @Autowired
    private IPrescriptionRecomService prescriptionRecomService;

    @Autowired
    private IProductService productService;

    @Autowired
    private IRecommendFeignClient recomFeignClient;

    @Autowired
    private ISurveyService surveyService;

    @Autowired
    private IStaffFeignClient staffFeignClient;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private ActivityCyclePlanService activityCyclePlanService;

    @Autowired
    private ActivityCyclePlanItemService activityCyclePlanItemService;

    @Autowired
    private SurveyMapper surveyMapper;

    @Autowired
    private RecomAuditLogMapper recomAuditLogMapper;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private ActivityTemplateDiagnosisService activityTemplateDiagnosisService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    private static final int ACTIVITY_EXIST = 1;

    private static final int ACTIVITY_NOT_EXIST = 0;
    private final String[] ACCOUNT_STATUS_STR = new String[]{"待判定","待结算","不结算","线上结算","线下结算"};

    private final String[] CURE_STATUS_STR = new String[]{"待判定","治疗中","治愈结束","失访结束","无效结束","有效结束"};

    private final String[] GROUP_STATUS_STR = new String[]{"进行中","已退组"};

    private final String[] ACTIVITY_STATUS_STR = new String[]{"上架中","已下架"};

    private Long getUserId() {
        JwtUser user = UserUtils.getUser();
        return user.getId();
    }

    private String getUserName() {
        JwtUser user = UserUtils.getUser();
        return user.getUsername();
    }

    @Override
    @Transactional
    public ActivityRelationMsgVO addOrUpdateNew(ActivityTemplateNewDTO activityTemplateNewDTO) throws BusinessException {
        ActivityRelationMsgVO vo = checkAddOrUpdateNewParam(activityTemplateNewDTO);
        if (!vo.isResult()) {
            return vo;
        }
        if (null == activityTemplateNewDTO.getActivityTemplateId()) {
            // 处理新增
            handleSaveActivityTemplate(activityTemplateNewDTO);
        } else {
            // 处理编辑
            handleUpdateActivityTemplate(activityTemplateNewDTO);
        }
        return vo;
    }

    @Override
    @Transactional
    public void activityTemplateOff(ActivityTemplateOffDTO activityTemplateOffDTO) {
        ActivityTemplate activityTemplate = this.getById(activityTemplateOffDTO.getActivityTemplateId());
        AssertUtils.notNull(activityTemplate, "活动模板不存在");
        AssertUtils.notTrue(activityTemplate.getTemplateStatus() == 1, "当前模板已下架");
        this.update(Wrappers.<ActivityTemplate>lambdaUpdate()
                .eq(ActivityTemplate::getId, activityTemplateOffDTO.getActivityTemplateId())
                .set(ActivityTemplate::getTemplateStatus, 1)
                .set(ActivityTemplate::getChangedBy, getUserName()));

        log.info("活动：{}下架/退组", activityTemplateOffDTO.getActivityTemplateId());
        // 下架之后需要将所有人移除组   0-正常，1-到期退组，2-人工移除组，3-下架退组
        BatchExitGroupRequest batchExitGroupRequest = new BatchExitGroupRequest();
        batchExitGroupRequest.setGroupStatus(ActivityGroupConstant.WITHDRAW_EXIT_GROUP_STATUS);
        batchExitGroupRequest.setOperType(OperateTypeEnum.CMS.getCode());
        batchExitGroupRequest.setOperUcUserId(getUserId());
        batchExitGroupRequest.setActivityTemplateId(activityTemplateOffDTO.getActivityTemplateId());
        doctorFeignClient.batchExitGroupByGroupId(batchExitGroupRequest);
    }

    @Override
    public ActivityTemplateNewVO getActivityTemplateDetailNew(Long activityTemplateId) {
        ActivityTemplate activityTemplate = this.getById(activityTemplateId);
        AssertUtils.notNull(activityTemplate, "活动模板不存在");
        ActivityTemplateNewVO vo = BeanMapper.map(activityTemplate, ActivityTemplateNewVO.class);
        vo.setActivityTemplateId(activityTemplateId)
                //活动诊断信息
                .setDiagnosisList(activityTemplateDiagnosisService.getDiagnosisListByTemplateId(activityTemplateId))
                // 查询推荐处方模板或者药品列表
                .setActivityRelationList(getActivityRelationList(activityTemplateId))
                // 查询周期计划列表
                .setActivityCyclePlanList(getActivityCyclePlanList(activityTemplateId));
        return vo;
    }

    @Override
    public boolean expiredExitGroupCheck(Long activityTemplateId) {
        ActivityTemplate activityTemplate = this.getById(activityTemplateId);
        if (activityTemplate != null && activityTemplate.getTemplateStatus() == 0) {
            // 预留1分钟系统时间差  当前时间大于过期时间
            if (System.currentTimeMillis() - ((activityTemplate.getEndTime().getTime()) - 1000 * 60) > 0) {
                return true;
            }
        }
        return false;
    }

    private List<ActivityCyclePlanDTO> getActivityCyclePlanList(Long activityTemplateId) {
        // 查询元数据
        List<ActivityCyclePlanDTO> activityPlanList =  new ArrayList<>();
        List<ActivityCyclePlan> activityCyclePlanList = activityCyclePlanService.list(Wrappers.<ActivityCyclePlan>lambdaQuery()
                .eq(ActivityCyclePlan::getActivityTemplateId, activityTemplateId)
                .eq(ActivityCyclePlan::getDeleteFlag, 0));
        if (CollectionUtil.isEmpty(activityCyclePlanList)) {
            return activityPlanList;
        }
        List<ActivityCyclePlanItem> activityCyclePlanItemList = activityCyclePlanItemService.list(Wrappers.<ActivityCyclePlanItem>lambdaQuery()
                .eq(ActivityCyclePlanItem::getActivityTemplateId, activityTemplateId)
                .eq(ActivityCyclePlanItem::getDeleteFlag, 0));
        Map<Long, List<ActivityCyclePlanItem>> cyclePlanToItemsMap = activityCyclePlanItemList.stream()
                .collect(Collectors.groupingBy(ActivityCyclePlanItem::getActivityCyclePlanId));

        // 组装数据
        for (ActivityCyclePlan activityCyclePlan : activityCyclePlanList) {
            List<ActivityCyclePlanItem> activityCyclePlanItems = cyclePlanToItemsMap.get(activityCyclePlan.getId());
            ActivityCyclePlanDTO planDTO = new ActivityCyclePlanDTO()
                    .setMedicationCycleBegin(activityCyclePlan.getMedicationCycleBegin())
                    .setMedicationCycleEnd(activityCyclePlan.getMedicationCycleEnd())
                    .setActivityCyclePlanItemList(getActivityCyclePlanItemList(activityCyclePlanItems));
            activityPlanList.add(planDTO);
        }
        return activityPlanList;
    }

    private List<ActivityCyclePlanItemDTO> getActivityCyclePlanItemList(List<ActivityCyclePlanItem> activityCyclePlanItems) {
        List<ActivityCyclePlanItemDTO> activityCyclePlanItemDTOS = new ArrayList<>();
        if (CollectionUtil.isEmpty(activityCyclePlanItems)) {
            return activityCyclePlanItemDTOS;
        }
        for (ActivityCyclePlanItem activityCyclePlanItem : activityCyclePlanItems) {
            ActivityCyclePlanItemDTO itemDTO = BeanMapper.map(activityCyclePlanItem, ActivityCyclePlanItemDTO.class);
            itemDTO.setActionBusinessInfoList(activityCyclePlanItem.getActionType() == 1 && StrUtil.isNotEmpty(activityCyclePlanItem.getActionBusinessIds())
                    ? getActionBusinessInfoList(activityCyclePlanItem.getActionBusinessIds()) : new ArrayList<>());
            activityCyclePlanItemDTOS.add(itemDTO);
        }
        CollectionUtil.sort(activityCyclePlanItemDTOS, Comparator.comparing(ActivityCyclePlanItemDTO::getItemOrder));
        return activityCyclePlanItemDTOS;
    }

    private List<ActionBusinessInfoDTO> getActionBusinessInfoList(String actionBusinessIds) {
        // 查询量表名  示例：12,23,32
        Set<Long> businessIdsSet = StrUtil.split(actionBusinessIds, ",")
                .stream().map(Long::valueOf).collect(Collectors.toSet());
        List<Survey> surveys = surveyMapper.selectList(Wrappers.<Survey>lambdaQuery()
                .in(Survey::getId, businessIdsSet)
                .select(Survey::getId, Survey::getName));
        List<ActionBusinessInfoDTO> actionBusinessInfos = new ArrayList<>();
        surveys.forEach(i -> actionBusinessInfos.add(new ActionBusinessInfoDTO().setBusinessId(i.getId()).setBusinessName(i.getName())));
        return actionBusinessInfos;
    }

    private List<ActivityReleationVO> getActivityRelationList(Long activityTemplateId) {
        List<ActivityTemplateRelation> activityTemplateRelations = activityTemplateRelationService.list(
                Wrappers.<ActivityTemplateRelation>lambdaQuery().in(ActivityTemplateRelation::getActivityTemplateId, activityTemplateId));
        Set<Long> relationIdSet = activityTemplateRelations.stream().map(ActivityTemplateRelation::getRelationId).collect(Collectors.toSet());
        return getActivityRelationVOS(activityTemplateRelations.get(0).getActivityType(), activityTemplateRelations.get(0).getRelationType(), relationIdSet);
    }

    private List<ActivityReleationVO> getActivityRelationVOS(int activityType, int relationType, Set<Long> relationIdSet) {
        List<ActivityReleationVO> activityRelationVOS = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(relationIdSet)) {
            switch (activityType) {
                case ActivityConstants.ACTIVITY_TYPE_OFFLINE:
                    List<Product> products = getProductByIds(relationIdSet);
                    products.forEach(spu -> {
                        ActivityReleationVO vo = new ActivityReleationVO();
                        vo.setRelationId(spu.getId());
                        vo.setActivityType(activityType);
                        vo.setRelationName(spu.getName());
                        vo.setRelationType(relationType);
                        activityRelationVOS.add(vo);
                    });
                    break;
                case ActivityConstants.ACTIVITY_TYPE_ONLINE:
                case ActivityConstants.ACTIVITY_TYPE_UNIVERSAL:
                    if (relationType == 0) {
                        List<PrescriptionRecom> prescriptionRecoms = getPrescriptionRecomByIds(relationIdSet);
                        prescriptionRecoms.forEach(pre -> {
                            ActivityReleationVO vo = new ActivityReleationVO();
                            vo.setRelationId(pre.getId());
                            vo.setActivityType(activityType);
                            vo.setRelationType(relationType);
                            vo.setRelationName(pre.getName());
                            activityRelationVOS.add(vo);
                        });
                    } else if (relationType == 1) {
                        ActivityPackageListReq req = new ActivityPackageListReq();
                        req.setPackageIds(relationIdSet.stream().collect(Collectors.toList()));
                        List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(req).getData();
                        recommendedPackageVOList.forEach(pre -> {
                            ActivityReleationVO vo = new ActivityReleationVO();
                            vo.setRelationId(pre.getId());
                            vo.setActivityType(activityType);
                            vo.setRelationType(relationType);
                            vo.setRelationName(pre.getPackageName());
                            activityRelationVOS.add(vo);
                        });
                    }

                    break;
                default:
                    break;
            }
        }
        return activityRelationVOS;
    }

    private void handleSaveActivityTemplate(ActivityTemplateNewDTO activityTemplateNewDTO) {
        // 保存活动模板主表
        String userName = getUserName();
        ActivityTemplate activityTemplate = getActivityTemplateByDTO(activityTemplateNewDTO);
        activityTemplate.setCreatedBy(userName);
        this.save(activityTemplate);

        //保存活动诊断表
        activityTemplateDiagnosisService.saveDiagnosisList(activityTemplateNewDTO.getDiagnosisList(), activityTemplate);

        // 保存活动模板关联表
        saveActivityTemplateRelations(activityTemplateNewDTO.getActivityRelationList(), userName, activityTemplate);

        // 保存临观随访计划表
        saveActivityCyclePlanAndItem(activityTemplateNewDTO, userName, activityTemplate.getId());

        // 发送延时mq处理到期退组
        HandleExpiredExitGroupRequest request = new HandleExpiredExitGroupRequest()
                .setActivityTemplateId(activityTemplate.getId())
                .setGroupStatus(ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS).setOperUcUserId(getUserId())
                .setExpiredTime(activityTemplate.getEndTime().getTime());
        log.info("发送延时消息处理到期退组, request={}", request);
        doctorFeignClient.handleExpiredExitGroup(request);
    }

    private void handleUpdateActivityTemplate(ActivityTemplateNewDTO activityTemplateNewDTO) {
        ActivityTemplate activityTemplate = activityTemplateNewDTO.getActivityTemplate();
        // 更新主表
        String userName = getUserName();
        ActivityTemplate template = getActivityTemplateByDTO(activityTemplateNewDTO);
        template.setId(activityTemplateNewDTO.getActivityTemplateId())
                .setChangedBy(userName);
        this.updateById(template);

        //更新活动诊断表：先删除  再重新插入
        activityTemplateDiagnosisService.remove(Wrappers.<ActivityTemplateDiagnosis>lambdaQuery()
                .eq(ActivityTemplateDiagnosis::getActivityTemplateId, activityTemplateNewDTO.getActivityTemplateId()));
        activityTemplateDiagnosisService.saveDiagnosisList(activityTemplateNewDTO.getDiagnosisList(), activityTemplate);

        // 更新活动模板关联表：先删除  再重新插入
        activityTemplateRelationService.remove(Wrappers.<ActivityTemplateRelation>lambdaQuery()
                .eq(ActivityTemplateRelation::getActivityTemplateId, activityTemplateNewDTO.getActivityTemplateId()));
        saveActivityTemplateRelations(activityTemplateNewDTO.getActivityRelationList(), userName, activityTemplate);

        // 更新临观随访计划表： 先删除 再重新插入
        activityCyclePlanService.remove(Wrappers.<ActivityCyclePlan>lambdaQuery()
                .eq(ActivityCyclePlan::getActivityTemplateId, activityTemplateNewDTO.getActivityTemplateId()));
        activityCyclePlanItemService.remove(Wrappers.<ActivityCyclePlanItem>lambdaQuery()
                .eq(ActivityCyclePlanItem::getActivityTemplateId, activityTemplateNewDTO.getActivityTemplateId()));
        saveActivityCyclePlanAndItem(activityTemplateNewDTO, userName, activityTemplate.getId());

        if (activityTemplateNewDTO.getEndTime().getTime() != activityTemplate.getEndTime().getTime()) {
            // 当endTime变更时 才发送延时mq处理到期退组
            HandleExpiredExitGroupRequest request = new HandleExpiredExitGroupRequest()
                    .setActivityTemplateId(activityTemplate.getId())
                    .setGroupStatus(ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS).setOperUcUserId(getUserId())
                    .setExpiredTime(activityTemplateNewDTO.getEndTime().getTime());
            log.info("到期时间发生修改,发送延时消息处理到期退组, request={}, ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS={}", request, ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS);
            doctorFeignClient.handleExpiredExitGroup(request);
        }
    }

    private ActivityTemplate getActivityTemplateByDTO(ActivityTemplateNewDTO activityTemplateNewDTO) {
        return new ActivityTemplate()
                .setActivityTemplateName(activityTemplateNewDTO.getActivityTemplateName())
                .setAgencyId(activityTemplateNewDTO.getAgencyId())
                .setBeginTime(activityTemplateNewDTO.getBeginTime())
                .setEndTime(activityTemplateNewDTO.getEndTime())
                .setActivityType(activityTemplateNewDTO.getActivityType())
                .setActivityGroupName(activityTemplateNewDTO.getActivityGroupName())
                .setActivityGroupIntroduction(activityTemplateNewDTO.getActivityGroupIntroduction())
                .setActivityPlanName(activityTemplateNewDTO.getActivityPlanName())
                .setGroupingMode(activityTemplateNewDTO.getGroupingMode());
    }

    private void saveActivityCyclePlanAndItem(ActivityTemplateNewDTO activityTemplateNewDTO, String userName, Long activityTemplateId) {
        if (CollectionUtil.isNotEmpty(activityTemplateNewDTO.getActivityCyclePlanList())) {
            List<ActivityCyclePlanItem> items = new ArrayList<>();
            for (ActivityCyclePlanDTO activityCyclePlanDTO : activityTemplateNewDTO.getActivityCyclePlanList()) {
                ActivityCyclePlan activityCyclePlan = new ActivityCyclePlan()
                        .setActivityTemplateId(activityTemplateId)
                        .setMedicationCycleBegin(activityCyclePlanDTO.getMedicationCycleBegin())
                        .setMedicationCycleEnd(activityCyclePlanDTO.getMedicationCycleEnd())
                        .setCreatedBy(userName);
                activityCyclePlanService.save(activityCyclePlan);

                for (ActivityCyclePlanItemDTO activityCyclePlanItemDTO : activityCyclePlanDTO.getActivityCyclePlanItemList()) {
                    String actionBusinessIds = null;
                    // 为量表时, 需要校验不能为空  以及量表id存在
                    if (activityCyclePlanItemDTO.getActionType() == 1) {
                        List<ActionBusinessInfoDTO> actionBusinessInfoList = activityCyclePlanItemDTO.getActionBusinessInfoList();
                        Set<Long> businessIds = actionBusinessInfoList.stream().map(ActionBusinessInfoDTO::getBusinessId).collect(Collectors.toSet());
                        AssertUtils.notTrue(CollectionUtil.isEmpty(actionBusinessInfoList) || CollectionUtil.isEmpty(businessIds), "量表id不能为空");
                        Integer count = surveyMapper.selectCount(Wrappers.<Survey>lambdaQuery().in(Survey::getId, businessIds));
                        AssertUtils.notTrue(count != businessIds.size(), "存在无效量表id");
                        actionBusinessIds = StrUtil.join(",", businessIds);
                    }
                    ActivityCyclePlanItem item = new ActivityCyclePlanItem()
                            .setActivityTemplateId(activityTemplateId)
                            .setActionType(activityCyclePlanItemDTO.getActionType())
                            .setCreatedBy(userName)
                            .setDelayNumber(activityCyclePlanItemDTO.getDelayNumber())
                            .setDelayUnit(activityCyclePlanItemDTO.getDelayUnit())
                            .setReferenceType(activityCyclePlanItemDTO.getReferenceType())
                            .setItemOrder(activityCyclePlanItemDTO.getItemOrder())
                            .setActivityCyclePlanId(activityCyclePlan.getId())
                            .setActionBusinessIds(actionBusinessIds)
                            .setActionTime(activityCyclePlanItemDTO.getActionTime());
                    items.add(item);
                }
            }
            activityCyclePlanItemService.saveBatch(items);
        }
    }

    private void saveActivityTemplateRelations(List<ActivityReleationVO> activityRelationVOS, String userName, ActivityTemplate activityTemplate) {
        List<ActivityTemplateRelation> activityTemplateRelations = new ArrayList<>();
        activityRelationVOS.forEach(s -> {
            ActivityTemplateRelation activityTemplateRelation = new ActivityTemplateRelation()
                    .setActivityTemplateId(activityTemplate.getId())
                    .setActivityType(activityTemplate.getActivityType())
                    .setRelationId(s.getRelationId())
                    .setRelationType(s.getRelationType())
                    .setCreatedBy(userName);
            activityTemplateRelations.add(activityTemplateRelation);
        });
        activityTemplateRelationService.saveBatch(activityTemplateRelations);
    }

    private ActivityRelationMsgVO checkAddOrUpdateNewParam(ActivityTemplateNewDTO activityTemplateNewDTO) throws BusinessException {
        if (null == activityTemplateNewDTO.getActivityTemplateId()) {
            // 新增时 校验名称不能重复
            boolean nameIfValid = nameIfValid(activityTemplateNewDTO.getActivityTemplateName(), activityTemplateNewDTO.getActivityType());
            AssertUtils.notTrue(!nameIfValid, "活动名称不能重复");
        } else {
            // 编辑 校验  模板名称、互联网医院、活动类型不可修改， 历史活动activityType!=2，不允许编辑  只支持未开始的活动模板编辑
            Date now = new Date();
            ActivityTemplate activityTemplate = this.getById(activityTemplateNewDTO.getActivityTemplateId());
            AssertUtils.notNull(activityTemplate, "活动模板id不正确");
            AssertUtils.notTrue(activityTemplate.getActivityType() != 2, "该活动模板不支持编辑");
            AssertUtils.notTrue(activityTemplate.getTemplateStatus() == 1, "该活动模板已下架不支持编辑");
            AssertUtils.notTrue(activityTemplate.getEndTime().before(now), "活动模板已结束, 不支持编辑");
            AssertUtils.notTrue(!activityTemplate.getActivityTemplateName().equals(activityTemplateNewDTO.getActivityTemplateName()), "活动名称不可编辑");
            AssertUtils.notTrue(!activityTemplate.getActivityType().equals(activityTemplateNewDTO.getActivityType()), "活动类型不可编辑");
            AssertUtils.notTrue(!activityTemplate.getAgencyId().equals(activityTemplateNewDTO.getAgencyId()), "互联网医院不可编辑");
            // 开始时间大于当前时间 说明是进行中的活动 只能编辑结束时间  不能编辑开始时间
            AssertUtils.notTrue(activityTemplate.getBeginTime().before(now) && !activityTemplate.getBeginTime()
                            .equals(activityTemplateNewDTO.getBeginTime()), "进行中的活动不允许编辑活动开始时间,只能编辑活动结束时间");
            activityTemplateNewDTO.setActivityTemplate(activityTemplate);
        }
        AssertUtils.notTrue(activityTemplateNewDTO.getActivityRelationList().size() > 1, "只能关联一个推荐处方或者推荐套餐");
        // 随访周期计划名称和计划表可以都为空   如果不为空 名称不能为空
        AssertUtils.notTrue(StrUtil.isEmpty(activityTemplateNewDTO.getActivityPlanName()) && CollectionUtil.isNotEmpty(activityTemplateNewDTO.getActivityCyclePlanList()), "随访周期计划名称不能为空");
        AssertUtils.notTrue(activityTemplateNewDTO.getEndTime().before(new Date()), "活动结束时间不能小于当前时间");
        ActivityRelationMsgVO activityRelationMsgVO = new ActivityRelationMsgVO();
        ActivityReleationVO activityReleationVO = activityTemplateNewDTO.getActivityRelationList().get(0);
        Long relationId = activityReleationVO.getRelationId();
        Integer relationType = activityReleationVO.getRelationType();
        //Map<Long, ActivityReleationVO> activityRelationVOMap = activityTemplateNewDTO.getActivityRelationList().stream().collect(Collectors.toMap(ActivityReleationVO::getRelationId, c -> c));

        //临观活动的诊断无法重复关联(临观活动/活动套餐相同的前提下)
        List<Long> templateIds = activityTemplateDiagnosisService.checkactivityTemplateDiagnosis(activityTemplateNewDTO.getActivityTemplateId(), activityTemplateNewDTO.getDiagnosisList().stream().map(CommonDiagnosisDTO::getDiagnosisId).collect(Collectors.toList()));
        if (CollectionUtils.isNotEmpty(templateIds)) {
            List<ActivityTemplateRelation> activityTemplateRelationList = activityTemplateRelationMapper.selectList(new LambdaQueryWrapper<ActivityTemplateRelation>().in(ActivityTemplateRelation::getActivityTemplateId, templateIds));
            if (CollectionUtils.isNotEmpty(activityTemplateRelationList.stream().filter(s -> s.getRelationId().equals(relationId)).collect(Collectors.toList()))) {
                throw new BusinessException("诊断无法重复关联，请检查后重试");
            }
        }

        //进行中的活动关联的id
/*        List<Long> underwayActivityReleationIds = activityTemplateRelationMapper.getUnderwayActivity(activityTemplateNewDTO.getActivityTemplateId(), Sets.newHashSet(relationId), relationType,
                DateUtil.formatDate(activityTemplateNewDTO.getBeginTime(), DateUtil.DATE_TIME_FORMAT),
                DateUtil.formatDate(activityTemplateNewDTO.getEndTime(), DateUtil.DATE_TIME_FORMAT));
        List<ActivityReleationVO> otherUnderwayList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(underwayActivityReleationIds)) {
            underwayActivityReleationIds.forEach(s -> {
                otherUnderwayList.add(activityRelationVOMap.get(s));
            });
            activityRelationMsgVO.setOtherUnderwayList(otherUnderwayList);
            activityRelationMsgVO.setResult(false);
        }*/

        //和其他活动时间冲突的关联id
/*        List<Long> conflictRelationIds = activityTemplateRelationMapper.getConflictRelationIds(activityTemplateNewDTO.getActivityTemplateId(), Sets.newHashSet(relationId), relationType,
                DateUtil.formatDate(activityTemplateNewDTO.getBeginTime(), DateUtil.DATE_TIME_FORMAT),
                DateUtil.formatDate(activityTemplateNewDTO.getEndTime(), DateUtil.DATE_TIME_FORMAT));
        List<ActivityReleationVO> conflictList  = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(conflictRelationIds)) {
            conflictRelationIds.forEach(s -> {
                conflictList.add(activityRelationVOMap.get(s));
            });
            activityRelationMsgVO.setConflictList(conflictList);
            activityRelationMsgVO.setResult(false);
        }*/

        //无效的关联
        List<ActivityReleationVO> invalidList = Lists.newArrayList();
        if (relationType == 0) {
            List<PrescriptionRecom> prescriptionRecomList = getPrescriptionRecomByIds(Sets.newHashSet(relationId));
            if (CollectionUtils.isEmpty(prescriptionRecomList)) {
                invalidList.add(activityReleationVO);
                activityRelationMsgVO.setResult(false);
            } else {
                PrescriptionRecom prescriptionRecom = prescriptionRecomList.get(0);
                if (prescriptionRecom.getInvalid().equals(ActivityConstants.ACTIVITY_RELEATION_INVALID) || !prescriptionRecom.getEffective().equals(ActivityConstants.ACTIVITY_RELEATION_INVALID)) {
                    invalidList.add(activityReleationVO);
                }
            }
        } else {
            List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(activityReleationVO.getRelationName(), activityTemplateNewDTO.getAgencyId()).getData();
            if (CollectionUtils.isEmpty(recommendedPackageVOList)) {
                //活动套餐已下架
                invalidList.add(activityReleationVO);
                activityRelationMsgVO.setResult(false);
            }
        }
        activityRelationMsgVO.setInvalidList(invalidList);
        return activityRelationMsgVO;
    }

    @Override
    public boolean nameIfValid(String activityTemplateName, Integer activityType) {
        Integer count = this.baseMapper.selectCount(
                Wrappers.<ActivityTemplate>lambdaUpdate()
                        .eq(ActivityTemplate::getActivityTemplateName, activityTemplateName)
                        .eq(ActivityTemplate::getActivityType, activityType)
        );
        if (count > 0) {
            return false;
        }
        return true;
    }

    @Override
    public ActivityTemplateVO getActivityTemplateDetailById(Long id) {
        ActivityTemplateVO vo = new ActivityTemplateVO();
        ActivityTemplate activityTemplate = this.baseMapper.selectById(id);
        BeanUtils.copyProperties(activityTemplate, vo);
        List<ActivityTemplateRelation> activityTemplateRelations = activityTemplateRelationService.getBaseMapper().selectList(Wrappers.<ActivityTemplateRelation>lambdaUpdate().eq(ActivityTemplateRelation::getActivityTemplateId, id));
        Set<Long> releationIds = activityTemplateRelations.stream().map(ActivityTemplateRelation::getRelationId).collect(Collectors.toSet());
        List<ActivityReleationVO> activityReleationVOS = new ArrayList<>();
        if (activityTemplate.getActivityType() == ActivityConstants.ACTIVITY_TYPE_ONLINE) {
            List<PrescriptionRecom> prescriptionRecoms = getPrescriptionRecomByIds(releationIds);
            prescriptionRecoms.forEach(s -> {
                ActivityReleationVO releationVO = new ActivityReleationVO();
                releationVO.setRelationId(s.getId());
                releationVO.setRelationName(s.getName());
                activityReleationVOS.add(releationVO);
            });
        } else {
            List<Product> products = getProductByIds(releationIds);
            products.forEach(s -> {
                ActivityReleationVO releationVO = new ActivityReleationVO();
                releationVO.setRelationId(s.getId());
                releationVO.setRelationName(s.getName());
                activityReleationVOS.add(releationVO);
            });
        }
        vo.setReleationList(activityReleationVOS);
        return vo;
    }

    @Override
    public boolean getCurrentIfExistValidActivity(Integer activityType) {
        Date current = DateUtil.getCurrentDate();
        LambdaQueryWrapper<ActivityTemplate> query = Wrappers.<ActivityTemplate>lambdaQuery()
                .ge(ActivityTemplate::getEndTime, current)
                .le(ActivityTemplate::getBeginTime, current)
                .eq(ActivityTemplate::getActivityType, activityType)
                .eq(ActivityTemplate::getTemplateStatus, ActivityConstants.TEMPLATE_STATUS_ENABLE);
        Integer count = this.baseMapper.selectCount(query);
        if (count > 0) {
            return true;
        }
        return false;
    }

    @Override
    public List<ActivityTemplateVO> getValidActivityList(Integer activityType) {
        Date current = DateUtil.getCurrentDate();
        LambdaQueryWrapper<ActivityTemplate> query = Wrappers.<ActivityTemplate>lambdaQuery()
                .ge(ActivityTemplate::getEndTime, current)
                .le(ActivityTemplate::getBeginTime, current)
                .eq(ActivityTemplate::getActivityType, activityType)
                .eq(ActivityTemplate::getTemplateStatus, ActivityConstants.TEMPLATE_STATUS_ENABLE);
        List<ActivityTemplate> activityTemplates = this.baseMapper.selectList(query);
        List<ActivityTemplateVO> vo = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(activityTemplates)) {
            activityTemplates.forEach(s -> {
                ActivityTemplateVO activityTemplateVO = new ActivityTemplateVO();
                BeanUtils.copyProperties(s, activityTemplateVO);
                vo.add(activityTemplateVO);
            });
        }
        return vo;
    }

    @Override
    public List<ActivityReleationVO> activityMedicationList(Long activityTemplateId) {
        List<ActivityTemplateRelation> activityTemplateRelations = activityTemplateRelationMapper.selectList(
                Wrappers.<ActivityTemplateRelation>lambdaQuery().eq(ActivityTemplateRelation::getActivityTemplateId, activityTemplateId)
        );
        List<ActivityReleationVO> vo = new ArrayList<>();
        Set<Long> ids = activityTemplateRelations.stream().map(ActivityTemplateRelation::getRelationId).collect(Collectors.toSet());
        List<Product> products = productService.getBaseMapper().selectList(Wrappers.<Product>lambdaQuery().in(Product::getId, ids));
        products.forEach(s -> {
            ActivityReleationVO activityReleationVO = new ActivityReleationVO();
            activityReleationVO.setRelationName(s.getName());
            activityReleationVO.setRelationId(s.getId());
            activityReleationVO.setActivityType(activityTemplateRelations.get(0).getActivityType());
            vo.add(activityReleationVO);
        });
        return vo;
    }

    @Override
    public PageVO<ActivityTemplateVO> queryActivityTemplatePage(ActivityTemplateRequest request) {
        //处理分页数据
        PageParamsVO pageParam = new PageParamsVO();
        pageParam.setPageNo(request.getPageNo());
        pageParam.setPageSize(request.getPageSize());
        ActivityTemplateDTO activityTemplate = new ActivityTemplateDTO();
        BeanUtils.copyProperties(request, activityTemplate);
        //活动分页查询
        Page<ActivityTemplateVO> activityTemplateVOPage = activityTemplateMapper.selectActivityTemplateByCondition(pageParam.getPage(), activityTemplate);
        Date current = DateUtil.getCurrentDate();
        if (CollectionUtils.isEmpty(activityTemplateVOPage.getRecords())) {
            return PageVO.toPageVo(null, 0L, request.getPageSize(), request.getPageNo());
        }
        List<ActivityTemplateVO> records = activityTemplateVOPage.getRecords();
        List<ActivityTemplateDiagnosis> diagnosisListByTemplateIdList = activityTemplateDiagnosisService.getDiagnosisListByTemplateIdList(records.stream().map(ActivityTemplateVO::getId).collect(Collectors.toList()));
        Map<Long, List<String>> diagnosisMap = diagnosisListByTemplateIdList.stream().collect(Collectors.groupingBy(ActivityTemplateDiagnosis::getActivityTemplateId, Collectors.mapping(ActivityTemplateDiagnosis::getDiagnosisName, Collectors.toList())));
        //活动关联处方模板、药品列表
        Set<Long> activityTemplateIds = activityTemplateVOPage.getRecords().stream().map(ActivityTemplateVO::getId).collect(Collectors.toSet());
        List<ActivityTemplateRelation> activityTemplateRelations = activityTemplateRelationMapper.selectList(Wrappers.<ActivityTemplateRelation>lambdaQuery().in(ActivityTemplateRelation::getActivityTemplateId, activityTemplateIds));
        //按活动模板id分组relationId
        Map<Long, List<ActivityTemplateRelation>> relationIdsGroup = activityTemplateRelations.stream().collect(Collectors.groupingBy(ActivityTemplateRelation::getActivityTemplateId));
        activityTemplateVOPage.getRecords().forEach(s -> {
            List<ActivityReleationVO> activityRelationVOS = new ArrayList<>();
            if (Objects.nonNull(relationIdsGroup.get(s.getId()))) {
                List<ActivityTemplateRelation> activityTemplateRelationList = relationIdsGroup.get(s.getId());
                activityRelationVOS = getActivityRelationVOS(s.getActivityType(), activityTemplateRelationList.get(0).getRelationType(), activityTemplateRelationList.stream().map(ActivityTemplateRelation::getRelationId).collect(Collectors.toSet()));
            }
            s.setReleationList(activityRelationVOS);
            if (current.before(s.getBeginTime())) {
                s.setActivityStatus(ActivityStatusEnum.NOT_START.getStatus());
            } else if (current.after(s.getEndTime())) {
                s.setActivityStatus(ActivityStatusEnum.FINISHED.getStatus());
            } else {
                s.setActivityStatus(ActivityStatusEnum.IN_PROGRESS.getStatus());
            }
            // 已下架时处理
            if (s.getActivityTemplateStatus() == 1) {
                s.setActivityStatus(ActivityStatusEnum.OFF.getStatus());
            }
            // 未开始或者进行中、且必须是新版综合类型的活动 才允许编辑 下架及已结束的 不允许编辑
            s.setEditStatus(0);
            if (s.getActivityType() == ActivityConstants.ACTIVITY_TYPE_UNIVERSAL
                    && (s.getActivityStatus().equals(ActivityStatusEnum.NOT_START.getStatus())
                    || s.getActivityStatus().equals(ActivityStatusEnum.IN_PROGRESS.getStatus()))) {
                s.setEditStatus(1);
            }
            //活动诊断
            s.setDiagnosisList(diagnosisMap.get(s.getId()));
        });
        return PageVO.toPageVo(activityTemplateVOPage);
    }

    public List<PrescriptionRecom> getPrescriptionRecomByIds(Set<Long> ids) {
        return prescriptionRecomService.getBaseMapper().selectList(Wrappers.<PrescriptionRecom>lambdaQuery().in(PrescriptionRecom::getId, ids));
    }

    public List<Product> getProductByIds(Set<Long> ids) {
        return productService.getBaseMapper().selectList(Wrappers.<Product>lambdaQuery().in(Product::getId, ids));
    }

    @Override
    public Map<Long, Integer> getActivityLabel(Set<Long> ids) {
        List<Long> releationIds = activityTemplateRelationMapper.getUnderwayActivityReleationIds(null, ids);
        Map<Long, Integer> mapVO = new HashMap<>();
        ids.forEach(s -> {
            if (releationIds.contains(s)) {
                mapVO.put(s, ACTIVITY_EXIST);
            } else {
                mapVO.put(s, ACTIVITY_NOT_EXIST);
            }
        });
        return mapVO;
    }

    @Override
    public ActivityTemplateBO getActivityTemplateInfoById(Long activityTemplateId) {
        ActivityTemplate template = this.getById(activityTemplateId);
        return BeanMapper.map(template, ActivityTemplateBO.class);
    }

    @Override
    public Long getActivityTemplateId(Long prescriptionId) {
        Long activityTemplateId = activityTemplateRelationMapper.getActivityTemplateId(prescriptionId);
        if (activityTemplateId == null) {
            activityTemplateId = 0L;
        }
        return activityTemplateId;
    }

    @Override
    public ActivityTemplate getActivityTemplateById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public PageResult<ActivityInfoVO> getActivityInfoPage(ActivityInfoDTO activityInfoDTO) {
        PageResult<ActivityInfoBO> page = recomFeignClient.getActivityInfoPage(activityInfoDTO);
        List<ActivityInfoVO> activityInfoVOList = new ArrayList<>();
        Map<Long, List<SurveySend>> surveyGroup = new HashMap<>();
        Map<Long, List<ChecklistVO>> checklistGroup = new HashMap<>();
        if (CollectionUtils.isNotEmpty(page.getList())) {
            List<Long> recomIds = page.getList().stream().map(ActivityInfoBO::getRecommendId).collect(Collectors.toList());
            List<SurveySend> surveySendList = surveyService.getActivityGaugeList(recomIds, activityInfoDTO.getActivityType());
            List<ChecklistVO> checklistVOList = emrFeignClient.getCheckListCount(recomIds, activityInfoDTO.getActivityType());
            surveyGroup = surveySendList.stream().collect(Collectors.groupingBy(SurveySend::getRecomId));
            checklistGroup = checklistVOList.stream().collect(Collectors.groupingBy(ChecklistVO::getRecommendId));
        }
        Map<Long, List<SurveySend>> finalSurveyGroup = surveyGroup;
        Map<Long, List<ChecklistVO>> finalChecklistGroup = checklistGroup;
        page.getList().forEach(s -> {
            ActivityInfoVO vo = new ActivityInfoVO();
            BeanUtils.copyProperties(s, vo);
            List<SurveySend> surveySendList = finalSurveyGroup.get(s.getRecommendId());
            List<ChecklistVO> checklistVOList = finalChecklistGroup.get(s.getRecommendId());
            if (CollectionUtils.isNotEmpty(surveySendList)) {
                vo.setObserveScale(ActivityConstants.YES_UPLOADED);
            }
            if (CollectionUtils.isNotEmpty(checklistVOList)) {
                vo.setObserveCheckList(ActivityConstants.YES_UPLOADED);
                Integer count = checklistVOList.stream().filter(c -> c.getChecklistStatus() != ActivityConstants.YES_UPLOADED).collect(Collectors.toList()).size();
                if (count > 0) {
                    vo.setObserveCheckListItem(ActivityConstants.YES_UPLOADED);
                }
            }
            activityInfoVOList.add(vo);
        });
        //处方优化版本处理诊断备注

        if(CollectionUtils.isNotEmpty(activityInfoVOList)){
            //获取诊断及备注
            List<DiagnosisRecomVO>list=this.recomAuditLogMapper.getDiagnosisInfoActivity(activityInfoVOList);
            //设置相同处方的诊断及备注
            for (ActivityInfoVO record : activityInfoVOList) {
                List<DiagnosisRecomVO> recomVOList = new ArrayList<>();
                for (DiagnosisRecomVO diagnosisRecomVO : list) {
                    if(record.getRecommendId().equals(diagnosisRecomVO.getRecommendId())){
                        recomVOList.add(diagnosisRecomVO);
                    }
                }
                record.setDiagnosisInfoList(recomVOList);
            }
        }
        return new PageResult<>(activityInfoVOList, page.getTotalCount(), page.getPageSize(), page.getCurrPage());
    }

    @Override
    public void exportActivityData(HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {

    }

    @Override
    public Page<ActivityDataVO> activityData(ActivityDataDTO activityDataDTO) {
        Page<ActivityDataVO> page = new Page<>(activityDataDTO.getPageSize() ==
                null ? 1 : activityDataDTO.getPageNo(), activityDataDTO.getPageSize() == null ? 10 : activityDataDTO.getPageSize());
        //临观数据分页
        Page<ActivityDataVO> dataVOPage = activityTemplateMapper.selectActivityData(page, activityDataDTO);
        List<ActivityDataVO> records = dataVOPage.getRecords();

        if (CollectionUtils.isNotEmpty(records)) {
            //获取不同活动id
            List<Long> collect = records.stream().map(ActivityDataVO::getActivityId).collect(Collectors.toList());
            List<ActivityDataVO> activityDataVOS = activityTemplateMapper.selectByActivityId(activityDataDTO, collect);
            Map<Long, Long> map = activityDataVOS.stream().collect(Collectors.toMap(e -> e.getActivityId(), e -> e.getRecomCnt()));
            for (ActivityDataVO record : records) {
                Long recomCnt = map.get(record.getActivityId());
                if (recomCnt != null) {
                    record.setRecomCnt(recomCnt);
                }
                record.setActivityTypeString(ActivityTypeEnum.getDescriptionByValue(record.getActivityType()));
                record.setAgencyIdString(record.getAgencyId() == 1 ? "海南施强互联网医院" : "桐庐施强互联网医院");
            }
        }
        return dataVOPage;

    }

    /**
     * 导出线上临观处方相关数据
     *
     * @param activityDataDTO
     * @param pageParamsVO
     * @return
     */
    @Override
    public void exportPrescriptViewData(ActivityInfoDTO activityDataDTO, PageParamsVO pageParamsVO, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        QueryWrapper<ActivityInfoDTO> entityWrapper = buildWrap(activityDataDTO, pageParamsVO);
        List<PrescriptionViewDataVO> viewDataVOS = activityTemplateMapper.getPrescriptView(entityWrapper);
        String title = "";
        if (ActivityInfoDTO.RECOM_TYPE_ONLINE.equals(activityDataDTO.getActivityType())) {
            title = "处方临观-线上详情-导出";
        } else if (ActivityInfoDTO.RECOM_TYPE_OUTLINE.equals(activityDataDTO.getActivityType())) {
            title = "处方临观-线下详情-导出";
        }
        //查出处方基本信息后查检查单信息，查erp，查表单信息
        getBdInfo(viewDataVOS);
        matchCheck(viewDataVOS);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode(title, "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        //没有数据不导出
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(viewDataVOS)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        viewDataVOS.stream().forEach(e->{
            e.setCureStatus(CURE_STATUS_STR[Integer.valueOf(e.getCureStatus())]);
            e.setAccountStatus(ACCOUNT_STATUS_STR[Integer.valueOf(e.getAccountStatus())]);
            if (ActivityInfoDTO.RECOM_TYPE_ONLINE.equals(activityDataDTO.getActivityType())){
                e.setPurchaseTime(e.getPurchaseTime().substring(0,e.getPurchaseTime().indexOf(".")));
            } else {
                e.setPurchaseTime(e.getPurchaseTime().substring(0,10));
            }
            if (e.getWritingAt() != null){
                e.setWritingAt(e.getWritingAt().substring(0,e.getWritingAt().indexOf(".")));
            }
            if(StringUtils.isNotEmpty(e.getActivityStatus())){
                e.setActivityStatus(ACTIVITY_STATUS_STR[Integer.valueOf(e.getActivityStatus())]);
            }
            if(StringUtils.isNotEmpty(e.getGroupStatus())){
                Integer groupStatus = Integer.valueOf(e.getGroupStatus());
                if(Objects.equals(groupStatus, 0)){
                    e.setGroupStatus(GROUP_STATUS_STR[groupStatus]);
                } else {
                    e.setGroupStatus(GROUP_STATUS_STR[1]);
                }
            }
        });
        EasyExcel.write(response.getOutputStream(), PrescriptionViewDataVO.class).sheet(title).doWrite(viewDataVOS);
    }

    /**
     * 匹配检查单
     *
     * @param viewDataVOS
     */
    private void matchCheck(List<PrescriptionViewDataVO> viewDataVOS) {
        viewDataVOS.stream().forEach(e -> {
            List<ChecklistVO> checklist = emrFeignClient.checklistByRecommendId(e.getSerialNumber());
            if (CollectionUtils.isNotEmpty(checklist)) {
                List<ChecklistVO> data = checklist.stream().sorted(Comparator.comparing(ChecklistVO::getUploadTime).reversed()).collect(Collectors.toList());
                if (data.size() > 0) {
                    e.setUploadTime(data.get(0).getUploadTime());
                    ChecklistVO checklistVO = emrFeignClient.checklistDetail(data.get(0).getId());
                    List<ChecklistDetailVO> checklistDetailVOS = checklistVO.getQuestions();
                    checklistDetailVOS.stream().forEach(c -> {
                        switch (c.getChecklistType()) {
                            case 1:
                                e.setCheckNameOne(c.getChecklistName());
                                Map<String, String> itemOne = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemOne.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitOne(formatMap(itemOne));
                                break;
                            case 2:
                                e.setCheckNameTwo(c.getChecklistName());
                                Map<String, String> itemTwo = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemTwo.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitTwo(formatMap(itemTwo));
                                break;
                            case 3:
                                e.setCheckNameThree(c.getChecklistName());
                                Map<String, String> itemThree = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemThree.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitThree(formatMap(itemThree));
                                break;
                            case 4:
                                e.setCheckNameFour(c.getChecklistName());
                                Map<String, String> itemFour = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemFour.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitFour(formatMap(itemFour));
                                break;
                            case 5:
                                e.setCheckNameFive(c.getChecklistName());
                                Map<String, String> itemFive = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemFive.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitFive(formatMap(itemFive));
                                break;
                            case 6:
                                e.setCheckNameSix(c.getChecklistName());
                                Map<String, String> itemSix = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemSix.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitSix(formatMap(itemSix));
                                break;
                            case 7:
                                e.setCheckNameSeven(c.getChecklistName());
                                Map<String, String> itemSeven = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemSeven.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitSeven(formatMap(itemSeven));
                                break;
                            case 8:
                                e.setCheckNameEight(c.getChecklistName());
                                Map<String, String> itemEight = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemEight.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitEight(formatMap(itemEight));
                                break;
                            case 9:
                                e.setCheckNameNine(c.getChecklistName());
                                Map<String, String> itemNine = new HashedMap();
                                c.getItems().stream().forEach(itemVO -> {
                                    itemNine.put(itemVO.getItemName(), itemVO.getValueDetailUnit());
                                });
                                e.setValueDetailUnitNine(formatMap(itemNine));
                                break;
                        }
                    });
                }
            }
        });
    }

    /**
     * 格式化检查单内容
     * @param map
     */
    private String formatMap(Map<String,String> map){
        StringBuilder sb = new StringBuilder();
        Set set = map.keySet();
        for (Object o : set) {
            String str= o.toString();
            sb.append( str.substring(str.indexOf("、")+1)+":"+map.get(o));
            sb.append("\n");
        }
        return sb.toString();
    }
    /**
     * 获取bd信息
     *
     * @param viewData
     */
    private void getBdInfo(List<PrescriptionViewDataVO> viewData) {
        //1.查询相关医生对应的bd-erp_id
        Set<String> erpIds = viewData.stream().filter(m->m.getErpId() != null).map(PrescriptionViewDataVO::getErpId).collect(Collectors.toSet());
        if (erpIds.size()<=0)
            return;
        //调用crm接口查询erp信息
        Result<List<StaffVo>> listResult = staffFeignClient.baseInfoList(new ArrayList<String>(erpIds));
        if (listResult.getSuccess()) {
            List<StaffVo> staffVos = listResult.getData();
            staffVos.stream().forEach(s -> {
                for (PrescriptionViewDataVO dataVO : viewData) {
                    if (s.getStaffSn().equals(dataVO.getErpId())) {
                        dataVO.setTrueName(s.getTrueName());
                        dataVO.setDptName(s.getDptName());

                    }
                }
            });
        }
    }

    /**
     * 配置查询条件
     * @param activityDataDTO
     * @param pageParamsVO
     * @return
     */
    private QueryWrapper<ActivityInfoDTO> buildWrap(ActivityInfoDTO activityDataDTO, PageParamsVO pageParamsVO) {
        QueryWrapper<ActivityInfoDTO> entityWrapper = pageParamsVO.getEntityWrapper("ar");
        Long activityTemplateId = activityDataDTO.getActivityTemplateId();
        entityWrapper.eq(activityTemplateId != null, "ar.activity_template_id", activityTemplateId);
        String prescriptionName = activityDataDTO.getPrescriptionName();
        entityWrapper.eq(StringUtils.isNotBlank(prescriptionName), "ar.prescription_name", prescriptionName);
        String patientName = activityDataDTO.getPatientName();
        entityWrapper.like(StringUtils.isNotBlank(patientName), "ar.patient_name", patientName);
        String doctorName = activityDataDTO.getDoctorName();
        entityWrapper.eq(StringUtils.isNotBlank(doctorName), "ar.doctor_name", doctorName);
        Long patientId = activityDataDTO.getPatientId();
        entityWrapper.like(patientId != null, "ar.patient_id", patientId);
        Long doctorId = activityDataDTO.getDoctorId();
        entityWrapper.eq(doctorId != null, "ar.doctor_id", doctorId);
        Integer cureStatus = activityDataDTO.getCureStatus();
        entityWrapper.eq(cureStatus != null, "ar.cure_status", cureStatus);
        Integer accountStatus = activityDataDTO.getAccountStatus();
        entityWrapper.eq(accountStatus != null, "ar.account_status", accountStatus);
        String dateGte = pageParamsVO.getDateGte();
        String dateLte = pageParamsVO.getDateLte();
        entityWrapper.ge(dateGte != null, "ar.created_at", dateGte);
        entityWrapper.le(dateLte != null, "ar.created_at", dateLte);
        return entityWrapper;
    }

    public int length(String value) {
        int valueLength = 0;
        String chinese = "[\u0391-\uFFE5]";
        /* 获取字段值的长度，如果含中文字符，则每个中文字符长度为2，否则为1 */
        for (int i = 0; i < value.length(); i++) {
            /* 获取一个字符 */
            String temp = value.substring(i, i + 1);
            /* 判断是否为中文字符 */
            if (temp.matches(chinese)) {
                /* 中文字符长度为2 */
                valueLength += 2;
            } else {
                /* 其他字符长度为1 */
                valueLength += 1;
            }
        }
        return valueLength;
    }
}
