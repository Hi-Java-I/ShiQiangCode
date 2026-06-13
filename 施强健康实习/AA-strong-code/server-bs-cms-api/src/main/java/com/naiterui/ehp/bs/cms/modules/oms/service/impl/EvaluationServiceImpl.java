package com.naiterui.ehp.bs.cms.modules.oms.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.evaluation.remote.api.EvaluationServiceApi;
import com.drstrong.health.evaluation.remote.domain.vo.OperationRecordVO;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordDetailVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.EfEvaluation;
import com.naiterui.ehp.bs.cms.modules.oms.enums.EvaluatorTypeEnum;
import com.naiterui.ehp.bs.cms.modules.oms.feign.LogFeign;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.*;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.EfEvaluationMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EfEvaluationVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.InitEvaluationTempReceiveVO;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.UserMapper;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EvaluationServiceImpl extends ServiceImpl<EfEvaluationMapper, EfEvaluation> implements IEvaluationService {

    @Autowired
    EfEvaluationMapper efEvaluationMapper;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    EvaluationServiceImpl  evaluationService;

    @Value("${health.cms.rocketmq.tag.health-log}")
    private String logTag;

    @Value("${health.cure.rocketmq.topic.health-log}")
    private String logTopic;

    @Autowired
    LogFeign logFeign;

    @Autowired
    private UcUserFacade ucUserFacade;


    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EvaluationServiceApi evaluationServiceApi;

    /**
     * 定时任务 自动评价 redisKey
     */
    private static final String redisKeyAutoAudit = "CMS:EVALUATION:JOB:AUTO:AUDIT";

    /**
     * 初始化数据 redisKey
     */
    private static final String redisKeyInitEvaluation = "CMS:EVALUATION:INIT:EVALUATION";

    /**
     * 一次任务 redisKey
     */
    private static final String handleEvaluationAgencyId = "handleEvaluationAgencyId";


    @Override
    // @Transactional
    public ReturnT<String> evaluationAutoAudit(String param) {
        // 校验权限
        if (!"B1PUcsJNkgSVfojG".equals(param)) {
            log.error("/evaluation/autoAudit evaluationAutoAudit 校验身份失败, param={}, ", param);
            return ReturnT.FAIL;
        }
        log.info("/evaluation/autoAudit evaluationAutoAudit 开始处理自动审核");

        // 控制并发
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKeyAutoAudit, "DEALING");
        if (absent == null || !absent) {
            log.error("/evaluation/autoAudit evaluationAutoAudit 当前定时任务正在处理中，请稍后再试, redisKey={}", redisKeyAutoAudit);
            return ReturnT.FAIL;
        }
        // 设置过期时间：因为版本问题 本来应该一个原子操作的
        redisTemplate.expire(redisKeyAutoAudit, 20, TimeUnit.MINUTES);
        try {
            //处理待审核数据   获取一个月前时间
            LocalDateTime localDateTime = LocalDateTime.now().minusMonths(1);
            Set<Long> ids = new HashSet<>();
            int size=0;
            int unSize=0;
            //获取待审核
            for (int j = 0; j < 100; j++) {
                log.info("/evaluation/autoAudit evaluationAutoAudit 本次处理待审核数据 累计 : {}",size);
                ids = evaluationService.batchUpdateEvaluation(localDateTime, ids);
                size += ids.size();
                if (CollectionUtils.isEmpty(ids)) {
                    break;
                }
                //调用日志服务，存储操作日志
                Map<String, String> contentMaps = new HashMap<>();
                contentMaps.put("operation", "系统审核");
                contentMaps.put("operatedById", "0");
                contentMaps.put("operatedType", "系统");
                contentMaps.put("created_by", "admin");
                contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
                //批量操作日志
                for (Long id : ids) {
                    BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, id.toString(), "admin", "admin", DateUtil.date(), contentMaps);
                    log.info("/evaluation/autoAudit evaluationAutoAudit 系统自动审核评价，日志存储，发送mq内容:{}", msg);
                    mqMessageHandler.sendMsg(logTopic, logTag, msg);
                }
                log.info("/evaluation/autoAudit evaluationAutoAudit 待审核数据执行次数:{}",j);
            }


            //处理待评价数据
            Set<Long> unIds = new HashSet<>();

            for (int j = 0; j < 100; j++) {
                log.info("/evaluation/autoAudit evaluationAutoAudit 本次处理待评价数据 累计 : {}",unSize);
                unIds = evaluationService.autoEvaluation(localDateTime, unIds);
                unSize += unIds.size();
                if (CollectionUtils.isEmpty(unIds)) {
                    break;
                }
                //调用日志服务，存储操作日志
                Map<String, String> map = new HashMap<>();
                map.put("operation", "系统评价");
                map.put("created_by", "admin");
                map.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
                //批量操作日志
                for (Long id : unIds) {
                    BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, id.toString(), "admin", "admin", DateUtil.date(), map);
                    log.info("/evaluation/autoAudit evaluationAutoAudit 系统自动审核评价，日志存储，发送mq内容:{}", msg);
                    mqMessageHandler.sendMsg(logTopic, logTag, msg);
                }

                //调用日志服务，存储操作日志
                Map<String, String> contentMaps = new HashMap<>();
                contentMaps.put("operation", "系统审核");
                contentMaps.put("created_by", "admin");
                contentMaps.put("operatedById", "0");
                contentMaps.put("operatedType", "系统");
                contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
                //批量操作日志
                for (Long id : unIds) {
                    BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, id.toString(), "admin", "admin", DateUtil.date(), contentMaps);
                    log.info("/evaluation/autoAudit evaluationAutoAudit 系统自动审核评价，日志存储，发送mq内容:{}", msg);
                    mqMessageHandler.sendMsg(logTopic, logTag, msg);
                }
                log.info("/evaluation/autoAudit evaluationAutoAudit 待评价数据执行次数:{}",j);
            }
            return ReturnT.SUCCESS;
        } finally {
            redisTemplate.delete(redisKeyAutoAudit);
        }
    }


    public Set<Long> autoEvaluation(LocalDateTime localDateTime, Set<Long> ids) {
        //每次查询5千条数据
        ids=efEvaluationMapper.getAutoSizeLimit(localDateTime);
        if(CollectionUtils.isNotEmpty(ids)) {
            //批量更新 乐观锁
            efEvaluationMapper.batchAutoUpdate(ids);
            //查找批量更新成功的数据，发送日志
            ids = efEvaluationMapper.getAutoSizeLimitSuccess(ids);
        }
        return ids;
    }


    /*@Override
    public CommonResponse<Object> initEvaluation(String param) {
        // 校验权限
        if (!"B1PUcsJNkgSVfojG".equals(param)) {
            log.error("/evaluation/init initEvaluation 校验身份失败, param={}, ", param);
            return CommonResponse.fail("权限校验不通过");
        }

        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKeyInitEvaluation, "1");
        if (absent == null || !absent) {
            return CommonResponse.fail("请不要重复操作");
        }
        redisTemplate.expire(redisKeyInitEvaluation, 1, TimeUnit.HOURS);
        //获取所有医助用户id
        try {
            List<Long> adAssistantIds = efEvaluationMapper.getasdAssitstant();
            Integer total = efEvaluationMapper.selectEvaluationCount();
            // Map<Long, Long> evaluationMap = ids.stream().collect(Collectors.toMap(Function.identity(), Function.identity()));
            long timeMillis = System.currentTimeMillis();
            for (int i = 0; i < 200; i++) {
                long startTime = System.currentTimeMillis();
                List<EfEvaluation> evaluations = evaluationService.batchInit(adAssistantIds);
                if (CollectionUtils.isEmpty(evaluations)) {
                    break;
                }
                long endTime = System.currentTimeMillis();
                log.info("/evaluation/init initEvaluation 本次 更新数据条数:{},待更新:{}，耗时:{},累计耗时:{}", evaluations.size(), total - evaluations.size(),
                        endTime - startTime + "ms", endTime - timeMillis + "ms");
            }
            log.info("/evaluation/init initEvaluation 数据处理完成");
        } finally {
            redisTemplate.delete(redisKeyInitEvaluation);
        }
        return null;
    }*/




    @Override
    public CommonResponse<PageResult<EvaluationConsultVO>> pageEvaluation(Integer current, Integer size, ConsultEvaluationQueryDTO queryDTO) {
        //检查参数
        AssertUtils.notNull(queryDTO, ResultStatus.PARAM_ERROR.getMessage());
        queryDTO.checkParam();

        List<EvaluationConsultVO> resultList = new ArrayList<>();
        Page<EfEvaluation> page = new Page<>(current, size);

        //根据查询参数构建查询条件
        Wrapper<EfEvaluation> queryWrapper = queryDTO.buildEvaluationQueryWrapper(queryDTO);
        IPage<EfEvaluation> consultPage = this.page(page, queryWrapper);
        List<EfEvaluation> records = consultPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(resultList, 0, size, current));
        }
        EvaluationConsultVO.transformVO(resultList, records);

        return CommonResponse.success(new PageResult<>(resultList, (int) consultPage.getTotal(), size, current));
    }

    @Override
    public CommonResponse<EvaluationConsultDetailVO> consultEvaluateDetail(Long evaluationId) {
        EfEvaluation efEvaluation = this.getById(evaluationId);
        if (efEvaluation == null) {
            return CommonResponse.fail("评价不存在");
        }
        EvaluationConsultDetailVO detailVO = new EvaluationConsultDetailVO();
        this.buildConsultEvaluationDetailVO(efEvaluation, detailVO);
        return CommonResponse.success(detailVO);
    }

    @Override
    public CommonResponse<List<EvaluationConsultVO>> listEvaluation(ConsultEvaluationQueryDTO queryDTO) {
        //检查参数
        AssertUtils.notNull(queryDTO, ResultStatus.PARAM_ERROR.getMessage());
        queryDTO.checkParam();
        List<EvaluationConsultVO> resultList = new ArrayList<>();

        //根据查询参数构建查询条件
        Wrapper<EfEvaluation> queryWrapper = queryDTO.buildEvaluationQueryWrapper(queryDTO);

        List<EfEvaluation> records = this.baseMapper.selectList(queryWrapper);
        if (org.springframework.util.CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(resultList);
        }
        EvaluationConsultVO.transformVO(resultList, records);

        return CommonResponse.success(resultList);
    }

    @Override
    public CommonResponse<Boolean> auditEvaluation(EvaluationUpdateDTO evaluationUpdateDTO) {
        Ensure.that(evaluationUpdateDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (CollUtil.isNotEmpty(evaluationUpdateDTO.getEvaluationIdList())) {
            boolean result = this.baseMapper.updateAuditEfEvaluation(evaluationUpdateDTO);
            //数据库没有更新时，如果评价状态全部是待评价状态需要返回false
            if(!result){
                //集合中有已评价的状态为true
                result = this.baseMapper.getEvaluateNumberByIdList(evaluationUpdateDTO.getEvaluationIdList()) > 0;
            }
            return CommonResponse.success(result);
        }
        return CommonResponse.success(true);
    }

    @Override
    public CommonResponse<Boolean> chosenEvaluation(EvaluationUpdateDTO evaluationUpdateDTO) {
        Ensure.that(evaluationUpdateDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (CollUtil.isNotEmpty(evaluationUpdateDTO.getEvaluationIdList())) {
            return CommonResponse.success(this.baseMapper.updateChosenEfEvaluation(evaluationUpdateDTO));
        }
        return CommonResponse.success(true);
    }

    @Override
    public CommonResponse<PennantRewardRecordDetailVO> pennantRewardRecordDetail(Long pennantRewardRecordId) {
        CommonResponse<PennantRewardRecordDetailVO> response = evaluationServiceApi.pennantRewardRecordDetail(pennantRewardRecordId);
        if (response != null && response.isSuccess() && response.getData() != null
                && CollectionUtil.isNotEmpty(response.getData().getOperationRecords())) {
            List<OperationRecordVO> records = response.getData().getOperationRecords();
            records.stream().forEach(i -> {
                String operatedType = i.getOperatedType();
                String operatedById = i.getOperatedById();
                String username = getCmsLatestUsername(operatedType, operatedById);
                if (!StringUtils.isEmpty(username)) {
                    i.setOperatedByName(username);
                }
            });
        }

        return response;
    }

    private String getCmsLatestUsername(String operatedType, String operatedById) {
        try {
            if (!StringUtils.isEmpty(operatedType) && "运营后台".equals(operatedType) && !StringUtils.isEmpty(operatedById)) {
                // 根据id去查询最新的用户名
                Long userId = Long.valueOf(operatedById);
                String username = userMapper.getNameById(userId);
                if (!StringUtils.isEmpty(username)) {
                    return "运营后台-" + username;
                }
            }
        } catch (Exception e) {
            log.error("查询操作日志异常 operatedType={}, operatedById={}", operatedType, operatedById, e);
        }
        return null;
    }

    /*@Override
    public ReturnT<String> handleEvaluationAgencyId(String param) {
        // 校验权限
        if (!"B1PUcsJNkgSVfojG".equals(param)) {
            log.error("/evaluation/handleAgencyId handleEvaluationAgencyId 校验身份失败, param={}, ", param);
            return ReturnT.FAIL;
        }

        Boolean hasKey = redisTemplate.hasKey(handleEvaluationAgencyId);
        if (hasKey == null || hasKey) {
            log.error("/evaluation/handleAgencyId handleEvaluationAgencyId 已处理请勿重复操作");
            return ReturnT.FAIL;
        }

        Boolean absent = redisTemplate.opsForValue().setIfAbsent(handleEvaluationAgencyId, "DONE");
        if (absent != null && absent) {
            long begin = System.currentTimeMillis();
            int result = this.baseMapper.handleEvaluationAgencyId();
            redisTemplate.expire(handleEvaluationAgencyId, 30, TimeUnit.DAYS);
            log.info("/evaluation/handleAgencyId handleEvaluationAgencyId result={}, 耗时cost={}ms", result, System.currentTimeMillis() - begin);
            return ReturnT.SUCCESS;
        }
        log.error("/evaluation/handleAgencyId handleEvaluationAgencyId setIfAbsent fail.");
        return ReturnT.FAIL;
    }*/


    private void buildConsultEvaluationDetailVO(EfEvaluation efEvaluation, EvaluationConsultDetailVO detailVO) {
        AssertUtils.notNull(efEvaluation, ResultStatus.PARAM_ERROR.getMessage());
        // 操作日志信息
        detailVO.setOpsList(this.getOperateRecordVOS(efEvaluation));

        // 评价信息
        BeanUtils.copyProperties(efEvaluation, detailVO);
        detailVO.setAgencyName(AgencyTypeEnum.getDescriptionByValue(efEvaluation.getAgencyId()));
        //设置评价人姓名
        String evaluatorName = null;
        if (!EvaluatorTypeEnum.isSysTem(efEvaluation.getEvaluatorType()) && efEvaluation.getEvaluatorId() != null && !Objects.equals(0L, efEvaluation.getEvaluatorId())) {
            Result<SimpleUcUserVO> evaluatorUcUser = ucUserFacade.getUcUserInfoById(efEvaluation.getEvaluatorId());
            evaluatorName = Optional.ofNullable(evaluatorUcUser).map(Result::getData)
                    .map(x -> CharSequenceUtil.isNotEmpty(x.getRealName()) ? x.getRealName() : String.valueOf(x.getId())).orElse("");
        }
        detailVO.setEvaluatorName(EvaluatorTypeEnum.getConnectNameByCodeAndName(efEvaluation.getEvaluatorType(), evaluatorName));
    }

    private List<OperateRecordVO> getOperateRecordVOS(EfEvaluation efEvaluation) {
        List<OperateRecordVO> operateRecordList = new ArrayList<>();
        //查询操作日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.EVALUATION, efEvaluation.getId().toString());
        if (data.isSuccess()) {
            for (HealthLogVO healthLogVO : data.getData()) {
                //获取操作内容
                OperateRecordVO cureReserveLogs = new OperateRecordVO();
                String operation = healthLogVO.getContentMaps().get("operation");
                cureReserveLogs.setContent(operation);
                //获取操作人
                String createdBy = healthLogVO.getContentMaps().get("created_by");
                cureReserveLogs.setName(createdBy);
                //获取操作时间
                String createdAt = healthLogVO.getContentMaps().get("created_at");
                cureReserveLogs.setOperateTime(createdAt);

                String operatedType = healthLogVO.getContentMaps().get("operatedType");
                String operatedById = healthLogVO.getContentMaps().get("operatedById");
                if (!StringUtils.isEmpty(operatedType)) {
                    try {
                        Long userId = Long.valueOf(operatedById);
                        cureReserveLogs.setUserId(userId);
                    } catch (Exception ignored) {

                    }
                }
                String latestUsername = getCmsLatestUsername(operatedType, operatedById);
                if (!StringUtils.isEmpty(latestUsername)) {
                    cureReserveLogs.setName(latestUsername);
                }
                operateRecordList.add(cureReserveLogs);
            }
        }
        return operateRecordList;
    }

    public Set<Long> batchUpdateEvaluation(LocalDateTime localDateTime,Set<Long>ids) {
        //每次查询5千条数据
        ids=efEvaluationMapper.getSizeLimit(localDateTime);
        if(CollectionUtils.isNotEmpty(ids)) {
            //批量更新 乐观锁
            efEvaluationMapper.batchUpdate(ids);
            //查找批量更新成功的数据，发送日志
            ids = efEvaluationMapper.getSizeLimitFail(ids);
        }
        return ids;
    }

    public BaseMessage getLogBaseMqMsgInstance(String logTag, String reserveSn, String createdBy, String createdById, Date createdAt, Map<String, String> contentMaps) {
        BaseMessage baseMessage = new BaseMessage();
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.EVALUATION)
                .tag(logTag)
                .businessId(reserveSn)
                .createdBy(createdBy)
                .createdById(createdById)
                .createdAt(createdAt)
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }




    /**
     * 批量更新医生老id 名字 及患者老Id名字
     * @param evaluations
     */
    private void batchInitOldId(List<EfEvaluationVO> evaluations) {
        efEvaluationMapper.batchUpdateOldId(evaluations);
    }


    public DoctorVO getDoctorInfoByUcDoctorId(Long ucDoctorId){
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(Arrays.asList(ucDoctorId));
        if (listResult == null || !listResult.isSuccess()) {
            return null;
        }
        List<DoctorVO> data = listResult.getData();
        if (org.springframework.util.CollectionUtils.isEmpty(data)) {
            return null;
        }
        return data.get(0);
    }

    /**
     * 批量获取患者list信息
     *
     * @param ucPatientIds
     * @return {@link List<  PatientVO >}
     * @author lx
     * @date 2022/1/7 15:19
     */
    public List<PatientVO> selectPatientInfoByUcPatientIds(List<Long> ucPatientIds){
        List<PatientVO> patientVOS = new ArrayList<>();
        Result<List<PatientVO>> result = patientFacade.selectByUcUserIdsPost(ucPatientIds);
        if (result == null || !result.isSuccess()) {
            return patientVOS;
        }
        patientVOS = result.getData();
        if (org.springframework.util.CollectionUtils.isEmpty(patientVOS)) {
            return patientVOS;
        }
        for (PatientVO patientVO : patientVOS) {
            // 如果患者的实名为空，则取患者的昵称
            patientVO.setName(StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
        }
        return patientVOS;
    }


    /**
     * 批量获取医生list信息
     *
     * @param ucDoctorIds
     * @return {@link List< DoctorVO>}
     * @author lx
     * @date 2022/1/7 15:19
     */
    public List<DoctorVO> selectDoctorInfoByUcDoctorIds(List<Long> ucDoctorIds){
        List<DoctorVO> doctorVOS = new ArrayList<>();
        Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucDoctorIds);
        if (result != null && result.isSuccess()) {
            doctorVOS = result.getData();
        }
        return doctorVOS;
    }

    public List<EfEvaluation> batchInit(List<Long> adAssistantIds) {
        //获取历史数据，限制 5K
        List<EfEvaluation>  evaluations = efEvaluationMapper.getUnInit();
        if(CollectionUtils.isEmpty(evaluations)){
            log.info("/evaluation/init initEvaluation 没有要处理的数据");
            return evaluations;
        }

        //批量获取医生信息
        /*List<DoctorVO> doctorVOS = this.selectDoctorInfoByUcDoctorIds(ucDoctorIds);
        Map<Long, DoctorVO> doctorMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity()));

        //批量获取患者信息
        /*List<Long> ucPatientIds = evaluations.stream().map(EfEvaluation::getUcPatientId).collect(Collectors.toList());
        List<PatientVO> patientVOS = this.selectPatientInfoByUcPatientIds(ucPatientIds);
        Map<Long, PatientVO> patientMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity()));*/

        List<Long> consultIds = evaluations.stream().map(EfEvaluation::getBusinessId).collect(Collectors.toList());
        List<InitEvaluationTempReceiveVO> consultInfos = efEvaluationMapper.getEvaluationInfosByConsultIds(consultIds);
        Map<Long, InitEvaluationTempReceiveVO> consultInfosMap = consultInfos.stream().collect(Collectors.toMap(InitEvaluationTempReceiveVO::getConsultId, i -> i));

        //获取医助的user_id
        List<EfEvaluation> unInit = new ArrayList<>(5000);
        for (EfEvaluation evaluation : evaluations) {
            //EfEvaluationVO efEvaluation = new EfEvaluationVO();
            EfEvaluation efEvaluation = new EfEvaluation();
            //如果是未评价的需要额外设置 评价人相关信息
            efEvaluation.setId(evaluation.getId());
            if(evaluation.getEvaluateStatus()==1){
                //初始化 评价时间 评价id,评价人id,评价人类型
                efEvaluation.setEvaluateTime(evaluation.getChangedAt());
                Long evaluatorId = evaluation.getChangedBy();
                efEvaluation.setEvaluatorId(evaluatorId);
                //医助map 里获取的到的话设置为医助
                if(adAssistantIds.contains(evaluation.getChangedBy())){
                    efEvaluation.setEvaluatorType(3);
                }else {
                    //获取不到设置为患者
                    efEvaluation.setEvaluatorType(2);
                }
            }

            InitEvaluationTempReceiveVO vo = consultInfosMap.get(evaluation.getBusinessId());
            efEvaluation.setDoctorId(-1L);
            efEvaluation.setPatientId(-1L);
            if(vo != null){
                efEvaluation.setDoctorId(vo.getDoctorId());
                efEvaluation.setDoctorName(vo.getDoctorName());
                efEvaluation.setPatientId(vo.getPatientId());
                efEvaluation.setPatientName(StringUtils.isEmpty(vo.getPatientName()) ? vo.getPatientNickName() : vo.getPatientName());
                // efEvaluation.setAgencyId(vo.getAgencyId());
            }
            unInit.add(efEvaluation);
        }
        // this.batchInitOldId(unInit);
        try {
            DynamicDataSourceContextHolder.push("ehp");
            this.updateBatchById(unInit);
        } finally {
            DynamicDataSourceContextHolder.clear();
        }

        return evaluations;
    }
}
