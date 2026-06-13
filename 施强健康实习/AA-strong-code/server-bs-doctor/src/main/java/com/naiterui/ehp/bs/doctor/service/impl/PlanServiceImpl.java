package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.form.model.response.form.FormResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.bo.recommend.OrderRecommendBO;
import com.naiterui.ehp.bp.bo.survey.*;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bs.doctor.config.CustomFormConfig;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.dao.mongo.JinshujuInfoDao;
import com.naiterui.ehp.bs.doctor.dao.mongo.SurveyResultDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.doctor.domain.*;
import com.naiterui.ehp.bs.doctor.enums.DrugCycleUnitEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.ImFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectManageFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.UserFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.mapper.SurveyMapper;
import com.naiterui.ehp.bs.doctor.mapper.SurveyShieldMapper;
import com.naiterui.ehp.bs.doctor.prodocl.SurveyQa;
import com.naiterui.ehp.bs.doctor.prodocl.SurveyResult;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IPAService;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.service.ISurveyService;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import com.naiterui.ehp.bs.doctor.utils.SurveyUtils;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.constants.JinshujuConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.text.ParseException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:28
 * @since 1.0.0
 */
@Slf4j
@Service
public class PlanServiceImpl implements IPlanService {

    @Autowired
    private IPlanDao planDao;
    @Autowired
    private IPatientDao patientDao;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private IDrPatientRemarkDao drPatientRemarkDao;
    @Autowired
    private IPlanTimeDao planTimeDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IBsUserInfoDao bsUserInfoDao;
    @Autowired
    private IPlanSendDao planSendDao;
    @Autowired
    private ISurveySendDao surveySendDao;
    @Autowired
    private ISurveyDao surveyDao;
    @Autowired
    private ISurveySendReportDao surveySendReportDao;
    @Autowired
    private JinshujuInfoDao jinshujuInfoDao;
    @Autowired
    private SurveyResultDao surveyResultDao;
    @Autowired
    private ISurveyDepartmentDao surveyDepartmentDao;
    @Autowired
    private ImFeignClient imFeignClient;
    @Autowired
    private IPAService ipaService;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private PatientFeignClient patientFeignClient;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Resource
    private NewImServiceImpl newImService;
    @Resource
    private SurveyMapper surveyMapper;

    @Resource
    private SurveyShieldMapper surveyShieldMapper;

    @Resource
    private ActivityProjectManageFeignPlus activityProjectManageFeignPlus;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private ISurveyService surveyService;

    @Value("${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @Value("${doctor.scale.center.common.list.max.size:5}")
    private Integer doctorScaleCenterCommonListMaxSize;

    @Override
    public void saveOrUpdatePlan(PlanDetailVO param, Long doctorId) throws BusinessException {
        //兼容旧接口
        List<Long> surveyIdParamList = Optional.ofNullable(param.getSurveyIdList()).orElse(new ArrayList<>());
        if (param.getSurveyId() != null) {
            surveyIdParamList.add(param.getSurveyId());
        }
        surveyIdParamList = surveyIdParamList.stream().distinct().collect(Collectors.toList());
        param.setSurveyIdList(surveyIdParamList);

        if (null != param.getId()) {
            // 编辑
            Plan plan = planDao.getByDoctorIdAndId(param.getId(), doctorId);
            if (null == plan) {
                throw new BusinessException(ExceptionCodes.SURVEY_PLAN_NOT_MATCH_DOCTOR);
            }
            // 重复名称校验
            if (!StringUtils.isEmpty(param.getName())) {
                List<Plan> nameList = this.planDao.findByNameAndDoctorIdAndNotId(param.getName(), doctorId, plan.getId());
                if (!CollectionUtils.isEmpty(nameList)) {
                    // 名称出现重复，请重新编辑名称
                    throw new BusinessException(ExceptionCodes.SURVEY_PLAN_NAME_REPEAT);
                }
            }

            //更新plan
            this.operatorPlanByPlanDetailVOAndDoctorId(param, plan);

            if (!CollectionUtils.isEmpty(param.getDays())) {
                // 修改执行日信息
                planDao.deletePlanDayByPlanId(plan.getId());
                // 去重
                Set<Integer> days = param.getDays().stream().collect(Collectors.toSet());
                days.stream().forEach(s -> {
                    PlanTime planTime = PlanTime.builder().createdAt(new Date()).day(s).planId(plan.getId()).build();
                    planTimeDao.save(planTime);
                });
            }
        } else {
            // 新增
            // 参数校验
            if (StringUtils.isEmpty(param.getName()) || CollUtil.isEmpty(param.getSurveyIdList()) || null == param.getType() || null == doctorId || CollectionUtils.isEmpty(param
                    .getDays())) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // 名称重复校验
            List<Plan> nameList = this.planDao.findByName(param.getName(), doctorId);
            if (!CollectionUtils.isEmpty(nameList)) {
                // 名称出现重复，请重新编辑名称
                throw new BusinessException(ExceptionCodes.SURVEY_PLAN_NAME_REPEAT);
            }

            //保存plan
            Plan parentPlan = this.savePlanByPlanDetailVOAndDoctorId(param, doctorId);

            // 去重
            Set<Integer> days = param.getDays().stream().collect(Collectors.toSet());
            // 执行日信息入库
            days.stream().forEach(s -> {
                PlanTime planTime = PlanTime.builder().createdAt(new Date()).day(s).planId(parentPlan.getId()).build();
                planTimeDao.save(planTime);
            });
        }
    }

    /**
     * 更新计划，存在多个量表
     */
    private void operatorPlanByPlanDetailVOAndDoctorId(PlanDetailVO param, Plan plan) {
        plan.setName(!StringUtils.isEmpty(param.getName()) ? param.getName() : plan.getName());
        plan.setChangedAt(new Date());
        plan.setRemark(!StringUtils.isEmpty(param.getRemark()) ? param.getRemark() : plan.getRemark());
        plan.setType(null != param.getType() ? param.getType() : plan.getType());
        plan.setSurveyId(0L);
        planDao.update(plan);

        List<Plan> planList = Optional.ofNullable(planDao.getPlanByParentId(plan.getId()))
                .orElse(new ArrayList<>());
        final Map<Long, Plan> surveyIdMap = planList.stream().collect(Collectors.toMap(Plan::getSurveyId, x -> x));
        final List<Long> surveyIdList = planList.stream().map(Plan::getSurveyId).collect(Collectors.toList());
        final List<Long> surveyIdParamList = param.getSurveyIdList();
        log.info("原来的量表:{}", surveyIdList);
        log.info("变更的量表:{}", surveyIdParamList);

        //新增
        final List<Long> addSurveyIdList = surveyIdParamList.stream().filter(item -> !surveyIdList.contains(item)).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(addSurveyIdList)){
            addSurveyIdList.forEach(surveyId -> {
                Plan addPlan = BeanMapper.map(plan, Plan.class);
                addPlan.setId(null)
                        .setParentId(plan.getId())
                        .setSurveyId(surveyId)
                        .setName(null)
                        .setType(YesNoEnum.NO.getValue())
                        .setRemark(null);
                planDao.save(addPlan);
            });
        }

        //删除
        final List<Long> deleteSurveyIdList = surveyIdList.stream().filter(item -> surveyIdMap.get(item).getAvailable() && !Objects.equals(0L, item) && !surveyIdParamList.contains(item)).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(deleteSurveyIdList)){
            deleteSurveyIdList.forEach(surveyId ->{
                Plan deletePlan = surveyIdMap.get(surveyId);
                deletePlan.setAvailable(Boolean.FALSE);
                planDao.update(plan);
            });
        }
    }

    /**
     * 保存计划，存在多个量表
     */
    private Plan savePlanByPlanDetailVOAndDoctorId(PlanDetailVO param, Long doctorId) {
        Plan parentPlan = Plan.builder()
                .createdAt(new Date())
                .name(param.getName())
                .remark(param.getRemark())
                .parentId(0L)
                .surveyId(0L)
                .type(param.getType())
                .doctorId(doctorId)
                .available(true)
                .build();
        planDao.save(parentPlan);

        final List<Long> surveyIdList = param.getSurveyIdList().stream().distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(param.getSurveyIdList())) {
            surveyIdList.forEach(surveyId -> {
                Plan plan = Plan.builder()
                        .createdAt(new Date())
                        .parentId(parentPlan.getId())
                        .surveyId(surveyId)
                        .doctorId(doctorId)
                        .available(true)
                        .build();
                planDao.save(plan);
            });
        }
        return parentPlan;
    }

    @Override

    public List<PlanVO> planList(Long doctorId) throws BusinessException {
        List<Plan> plans = planDao.getPlanByDoctorId(doctorId);
        List<PlanVO> result = new ArrayList<>();
        Optional.ofNullable(plans).ifPresent(s -> s.forEach(k -> result.add(PlanVO.builder().id(k.getId()).name(k.getName()).build())));
        return result;
    }

    @Override
    public PlanDetailVO planDetail(Long id) throws BusinessException {
        //1.查找计划对应的多个量表
        Plan plan = this.planDao.get(id);
        if (null == plan) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //兼容旧历史数据
        List<Plan> planByParentId = this.planDao.getPlanByParentId(plan.getId());
        PlanDetailVO result = new PlanDetailVO();
        BeanUtils.copyProperties(plan, result);

        //2.查询量表名字
        List<Long> surveyIdList = planByParentId.stream()
                .filter(surveyPlan -> !Objects.equals(surveyPlan.getSurveyId(),0L))
                .map(Plan::getSurveyId).sorted().collect(Collectors.toList());
        log.info("已排序，计划中的多个量表:{}", surveyIdList);
        AssertUtils.isTrue(CollUtil.isNotEmpty(surveyIdList), "没有随访量表");
        result.setSurveyIdList(surveyIdList);
        result.setSurveyId(surveyIdList.get(0));
        List<Survey> surveyList = this.surveyDao.getSurveyByIdList(surveyIdList);
        final List<String> surveyNameList = surveyList.stream().map(Survey::getName).collect(Collectors.toList());
        AssertUtils.isTrue(CollUtil.isNotEmpty(surveyNameList), "未找到随访量表");
        result.setSurveyNameList(surveyNameList);
        result.setSurveyName(surveyNameList.get(0));

        // 随访执行时间表
        List<PlanTime> planTimes = planTimeDao.getByPlanId(plan.getId());
        List<Integer> days = planTimes.stream().map(k -> k.getDay()).collect(Collectors.toList());
        result.setDays(days);
        return result;
    }

    /**
     * 获取某医生对应科室下的问卷列表
     *
     * @param doctorId
     * @param keyword
     *
     * @return
     */
    @Override
    public List<SurveyVO> surveyList(Long doctorId, String keyword, String projectCode) {
        return getOldSurveyVOList(doctorId, keyword, projectCode);
    }

    @Override
    public List<SurveyVO> surveyListV2(Long doctorId, String keyword, String projectCode, Long departmentId) {
        return getNewSurveyVOList(doctorId, keyword, projectCode, departmentId);
    }

    /**
     * 新量表列表兼容老随访量表列表、项目量表列表（量表中心逻辑）
     */
    private List<SurveyVO> getNewSurveyVOList(Long doctorId, String keyword, String projectCode, Long departmentId) {
        // 还需要兼容老随访量表逻辑（因此还是要查出来老随访）
        List<SurveyVO> oldSurveyVOList = getOldSurveyVOListByScaleCenter(doctorId, keyword, projectCode, departmentId);
        // 获取新量表数据（按优先级处理）
        List<SurveyVO> newSurveyVOList = getNewSurveyVOListByScaleCenter(doctorId, keyword, projectCode, departmentId);
        // 合并
        List<SurveyVO> result = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(oldSurveyVOList)) {
            result.addAll(oldSurveyVOList);
        }
        if (CollectionUtil.isNotEmpty(newSurveyVOList)) {
            result.addAll(newSurveyVOList);
        }
        // 有些配置的量表不需要在随访量表中展示，需要进行过滤
        List<Long> doctorSurveyBlackList = customFormConfig.getDoctorSurveyBlackList();
        if (CollUtil.isNotEmpty(doctorSurveyBlackList)) {
            result = result.stream().filter(item -> !doctorSurveyBlackList.contains(item.getId())).collect(Collectors.toList());
        }
        return result.stream().sorted(Comparator.comparing(SurveyVO::getScaleSort)).collect(Collectors.toList());
    }

    /**
     * 获取老随访量表数据（新量表中心逻辑）
     */
    private List<SurveyVO> getOldSurveyVOListByScaleCenter(Long doctorId, String keyword, String projectCode, Long departmentId) {
        if (ObjectUtil.isNotNull(departmentId)) {
            // 按照科室搜索对应的老随访量表
            List<SurveyVO> surveyVOList = planDao.getSurveyByDepartmentAndKeyword(Math.toIntExact(departmentId), keyword);
            if (CollectionUtil.isEmpty(surveyVOList)) {
                return Lists.newArrayList();
            }
            List<Long> surveyIdList = surveyVOList.stream().map(SurveyVO::getId).collect(Collectors.toList());
            Map<Long, List<Integer>> surveyDepartmentMap = surveyDepartmentDao.findSurveyDepartmentMap(surveyIdList);
            if (MapUtil.isEmpty(surveyDepartmentMap)) {
                return Lists.newArrayList();
            }
            // 查询量表中心配置的主键ID
            Map<Long, ScaleSimpleVO> scaleSimpleMapByScaleId = queryScaleCenterIdMap(surveyIdList);
            if (MapUtil.isEmpty(scaleSimpleMapByScaleId)) {
                return Lists.newArrayList();
            }
            return surveyVOList.stream()
                    .filter(s -> {
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
                        return ObjectUtil.isNotNull(scaleSimpleVO);
                    }).peek(s -> {
                        s.setSurveyType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
                        s.setBusinessType(YesNoEnum.NO.getValue());
                        List<Integer> departmentIdList = surveyDepartmentMap.get(s.getId());
                        if (CollectionUtil.isNotEmpty(departmentIdList)) {
                            s.setBusinessCodeList(departmentIdList.stream().map(String::valueOf).collect(Collectors.toList()));
                        }
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
                        // 赋值量表中心配置的主键ID
                        s.setId(scaleSimpleVO.getScaleCenterId());
                        s.setScaleSort(scaleSimpleVO.getScaleSort());
                    }).collect(Collectors.toList());
        }
        if (Objects.isNull(doctorId)) {
            // 系统级查询：查询所有可用量表
            LambdaQueryWrapper<Survey> queryWrapper = Wrappers.<Survey>lambdaQuery().eq(Survey::getType, YesNoEnum.YES.getValue())
                    .eq(Survey::getAvailable, 1)
                    .orderByDesc(Survey::getSort);
            List<Survey> surveyList = surveyMapper.selectList(queryWrapper);
            if (CollectionUtil.isEmpty(surveyList)) {
                return Lists.newArrayList();
            }
            List<Long> surveyIdList = surveyList.stream().map(Survey::getId).collect(Collectors.toList());
            Map<Long, List<Integer>> surveyDepartmentMap = surveyDepartmentDao.findSurveyDepartmentMap(surveyIdList);
            if (MapUtil.isEmpty(surveyDepartmentMap)) {
                return Lists.newArrayList();
            }
            // 查询量表中心配置的主键ID
            Map<Long, ScaleSimpleVO> scaleSimpleMapByScaleId = queryScaleCenterIdMap(surveyIdList);
            if (MapUtil.isEmpty(scaleSimpleMapByScaleId)) {
                return Lists.newArrayList();
            }
            return surveyList.stream()
                    .filter(s -> {
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
                        return ObjectUtil.isNotNull(scaleSimpleVO);
                    }).map(x -> {
                        SurveyVO surveyVO = new SurveyVO();
                        BeanUtils.copyProperties(x, surveyVO);
                        surveyVO.setSurveyType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
                        // 科室量表
                        surveyVO.setBusinessType(YesNoEnum.NO.getValue());
                        // 科室ID
                        List<Integer> departmentIdList = surveyDepartmentMap.get(surveyVO.getId());
                        if (CollectionUtil.isNotEmpty(departmentIdList)) {
                            surveyVO.setBusinessCodeList(departmentIdList.stream().map(String::valueOf).collect(Collectors.toList()));
                        }
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(surveyVO.getId());
                        // 赋值量表中心配置的主键ID
                        surveyVO.setId(scaleSimpleVO.getScaleCenterId());
                        surveyVO.setScaleSort(scaleSimpleVO.getScaleSort());
                        return surveyVO;
                    })
                    .filter(s -> CollectionUtil.isNotEmpty(s.getBusinessCodeList()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isEmpty(projectCode)) {
            // 医生级查询：根据医生科室查询
            Doctor doctor = doctorMapper.selectById(doctorId);
            Integer curDepartmentId = doctor.getDepartmentId();
            List<SurveyVO> surveyVOList = planDao.getSurveyByDepartmentAndKeyword(curDepartmentId, keyword);
            if (CollectionUtil.isEmpty(surveyVOList)) {
                return Lists.newArrayList();
            }
            List<Long> surveyIdList = surveyVOList.stream().map(SurveyVO::getId).collect(Collectors.toList());
            Map<Long, List<Integer>> surveyDepartmentMap = surveyDepartmentDao.findSurveyDepartmentMap(surveyIdList);
            if (MapUtil.isEmpty(surveyDepartmentMap)) {
                return Lists.newArrayList();
            }
            // 查询量表中心配置的主键ID
            Map<Long, ScaleSimpleVO> scaleSimpleMapByScaleId = queryScaleCenterIdMap(surveyIdList);
            if (MapUtil.isEmpty(scaleSimpleMapByScaleId)) {
                return Lists.newArrayList();
            }
            return surveyVOList.stream()
                    .filter(s -> {
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
                        return ObjectUtil.isNotNull(scaleSimpleVO);
                    }).peek(s -> {
                        s.setSurveyType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
                        s.setBusinessType(YesNoEnum.NO.getValue());
                        List<Integer> departmentIdList = surveyDepartmentMap.get(s.getId());
                        if (CollectionUtil.isNotEmpty(departmentIdList)) {
                            s.setBusinessCodeList(departmentIdList.stream().map(String::valueOf).collect(Collectors.toList()));
                        }
                        ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
                        // 赋值量表中心配置的主键ID
                        s.setId(scaleSimpleVO.getScaleCenterId());
                        s.setScaleSort(scaleSimpleVO.getScaleSort());
                    }).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 获取老量表在新量表中心的ID映射
     *
     * @param surveyIdList
     * @return
     */
    private Map<Long, ScaleSimpleVO> queryScaleCenterIdMap(List<Long> surveyIdList) {
        if (CollectionUtil.isEmpty(surveyIdList)) {
            return Maps.newHashMap();
        }
        ScaleCenterBaseParam scaleCenterBaseParam = ScaleCenterBaseParam.builder()
                .scaleIdList(surveyIdList)
                .scaleType(ScaleCenterTypeEnum.OLD_SURVEY.getValue())
                .build();
        List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleCenterByScaleTypeAndScaleIdList(scaleCenterBaseParam);
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Maps.newHashMap();
        }
        Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleId, dto -> dto, (v1, v2) -> v1));
        if (MapUtil.isEmpty(scaleSimpleMap)) {
            return Maps.newHashMap();
        }
        return scaleSimpleMap;
    }

    /**
     * 获取新量表数据（新量表中心逻辑）
     */
    private List<SurveyVO> getNewSurveyVOListByScaleCenter(Long doctorId, String keyword, String projectCode, Long departmentId) {
        if (StrUtil.isNotEmpty(projectCode)) {
            // 【医生端】按照项目标签搜索（老逻辑）
            ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageFeignPlus.getByCode(projectCode);
            if (Objects.isNull(activityManageInfoResponse)) {
                return Lists.newArrayList();
            }
            List<Long> scaleIds = activityManageInfoResponse.getScaleIds();
            if (CollectionUtil.isEmpty(scaleIds)) {
                return Lists.newArrayList();
            }
            Long scaleId = scaleIds.get(0);
            ScaleSimpleVO scaleSimpleVO = userFeignPlus.queryScaleSimpleByScaleTypeAndScaleId(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue(), scaleId);
            if (ObjectUtil.isNull(scaleSimpleVO)) {
                return Lists.newArrayList();
            }
            List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(scaleIds);
            return buildNewProjectSurveyVOList(formResponses, activityManageInfoResponse, scaleSimpleVO);
        }
        if (ObjectUtil.isNotNull(departmentId)) {
            // 【医生端】按照科室搜索
            List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.searchScaleCenterByDepartmentId(departmentId);
            return buildNewSurveyVOList(scaleSimpleVOList);
        }
        if (ObjectUtil.isNotNull(doctorId)) {
            // 查询医生所处科室下的量表（即按照科室查询）
            DoctorInfoVO doctorInfoVO = doctorService.getDoctorByIdOrUcId(null, doctorId);
            if (ObjectUtil.isNull(doctorInfoVO)) {
                return Lists.newArrayList();
            }
            Integer currentDepartmentId = doctorInfoVO.getDepartmentId();
            List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.searchScaleCenterByDepartmentId(Long.valueOf(currentDepartmentId));
            if (StrUtil.isNotEmpty(keyword)) {
                // 按照关键字搜索
                List<ScaleSimpleVO> searchScaleSimpleVOList = userFeignPlus.searchScaleCenterBySearchKey(AccountTypeEnum.DOCTOR.getValue(), keyword);
                if (ObjectUtil.equals(AccountTypeEnum.DOCTOR.getValue(), UserUtil.getRole())) {
                    // 医生端搜索，搜索所有的量表（使用searchScaleSimpleVOList）
                    return buildNewSurveyVOList(searchScaleSimpleVOList);
                } else if (ObjectUtil.equals(AccountTypeEnum.ASSISTANT.getValue(), UserUtil.getRole())) {
                    // BD端搜索，搜索医生关联科室下的量表（需要过滤，科室下量表过滤一下key搜索的列表）
                    if (CollectionUtil.isNotEmpty(searchScaleSimpleVOList) && CollectionUtil.isNotEmpty(scaleSimpleVOList)) {
                        // 取两者的交集：既在科室下又匹配搜索关键词的量表
                        Set<Long> departmentScaleCenterIds = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleCenterId).collect(Collectors.toSet());

                        List<ScaleSimpleVO> filteredScaleSimpleVOList = searchScaleSimpleVOList.stream()
                                .filter(scale -> departmentScaleCenterIds.contains(scale.getScaleCenterId()))
                                .collect(Collectors.toList());

                        return buildNewSurveyVOList(filteredScaleSimpleVOList);
                    } else {
                        // 如果任一列表为空，则返回空结果
                        return Lists.newArrayList();
                    }
                }
            }
            return buildNewSurveyVOList(scaleSimpleVOList);
        }
        return Lists.newArrayList();
    }

    private List<SurveyVO> getOldSurveyVOList(Long doctorId, String keyword, String projectCode) {
        // 如果医生为空，返回所有老量表
        if (Objects.isNull(doctorId)) {
            LambdaQueryWrapper<Survey> queryWrapper = Wrappers.<Survey>lambdaQuery().eq(Survey::getType, YesNoEnum.YES.getValue())
                    .eq(Survey::getAvailable, 1)
                    .orderByDesc(Survey::getSort);
            List<Survey> surveyList = surveyMapper.selectList(queryWrapper);
            return surveyList.stream().map(x -> {
                SurveyVO surveyVO = new SurveyVO();
                BeanUtils.copyProperties(x, surveyVO);
                return surveyVO;
            }).collect(Collectors.toList());
        }
        // 如果项目为空，表示查询医生关联的老量表
        if (StringUtils.isEmpty(projectCode)) {
            Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
            Integer departmentId = doctor.getDepartmentId();
            return planDao.getSurveyByDepartmentAndKeyword(departmentId, keyword);
        }
        // 如果项目不为空，查询项目关联的新老量表
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageFeignPlus.getByCode(projectCode);
        if (Objects.isNull(activityManageInfoResponse)) {
            return Collections.emptyList();
        }
        List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(activityManageInfoResponse.getScaleIds());
        return buildSurveyVOList(formResponses, activityManageInfoResponse);
    }

    @Override
    public List<SurveyVO> commonList(Long doctorId) {
        DoctorInfoVO doctorInfoVO = doctorService.getDoctorByIdOrUcId(UserUtil.getUserId(), doctorId);
        if (ObjectUtil.isNull(doctorInfoVO)) {
            return Lists.newArrayList();
        }
        List<SurveyVO> surveyVOList = new ArrayList<>();
        // 查询老量表
        List<SurveyVO> oldSurveyVO = getOldSurveySendCount(doctorInfoVO);

        // 查询新量表
        List<SurveyVO> newSurveyVO = getNewSurveySendCount(doctorInfoVO);

        if (CollectionUtil.isNotEmpty(oldSurveyVO)) {
            surveyVOList.addAll(oldSurveyVO);
        }
        if (CollectionUtil.isNotEmpty(newSurveyVO)) {
            surveyVOList.addAll(newSurveyVO);
        }
        // 取前5条数据
        return surveyVOList.stream().sorted(Comparator.comparing(SurveyVO::getSendCount).reversed()).limit(doctorScaleCenterCommonListMaxSize).collect(Collectors.toList());
    }

    /**
     * 查询老随访量表发送情况
     */
    private List<SurveyVO> getOldSurveySendCount(DoctorInfoVO doctorInfoVO) {
        // 查询该医生的量表发送情况
        Map<Long, Long> surveySendCountByUcDoctorId = surveySendDao.findSurveySendCountByUcDoctorId(doctorInfoVO.getUcUserId());
        if (MapUtil.isEmpty(surveySendCountByUcDoctorId)) {
            return Lists.newArrayList();
        }
        Set<Long> surveyIdList = surveySendCountByUcDoctorId.keySet();

        List<Survey> surveyList = surveyMapper.selectBatchIds(surveyIdList);
        surveyList = surveyList.stream().filter(s -> ObjectUtil.equals(true, s.getAvailable())).collect(Collectors.toList());

        // 获取所属科室，用于客户端回填
        Map<Long, List<Integer>> surveyDepartmentMap = surveyDepartmentDao.findSurveyDepartmentMap(new ArrayList<>(surveyIdList));
        if (MapUtil.isEmpty(surveyDepartmentMap)) {
            return Lists.newArrayList();
        }
        // 查询量表中心配置的主键ID
        Map<Long, ScaleSimpleVO> scaleSimpleMapByScaleId = queryScaleCenterIdMap(new ArrayList<>(surveyIdList));
        if (MapUtil.isEmpty(scaleSimpleMapByScaleId)) {
            return Lists.newArrayList();
        }
        return surveyList.stream().filter(s -> {
            ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(s.getId());
            return ObjectUtil.isNotNull(scaleSimpleVO);
        }).map(s -> {
            SurveyVO surveyVO = new SurveyVO();
            BeanUtils.copyProperties(s, surveyVO);
            surveyVO.setSurveyType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
            // 科室量表
            surveyVO.setBusinessType(YesNoEnum.NO.getValue());
            // 科室ID
            List<Integer> departmentIdList = surveyDepartmentMap.get(surveyVO.getId());
            if (CollectionUtil.isNotEmpty(departmentIdList)) {
                surveyVO.setBusinessCodeList(departmentIdList.stream().map(String::valueOf).collect(Collectors.toList()));
            }
            // 发送次数
            Long sendCount = surveySendCountByUcDoctorId.get(surveyVO.getId());
            if (ObjectUtil.isNotNull(sendCount)) {
                surveyVO.setSendCount(Math.toIntExact(sendCount));
            }
            ScaleSimpleVO scaleSimpleVO = scaleSimpleMapByScaleId.get(surveyVO.getId());
            // 赋值量表中心配置的主键ID
            surveyVO.setId(scaleSimpleVO.getScaleCenterId());
            return surveyVO;
        }).collect(Collectors.toList());
    }

    /**
     * 查询新量表发送情况
     */
    private List<SurveyVO> getNewSurveySendCount(DoctorInfoVO doctorInfoVO) {
        List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleCenterSendListByUserTypeAndUcUserId(UserUtil.getRole(), doctorInfoVO.getUcUserId());
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Lists.newArrayList();
        }
        return buildNewSurveyVOList(scaleSimpleVOList);
    }

    /**
     * 使用计划
     */
    @Override
    public void saveUsePlan(UsePlanParamVO param) throws BusinessException {
        Plan plan = planDao.get(param.getPlanId());
        List<Plan> planByParentId = planDao.getPlanByParentId(plan.getId());
        List<Long> surveyIdList = planByParentId.stream().map(Plan::getSurveyId)
                .filter(surveyId -> !Objects.equals(0L, surveyId)).collect(Collectors.toList());
        List<Survey> surveyByIdList = surveyDao.getSurveyByIdList(surveyIdList);

        List<PlanTime> planTimes = planTimeDao.getByPlanId(param.getPlanId());
        List<String> planDetail = new ArrayList<>();
        Optional.ofNullable(planTimes).ifPresent(times -> times.forEach(t -> {
            planDetail.add("第" + t.getDay() + "天");
        }));

        for (Survey survey : surveyByIdList) {
            // 调用IM内部接口
            Long consultSessionId = imFeignClient.sendSurveyPlan(SurveyPlanSendBO
                    .builder()
                    .patientId(param.getPatientId())
                    .doctorId(param.getDoctorId())
                    .planRecordId(param.getPlanId())
                    .surveyTitle(survey.getName())
                    .planTitle(plan.getName())
                    .planType(plan.getType())
                    .planDetail(planDetail)
                    .build());

            //保存计划发送记录
            PlanSend planSend = PlanSend.builder()
                    .planId(param.getPlanId())
                    .createdAt(new Date())
                    .doctorId(param.getDoctorId())
                    .patientId(param.getPatientId())
                    .type(PlanSend.PLAN_SEND_TYPE_PLAN)
                    //设置IM会话ID
                    .sessionId(consultSessionId)
                    .build();
            Long planSendId = planSendDao.save(planSend);

            //生成计划所需要的随访推送记录
            if (!CollectionUtils.isEmpty(planTimes)) {
                int planNumber = 0;
                Doctor doctor = getDoctor(param.getDoctorId());
                for (PlanTime planTime : planTimes) {
                    planNumber++;
                    //录入发送记录
                    SurveySend surveySend = SurveySend.builder()
                            .surveyId(survey.getId()).surveyUrl(survey.getUrl())
                            .doctorId(param.getDoctorId()).patientId(param.getPatientId())
                            .planSendId(planSendId).sessionId(consultSessionId)
                            .planId(plan.getId()).planDay(planTime.getDay()).planNumber(planNumber)
                            .status(SurveySend.STATUS_INIT)
                            .build();
                    surveySend.fillSurveySendNewField(survey, doctor.getName());
                    log.info("要保存的发送量表数据：{}",surveySend);
                    surveySendDao.save(surveySend);
                }
            }
        }
    }

    private Doctor getDoctor(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
		if (doctor == null) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生不存在");
		}
		return doctor;
	}

    /**
     * 如果健康管家存在，则返回健康管家姓名，否则返回医生姓名
     */
    private String getSendPerson(Long doctorId, Long businessId) throws BusinessException {
    	if (businessId != null && businessId > 0) {
    		BsUserInfo bsUserInfo = bsUserInfoDao.get(businessId);
    		if (bsUserInfo == null) {
    			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "健康管家不存在");
    		}
    		return bsUserInfo.getUserName();
    	}
    	Doctor doctor = getDoctor(doctorId);
    	return doctor.getName();
    }

    @Override
    public void saveUseSurvey(UseSurveyParamVO param) throws BusinessException {
    	saveUseSurvey(param, null);
    }

    @Override
    public void saveUseSurvey(UseSurveyParamVO param, MedicationRecomBO recom) throws BusinessException {
    	Survey survey = surveyDao.get(param.getSurveyId());
    	//获取发送人姓名
    	String sendPerson = getSendPerson(param.getDoctorId(), param.getBusinessId());

        PlanSend planSend = PlanSend.builder()
        		.surveyId(param.getSurveyId())
        		.doctorId(param.getDoctorId()).patientId(param.getPatientId())
        		.createdAt(new Date()).build();
        if (Survey.TYPE_NEW.equals(survey.getType())) {
        	planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY_NEW);
        } else {
        	planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY);
        }
        Long planSendId = planSendDao.save(planSend);

        boolean isManualSendSurvey = Survey.SEND_METHOD_MANUAL.equals(survey.getSendMethod());
        Date sendTime = new Date(param.getSendTime());
        // 录入发送记录
        SurveySend surveySend = SurveySend.builder()
                                          .sendAt(sendTime)
                                          .surveyId(param.getSurveyId())
                                          .doctorId(param.getDoctorId())
                                          .patientId(param.getPatientId())
                                          .businessId(param.getBusinessId())
                                          .status(SurveySend.STATUS_INIT)
                                          .planSendId(planSendId)
                                          .surveyUrl(survey.getUrl())
                                          .build();
        surveySend.fillSurveySendNewField(survey, sendPerson);
        if (!isManualSendSurvey && recom != null) {
        	surveySend.setSessionId(recom.getSessionId());
        	surveySend.setRecomId(recom.getId());
        }
        Long surveySendId = surveySendDao.save(surveySend);

        // 如果发送时间在当前时间之后的1分钟内，则不走定时，直接发送。
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime result = localDateTime.plusMinutes(1);
        Date nowSendEndTime = Date.from(result.atZone(ZoneId.systemDefault()).toInstant());

        // 调用IM内部接口使用该问卷
        if (isManualSendSurvey) {
        	SurveyFormSendBO surveyFormSendBo = SurveyFormSendBO.builder()
        	        .formRecordId(param.getSurveyId())
        	        .formSendId(surveySendId)
        	        .formTime(sendTime).formTitle(survey.getName())
        	        .formUrl(survey.getUrl() + "?" + JinshujuConstants.JINSHUJU_EXTRA_KEY + "=" + surveySendId)
        	        .sendType(planSend.getType())
        	        .doctorId(param.getDoctorId()).patientId(param.getPatientId()).businessId(param.getBusinessId())
        	        .build();
            imFeignClient.sendSurveyForm(surveyFormSendBo);
        }

        if (sendTime.before(nowSendEndTime)) {
            // 立即发送
            this.send(surveySendId);
        } else {
        	//增加定时任务处理
            addCustomerTask(surveySendId, sendTime, surveySendId.toString());
        }
    }

//    private static SurveySend setSurveySendNewField(SurveySend surveySend, Survey survey, String sendPerson) {
//    	surveySend.setSurveyName(survey.getName());
//    	surveySend.setSurveyType(survey.getType());
//    	surveySend.setSendMethod(survey.getSendMethod());
//    	surveySend.setSendPerson(sendPerson);
//    	if (surveySend.getBusinessId() == null) {
//    		surveySend.setBusinessId(0L);
//    	}
//    	surveySend.setSurveyScore(0);
//    	surveySend.setCreatedAt(new Date());
//    	if (surveySend.getActivityFlag() == null){
//    	    surveySend.setActivityFlag(0);
//        }
//        if (surveySend.getAdPlanId() == null) {
//            surveySend.setAdPlanId(0L);
//        }
//        if (surveySend.getRecomId() == null) {
//            surveySend.setRecomId(0L);
//        }
//        if (surveySend.getOnLine() == null) {
//            surveySend.setOnLine(0);
//        }
//    	return surveySend;
//    }

    /**
	 * 增加定时任务处理
	 * @param surveySendId 随访量表推送ID
	 * @param sendTime 发送时间
	 * @param unionId 自定义任务业务id
	 */
	private static void addCustomerTask(Long surveySendId, Date sendTime, String unionId) {
		try {
			String scheduleHost = ConfigUtil.getString("schedule.host.url");
			String refreshTimeStr = DateUtil.formatDate(sendTime, DateUtil.CRON_TIME_FORMAT);
			//String rollbackUrl = ConfigUtil.getString("survey.send.rollback.url");
			String rollbackUrl = ConfigUtil.getString("survey.send.v2.rollback.url");
			Map<String, String> scheduleParam = new HashMap<>();
			scheduleParam.put("surveySendId", surveySendId.toString());
			scheduleParam.put("surveySendId", surveySendId.toString());

			log.info("使用随访量表定时添加，Host {}, 触发时间 {}, 回调地址 {}, 回调参数 {}", scheduleHost, refreshTimeStr,
					rollbackUrl, scheduleParam);
            ScheduleUtils.addCustomerTask(scheduleHost, refreshTimeStr,
                    ScheduleUtils.TASK_TYPE_SURVEY_SEND, unionId, rollbackUrl, scheduleParam);
        } catch (Exception e) {
            log.info("随访量表定时推送失败，参数为 surveySendId {}", surveySendId);
        }
	}

    /**
     * 患者详情问卷随访信息
     *
     * @param doctorId
     * @param patientId
     * @param pageParamsVO
     *
     * @return
     */
    @Override
    public PageVO<PatientSurveyInfoVO> getPatientSurveyInfo(Long doctorId, Long patientId, PageParamVO pageParamsVO) {
        Page<PlanSend> planSendPage = planSendDao.getPlanSendPage(doctorId, patientId, pageParamsVO.getPage(), pageParamsVO.getNum());
        List<PlanSend> planSends = planSendPage.getResult();
        // 结果记录信息
        List<PatientSurveyInfoVO> resultList = new ArrayList<>();

        // 问卷推送记录ID
        StringBuffer planSendIds = new StringBuffer();
        Optional.ofNullable(planSends).ifPresent(s -> s.forEach(planSend -> {
            if (PlanSend.PLAN_SEND_TYPE_SURVEY == planSend.getType().intValue()) {
                planSendIds.append(planSend.getId() + ",");
            }
        }));

        Optional.ofNullable(planSends).ifPresent(s -> s.forEach(planSend -> {
            PatientSurveyInfoVO resultVo = new PatientSurveyInfoVO();
            if (PlanSend.PLAN_SEND_TYPE_PLAN == planSend.getType().intValue()) {
                // 计划
                Plan plan = planDao.get(planSend.getPlanId());
                // 填写时间(取计划里最近的一个填写时间)
                Date sendAt = planSendDao.getMaxSendAtByPlanSendId(planSend.getId());
                resultVo.setSendAt(null != sendAt ? DateUtil.formatDate(sendAt, DateUtil.DATE_TIME_FORMAT) : null);
                // 发送时间(取计划里最近的一个发送时间)
                Date writingAt = planSendDao.getMaxWritingAtByPlanSendId(planSend.getId());
                resultVo.setWriteAt(null != writingAt ? DateUtil.formatDate(writingAt, DateUtil.DATE_TIME_FORMAT) : null);
                // 发送次数
                Integer maxNumbers = planSendDao.getMaxNumberByPlanSendId(planSend.getId());
                maxNumbers = null != maxNumbers ? maxNumbers : 0;
                // 完成次数
                Integer writingNum = planSendDao.getCountWritingNumByPlanSendId(planSend.getId());
                writingNum = null != writingNum ? writingNum : 0;
                // 总次数
                Integer times = planSendDao.getCountTimesByPlanId(planSend.getPlanId());
                // 发送次数
                resultVo.setSendNumber(maxNumbers + "/" + times);
                // 完成次数
                resultVo.setWriteNumber(writingNum + "/" + times);
                resultVo.setType(PlanSend.PLAN_SEND_TYPE_PLAN);
                resultVo.setName(plan.getName());
            } else if (PlanSend.PLAN_SEND_TYPE_SURVEY == planSend.getType().intValue()) {
                // 问卷
                // PatientSurveyVO patientSurveyVO = patientSurveyInfoMap.get(planSend.getId());
                List<SurveySend> surveySendList = surveySendDao.getSurveySendList(planSend.getId());
                SurveySend surveySend = !CollectionUtils.isEmpty(surveySendList) ? surveySendList.get(0) : null;
                Long surveyId = planSend.getSurveyId();
                Survey survey = surveyDao.get(surveyId);
                if (null != surveySend) {
                    resultVo.setWriteAt(null != surveySend.getWritingAt() ? DateUtil.formatDate(surveySend.getWritingAt(),
                            DateUtil.DATE_TIME_FORMAT) : null);
                    resultVo.setSendAt(null != surveySend.getSendAt() ? DateUtil.formatDate(surveySend.getSendAt(),
                            DateUtil.DATE_TIME_FORMAT) : null);
                    try {
                        resultVo.setLinkUrl(ConfigUtil.getString("followup.h5app.url") + URLEncoder.encode("[{\"recordId\":\"" + surveySend.getId() + "\"}]", "UTF-8"));
                    } catch (UnsupportedEncodingException e) {
                        log.warn("getPatientSurveyInfo setLinkUrl ERROR ; ", e);
                    }
                }
                resultVo.setName(null != survey ? survey.getName() : "");
                resultVo.setType(PlanSend.PLAN_SEND_TYPE_SURVEY);

            }
            resultVo.setSessionId(planSend.getSessionId());
            resultVo.setId(planSend.getId());
            resultVo.setPlanId(planSend.getPlanId());
            resultList.add(resultVo);
        }));
        return CustomizedPageConvertor.pageConvert(planSendPage, resultList);
    }

    @Override
    public Long saveOrUpdate(@RequestBody SurveyBO param) throws BusinessException {
        Long surveyId = param.getId();
        if (null != surveyId) {
            Survey survey = surveyDao.get(surveyId);
            if (null == survey) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            survey.setName(!StringUtils.isEmpty(param.getName()) ? param.getName() : survey.getName());
            survey.setUrl(!StringUtils.isEmpty(param.getUrl()) ? param.getUrl() : survey.getUrl());
            survey.setAvailable(null != param.getAvailable() ? param.getAvailable() : survey.getAvailable());
            surveyDao.update(survey);
        } else {
            Survey survey = Survey.builder().name(param.getName()).url(param.getUrl()).available(param.getAvailable()).build();
            survey.setCreatedAt(new Date());
            surveyId = surveyDao.save(survey);
        }
        return surveyId;
    }

    @Override
    public void saveSurveyDepartmentBatch(SurveyDepartmentListBO param) {
        if (null != param) {
            List<SurveyDepartmentBO> list = param.getList();
            list.forEach(s -> {
                SurveyDepartment department = SurveyDepartment
                        .builder()
                        .departmentId(s.getDepartmentId())
                        .surveyId(s.getSurveyId())
                        .createdAt(new Date())
                        .build();
                surveyDepartmentDao.save(department);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void send(Long surveySendId) throws BusinessException {
        SurveySend surveySend = surveySendDao.get(surveySendId);
        // 维护survey_send状态
        surveySend.setStatus(SurveySend.STATUS_SENDED);
        surveySendDao.update(surveySend);
        // 累加发送总数
        surveySendReportDao.updateSendCount(surveySend.getSurveyId(), 1);

        patientFeignClient.publishMessage(MsgPublishParamBO.builder()
                                                           .doctorId(surveySend.getDoctorId())
                                                           .patientId(surveySend.getPatientId())
                                                           .surveyRecordId(surveySendId + "")
                                                           .msgType(PatientMsgSendParamBO.MsgType.SURVEY)
                                                           .build());

        Long planId = surveySend.getPlanId();
        // 如果是计划类型的问卷推送，判断是否有下一次，有的话更新下一次推送的相关时间并建立定时
        if (planId != null) {
        	SurveySend nextSend = getNextSurveySend(surveySend);
        	if (nextSend != null) {
        		nextSend.setRecomId(surveySend.getRecomId());
            	updateSurveySendTime(nextSend, surveySend.getReferenceAt());
                // 增加定时任务处理
                addCustomerTask(nextSend.getId(), nextSend.getSendAt(), System.currentTimeMillis() + "");
        	}
        }
    }

    private SurveySend getNextSurveySend(SurveySend currentSend) {
    	List<SurveySend> sends = surveySendDao.findBySessionIdAndPlanSendId(currentSend.getSessionId(), currentSend.getPlanSendId());
    	if (!CollectionUtils.isEmpty(sends)) {
    		int sendSize = sends.size();
    		for (int i = 0; i < sendSize; i++) {
    			SurveySend send = sends.get(i);
    			if (send.getId().equals(currentSend.getId())) {
    				i++;
    				if (i < sendSize) {
    					SurveySend nextSend = sends.get(i);
    					if (nextSend.getReferenceAt() == null && nextSend.getSendAt() == null) {
    						return nextSend;
    					}
    				}
    			}
    		}
    	}
    	return null;
    }

    @Async
    @Override
    public void saveCloseSessionSurveySend(Long sessionId) throws BusinessException {
        log.info("会话结束随访计划逻辑处理，sessionId {}", sessionId);
        List<BigInteger> planSendIds = planSendDao.getSessionClosePlanSendId(sessionId);
        if (!CollectionUtils.isEmpty(planSendIds)) {
            for (BigInteger id : planSendIds) {
            	Long planSendId = id.longValue();
                log.info("会话结束随访处理， sessionId={}, planSendId={}", sessionId, planSendId);
                List<SurveySend> sends = surveySendDao.findBySessionIdAndPlanSendId(sessionId, planSendId);
                if (!CollectionUtils.isEmpty(sends)) {
                	SurveySend firstSend = sends.get(0);
                	updateSurveySendTime(firstSend, new Date());
                    // 增加定时任务处理
                    addCustomerTask(firstSend.getId(), firstSend.getSendAt(), System.currentTimeMillis() + "");
                }
            }
        }
    }

    private void updateSurveySendTime(SurveySend send, Date referenceAt) {
    	send.setReferenceAt(referenceAt);
    	send.setSendAt(getSendAt(referenceAt, send.getPlanDay()));
        surveySendDao.save(send);
    }

    /**
     * 问卷推送执行时间
     */
    public static Date getSendAt(Date referenceAt, Integer day) {
        LocalDateTime sendAt = referenceAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().plusDays(day);
        return Date.from(sendAt.atZone(ZoneId.systemDefault()).toInstant());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void planCallback(JinshujuInfo jinshujuInfo) throws BusinessException {
        String bizId = jinshujuInfo.getBizId();
        if (StringUtils.isBlank(bizId)) {
            log.warn("表单回调数据用户信息不完善，忽略处理");
            return;
        }
        Long recordId = Long.parseLong(bizId);

        //随访计划问卷
        SurveySend surveySend = surveySendDao.get(recordId);
        Long patientId = surveySend.getPatientId();
        surveySend.setWritingAt(new Date());
        surveySend.setChangedAt(new Date());
        surveySend.setStatus(SurveySend.STATUS_ANSWERED);
        this.surveySendDao.update(surveySend);

        Patient patient = patientMapper.selectById(patientId);
//        Patient patient = this.patientDao.get(patientId);
        jinshujuInfo.setOpenId(patient.getOpenId());
        this.jinshujuInfoDao.save(jinshujuInfo);

        // 金数据，数据回调结果处理保存
        List<SurveyQa> qaList = new ArrayList<>();
        jinshujuInfo.getQaList().forEach(jinshujuQA -> {
            String question = jinshujuQA.getType() == 99 ? "其他字段" : jinshujuQA.getQuestion();
            List<String> value = jinshujuQA.getAnswers().stream()
                                           .map(answer -> answer.replace("[", "").replace("]", ""))
                                           .collect(Collectors.toList());
            String key = jinshujuQA.getFiled();
            qaList.add(SurveyQa.builder().key(key).question(question).answers(value)
                               // 暂时答案存在http则认为是图片类型字段
                               .type(value.get(0).contains("http") ? 2 : 1)
                               .build());
        });
        Integer surveySendType = surveySend.getPlanId() == null ? SurveySend.SURVEY_TYPE_FORM : SurveySend.SURVEY_TYPE_PLAN;
        this.surveyResultDao.save(SurveyResult
                .builder()
                .createdAt(new Date())
                .formName(jinshujuInfo.getFormName()).qaList(qaList)
                .recordId(recordId).recordType(surveySendType).build());

        followUpNotice(recordId, jinshujuInfo.getFormName());
    }

    /**
     * 随访提交结果通知
     */
    @Override
    public void followUpNotice(Long surveySendId, String surveyName) {
    	SurveySend surveySend = surveySendDao.get(surveySendId);
    	Long doctorId = surveySend.getDoctorId();
        Patient patient = patientMapper.selectById(surveySend.getPatientId());
//        Patient patient = patientDao.get(surveySend.getPatientId());
    	DrPatientRemarkname remarkInfo = drPatientRemarkDao.getRemarkname(doctorId, patient.getId());
        String patientName = PatientUtil.getPatientName(patient, remarkInfo);
        String followLogoPath = ImageUrlUtil.genNoticePath(ConfigUtil.getString("img.notice.followup"));
        Integer surveySendType = surveySend.getPlanId() == null ? SurveySend.SURVEY_TYPE_FORM : SurveySend.SURVEY_TYPE_PLAN;
        try {
        	String followupContent = String.format("%s患者完成了「%s」，<a href='%s'>点击进行查看</a>",
            		patientName,
            		StringUtils.isNotBlank(surveyName) ? surveyName : surveySend.getSurveyName(),
            		AppJumpProtocol.DR_WEB.parse(PAServiceImpl.getRecordUrl(surveySend))
            		);
        	AppNoticeUtil.FollowUpResult followUpResult = new AppNoticeUtil.FollowUpResult(
            		followupContent, System.currentTimeMillis(),
            		AppJumpProtocol.DR_FOLLOWUP.parse(), followLogoPath);
            ipaService.saveFollowup(doctorId, surveySendType, surveySendId, followUpResult);
        } catch (JsonProcessingException e) {
        	log.error("随访提交结果通知失败：{}", e.getMessage());
        }
    }

    @Override
    public SurveyResultVO surveyResult(Long recordId) {
        SurveyResult surveyResult = this.surveyResultDao.byRecordId(recordId);
        if (surveyResult == null) {
            return SurveyResultVO.builder().build();
        }
        SurveyResultVO surveyResultVO = SurveyResultVO
                .builder()
                .createdAt(surveyResult.getCreatedAt())
                .formName(surveyResult.getFormName())
                .recordId(recordId)
                .qaList(surveyResult
                        .getQaList()
                        .stream().map(qa -> SurveyQaVO
                                .builder()
                                .type(qa.getType())
                                .question(qa.getQuestion())
                                .answers(qa.getAnswers())
                                .build())
                        .collect(Collectors.toList())).build();
        return surveyResultVO;
    }

    @Override
    public SurveySendVO surveyInfo(Long recordId) {
        SurveySend surveySend = this.surveySendDao.get(recordId);
        if (surveySend == null) {
            return null;
        }
        SurveySendVO surveySendVO = SurveySendVO.builder().build();
        BeanUtil.copyProperties(surveySend, surveySendVO);
        boolean isAnswered = surveySend.getStatus() >= SurveySend.STATUS_ANSWERED;
        boolean isSurveyNew = Survey.TYPE_NEW.equals(surveySend.getSurveyType());
        surveySendVO.setAnswered(isAnswered);
        surveySendVO.setSurveyNew(isSurveyNew);
        if (isSurveyNew) {
        	if (isAnswered) {
        		surveySendVO.setAimUrl(SurveyUtils.surveySendAnsweredUrl(surveySend.getId(),
        				surveySend.getSurveyId(), surveySend.getSurveyUrl()));
        	} else {
        		surveySendVO.setAimUrl(SurveyUtils.surveySendQuestionListUrl(surveySend.getId(),
        				surveySend.getSurveyId(), surveySend.getSurveyUrl()));
        	}
        } else {
        	surveySendVO.setAimUrl(surveySend.getSurveyUrl() + "?" + JinshujuConstants.JINSHUJU_EXTRA_KEY + "=" + recordId);
        }
        return surveySendVO;
    }

    @Override
    public void saveOrderReceivedSurveySend(OrderRecommendBO recom) throws BusinessException, ParseException {
    	// 获取到推荐信息(里面包含sessionId)
    	String recomIds = StringUtil.convertListToStr(recom.getRecomIds());
        List<MedicationRecomBO> medicationRecomBOS = recomFeginClient.getRecomList(recomIds);
        if (medicationRecomBOS != null) {
        	Integer recomType = recom.getRecomType();
        	//处理一个问诊会话的订单签收随访量表
            handleSessionSurvey(medicationRecomBOS);
        	//处理系统自动发送的随访量表，v2.22去除
        	//handleAutoSendSurvey(recomIds, medicationRecomBOS, recomType);
        	//处理用药中期进行人工回访
            // pushAfterProcessing(recomIds, medicationRecomBOS, medicationRecomBOS.get(0).getRecomType());
        }
    }

    /**
     * 处理一个问诊会话的订单签收随访量表
     */
    private void handleSessionSurvey(List<MedicationRecomBO> medicationRecomBOS) {
    	for (MedicationRecomBO recommend : medicationRecomBOS) {
    		Long sessionId = recommend.getSessionId();
            if (null != sessionId) {
                // 查询该sessionId会话里是否推送订单签收的随访计划
                List<BigInteger> planSendIds = planSendDao.getOrderReceivePlanSendId(sessionId);
                if (!CollectionUtils.isEmpty(planSendIds)) {
                    for (BigInteger id : planSendIds) {
                        Long planSendId = id.longValue();
                        // 同一个会话，同一个签收计划，在同一个会话里针对多个订单的情况只有第一个签收的订单会触发随访发送
                        List<SurveySend> sends = surveySendDao.findBySessionIdAndPlanSendId(sessionId, planSendId);
                        log.info("订单签收随访处理，sessionId={}, planSendId={}, surveySendCount={}", sessionId, planSendId,
                        		sends != null ? sends.size() : 0);
                        if (!CollectionUtils.isEmpty(sends)) {
                        	SurveySend firstSend = sends.get(0);
                        	if (firstSend.getReferenceAt() != null && firstSend.getSendAt() != null) {
                        		// 已有过发送记录，返回
                                log.info("订单签收随访处理，sessionId={}, planSendId={}, 已存在订单签收计划问卷发送，此次订单签收不做处理", sessionId, planSendId);
                                return;
                        	}
                        	firstSend.setRecomId(recommend.getId());
                        	updateSurveySendTime(firstSend, new Date());
                            // 增加定时任务处理
                            addCustomerTask(firstSend.getId(), firstSend.getSendAt(), System.currentTimeMillis() + "");
                        }
                    }
                }
            }
    	}
    }

    /**
     * 处理系统自动发送的随访量表
     */
    private void handleAutoSendSurvey(String recomIds, List<MedicationRecomBO> medicationRecomBOS, Integer recomType) throws BusinessException {
    	List<Survey> autoSendSurveys = surveyDao.findAutoSendSurveys();
    	if (CollectionUtils.isEmpty(autoSendSurveys) || CollectionUtils.isEmpty(medicationRecomBOS)) {
        	return;
        }
    	for (Survey survey : autoSendSurveys) {
        	//发送日偏移值
        	Integer dayOffset = survey.getSendMethod();
        	//目前只能根据 dayOffset 这个值区分“用药情况随访问卷”和“复诊情况随访问卷”
            //新增量表注意更新量表黑名单
        	if (dayOffset > 0) {
        		//处理“用药情况随访问卷”
                //查询随访问卷黑名单，
                //Map<Long, Long> shieldHashMap = getBlackList(SurveyConstants.MEDICINE);
                for (MedicationRecomBO recom : medicationRecomBOS) {
        			if (!isAutoSendBefore(recom, survey.getId())) {
        				UseSurveyParamVO param = new UseSurveyParamVO();
                		param.setSurveyId(survey.getId());
                		param.setDoctorId(recom.getDoctorId());
                		param.setPatientId(recom.getPatientId());
                		//直接加上日偏移进行发送
                		param.setSendTime(System.currentTimeMillis() + Duration.ofDays(dayOffset).getSeconds() * 1000);
                		/*if(shieldHashMap.get(recom.getDoctorId())!=null){
                		    continue;
                        }*/
                		newImService.saveUseSurveyByUserCenter(param, recom);
        			}
        		}
        	} else {
        		//处理“复诊情况随访问卷”
                //Map<Long, Long> shieldHashMap = getBlackList(SurveyConstants.FURTHER_CONSULTATION);
        		if (OrderRecommendBO.RECOM_TYPE_WESTERN.equals(recomType)) {
        			List<MedicationRecomDetailBO> recomDetails = recomFeginClient.getRecomDetails(recomIds);
            		//西药：选择用药周期最长的时间
            		int maxDrugCycleHours = 0;
            		MedicationRecomDetailBO maxDrugCycleRecomDetail = null;
            		for (MedicationRecomDetailBO recomDetail : recomDetails) {
            			int drugCycleHours = drugCycleHours(recomDetail);
            			if (drugCycleHours > maxDrugCycleHours) {
            				maxDrugCycleHours = drugCycleHours;
            				maxDrugCycleRecomDetail = recomDetail;
            			}
            		}
            		//有用药周期时，才发送
            		if (maxDrugCycleHours > 0 && maxDrugCycleRecomDetail != null) {
            			//并且当 用药周期+发送日偏移时间 > 0，才发送
                		long sendDelaySeconds = Duration.ofHours(maxDrugCycleHours).getSeconds()
                				+ Duration.ofDays(dayOffset).getSeconds();
                		if (sendDelaySeconds > 0) {
                            MedicationRecomBO maxDrugCycleRecom = getRecomById(medicationRecomBOS, maxDrugCycleRecomDetail.getRecommendId());
                            if (!isAutoSendBefore(maxDrugCycleRecom, survey.getId())) {
                                UseSurveyParamVO param = new UseSurveyParamVO();
                                param.setSurveyId(survey.getId());
                                param.setDoctorId(maxDrugCycleRecom.getDoctorId());
                                param.setPatientId(maxDrugCycleRecom.getPatientId());
                                param.setSendTime(System.currentTimeMillis() + sendDelaySeconds * 1000);
                                /*if(shieldHashMap.get(maxDrugCycleRecom.getDoctorId())!=null){
                                    continue;
                                }*/
                                newImService.saveUseSurveyByUserCenter(param, maxDrugCycleRecom);
                            }
                        }
            		}
        		} else if (OrderRecommendBO.RECOM_TYPE_CHINESE.equals(recomType)) {
        			//中药： 签收时间+医生开具的帖数-3天
        			if (!CollectionUtils.isEmpty(medicationRecomBOS)) {
        				//中药目前一个订单只有一个处方
        				MedicationRecomBO recomBO = medicationRecomBOS.get(0);
        				//医生开具的帖数
        				Integer postNum = recomBO.getPostsNum();
        				// 当中药处方贴数<3或=3时，不推送复诊情况随访问卷
        				if (postNum > 3) {
                            int postNumValue = postNum != null ? postNum : 0;
                            long sendDelaySeconds = Duration.ofDays(postNumValue + dayOffset).getSeconds();
                            UseSurveyParamVO param = new UseSurveyParamVO();
                            param.setSurveyId(survey.getId());
                            param.setDoctorId(recomBO.getDoctorId());
                            param.setPatientId(recomBO.getPatientId());
                            param.setSendTime(System.currentTimeMillis() + sendDelaySeconds * 1000);
                           /* if(shieldHashMap.get(recomBO.getDoctorId())!=null){
                                continue;
                            }*/
                            newImService.saveUseSurveyByUserCenter(param, recomBO);
                        }
        			}
        		}
        	}
    	}
	}

    /**
     * 用药中期，签收完成后，取用药中期，发送消息推送问卷
     * 1.获取处方最长的一个药品的中期，按天为单位，按天消费消息，直到消费时间是中期时间
     */
    public void   pushAfterProcessing(String recomIds, List<MedicationRecomBO> medicationRecomBOS, Integer recomType) throws ParseException {
        Set<String> recomSet  = new HashSet<>();
        recomSet.addAll(Arrays.asList(recomIds.trim().split(",")));
        for (String recomId : recomSet){
            if (OrderRecommendBO.RECOM_TYPE_WESTERN.equals(recomType)) {
                List<MedicationRecomDetailBO> recomDetails = recomFeginClient.getRecomDetails(recomId);
                //西药：选择用药周期最长的时间
                int maxDrugCycleHours = 0;
                MedicationRecomDetailBO maxDrugCycleRecomDetail = null;
                for (MedicationRecomDetailBO recomDetail : recomDetails) {
                    int drugCycleHours = drugCycleHours(recomDetail);
                    if (drugCycleHours > maxDrugCycleHours) {
                        maxDrugCycleHours = drugCycleHours;
                        maxDrugCycleRecomDetail = recomDetail;
                    }
                }
                //有用药周期时，才发送
                if (maxDrugCycleHours > 0 && maxDrugCycleRecomDetail != null) {

                    //并且当 用药周期+发送日偏移时间 > 0，才发送
                    //以时间为标注，除以2再除以24，获取中期的时间，
                    //用药周期除以2
                    String interimDate = DateUtil.plusDay(maxDrugCycleHours/48);
                    if (maxDrugCycleHours/48 >=1) {
                        //获取中期发送的时间之后，推送mq，以天为延迟进行推送
                        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.NEED_TO_VISIT)
                                .alternateField(interimDate)
                                .doctorId(medicationRecomBOS.get(0).getDoctorId())
                                .patientId(medicationRecomBOS.get(0).getPatientId())
                                .businessId(maxDrugCycleRecomDetail.getRecommendId() + "").build();
//                        mqMessageHandler.sendDelyMsg("topId_doctor_assistant_work_order", "tagId_patient_visit_delay", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_patient_visit_delay", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        log.info("西药用药周期中（取中间值），提醒健管进行人工回访{}", workOrderMqMsg);
                    }
                    //用药周期结束  1.回访患者用药消息推送
                    // 2.用药周期结束后24h发送疗效跟踪表
                    String endDate = DateUtil.plusDay(maxDrugCycleHours/24);
                    if (maxDrugCycleHours/24>=1){
                        //获取周期发送的时间之后，推送mq，以天为延迟进行推送
                        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.NEED_TO_VISIT)
                                .alternateField(endDate)
                                .doctorId(medicationRecomBOS.get(0).getDoctorId())
                                .patientId(medicationRecomBOS.get(0).getPatientId())
                                .businessId(maxDrugCycleRecomDetail.getRecommendId() + "").build();
//                        mqMessageHandler.sendDelyMsg("topId_doctor_assistant_work_order", "tagId_judge_expire_patient_visit", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_expire_patient_visit", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        log.info(" 用药周期结束后，发送一个即时消息提醒工单作废{}", workOrderMqMsg);

                        workOrderMqMsg.setEventId(EventIdConstant.CURATIVE_EFFECT_FOLLOW);
//                        mqMessageHandler.sendDelyMsg("topId_doctor_assistant_work_order", "tagId_judge_efficacy_tracking", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_efficacy_tracking", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        log.info(" 用药周期结束后24h发送疗效跟踪表{}", workOrderMqMsg);
                    }
                }
            } else if (OrderRecommendBO.RECOM_TYPE_CHINESE.equals(recomType)) {
                //中药： 签收时间+医生开具的帖数-3天
                if (!CollectionUtils.isEmpty(medicationRecomBOS)) {
                    //中药目前一个订单只有一个处方
                    MedicationRecomBO recomBO = medicationRecomBOS.get(0);
                    //医生开具的帖数
                    Integer postNum = recomBO.getPostsNum();
                    // 当中药处方贴数<3或=3时，不推送复诊情况随访问卷
                    if (postNum > 1){
                        String interimDate = DateUtil.plusDay(postNum/2);
                        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.NEED_TO_VISIT)
                                .alternateField(interimDate)
                                .doctorId(recomBO.getDoctorId())
                                .patientId(recomBO.getPatientId())
                                .businessId(recomBO.getId() + "").build();
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_patient_visit_delay", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
                        log.info("中药用药周期中（取中间值），提醒健管进行人工回访{}", workOrderMqMsg);
                    }
                    String endDate = DateUtil.plusDay(postNum);
                    DoctorAssistantMqMsg endOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.NEED_TO_VISIT)
                            .alternateField(endDate)
                            .doctorId(recomBO.getDoctorId())
                            .patientId(recomBO.getPatientId())
                            .businessId(recomBO.getId() + "").build();
                    if (postNum >= 1) {
                        //获取周期发送的时间之后，推送mq，以天为延迟进行推送
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_expire_patient_visit", MqDelayLevelEnum._24_HOUR.getDelayLevel(), endOrderMqMsg);
                        log.info(" 用药周期结束后，发送一个即时消息提醒工单作废{}", endOrderMqMsg);
                        endOrderMqMsg.setEventId(EventIdConstant.CURATIVE_EFFECT_FOLLOW);
                        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_judge_efficacy_tracking", MqDelayLevelEnum._24_HOUR.getDelayLevel(), endOrderMqMsg);
                        log.info(" 用药周期结束后24h发送疗效跟踪表{}", endOrderMqMsg);
                    }
                }


            }
        }
    }



    /**
     * 获取随访问卷黑名单
     * 新增量表注意更新量表黑名单
     * @param medicine
     * @return
     */
    private Map<Long, Long> getBlackList(Integer medicine) {
        QueryWrapper<SurveyShield> shieldQueryWrapper = new QueryWrapper<>();
        shieldQueryWrapper.eq("survey_id", medicine);
        shieldQueryWrapper.eq("delete_flag", false);
        List<SurveyShield> surveyShields = surveyShieldMapper.selectList(shieldQueryWrapper);
        Map<Long, Long>  shieldHashMap = new HashMap<>(16);
        if (!CollectionUtils.isEmpty(surveyShields)){
            shieldHashMap = surveyShields.stream().collect(Collectors.toMap(SurveyShield::getDoctorId,SurveyShield::getSurveyId));
        }
        return shieldHashMap;
    }

    /**
     * 判断一个处方是否已自动发送过
     */
    private boolean isAutoSendBefore(MedicationRecomBO recom, Long surveyId) {
    	Long autoSendCount = surveySendDao.countBySurveyIdAndSessionIdAndRecomId(surveyId, recom.getSessionId(), recom.getId());
    	if (autoSendCount > 0) {
    		if (autoSendCount > 1) {
    			log.error("订单签收自动发送量表重复校验：同一处方存在多次自动发送量表，sessionId={}, recomId={}", recom.getSessionId(), recom.getId());
    		}
    		return true;
    	}
    	return false;
    }

    private static MedicationRecomBO getRecomById(List<MedicationRecomBO> medicationRecomBOS, Long recomId) {
    	for (MedicationRecomBO bo : medicationRecomBOS) {
    		if (recomId.equals(bo.getId())) {
    			return bo;
    		}
    	}
    	//This should not happen
    	log.error("订单签收“复诊情况随访问卷”处理状态错误，处方信息不存在，recomId={}", recomId);
    	return medicationRecomBOS.get(0);
    }

    /**
     * 计算用药周期，转换为小时数
     */
    private static int drugCycleHours(MedicationRecomDetailBO detail) {
    	if (detail != null) {
    		DrugCycleUnitEnum cycleUnit = DrugCycleUnitEnum.valuesOf(detail.getDrugCycleUnit());
        	Double drugCycle = detail.getDrugCycle();
        	if (cycleUnit != null && drugCycle != null) {
        		switch (cycleUnit) {
        		case HOUR: return drugCycle.intValue();
        		case DAY:
        		case DAY_ALIAS:
        			return 24 * drugCycle.intValue();
        		case WEEK:
        			return 7 * 24 * drugCycle.intValue();
        		case MONTH:
        			return 30 * 24 * drugCycle.intValue();
        		}
        	}
    	}
    	return 0;
    }

	@Override
    public PatientPlanFinishDetailVO patientPlanDetail(Long patientId, Long planId, Long sessionId) {
        Plan plan = planDao.get(planId);
        List<Plan> planByParentId = planDao.getPlanByParentId(planId);
        final List<Long> surveyIdList = planByParentId.stream().map(Plan::getSurveyId).collect(Collectors.toList());
        final List<Survey> surveyByIdList = surveyDao.getSurveyByIdList(surveyIdList);

        // 该计划下所有待执行天信息
        List<PlanTime> planTimes = planTimeDao.getByPlanId(planId);
        List<PatientPlanNumberVO> planNumberVOLinkList = new LinkedList<>();
        for (Survey survey : surveyByIdList) {
            String surveyName = survey != null ? survey.getName() : "";
            Map<Integer, PatientPlanNumberVO> map = planTimes.stream().collect(Collectors.toMap(PlanTime::getDay,
                    p -> PatientPlanNumberVO.builder()
                            .day(p.getDay())
                            .planType(plan.getType())
                            .status(SurveySend.STATUS_INIT)
                            .surveyName(surveyName)
                            .build()));


            List<SurveySend> surveySends = surveySendDao.findBySessionIdAndPlanId(sessionId, planId);
            Optional.ofNullable(surveySends).ifPresent(sends -> sends.forEach(send -> {
                String linkUrl = "";
                try {
                    linkUrl = ConfigUtil.getString("followup.h5app.url") + URLEncoder.encode("[{\"recordId\":\"" + send.getId() + "\"}]", "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    log.warn("patientPlanDetail ERROR ; ", e);
                }
                PatientPlanNumberVO vo = PatientPlanNumberVO.builder()
                        .day(send.getPlanDay())
                        .planType(plan.getType())
                        .sendTime(DateUtil.formatDate(send.getSendAt(), DateUtil.DATE_TIME_FORMAT))
                        .status(send.getStatus())
                        .surveyName(surveyName)
                        .linkUrl(linkUrl)
                        .build();
                // 使用已发送的记录覆盖原有记录
                map.put(send.getPlanDay(), vo);
            }));

            for (Map.Entry<Integer, PatientPlanNumberVO> entry : map.entrySet()) {
                planNumberVOLinkList.add(entry.getValue());
            }
        }
        planNumberVOLinkList.sort((t1, t2) -> t1.getDay() - t2.getDay());

        return PatientPlanFinishDetailVO.builder()
                                         .createdAt(DateUtil.formatDate(plan.getCreatedAt(), DateUtil.DATE_TIME_FORMAT))
                                         .planName(plan.getName())
                                         .planNumbers(planNumberVOLinkList)
                                         .build();
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void removePlan(Long doctorId, Long planId) throws BusinessException {
        Plan plan = planDao.get(planId);
        if (!plan.getDoctorId().equals(doctorId)) {
            // 医生-计划 信息不符
            throw new BusinessException(ExceptionCodes.SURVEY_PLAN_NOT_MATCH_DOCTOR);
        }
        plan.setAvailable(false);
        planDao.update(plan);

        final List<Plan> planByParentId = planDao.getPlanByParentId(plan.getId());
        for (Plan p : planByParentId) {
            p.setAvailable(Boolean.FALSE);
            planDao.update(p);
        }
    }

    private List<SurveyVO> buildSurveyVOList(List<FormResponse> formResponses, ActivityManageInfoResponse activityManageInfoResponse) {
        return formResponses.stream().map(formResponse -> SurveyVO.builder()
                .id(formResponse.getId())
                .name(formResponse.getFormName())
                .surveyType(YesNoEnum.YES.getValue())
                .url(String.format(customFormConfig.getCustomFormReadonlyUrl(), formResponse.getId()))
                .surveyShape(YesNoEnum.NO.getValue())
                .clinicalFlag(YesNoEnum.NO.getValue())
                // 项目编码
                .businessCodeList(Collections.singletonList(activityManageInfoResponse.getProjectCode()))
                // 项目量表
                .businessType(YesNoEnum.YES.getValue())
                .build()).collect(Collectors.toList());
    }

    private List<SurveyVO> buildNewProjectSurveyVOList(List<FormResponse> formResponses, ActivityManageInfoResponse activityManageInfoResponse, ScaleSimpleVO scaleSimpleVO) {
        return formResponses.stream().map(formResponse ->
                        SurveyVO.builder()
                                .id(scaleSimpleVO.getScaleCenterId())
                                .name(formResponse.getFormName())
                                .surveyType(scaleSimpleVO.getScaleType())
                                .url(String.format(customFormConfig.getCustomFormReadonlyUrl(), formResponse.getId()))
                                .surveyShape(YesNoEnum.NO.getValue())
                                .clinicalFlag(YesNoEnum.NO.getValue())
                                // 项目编码
                                .businessCodeList(Collections.singletonList(activityManageInfoResponse.getProjectCode()))
                                // 项目量表
                                .businessType(YesNoEnum.YES.getValue())
                                .build())
                .collect(Collectors.toList());
    }

    private List<SurveyVO> buildNewSurveyVOList(List<ScaleSimpleVO> scaleSimpleVOList) {
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Lists.newArrayList();
        }
        Map<Long, Survey> oldSurveyMap = queryOldSurveySetting(scaleSimpleVOList);
        List<Long> scaleCenterIdList = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleCenterId).distinct().collect(Collectors.toList());
        Map<Long, List<Long>> scaleCenterDepartmentMap = userFeignPlus.queryDepartmentIdByScaleCenterIds(scaleCenterIdList);
        return scaleSimpleVOList.stream().map(scaleSimpleVO -> {
                    SurveyVO surveyVO = SurveyVO.builder()
                            // 量表中心ID
                            .id(scaleSimpleVO.getScaleCenterId())
                            .name(scaleSimpleVO.getScaleName())
                            .surveyType(scaleSimpleVO.getScaleType())
                            // 量表模板ID（老随访问卷ID or 中台量表中心模板ID）
                            .url((MapUtil.isNotEmpty(oldSurveyMap) && ObjectUtil.equals(ScaleCenterTypeEnum.OLD_SURVEY.getValue(), scaleSimpleVO.getScaleType()))
                                    ? oldSurveyMap.get(scaleSimpleVO.getScaleId()).getUrl() : String.format(customFormConfig.getCustomFormReadonlyUrl(), scaleSimpleVO.getScaleId()))
                            .surveyShape((MapUtil.isNotEmpty(oldSurveyMap) && ObjectUtil.equals(ScaleCenterTypeEnum.OLD_SURVEY.getValue(), scaleSimpleVO.getScaleType()))
                                    ? oldSurveyMap.get(scaleSimpleVO.getScaleId()).getSurveyShape() : YesNoEnum.NO.getValue())
                            .clinicalFlag((MapUtil.isNotEmpty(oldSurveyMap) && ObjectUtil.equals(ScaleCenterTypeEnum.OLD_SURVEY.getValue(), scaleSimpleVO.getScaleType()))
                                    ? oldSurveyMap.get(scaleSimpleVO.getScaleId()).getClinicalFlag() : YesNoEnum.NO.getValue())
                            .healthScaleCenterFlag(YesNoEnum.YES.getValue())
                            // 科室量表
                            .businessType(YesNoEnum.NO.getValue())
                            .sendCount(scaleSimpleVO.getSendCount())
                            .scaleSort(scaleSimpleVO.getScaleSort())
                            .build();
                    if (MapUtil.isNotEmpty(scaleCenterDepartmentMap)) {
                        // 赋值关联科室ID
                        List<Long> departmentIdList = scaleCenterDepartmentMap.get(scaleSimpleVO.getScaleCenterId());
                        if (CollectionUtil.isNotEmpty(departmentIdList)) {
                            surveyVO.setBusinessCodeList(departmentIdList.stream().map(String::valueOf).collect(Collectors.toList()));
                        }
                    }
                    return surveyVO;
                })
                .filter(s -> CollectionUtil.isNotEmpty(s.getBusinessCodeList()))
                .collect(Collectors.toList());
    }

    /**
     * 查询老随访量表图片、临观配置
     */
    private Map<Long, Survey> queryOldSurveySetting(List<ScaleSimpleVO> scaleSimpleVOList) {
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return Maps.newHashMap();
        }
        List<ScaleSimpleVO> oldScaleSimpleVOList = scaleSimpleVOList.stream().filter(s -> ObjectUtil.equals(ScaleCenterTypeEnum.OLD_SURVEY.getValue(), s.getScaleType())).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(oldScaleSimpleVOList)) {
            return Maps.newHashMap();
        }
        List<Long> scaleIdList = oldScaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleId).distinct().collect(Collectors.toList());
        // 查询老量表图片，临观配置
        return surveyService.querySurveySettingByIds(scaleIdList);
    }
}
