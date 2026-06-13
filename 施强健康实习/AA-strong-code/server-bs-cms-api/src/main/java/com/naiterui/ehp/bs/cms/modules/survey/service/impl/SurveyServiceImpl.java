package com.naiterui.ehp.bs.cms.modules.survey.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.followup.model.request.BindFollowUpAssociationRequest;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.naiterui.ehp.bp.bo.patient.FamilyBO.GenderEnum;
import com.naiterui.ehp.bp.bo.survey.SurveyBO;
import com.naiterui.ehp.bp.bo.survey.SurveyDepartmentBO;
import com.naiterui.ehp.bp.bo.survey.SurveyDepartmentListBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.Department;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.common.mapper.DepartmentMapper;
import com.naiterui.ehp.bs.cms.modules.common.mapper.HospitalMapper;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendNewDTO;
import com.naiterui.ehp.bs.cms.modules.maintain.po.CmsCityPO;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.survey.entity.*;
import com.naiterui.ehp.bs.cms.modules.survey.fegin.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.survey.mapper.*;
import com.naiterui.ehp.bs.cms.modules.survey.service.ISurveyService;
import com.naiterui.ehp.bs.cms.modules.survey.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.text.DecimalFormat;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 问卷相关业务逻辑
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:56
 * @since 1.0.0
 */
@Service
@Slf4j
public class SurveyServiceImpl extends ServiceImpl<SurveyMapper, Survey> implements ISurveyService {

    private static final Integer TOP_DEPARTMENT_PARENT_ID = 0;

    @Autowired
    private SurveyMapper surveyMapper;
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private SurveyDepartmentMapper surveyDepartmentMapper;
    @Autowired
    private SurveyQuestionMapper surveyQuestionMapper;
    @Autowired
    private SurveyOptionMapper surveyOptionMapper;
    @Autowired
    private SurveySendMapper surveySendMapper;
    @Autowired
    private SurveySendAnswerMapper surveySendAnswerMapper;
    @Autowired
    private SurveySendReportMapper surveySendReportMapper;
    @Autowired
    private HospitalMapper hospitalMapper;
    @Autowired
    private CityMapper cityMapper;
    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private FileService fileService;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private IRecomFeignClient recomFeignClient;

    @Value("${survey.picture.id}")
    private Long pictureSurveyId;

    private final String[] AGENCY_NAME = new String[]{"", "海南施强互联网医院", "桐庐施强互联网医院"};
    private final String[] GAUGE_NAME = new String[]{"待推送", "已推送", "已提交", "已指导"};

    @Override
    public PageVO<SurveyVO> pageList(PageParamsVO pageParamsVO, String name, Long id) {
        QueryWrapper<SurveyVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.like(StringUtils.hasText(name), "t.name", name);
        entityWrapper.eq(null != id, "t.id", id);
        entityWrapper.eq("t.available", true);
        entityWrapper.eq("t.type", Survey.TYPE_NEW);
        Page<SurveyVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        List<SurveyVO> surveys = page.getRecords();
        if (!CollectionUtils.isEmpty(surveys)) {
            //根据surveyIds 获取科室信息
            Set<Long> surveyIds = surveys.stream().map(survey -> survey.getId()).collect(Collectors.toSet());
            List<SurveyDepartmentVO> surveyDepartments = surveyDepartmentMapper.getDepartmentsBySurveyIds(surveyIds);
            //按surveyId 分组
            Map<Long, List<SurveyDepartmentVO>> surveyDepartmentsMap = surveyDepartments.stream().
                    collect(Collectors.groupingBy(surveyDepartment -> surveyDepartment.getSurveyId()));

            surveys.forEach(survey -> {
                //设置科室信息
                survey.setDepartments(surveyDepartmentsMap.get(survey.getId()));
                //设置患者提交率，医生回复率
                survey.setSubmitRate(getRate(survey.getSubmitCount(), survey.getSendCount()));
                survey.setGuideRate(getRate(survey.getGuideCount(), survey.getSubmitCount()));
            });

        }
        return PageVO.toPageVo(page);
    }

    private static String getRate(Integer count, Integer total) {
        if (count != null && total != null && total > 0) {
            double rate = count * 1.0f / total;
            return new DecimalFormat("#.#%").format(rate);
        }
        return "";
    }

    @Override
    public SurveyDetailVO getDetail(Long surveyId) throws BusinessException {
        Survey survey = baseMapper.findById(surveyId);
        if (survey == null) {
            throw new BusinessException("随访量表不存在");
        }
        SurveyDetailVO detail = new SurveyDetailVO(survey.getId(), survey.getName(),
                survey.getDescription(), survey.getWarmReminder(), survey.getSendMethod(), null);

        //获取随访量表关联的所有选项，并按问题ID分组
        List<SurveyOption> options = surveyOptionMapper.selectBySurveyId(survey.getId());
        Map<Long, List<SurveyOption>> questionToOptionsMap = options.stream()
                .collect(Collectors.groupingBy(option -> option.getSurveyQuestionId()));
        //设置问题列表
        List<SurveyQuestionVO> questions = surveyQuestionMapper.selectBySurveyId(survey.getId());
        questions.forEach(question -> question.setOptions(questionToOptionsMap.get(question.getId())));
        detail.setQuestions(questions);
        return detail;
    }

    @Override
    public void saveOrUpdate(SurveyParamVO paramVO) throws BusinessException {

        if (null != paramVO.getId()) {
            // 修改
            Survey survey = surveyMapper.findById(paramVO.getId());
            if (null == survey) {
                throw new BusinessException("问卷记录不存在，请核实!");
            }

            // 名称重复校验
            if (!StringUtils.isEmpty(paramVO.getName())) {
                Survey sur = surveyMapper.findByNameAndNotId(paramVO.getName(), survey.getId());
                if (null != sur) {
                    throw new BusinessException("问卷名称出现重复！");
                }
            }

            survey.setName(!StringUtils.isEmpty(paramVO.getName()) ? paramVO.getName() : survey.getName());
            survey.setUrl(!StringUtils.isEmpty(paramVO.getUrl()) ? paramVO.getUrl() : survey.getUrl());
            doctorFeignClient.saveOrUpdate(SurveyBO.builder().name(paramVO.getName()).url(paramVO.getUrl()).id(paramVO.getId()).build());
            if (null != paramVO.getDepartmentIds() && paramVO.getDepartmentIds().size() > 0) {
                // 科室信息修改，清理关联旧数据
                surveyDepartmentMapper.deleteBySurveyId(paramVO.getId());
                // 录入新关联数据
                List<SurveyDepartmentBO> departmentList = new ArrayList<>();
                paramVO.getDepartmentIds().forEach(s -> {
                    departmentList.add(SurveyDepartmentBO.builder().departmentId(s).surveyId(paramVO.getId()).build());
                });
                doctorFeignClient.saveDepartments(SurveyDepartmentListBO.builder().list(departmentList).build());
            }
        } else {
            // 新增
            if (StringUtils.isEmpty(paramVO.getName()) || StringUtils.isEmpty(paramVO.getUrl()) || CollectionUtils.isEmpty(paramVO.getDepartmentIds())) {
                throw new BusinessException("新增问卷参数缺失！");
            }

            // 重复名称校验
            if (StringUtils.hasText(paramVO.getName())) {
                List<Survey> nameList = this.surveyMapper.findByName(paramVO.getName());
                if (!CollectionUtils.isEmpty(nameList)) {
                    throw new BusinessException("名称出现重复");
                }
            }

            Long surveyId = doctorFeignClient.saveOrUpdate(SurveyBO.builder().url(paramVO.getUrl()).name(paramVO.getName()).available(true).build());
            // 录入新关联数据
            List<SurveyDepartmentBO> departmentList = new ArrayList<>();
            paramVO.getDepartmentIds().forEach(s -> {
                departmentList.add(SurveyDepartmentBO.builder().departmentId(s).surveyId(surveyId).build());
            });
            doctorFeignClient.saveDepartments(SurveyDepartmentListBO.builder().list(departmentList).build());

            //新增推送送统计记录
            SurveySendReport report = SurveySendReport.builder()
                    .surveyId(surveyId)
                    .sendCount(0).submitCount(0).guideCount(0)
                    .build();
            surveySendReportMapper.insert(report);
        }
    }

    /**
     * 获取顶级科室列表
     */
    @Override
    public List<DepartmentVO> getTopDepartmentList() {
        // 获取所有的部门列表信息
        List<Department> list = departmentMapper.findAll();
        // 按父部门ID分组
        Map<Integer, List<DepartmentVO>> departmentMap = list.stream()
                .map(department -> {
                    return new DepartmentVO(department.getId(), department.getName(), department.getParentId());
                })
                .collect(Collectors.groupingBy(department -> department.getParentId()));
        // 设置顶级部门的子部门
        List<DepartmentVO> topDepartments = departmentMap.get(TOP_DEPARTMENT_PARENT_ID);
        if (!CollectionUtils.isEmpty(topDepartments)) {
            topDepartments.forEach(topDepartment -> topDepartment.setChilds(departmentMap.get(topDepartment.getId())));
        }
        return topDepartments;
    }

    @Override
    public void updateDepartments(Long surveyId, List<Integer> deptIds) {
        // 删除原关联数据
        surveyDepartmentMapper.deleteBySurveyId(surveyId);
        if (!CollectionUtils.isEmpty(deptIds)) {
            // 创建新的关联数据
            List<SurveyDepartment> surveyDepartments = new ArrayList<>();
            Date now = new Date();
            deptIds.forEach(deptId -> {
                SurveyDepartment surveyDepartment = SurveyDepartment
                        .builder()
                        .departmentId(deptId)
                        .surveyId(surveyId)
                        .build();
                surveyDepartment.setCreatedAt(now);
                surveyDepartments.add(surveyDepartment);
            });
            surveyDepartmentMapper.insertBatch(surveyDepartments);
        }
    }

    /**
     * 删除问卷
     *
     * @param surveyId
     * @throws BusinessException
     */
    @Override
    public void removeSurvey(Long surveyId) throws BusinessException {
        /*List<Plan> plans = planMapper.getBySurveyId(surveyId);
        if (null != plans && plans.size() > 0) {
            throw new BusinessException("已存在计划使用该问卷，禁止删除！");
        }
        // 执行删除动作
        surveyMapper.deleteDepartments(surveyId);
        surveyMapper.deleteById(surveyId);*/
        // 逻辑删除
        Survey survey = surveyMapper.findById(surveyId);
        if (null == survey) {
            throw new BusinessException("问卷不存在，请返回重新操作");
        }
        survey.setAvailable(false);
        doctorFeignClient.saveOrUpdate(SurveyBO.builder()
                .id(survey.getId())
                .available(survey.getAvailable())
                .build());
    }

    @Override
    public SurveySendPageVO getSendPage(PageParamsVO pageParamsVO, GaugaParamVO gaugaParamVO) {
        QueryWrapper<SurveyVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.eq(gaugaParamVO.getSurveySendId() != null, "t.id", gaugaParamVO.getSurveySendId());
        entityWrapper.eq(gaugaParamVO.getSurveyId() != null, "t.survey_id", gaugaParamVO.getSurveyId());
        entityWrapper.eq(gaugaParamVO.getStatus() != null, "t.status", gaugaParamVO.getStatus());
        entityWrapper.eq(gaugaParamVO.getAgencyId() != null, "fp.agency_id", gaugaParamVO.getAgencyId());
        entityWrapper.like(StringUtils.hasText(gaugaParamVO.getDoctorName()), "d.name", gaugaParamVO.getDoctorName());
        entityWrapper.like(StringUtils.hasText(gaugaParamVO.getPatientName()), "p.name", gaugaParamVO.getPatientName());

        Page<SurveySendVO> pageData = surveySendMapper.getSendPage(pageParamsVO.getPage(), entityWrapper);
        List<SurveySendVO> records = pageData != null ? pageData.getRecords() : Collections.emptyList();
        if (!CollectionUtils.isEmpty(records)) {
            //获取医生科室
            Set<Integer> departmentIds = records.stream().map(record -> record.getDoctorDepartmentId()).collect(Collectors.toSet());
            Map<Integer, String> departmentIdToNameMap = departmentMapper.findByIds(departmentIds).stream()
                    .collect(Collectors.toMap(DepartmentVO::getId, DepartmentVO::getName));
            //获取医生医院
            Set<Long> hospitalIds = records.stream().map(record -> record.getHospitalId()).collect(Collectors.toSet());
            Map<Long, String> hospitalIdToNameMap = hospitalMapper.findByIds(hospitalIds).stream()
                    .collect(Collectors.toMap(Hospital::getId, Hospital::getName));
            //获取患者城市名称
            Set<Long> cityIds = records.stream().map(record -> record.getPatientCityId()).collect(Collectors.toSet());
            Map<Long, String> cityIdToNameMap = cityMapper.findCmsCityByIds(cityIds).stream()
                    .collect(Collectors.toMap(CmsCityPO::getId, CmsCityPO::getName));
            //获取随访量表答案列表，并按surveySendId分组
            Set<Long> surveySendIds = records.stream().map(record -> record.getId()).collect(Collectors.toSet());
            Map<Long, List<SurveySendAnswer>> answersMap = surveySendAnswerMapper.findBySurveySendIds(surveySendIds).stream()
                    .collect(Collectors.groupingBy(surveySendAnswer -> surveySendAnswer.getSurveySendId()));

            records.forEach(record -> {
                //系统发送的量表，发起人显示system
                if (!Survey.SEND_METHOD_MANUAL.equals(record.getSendMethod())) {
                    record.setSendPerson("system");
                }
                if (!StringUtils.isEmpty(record.getRealName())) {
                    record.setSendPerson(record.getRealName());
                }
                if (record.getAgencyId() != null) {
                    record.setAgencyName(AGENCY_NAME[record.getAgencyId()]);
                }
                record.setDoctorDepartmentName(departmentIdToNameMap.get(record.getDoctorDepartmentId()));
                record.setHospitalName(hospitalIdToNameMap.get(record.getHospitalId()));
                GenderEnum gender = GenderEnum.val(record.getPatientGenderValue());
                record.setPatientGender(gender != null ? gender.getName() : "");
                record.setPatientCityName(cityIdToNameMap.get(record.getPatientCityId()));
                record.setSendType(sendType(record.getSendMethod(), record.getBusinessId(), record.getUcAssistantId()));
                record.setWritingDuration(writingDuration(record.getSendTime(), record.getWritingStart(), record.getWritingTime()));
                record.setAnswers(setType(answersMap.get(record.getId()), record.getSurveyId()));
            });
        }
        //获取随访量表问题列表
        //补充填写为无给默认值
        List<SurveyQuestionVO> questions = surveyQuestionMapper.selectBySurveyId(gaugaParamVO.getSurveyId());

        SurveySendPageVO sendPageVo = SurveySendPageVO.builder()
                .questions(questions).sendPage(PageVO.toPageVo(pageData))
                .build();
        return sendPageVo;
    }

    /**
     * 处理默认数据为无
     *
     * @param surveySendAnswers
     * @param surveyId
     * @return
     */
    private List<SurveySendAnswer> setType(List<SurveySendAnswer> surveySendAnswers, Long surveyId) {
        if (surveyId == 19L && !CollectionUtils.isEmpty(surveySendAnswers)) {
            for (SurveySendAnswer surveySendAnswer : surveySendAnswers) {
                if (StringUtils.isEmpty(surveySendAnswer.getAnswerDetail())) {
                    surveySendAnswer.setAnswerDetail("无");
                }
            }
        }
        if(!CollectionUtils.isEmpty(surveySendAnswers)){
            Map<Long, List<SurveySendAnswer>> collect = surveySendAnswers.stream().collect(Collectors.groupingBy(SurveySendAnswer::getSurveyQuestionId));
            surveySendAnswers = surveySendAnswers.stream().
                    collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(e -> e.getSurveyQuestionId()))), ArrayList::new));
            for (SurveySendAnswer surveySendAnswer : surveySendAnswers) {
                List<SurveySendAnswer> sendAnswers = collect.get(surveySendAnswer.getSurveyQuestionId());
                String answer = sendAnswers.stream().map(SurveySendAnswer::getAnswerDetail).collect(Collectors.joining(","));
                surveySendAnswer.setAnswerDetail(answer);

            }
        }

        return surveySendAnswers;
    }


    /**
     * 计算填写时长，格式为 MM分ss秒
     *
     * @param sendAt       发送时间
     * @param writingStart 填写开始时间
     * @param writingAt    提交时间
     * @return 填写时长
     */
    private static String writingDuration(Date sendAt, Date writingStart, Date writingAt) {
        if (sendAt != null && writingAt != null) {
            Date startTime = writingStart != null ? writingStart : sendAt;
            long durationMills = writingAt.getTime() - startTime.getTime();
            if (durationMills > 0) {
                Duration duration = Duration.ofMillis(durationMills);
                long minutes = duration.toMinutes();
                long seconds = duration.minus(Duration.ofMinutes(minutes)).toMillis() / 1000;
                return String.format("%d分%d秒", minutes, seconds);
            }
            return "?";
        }
        return "";
    }

    /**
     * 发送方式
     *
     * @param sendMethod    发送方法
     * @param ucAssistantId
     * @param businessId    健康管家ID
     */
    private static String sendType(Integer sendMethod, Long businessId, Long ucAssistantId) {
        if (businessId != null && businessId > 0) {
            return "健康管家";
        } else if (ucAssistantId > 0) {
            return "医生助手";
        } else if (Survey.SEND_METHOD_MANUAL.equals(sendMethod)) {
            return "医生";
        }


        return "系统";
    }

    @Override
    public PageVO<SendSurveyInfoVO> sendSurveyInfo(PageParamsVO pageParamsVO, Long patientId) {
        QueryWrapper<SurveyVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        entityWrapper.eq(null != patientId, "t.patient_id", patientId);
        Page<SendSurveyInfoVO> page = this.surveySendMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        List<PlanTimesVO> planTimesVOS = surveySendMapper.getPlanTimes();
        // <计划ID:执行总次数>
        Map<Long, Integer> planTimeMap = new HashMap<>();
        Optional.ofNullable(planTimesVOS).ifPresent(times -> times.forEach(time -> planTimeMap.put(time.getPlanId(), time.getNum())));

        List<SendSurveyInfoVO> surveySendList = page.getRecords();
        Optional.ofNullable(surveySendList).ifPresent(info -> info.forEach(s -> {
            s.setType(null != s.getPlanId() ? SurveySend.SURVEY_TYPE_PLAN : SurveySend.SURVEY_TYPE_FORM);
            Long planId = s.getPlanId();
            if (null != planId) {
                // 类型为随访计划量表
                String executionNumber = "第" + s.getPlanNumber() + "次 (共" + planTimeMap.get(planId) + "次)";
                s.setExecutionNumber(executionNumber);
            }
        }));
        return PageVO.toPageVo(page);
    }

    @Override
    public List<SurveySendVO> getGaugeList(GaugaParamVO paramVO) {
        QueryWrapper<GaugaParamVO> entityWrapper = new QueryWrapper<>();
        entityWrapper.eq(null != paramVO.getRecomId(), "ds.recom_id", paramVO.getRecomId());
        entityWrapper.eq(null != paramVO.getPatientId(), "ds.patient_id", paramVO.getPatientId());
        entityWrapper.eq(null != paramVO.getOnLine(), "ds.on_line", paramVO.getOnLine());
        List<SurveySendVO> surveySendVOS = surveySendMapper.getGaugeList(entityWrapper);
        surveySendVOS.stream().forEach(e -> {
            if (e.getStatus() != null) {
                e.setStatusStr(GAUGE_NAME[e.getStatus()]);
            }
        });
        return surveySendVOS;
    }

    @Override
    public List<SurveySend> getActivityGaugeList(List<Long> recomIds, Integer onLine) {
        LambdaQueryWrapper<SurveySend> query = Wrappers.<SurveySend>lambdaQuery()
                .in(!CollectionUtils.isEmpty(recomIds), SurveySend::getRecomId, recomIds)
                .eq(SurveySend::getOnLine, onLine);
        return surveySendMapper.selectList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdatePictureSurvey(PictureSurveySendDTO pictureSurveySendDto) throws BusinessException {
        pictureSurveySendDto.checkParam();
        log.info("pictureSurveySendDto:{}", pictureSurveySendDto);

        Long adPlanId = pictureSurveySendDto.getAdPlanId();
        CommonResponse<FollowUpPlanDetailVO> followUpPlanDetailResult = followupServiceApi.cmsFollowUpPlanDetail(adPlanId);
        log.info("获取随访计划详情:{}", followUpPlanDetailResult);
        if (Objects.isNull(followUpPlanDetailResult) || !followUpPlanDetailResult.isSuccess() || Objects.isNull(followUpPlanDetailResult.getData())) {
            log.error("获取随访详情失败");
            throw new BusinessException("获取随访详情失败");
        }
        FollowUpPlanDetailVO followUpPlanDetailVO = followUpPlanDetailResult.getData();
        pictureSurveySendDto.fillByFollowUpPlanDetailVO(followUpPlanDetailVO);

        //保存或更新图片量表
        log.info("图片量表参数:{}", pictureSurveySendDto);
        PictureSurveySendNewDTO pictureSurveySendDTO = doctorFeignClient.saveOrUpdatePictureSurvey(pictureSurveySendDto);

        if  (pictureSurveySendDto.getFollowUpPlanFlowId() != null) {
            //关联子随访
            BindFollowUpAssociationRequest bindFollowUpAssociationRequest = new BindFollowUpAssociationRequest();
            bindFollowUpAssociationRequest.setFollowUpFlowId(pictureSurveySendDto.getFollowUpPlanFlowId());
            FollowupContentInfo followupContentInfo = new FollowupContentInfo();
            followupContentInfo.setBusinessType(3);
            followupContentInfo.setBusinessId(pictureSurveyId);
            followupContentInfo.setBusinessName("随访量表");
            followupContentInfo.setResult(pictureSurveySendDTO.getId().toString());
            followupContentInfo.setCommitFlag(YesNoEnum.YES.getValue());
            followupContentInfo.setCommitTime(new Date());
            followupContentInfo.setExtra(pictureSurveySendDTO.getSurveyName());
            bindFollowUpAssociationRequest.setFollowupContentInfo(followupContentInfo);
            followupServiceApi.bindFollowUpAssociation(bindFollowUpAssociationRequest);
        }
    }

    @Override
    public void updateClincal(SurveyParamVO surveyParamVO) throws BusinessException {
        Assert.isFalse(Objects.isNull(surveyParamVO.getId()) || Objects.isNull(surveyParamVO.getClinicalFlag()) , () -> new BusinessException("参数异常"));
        Wrapper<Survey> ew = Wrappers.<Survey>lambdaUpdate()
                .eq(Survey::getId, surveyParamVO.getId())
                .set(Survey::getClinicalFlag, surveyParamVO.getClinicalFlag());
        this.baseMapper.update(null, ew);
    }
}
