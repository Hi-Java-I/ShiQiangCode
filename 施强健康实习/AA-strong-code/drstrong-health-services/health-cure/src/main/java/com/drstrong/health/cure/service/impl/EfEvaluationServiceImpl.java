package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.FillConsultEvaluationMsg;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.EvaluationConstant;
import com.drstrong.health.cure.dto.ef.*;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.Patient;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import com.drstrong.health.cure.enums.EvaluationStatusEnum;
import com.drstrong.health.cure.enums.EvaluatorTypeEnum;
import com.drstrong.health.cure.feign.LogFeign;
import com.drstrong.health.cure.mapper.EfEvaluationMapper;
import com.drstrong.health.cure.mapper.PatientMapper;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.plus.UserFeignPlus;
import com.drstrong.health.cure.properties.AiComparisonGroupConfigProperties;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.IEfEvaluationService;
import com.drstrong.health.cure.service.handler.DoctorAssistantMqHandler;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.service.handler.UserHandler;
import com.drstrong.health.cure.util.ImMsgSettingUtil;
import com.drstrong.health.cure.util.SensitiveWordUtil;
import com.drstrong.health.cure.vo.HealthLogVO;
import com.drstrong.health.cure.vo.ef.*;
import com.drstrong.health.cure.vo.old.PatientRemarkNameVO;
import com.drstrong.health.cure.vo.reserve.CureReserveLogs;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 评价 服务实现类
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@Service
@Slf4j
public class EfEvaluationServiceImpl extends ServiceImpl<EfEvaluationMapper, EfEvaluation> implements IEfEvaluationService {

    @Autowired
    private ImMessageHandler imMessageHandler;

    @Autowired
    private UserHandler userHandler;

    @Value("${doctor.img-url}")
    private String fileDomain;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private RocketMqDelayLevelProperties mqDelayLevelProperties;

    @Value("${health.cure.rocketmq.topic.patient-24h-not-evaluate-consult}")
    private String patient24HourNotEvaluateConsultTopic;

    @Value("${health.cms.rocketmq.tag.health-log}")
    private String logTag;

    @Value("${health.cure.rocketmq.topic.health-log}")
    private String logTopic;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    private ICureConsultService iCureConsultService;

    @Autowired
    private EfEvaluationMapper efEvaluationMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    LogFeign logFeign;

    @Resource
    private AiComparisonGroupConfigProperties comparisonGroupConfigProperties;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource IEfEvaluationService efEvaluationService;

    @Override
    public CommonResponse<EfEvaluationVO> detail(Long evaluationId) {
        EfEvaluationVO efEvaluationVO = new EfEvaluationVO();
        EfEvaluation evaluation = this.getById(evaluationId);
        if (evaluation == null) {
            CommonResponse.fail("该评价不存在");
        }
        BeanUtils.copyProperties(evaluation, efEvaluationVO);
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(evaluation.getUcDoctorId());
        if (doctorVO != null) {
            efEvaluationVO.setDoctorName(doctorVO.getName());
            efEvaluationVO.setHeadUrl(fileDomain + doctorVO.getHeadUrl());
            efEvaluationVO.setUcDoctorId(doctorVO.getUcUserId());
            efEvaluationVO.setDepartmentName(doctorVO.getDepartmentName());
            efEvaluationVO.setStatus(doctorVO.getStatus());
            efEvaluationVO.setAcademicTitle(doctorVO.getAcademicTitle());
        }
        //获取患者信息
        PatientVO patientVO = userHandler.getPatientInfoByUcDoctorIdAndUcPatientId(evaluation.getUcDoctorId(), evaluation.getUcPatientId());
        if (patientVO != null) {
            efEvaluationVO.setPatientHeadUrl(patientVO.getHeadUrl());
            efEvaluationVO.setPatientName(patientVO.getName() != null ? patientVO.getName() : patientVO.getNickName());
            efEvaluationVO.setAge(patientVO.getAge() + "");
            efEvaluationVO.setPatientStatus(patientVO.getStatus());
            if (patientVO.getGender() != null) {
                efEvaluationVO.setGender(patientVO.getGender() == 1 ? "男" : "女");
            } else {
                efEvaluationVO.setGender("未知");
            }
        }

        //已评价的话设置评价时间 和评价人
        if (evaluation.getEvaluateStatus() == 1) {
            efEvaluationVO.setEvaluateTime(evaluation.getEvaluateTime());
            Long evaluatorId = evaluation.getEvaluatorId();
            Integer evaluatorType = evaluation.getEvaluatorType();
            //患者评价
            if (evaluatorType == 2) {
                efEvaluationVO.setEvaluatorName("患者-" + efEvaluationVO.getPatientName());
            } else if (evaluatorType == 3) {
                //医助评价
                Set<Long> set = new HashSet<>();
                set.add(evaluatorId);
                Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(null, null, null, set));
                UserInfoVO usersInfo = result.getData();
                //获取医助名字
                String name = usersInfo.getDoctorAssistantMap().get(evaluatorId);
                efEvaluationVO.setEvaluatorName("医助-" + name);
            } else if (evaluatorType == 1) {
                efEvaluationVO.setEvaluatorName("系统评价");
            }
        }
        //设置问诊Id
        if (evaluation.getBusinessType() == 1) {
            efEvaluationVO.setCureId(evaluation.getBusinessId() + "");
        }
        efEvaluationVO.setEvaluatorType(evaluation.getEvaluatorType());
        efEvaluationVO.setEvaluateStatusString(EvaluationStatusEnum.getDesBy(evaluation.getAuditStatus()));
        if (YesNoEnum.isYes(evaluation.getChosenStatus()) && EvaluationStatusEnum.isPass(evaluation.getAuditStatus())) {
            efEvaluationVO.setEvaluateStatusString(EvaluationStatusEnum.SELECT.getDes());
        }
        bulidLog(efEvaluationVO);
        return CommonResponse.success(efEvaluationVO);
    }

    @Override
    public CommonResponse<EfEvaluationVO> getOneByBusinessIdAndType(Long businessId, Integer businessType) {
        LambdaQueryWrapper<EfEvaluation> queryWrapper = Wrappers.<EfEvaluation>lambdaQuery()
                .eq(EfEvaluation::getBusinessId, businessId)
                .eq(EfEvaluation::getBusinessType, businessType)
                .last("limit 1");
        EfEvaluationVO efEvaluationVO = new EfEvaluationVO();

        EfEvaluation evaluation = this.getOne(queryWrapper);
        if (evaluation == null) {
            return CommonResponse.fail("该问诊评价不存在");
        }
        BeanUtils.copyProperties(evaluation, efEvaluationVO);
        return CommonResponse.success(efEvaluationVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> updateConsultEvaluate(ConsultEvaluationUpdateDTO consultEvaluateDTO) {
        Long userId = UserUtil.getUserId();
        Long evaluationId = consultEvaluateDTO.getEvaluationId();
        EfEvaluation evaluation = this.getById(evaluationId);

        CureConsult cureConsult = iCureConsultService.getById(evaluation.getBusinessId());
        CommonResponse<Void> response = checkParams(evaluation, consultEvaluateDTO, cureConsult);
        if (!response.isSuccess()) {
            return response;
        }
        LambdaUpdateWrapper<EfEvaluation> updateWrapper = Wrappers.<EfEvaluation>lambdaUpdate()
                .eq(EfEvaluation::getId, evaluationId)
                .set(EfEvaluation::getScore, consultEvaluateDTO.getScore())
                .set(EfEvaluation::getChangedBy, userId)
                .set(!StringUtils.isEmpty(consultEvaluateDTO.getContent()), EfEvaluation::getContent, consultEvaluateDTO.getContent())
                .set(EfEvaluation::getEvaluateStatus, BusinessConstant.EvaluateStatus.EVALUATED)
                .set(EfEvaluation::getEvaluateTime, new Date())
                .set(EfEvaluation::getEvaluatorId, Long.valueOf(UserUtil.getUserId()));
        //如果没有评价内容 且分值大于 4星 设置为自动审核
        String content = consultEvaluateDTO.getContent();
        if (((content != null && content.trim().length() == 0)) && consultEvaluateDTO.getScore().compareTo(new BigDecimal(4)) >= 0) {
            updateWrapper.set(EfEvaluation::getAuditStatus, 1)
                    .set(EfEvaluation::getAuditTime, new Date())
                    .set(EfEvaluation::getEvaluatorType, 1)
                    .set(EfEvaluation::getEvaluateTime, new Date());
        }
        //提交评价角色
        Integer role = UserUtil.getRole();
        if (AccountTypeEnum.PATIENT.getValue().equals(role)) {
            updateWrapper.set(EfEvaluation::getEvaluatorType, 2);
        } else if (AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(role)) {
            updateWrapper.set(EfEvaluation::getEvaluatorType, 3);
        }

        this.update(updateWrapper);
        //新增操作日志
        String operatedById = UserUtil.getUserId().toString();
        String operatedType = AccountTypeEnum.getByValue(UserUtil.getRole()).getDescription();
        updatelog(userId, evaluationId, operatedById, operatedType);
        //自动审核日志
        //如果 评价内容为空 并且 大于等于四分
        if (((content != null && content.trim().length() == 0)) && consultEvaluateDTO.getScore().compareTo(new BigDecimal(4)) >= 0) {
            updateAuditlog(evaluationId, operatedById, "系统");
        }
        // 作废医助工单
        doctorAssistantMqHandler.invalidPatientNotEvaluateConsult(evaluation.getUcDoctorId(), evaluation.getUcPatientId(), evaluation.getBusinessId(), cureConsult.getGroupId());
        return CommonResponse.success();
    }

    /**
     * 校验参数
     *
     * @param evaluation
     * @param consultEvaluateDTO
     * @param cureConsult
     * @return
     */
    private CommonResponse<Void> checkParams(EfEvaluation evaluation, ConsultEvaluationUpdateDTO consultEvaluateDTO, CureConsult cureConsult) {
        if (evaluation == null) {
            return CommonResponse.fail("该评价不存在");
        }

        if (consultEvaluateDTO.getScore().compareTo(BigDecimal.ZERO) <= 0) {
            return CommonResponse.fail("评分至少为1分");
        }
        if (consultEvaluateDTO.getScore().compareTo(new BigDecimal(5)) > 0) {
            return CommonResponse.fail("评分最多为5分");
        }
        LambdaQueryWrapper<EfEvaluation> eq = Wrappers.<EfEvaluation>lambdaQuery().
                eq(EfEvaluation::getId, evaluation.getId()).
                eq(EfEvaluation::getEvaluateStatus, BusinessConstant.EvaluateStatus.EVALUATED);
        EfEvaluation one = this.getOne(eq);
        if (one != null) {
            return CommonResponse.fail("该评价已被评论");
        }
        if (cureConsult == null) {
            return CommonResponse.fail("问诊记录不存在");
        }
        // 敏感词校验
        if (!StringUtils.isEmpty(consultEvaluateDTO.getContent())) {
            Set<String> sensitiveWordSet = SensitiveWordUtil.getSensitiveWord(consultEvaluateDTO.getContent());
            if (sensitiveWordSet.size() > 0) {
                log.error("敏感词校验失败, 包含以下敏感词:" + sensitiveWordSet);
                throw new BusinessException("留言中包含敏感词汇，请修改评价内容");
            }
        }
        String content = consultEvaluateDTO.getContent();
        if ((content != null && content.trim().length() == 0) && consultEvaluateDTO.getScore().compareTo(new BigDecimal(3)) <= 0) {
            return CommonResponse.fail("评价小于三分需填写内容");
        }
        if (content == null && consultEvaluateDTO.getScore().compareTo(new BigDecimal(3)) <= 0) {
            return CommonResponse.fail("评价小于三分需填写内容");
        }

        return CommonResponse.success();
    }

    @Override
    public Map<Long, ConsultEvaluationDTO> getConsultEvaluationMapByConsultIds(List<Long> consultIds) {
        if (CollUtil.isEmpty(consultIds)) {
            return new HashMap<>();
        }
        LambdaQueryWrapper<EfEvaluation> queryWrapper = Wrappers.<EfEvaluation>lambdaQuery()
                .in(EfEvaluation::getBusinessId, consultIds)
                .eq(EfEvaluation::getBusinessType, EvaluationTypeEnum.CONSULT.getValue());
        List<EfEvaluation> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(EfEvaluation::getBusinessId,
                efEvaluation -> ConsultEvaluationDTO.builder()
                        .evaluationId(efEvaluation.getId())
                        .score(efEvaluation.getScore())
                        .evaluateStatus(efEvaluation.getEvaluateStatus())
                        .auditStatus(efEvaluation.getAuditStatus())
                        .chosenStatus(efEvaluation.getChosenStatus())
                        .evaluateTime(efEvaluation.getEvaluateTime())
                        .build(), (v1,v2) -> v2));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveConsultEvaluationAndSendMsg(Long consultId, String groupId, Long patientId, Long doctorId) {
        int count = this.count(Wrappers.<EfEvaluation>lambdaQuery()
                .eq(EfEvaluation::getBusinessType, EvaluationTypeEnum.CONSULT.getValue())
                .eq(EfEvaluation::getBusinessId, consultId));
        if (count > 0) {
            return;
        }
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(doctorId);
        //获取医生老id 名字，患者老id 名字
        UserHandler.NameAndIdVo nameAndIdVo = userHandler.getNameAndIdInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        EfEvaluation efEvaluation = new EfEvaluation();
        efEvaluation.setUcDoctorId(doctorId);
        efEvaluation.setUcPatientId(patientId);
        efEvaluation.setBusinessType(EvaluationTypeEnum.CONSULT.getValue());
        efEvaluation.setBusinessId(consultId);
        efEvaluation.setCreatedBy(doctorId);
        efEvaluation.setChangedBy(doctorId);
        if (doctorVO != null) {
            efEvaluation.setAgencyId(doctorVO.getAgencyId());
        }
        efEvaluation.setDoctorName(nameAndIdVo.getDoctorName());
        efEvaluation.setDoctorId(nameAndIdVo.getDoctorId());
        efEvaluation.setPatientId(nameAndIdVo.getPatientId());
        efEvaluation.setPatientName(nameAndIdVo.getPatientName());
        this.save(efEvaluation);

        // 推送患者问诊评价消息
        Long evaluationId = efEvaluation.getId();
        FillConsultEvaluationMsg evaluationImMsg = FillConsultEvaluationMsg.builder().consultId(consultId).evaluationId(evaluationId).build();
        imMessageHandler.sendMessageAndExtWithDoctorIdAndPatientId(UserTypeEnum.DOCTOR, doctorId + "", doctorId, patientId, MsgTypeEnum.FILL_CONSULT_EVALUATE.getBusinessType(), evaluationImMsg, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);

        // 生产mq延时消息，处理患者24小时未填问诊评价
        CommonMqMsg evaluationMqMsg = CommonMqMsg.builder().businessId(evaluationId).ext(groupId).build();
        mqMessageHandler.sendDelayMsg(patient24HourNotEvaluateConsultTopic, null, mqDelayLevelProperties.getPatientNotEvaluateConsult(), evaluationMqMsg);
    }

    @Override
    public EvaluationScoreVO score(Integer type, Long ucDoctorId) {
        LocalDateTime localDateTime = null;
        if (type != null && type == 1) {
            localDateTime = LocalDateTime.now().minusMonths(3);
        } else if (type != null && type == 2) {
            localDateTime = LocalDateTime.now().minusMonths(6);
        }
        EvaluationScoreVO evaluationScoreVO = efEvaluationMapper.score(type, ucDoctorId, localDateTime);
        double score = evaluationScoreVO.getScore();
        //评价平均分 逢5 取0 大于5保留5
        if (score > 0) {
            double floor = Math.floor(score);
            if (floor + 0.5 < score) {
                score = floor;
            } else {
                score = floor + 0.5;
            }
        }
        //如果满意度小于 80 取80
        BigDecimal percent = evaluationScoreVO.getPercent();
        if ((percent.compareTo(BigDecimal.ZERO) > 0) && percent.compareTo(new BigDecimal(80)) < 0) {
            evaluationScoreVO.setPercent(new BigDecimal(80.00).setScale(2));
        }
        evaluationScoreVO.setPercentString(evaluationScoreVO.getPercent() + "%");
        return evaluationScoreVO;
    }

    @Override
    public List<EvaluationScoreVO> batchScore(List<Long> doctorIds) {
        LocalDateTime localDateTime = LocalDateTime.now().minusMonths(3);
        List<EvaluationScoreVO> list = efEvaluationMapper.batchScore(doctorIds, localDateTime);
        for (EvaluationScoreVO evaluationScoreVO : list) {
            evaluationScoreVO.setPercentString(evaluationScoreVO.getPercent() + "%");
        }
        return list;
    }

    @Override
    public CommonResponse<EvaluationConsultAvgVO> getEvaluationPage(EvaluationQueryDTO evaluationQueryDTO, Integer role) {
        Integer pageNo = evaluationQueryDTO.getPageNo();
        Integer pageSize = evaluationQueryDTO.getPageSize();
        List<EvaluationConsultVO> resultList = new ArrayList<>();
        //校验参数
        Integer finalRole = evaluationQueryDTO.checkParam(role);

        //销售端需要平均评价分
        BigDecimal avgScore = null;
        if (AccountTypeEnum.isDoctorAssistant(finalRole)) {
            avgScore = this.baseMapper.getAvgEvaluationByEvaluationQueryDTO(evaluationQueryDTO);
        }

        //分页查询
        Page<EfEvaluation> page = new Page<>(pageNo, pageSize);
        Wrapper<EfEvaluation> queryWrapper = evaluationQueryDTO.getEvaluationQueryWrapper(finalRole);
        IPage<EfEvaluation> consultPage = this.page(page, queryWrapper);
        List<EfEvaluation> records = consultPage.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new EvaluationConsultAvgVO(avgScore, new PageResult<>(resultList, 0, pageSize, pageNo)));
        }
        //设置EvaluationConsultVO属性
        this.transformEvaluationConsultVO(resultList, records, evaluationQueryDTO.getUcDoctorId(), finalRole);

        return CommonResponse.success(new EvaluationConsultAvgVO(avgScore, new PageResult<>(resultList, (int) consultPage.getTotal(), pageSize, pageNo)));
    }

    @Override
    public CommonResponse<Map<Long, Double>> getDoctorAvgEvaluationScore(EvaluationQueryDTO evaluationQueryDTO) {
        List<EvaluationScoreVO> doctorAvgEvaluationScore = this.getBaseMapper().getDoctorAvgEvaluationScore(evaluationQueryDTO);
        Map<Long, Double> map = doctorAvgEvaluationScore.stream().collect(Collectors.toMap(EvaluationScoreVO::getDoctorId, e -> e.getScore()));
        return CommonResponse.success(map);
    }

    @Override
    public Boolean showEvaluationEntrance(Long bdUcId, Long ucDoctorId, String groupId) {
        if (ObjectUtil.isNull(bdUcId)) {
            bdUcId = userFeignPlus.getBdUcUserIdByDoctorId(ucDoctorId);
            if (ObjectUtil.isNull(bdUcId)) {
                return Boolean.FALSE;
            }
        }
        return checkBdReplyStatus(bdUcId, groupId);
    }

    @Override
    public void saveAssistantServiceEvaluation(AssistantServiceEvaluationDTO evaluationDTO) {
        String patientEmId = UserUtil.getEmUserId(UserUtil.getUserId(), UserTypeEnum.PATIENT);
        log.info("保存医助服务评价,param:{}", JSONUtil.toJsonStr(evaluationDTO));

        Long groupId = evaluationDTO.getGroupId();
        GroupBaseInfoVO groupBaseInfoVO = imServicePlus.getGroupBaseInfoByGroupId(String.valueOf(groupId));
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            throw new BusinessException("群聊不存在");
        }
        Integer groupType = groupBaseInfoVO.getGroupType();
        if (ObjectUtil.notEqual(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) && ObjectUtil.notEqual(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            log.warn("评价群聊只能为医患群聊和患者私聊群,groupId:{}", groupId);
            return;
        }

        Long ucDoctorId;
        if (ObjectUtil.equal(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            ucDoctorId = groupBaseInfoVO.getOwner();
        } else {
            ucDoctorId = Long.valueOf(groupBaseInfoVO.getGroupBusinessId());
        }

        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("医生用户id不存在,groupId:{}", groupId);
            return;
        }

        BsUserInfoVO bsUserInfoVO = userFeignPlus.selectBDByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(bsUserInfoVO)) {
            log.info("医生未绑定BD,ucDoctorId:{}", ucDoctorId);
            return;
        }

        Boolean exist = comparisonGroupConfigProperties.checkInUseAiBdUcId(bsUserInfoVO.getUcUserId());
        if (!BooleanUtil.isTrue(exist)) {
            log.warn("评价的bd不在对照组配置中,groupId:{}", groupId);
            return;
        }

        Date todayMin = DateUtil.beginOfDay(DateUtil.date());
        Date todayMax = DateUtil.endOfDay(DateUtil.date());
        Integer evaluationCount = this.getEvaluationCountByGroupIdAndTime(StrUtil.toString(groupId), todayMin, todayMax);

        DirectedMessageDTO messageDTO = buildDirectedMessageDTO(StrUtil.toString(groupId), Collections.singletonList(patientEmId));
        if (evaluationCount > 0) {
            log.info("已评价过医助服务,count:{}", evaluationCount);
            //发送已评价消息提醒
            messageDTO.setMsg(EvaluationConstant.REPEAT_EVALUATION_MSG_CONTENT);
            imServicePlus.sendDirectedMessage(messageDTO);
            return;
        }
        saveAssistantServiceEfEvaluation(groupBaseInfoVO, bsUserInfoVO, evaluationDTO.getScore());
        //发送评价完成消息
        imServicePlus.sendDirectedMessage(messageDTO);
    }

    @Override
    public Boolean sendMsgJoinAi(Long bdUcId, Long ucDoctorId) {
        if (ObjectUtil.isNotNull(bdUcId)) {
            return comparisonGroupConfigProperties.checkInUseAiBdUcId(bdUcId);
        }
        bdUcId = userFeignPlus.getBdUcUserIdByDoctorId(ucDoctorId);
        return ObjectUtil.isNull(bdUcId) ? Boolean.FALSE : comparisonGroupConfigProperties.checkInUseAiBdUcId(bdUcId);
    }

    @Override
    public Boolean checkAssistantServiceEvaluation(String groupId) {

        Boolean result = Boolean.TRUE;
        DateTime todayMin = DateUtil.beginOfDay(DateUtil.date());
        DateTime todayMax = DateUtil.endOfDay(DateUtil.date());

        log.info("校验医助服务评价,groupId:{}", groupId);
        GroupBaseInfoVO groupBaseInfoVO = imServicePlus.getGroupBaseInfoByGroupId(String.valueOf(groupId));
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            throw new BusinessException("群聊不存在");
        }

        Integer groupType = groupBaseInfoVO.getGroupType();
        if (ObjectUtil.notEqual(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) && ObjectUtil.notEqual(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            log.warn("评价群聊只能为医患群聊和患者私聊群,groupId:{}", groupId);
            return Boolean.TRUE;
        }

        Long ucDoctorId;
        if (ObjectUtil.equal(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            ucDoctorId = groupBaseInfoVO.getOwner();
        } else {
            ucDoctorId = Long.valueOf(groupBaseInfoVO.getGroupBusinessId());
        }
        BsUserInfoVO bsUserInfoVO = userFeignPlus.selectBDByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(bsUserInfoVO)) {
            log.warn("医生关联bd不存在,ucDoctorId:{}, groupId:{}", ucDoctorId, groupId);
            return Boolean.TRUE;
        }

        Long startTimestamp = todayMin.getTime();
        Long endTimestamp = todayMax.getTime();
        CommonResponse<Boolean> response = imServicePlus.bdWhetherReplyMessage(groupId, bsUserInfoVO.getUcUserId(), startTimestamp, endTimestamp);
        if (response.isSuccess() && ObjectUtil.isNotNull(response) && BooleanUtil.isTrue(response.getData())) {
            log.info("当天医助未服务过患者,无法评价,groupId:{}", groupId);
            sendEfEvaluationDirectedMessage(groupId, UserUtil.getEmUserId(UserUtil.getUserId(), UserTypeEnum.PATIENT), EvaluationConstant.ASSISTANT_NOT_SERVICE_MSG_CONTENT);
            return Boolean.TRUE;
        }

        Integer count = getEvaluationCountByGroupIdAndTime(groupId, todayMin, todayMax);
        result = count > 0;

        if (result) {
            //发送已评价消息
            log.info("当天已评价过服务,ucPatientId:{}, groupId:{},count:{}", UserUtil.getUserId(), groupId, count);
            sendEfEvaluationDirectedMessage(groupId, UserUtil.getEmUserId(UserUtil.getUserId(), UserTypeEnum.PATIENT), EvaluationConstant.REPEAT_EVALUATION_MSG_CONTENT);
        }

        return result;
    }

    @Override
    public Integer getEvaluationCountByGroupIdAndTime(String groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<EfEvaluation> queryWrapper = Wrappers.<EfEvaluation>lambdaQuery()
                .eq(EfEvaluation::getBusinessType, EvaluationTypeEnum.ASSISTANT_SERVICE.getValue())
                .eq(EfEvaluation::getBusinessId, groupId)
                .ge(EfEvaluation::getEvaluateTime, startTime)
                .le(EfEvaluation::getEvaluateTime, endTime);
        return this.count(queryWrapper);
    }

    private void sendEfEvaluationDirectedMessage(String groupId, String emId, String content) {
        DirectedMessageDTO messageDTO = buildDirectedMessageDTO(groupId, Collections.singletonList(emId));
        messageDTO.setMsg(content);
        imServicePlus.sendDirectedMessage(messageDTO);
    }

    private DirectedMessageDTO buildDirectedMessageDTO(String groupId, List<String> users) {
        DirectedMessageDTO messageDTO = new DirectedMessageDTO();
        messageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
        messageDTO.setTo(StrUtil.toString(groupId));
        messageDTO.setMsgType(MsgTypeEnum.TXT.getBusinessType());
        messageDTO.setMsg(EvaluationConstant.EVALUATION_SUCCESS_MSG_CONTENT);
        messageDTO.setUsers(users);
        return messageDTO;
    }

    private void saveAssistantServiceEfEvaluation(GroupBaseInfoVO groupBaseInfoVO, BsUserInfoVO bsUserInfoVO, BigDecimal score) {
        Long ucDoctorId;
        Long ucPatientId;
        if (ObjectUtil.equal(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            ucDoctorId = groupBaseInfoVO.getOwner();
            ucPatientId = Long.valueOf(groupBaseInfoVO.getGroupBusinessId());
        } else {
            ucDoctorId = Long.valueOf(groupBaseInfoVO.getGroupBusinessId());
            ucPatientId = groupBaseInfoVO.getOwner();
        }

        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        EfEvaluation evaluation = new EfEvaluation();
        evaluation.setBusinessId(Long.valueOf(groupBaseInfoVO.getGroupId()));
        evaluation.setBusinessType(EvaluationTypeEnum.ASSISTANT_SERVICE.getValue());
        evaluation.setUcDoctorId(ucDoctorId);
        evaluation.setDoctorId(doctorVO.getId());
        evaluation.setDoctorName(doctorVO.getName());
        evaluation.setUcPatientId(ucPatientId);
        evaluation.setPatientId(patientVO.getId());
        evaluation.setBdUcId(bsUserInfoVO.getUcUserId());
        evaluation.setPatientName(patientVO.getName());
        evaluation.setEvaluateStatus(EvaluationStatusEnum.PASS.getCode());
        evaluation.setEvaluatorType(EvaluatorTypeEnum.PATIENT.getCode());
        evaluation.setEvaluatorId(ucPatientId);
        evaluation.setAgencyId(doctorVO.getAgencyId());
        evaluation.setScore(score);
        evaluation.setEvaluateTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        this.save(evaluation);
    }

    /**
     * 设置EvaluationConsultVO属性
     */
    private void transformEvaluationConsultVO(List<EvaluationConsultVO> resultList, List<EfEvaluation> records, Long ucDoctorId, Integer role) {
        // 处理患者姓名
        List<Long> ucPatientIds = records.stream().map(EfEvaluation::getUcPatientId).distinct().collect(Collectors.toList());
        Map<Long, PatientVO> patientVOMap = userHandler.selectOriginPatientVOMapByUcPatientIds(ucPatientIds);
        final DoctorVO doctorInfo = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Map<Long, PatientRemarkNameVO> patientRemarkNameVOMap = userHandler.selectPatientRemarkNameVOMapByUcPatientIds(ucDoctorId, ucPatientIds);

        for (EfEvaluation record : records) {
            EvaluationConsultVO evaluationVO = new EvaluationConsultVO();
            BeanUtils.copyProperties(record, evaluationVO);
            Long ucPatientId = record.getUcPatientId();
            evaluationVO.setAgencyName(AgencyEnum.isHaiNan(record.getAgencyId()) ? "海南施强互联网医院" : "桐庐施强互联网医院");
            //设置患者信息
            evaluationVO.setPatientInfo(patientVOMap.get(ucPatientId), patientRemarkNameVOMap.get(ucPatientId), role);
            //设置医生信息
            evaluationVO.setDoctorInfo(doctorInfo);
            //时间处理
            evaluationVO.dealClientTime(record, role);
            resultList.add(evaluationVO);
        }
    }

    /**
     * 批量发消息
     *
     * @param logTag
     * @param reserveSn
     * @param createdBy
     * @param createdById
     * @param createdAt
     * @param contentMaps
     * @return
     */
    private BaseMessage getLogBaseMqMsgInstance(String logTag, String reserveSn, String createdBy, String createdById, Date
            createdAt, Map<String, String> contentMaps) {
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

    public Patient selectPatientByUcUserId(Long ucUserId) {
        Wrapper<Patient> patientWrapper = Wrappers.<Patient>lambdaQuery()
                .eq(Patient::getUcUserId, ucUserId);
        List<Patient> patients = patientMapper.selectList(patientWrapper);

        if (CollUtil.isNotEmpty(patients)) {
            return patients.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                    .orElse(patients.get(0));
        } else {
            throw new BusinessException("患者信息异常");
        }
    }

    /**
     * 新增操作日志
     *
     * @param userId
     * @param evaluationId
     */
    private void updatelog(Long userId, Long evaluationId, String operatedById, String operatedType) {
        //获取当前用户基本信息
        String name = "";
        Integer identityType = UserUtil.getRole();
        //用户是患者
        if (identityType.equals((AccountTypeEnum.PATIENT.getValue()))) {
            Patient patient = selectPatientByUcUserId(userId);
            name = StrUtil.isBlank(patient.getName()) ? patient.getNickName() : patient.getName();
            name = "用户-" + name;
        } else if (identityType.equals((AccountTypeEnum.DOCTOR_ASSISTANT.getValue()))) {
            //用户是医助
            log.info("当前用户身份为医助");
            Set<Long> set = new HashSet<>();
            set.add(userId);
            Result<UserInfoVO> userInfoVOResult = ucUserFacade.id2User(new UserInfoDTO(null, null, null, set));
            if (userInfoVOResult.isSuccess()) {
                name = userInfoVOResult.getData().getDoctorAssistantMap().get(userId);
            }
            name = "医助-" + name;
        }
        log.info("当前用户消息身份 {} 用户id {}", UserUtil.getIdentityType(), UserUtil.getUserId());
        //调用日志服务，存储操作日志
        Map<String, String> contentMaps = new HashMap<>();
        contentMaps.put("operatedById", operatedById);
        contentMaps.put("operatedType", operatedType);
        contentMaps.put("operation", "提交评价");
        contentMaps.put("created_by", name);
        contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
        BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, evaluationId.toString(), userId.toString(), userId.toString(), new Date(), contentMaps);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    /**
     * 自动审核日志
     *
     * @param evaluationId
     * @param operatedById
     */
    private void updateAuditlog(Long evaluationId, String operatedById, String operatedType) {
        //调用日志服务，存储操作日志
        Map<String, String> contentMaps = new HashMap<>();
        contentMaps.put("operatedById", operatedById);
        contentMaps.put("operatedType", operatedType);
        contentMaps.put("operation", "系统审核");
        contentMaps.put("created_by", "admin");
        contentMaps.put("created_at", com.drstrong.health.common.utils.DateUtil.getCurrentFormatDateTime());
        BaseMessage msg = this.getLogBaseMqMsgInstance(logTag, evaluationId.toString(), "admin", "admin", new Date(), contentMaps);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    /**
     * 构建日志
     *
     * @param efEvaluationVO
     */
    private void bulidLog(EfEvaluationVO efEvaluationVO) {
        List<CureReserveLogs> operateRecordList = new ArrayList<>();
        //查询操作日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.EVALUATION, efEvaluationVO.getId().toString());
        if (data.isSuccess()) {
            for (HealthLogVO healthLogVO : data.getData()) {
                //获取操作内容
                CureReserveLogs cureReserveLogs = new CureReserveLogs();
                String operation = healthLogVO.getContentMaps().get("operation");
                cureReserveLogs.setContent(operation);
                //获取操作人
                String createdBy = healthLogVO.getContentMaps().get("created_by");
                cureReserveLogs.setOperatedByName(createdBy);
                //获取操作时间
                String createdAt = healthLogVO.getContentMaps().get("created_at");
                cureReserveLogs.setOperatedAt(createdAt);
                operateRecordList.add(cureReserveLogs);
            }
        }
        efEvaluationVO.setOperationLog(operateRecordList);
    }

    private Boolean checkBdReplyStatus(Long bdUcId, String groupId) {
        if (BooleanUtil.isFalse(comparisonGroupConfigProperties.checkInUseAiBdUcId(bdUcId))) {
            return Boolean.FALSE;
        }
        //检验当天是否评价过
        DateTime startDateTime = DateUtil.beginOfDay(DateUtil.date());
        DateTime endDateTime = DateUtil.endOfDay(DateUtil.date());
        Integer count = efEvaluationService.getEvaluationCountByGroupIdAndTime(groupId, startDateTime, endDateTime);
        if (count > 0) {
            return Boolean.FALSE;
        }
        if (StrUtil.isNotEmpty(groupId)) {
            long startTime = startDateTime.getTime();
            long endTime = endDateTime.getTime();
            CommonResponse<Boolean> response = imServicePlus.bdWhetherReplyMessage(groupId, bdUcId, startTime, endTime);
            if (response.isSuccess() && BooleanUtil.isFalse(response.getData())) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }
}
