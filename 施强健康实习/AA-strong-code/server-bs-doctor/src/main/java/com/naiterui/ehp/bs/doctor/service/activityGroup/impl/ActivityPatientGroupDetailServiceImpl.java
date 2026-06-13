package com.naiterui.ehp.bs.doctor.service.activityGroup.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.vo.activityGroup.ActivityGroupPatientDetailVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import com.naiterui.ehp.bp.domain.activity.request.*;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.domain.activity.ActivityGroupDisbandRemind;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityGroupCountDTO;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityPatientGroupDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.handler.DelayMqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.ActivityGroupDisbandRemindMapper;
import com.naiterui.ehp.bs.doctor.mapper.ActivityGroupPatientDetailMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.PatientFacadePlus;
import com.naiterui.ehp.bs.doctor.service.IDrPatientRemarkService;
import com.naiterui.ehp.bs.doctor.service.IPatientMybatisService;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.service.impl.DoctorServiceImpl;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 临观分组详情表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-03-28
 */
@Slf4j
@Service
public class ActivityPatientGroupDetailServiceImpl extends ServiceImpl<ActivityGroupPatientDetailMapper, ActivityGroupPatientDetail> implements IActivityGroupPatientDetailService {

    @Value("${rocketmq.activity.expiredExitGroup.topic}")
    private String expiredExitGroupTopic;

    @Resource
    private ActivityGroupPatientDetailMapper activityGroupPatientDetailMapper;

    @Resource
    private ActivityGroupDisbandRemindMapper activityGroupDisbandRemindMapper;

    @Autowired
    private DelayMqMessageHandler mqMessageHandler;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private IPatientMybatisService patientMybatisService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private DoctorServiceImpl doctorServiceImpl;

    @Override
    public void singleInvalidGroup(SingleInvalidGroupRequest request) {
        if (request.getOperUcUserId() == null) {
            request.setOperUcUserId(0L);
        }
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getSerialNumber, request.getSerialNumber())
                    .eq(ActivityGroupPatientDetail::getUcPatientId, request.getUcPatientId())
                    .set(ActivityGroupPatientDetail::getEffective, ActivityGroupConstant.INVALID)
                    .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
        activityGroupPatientDetailMapper.update(null, wrapper);
    }

    @Override
    public void singleJoinGroup(SingleJoinGroupRequest request) {
        // 删除代码，4.2不做入组操作
    }

    /**
     * 根据患者id校验患者是否已经入临观组
     * @param patientId
     * @return
     */
    private Boolean checkPatientRepeat(Long patientId) {
        Boolean flag = Boolean.TRUE;
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getPatientId, patientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        ActivityGroupPatientDetail entity = activityGroupPatientDetailMapper.selectOne(wrapper);
        if (entity != null) {
            log.info("入组校验：id为{}的患者已入{}临观组", patientId, entity.getActivityTemplateId());
            flag = Boolean.FALSE;
        }
        return flag;
    }

    @Override
    public void singleExitGroup(SingleExitGroupRequest request) {
        log.info("单个患者发起售后退组，入参为:{}", request);
        if (request.getOperUcUserId() == null) {
            request.setOperUcUserId(0L);
        }

        List<ActivityGroupPatientDetail> activityGroupPatientDetailList = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getSerialNumber, request.getSerialNumber())
                .eq(ActivityGroupPatientDetail::getUcPatientId, request.getUcPatientId())
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));

        List<String> serialNumberList = activityGroupPatientDetailList.stream().map(ActivityGroupPatientDetail::getSerialNumber).collect(Collectors.toList());
        followupServiceApi.batchDaCancelFollowUpPlan(serialNumberList);

        // 如果是发起售后导致退组，需要修改推送状态
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getSerialNumber, request.getSerialNumber())
                    .eq(ActivityGroupPatientDetail::getUcPatientId, request.getUcPatientId())
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                    .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                    .set(ActivityGroupPatientDetail::getGroupStatus, request.getGroupStatus())
                    .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
        activityGroupPatientDetailMapper.update(null, wrapper);
    }

    /**
     * 临观活动下架/到期
     * 1.批量插入医生解散组提示表
     * 2.对应临观组内患者退组
     * @param request
     */
    @Override
    public void batchExitGroupAndGenerateRemindByGroupId(BatchExitGroupRequest request) {
        log.info("活动下架/到期，提示信息入组，入参为:{}", request);
        //参数校验
        Ensure.that(request.getActivityTemplateId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getGroupStatus()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        //根据临观活动id查询出组内所有信息
        Long activityId = request.getActivityTemplateId();
        List<ActivityGroupPatientDetail> groupList = selectListByActivityId(activityId);
        if (CollUtil.isNotEmpty(groupList)) {

            List<ActivityGroupPatientDetail> activityGroupPatientDetailList = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));

            List<String> serialNumberList = activityGroupPatientDetailList.stream().map(ActivityGroupPatientDetail::getSerialNumber).collect(Collectors.toList());
            followupServiceApi.batchDaCancelFollowUpPlan(serialNumberList);

            Set<Long> doctorIdSet = groupList.stream().map(ActivityGroupPatientDetail::getDoctorId).collect(Collectors.toSet());
            //批量插入医生提示表
            batchInsertDisbandRemind(activityId, doctorIdSet);
            Wrapper<ActivityGroupPatientDetail> wrapper;
            if (Objects.equals(request.getGroupStatus(), ActivityGroupConstant.EXPIRE_EXIT_GROUP_STATUS) || Objects.equals(request.getGroupStatus(), ActivityGroupConstant.WITHDRAW_EXIT_GROUP_STATUS)) {
                wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                        .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                        .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                        .set(ActivityGroupPatientDetail::getGroupStatus, request.getGroupStatus())
                        .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                        .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
            } else {
                wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                        .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                        .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                        .set(ActivityGroupPatientDetail::getGroupStatus, request.getGroupStatus())
                        .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                        .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                        .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
            }
            //批量退组
            activityGroupPatientDetailMapper.update(null, wrapper);

        }
    }

    /**
     * 根据临观组id和医生Set集合插入提示表
     * @param activityId
     * @param doctorIdSet
     */
    private void batchInsertDisbandRemind(Long activityId, Set<Long> doctorIdSet) {
        if (CollUtil.isNotEmpty(doctorIdSet)) {
            doctorIdSet.forEach(doctorId -> {
                ActivityGroupDisbandRemind entity = new ActivityGroupDisbandRemind();
                entity.setDoctorId(doctorId);
                entity.setActivityTemplateId(activityId);
                entity.setRemindFlag(ActivityGroupConstant.DISBAND_NOT_REMIND);
                activityGroupDisbandRemindMapper.insert(entity);
            });
        }
    }

    /**
     * 根据临观活动id查询状态正常的组员
     * @param activityTemplateId
     * @return
     */
    private List<ActivityGroupPatientDetail> selectListByActivityId(Long activityTemplateId) {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityTemplateId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        return activityGroupPatientDetailMapper.selectList(wrapper);
    }

    @Override
    public ActivityGroupPatientDetailVO queryBySerialNumber(String serialNumber) {
        ActivityGroupPatientDetail entity = this.getOne(Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getSerialNumber, serialNumber)
                // .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .orderByDesc(ActivityGroupPatientDetail::getId).last("limit 1"));
        if (entity == null) {
            return null;
        }
        ActivityGroupPatientDetailVO vo = new ActivityGroupPatientDetailVO();
        BeanUtil.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public List<ActivityGroupPatientDetailVO> queryAllBySerialNumber(String serialNumber) {
        List<ActivityGroupPatientDetail> details = this.list(Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getSerialNumber, serialNumber));
        return BeanMapper.mapList(details, ActivityGroupPatientDetail.class, ActivityGroupPatientDetailVO.class);
    }

    @Override
    public void handleExpiredExitGroup(HandleExpiredExitGroupRequest handleExpiredExitGroupRequest) {
        // 发送一个延时mq消息，到期处理批量退出组操作  注意单位转换
        long delayTime = (handleExpiredExitGroupRequest.getExpiredTime() - System.currentTimeMillis()) / 1000;
        AssertUtils.notTrue(delayTime < 0, "结束时间不能比当前时间小");
        ExpiredExitGroupMqMsg expiredExitGroupMqMsg = new ExpiredExitGroupMqMsg()
                .setActivityTemplateId(handleExpiredExitGroupRequest.getActivityTemplateId())
                .setGroupStatus(handleExpiredExitGroupRequest.getGroupStatus())
                .setOperUcUserId(handleExpiredExitGroupRequest.getOperUcUserId());
        AssertUtils.notTrue(!mqMessageHandler.sendSelfDefineDelayMsg(expiredExitGroupTopic, MqConstant.TAGID_EXPIRED_EXIT_GROUP, delayTime, expiredExitGroupMqMsg),
                "发送延时mq失败， handleExpiredExitGroupRequest=" + handleExpiredExitGroupRequest);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Void> batchExitGroupByPatientIds(BatchExitGroupRequest request) {
        log.info("批量出临观组操作，操作人id：{}，操作人类型：{}，医生用户中心id：{}，临观组id：{}，患者用户中心集合：{}", request.getOperUcUserId(), OperateTypeEnum.getValueByCode(request.getOperType()), request.getUcDoctorId(), request.getActivityTemplateId(), request.getUcPatientIds());
        //参数校验
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getActivityTemplateId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcPatientIds()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        DoctorVO doctorVo = doctorFacadePlus.selectDoctorByUcUserId(request.getUcDoctorId());
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);

        //检查活动是否结束，结束则构造返回结果并return
        if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(request.getActivityTemplateId(), doctorVo.getId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }
        List<ActivityRecordBaseInfoVO> activityRecordBaseInfoVOList = recomFeginClient.getActivityGroupNameListByIdList(Lists.newArrayList(request.getActivityTemplateId()));
        if (CollectionUtil.isNotEmpty(activityRecordBaseInfoVOList)) {
            ActivityRecordBaseInfoVO activityRecordBaseInfoVO = activityRecordBaseInfoVOList.iterator().next();
            if (activityRecordBaseInfoVO.getGroupingMode() == 1) {
                response.setCode(BaseExceptionCodes.UNABLE_TO_MANUALLY_JOIN_GROUP_ERROR);
                response.setMsg(ActivityGroupConstant.UNABLE_TO_MANUALLY_JOIN_GROUP_ERROR_STR);
                return response;
            }
        }

        List<PatientVO> patientList = patientFacadePlus.selectPatientListByUcUserIdList(request.getUcPatientIds());
        request.setGroupStatus(GroupUtil.getQuitGroupStatusByOperType(request.getOperType()));

        //查询有正在进行临观随访的患者用户中心id集合（注释，后面优化可能会用到）
        List<Long> cantOutGroupPatienIdList = new ArrayList<>();

        //patientList中的数据是没有随访的患者，执行退组操作
        if (CollUtil.isNotEmpty(patientList)) {
            List<Long> needChangeStatusPatientIdList = patientList.stream().map(PatientVO::getId).collect(Collectors.toList());
            needChangeStatusPatientIdList.forEach(l -> {
                String key = RedisKeyGenerator.genDoctorActivityExitGroupKey(l);
                Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
                redisTemplate.expire(key, 3, TimeUnit.SECONDS);
                if (absent == null || !absent) {
                    log.error("当前患者有其他人员操作出组：{}", l);
                    cantOutGroupPatienIdList.add(l);
                } else if (Boolean.TRUE.equals(checkActivityGroupCanOut(request.getActivityTemplateId(), doctorVo.getUcUserId(), l))) {
                    try {
                        List<ActivityGroupPatientDetail> activityGroupPatientDetailList = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                                .eq(ActivityGroupPatientDetail::getActivityTemplateId, request.getActivityTemplateId())
                                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                                .eq(ActivityGroupPatientDetail::getPatientId, l));

                        List<String> serialNumberList = activityGroupPatientDetailList.stream().map(ActivityGroupPatientDetail::getSerialNumber).collect(Collectors.toList());
                        followupServiceApi.batchDaCancelFollowUpPlan(serialNumberList);

                        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                                .eq(ActivityGroupPatientDetail::getActivityTemplateId, request.getActivityTemplateId())
                                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                                .eq(ActivityGroupPatientDetail::getPatientId, l)
                                .set(ActivityGroupPatientDetail::getGroupStatus, request.getGroupStatus())
                                .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                                .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                                .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
                        activityGroupPatientDetailMapper.update(null, wrapper);
                    } catch (Exception e) {
                        cantOutGroupPatienIdList.add(l);
                        log.info("批量出临观组操作 , e", e);
                    }
                } else {
                    cantOutGroupPatienIdList.add(l);
                }
            });
        }

        //组装没有随访患者的名称
        if (CollUtil.isNotEmpty(cantOutGroupPatienIdList)) {
            List<String> cantOutGroupPatientNameList = new ArrayList<>();
            Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorVo.getId());
            List<Patient> patientInfoList = patientMybatisService.selectList(cantOutGroupPatienIdList);
            patientInfoList.forEach(l -> cantOutGroupPatientNameList.add(patientNameDeal(remarkInfoMap.get(l.getId()), l)));
            String patientName = StringUtils.join(cantOutGroupPatientNameList, "、");
            GroupUtil.buildPatientHaveOutRemindResponse(patientName, response);
        }
        return response;
    }

    //todo 4.3 重构
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Void> batchJoinGroupByPatientIds(BatchJoinGroupRequest request) {
        log.info("批量进临观组操作，操作人id：{}，操作人类型：{}，医生用户中心id：{}，临观组id：{}，患者用户中心集合：{}", request.getOperUcUserId(), OperateTypeEnum.getValueByCode(request.getOperType()), request.getUcDoctorId(), request.getActivityTemplateId(), request.getUcPatientIds());
        //参数校验
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getActivityTemplateId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcPatientIds()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        DoctorVO doctorVo = doctorFacadePlus.selectDoctorByUcUserId(request.getUcDoctorId());

        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);

        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(request.getActivityTemplateId(), doctorVo.getId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }
        List<ActivityRecordBaseInfoVO> activityRecordBaseInfoVOList = recomFeginClient.getActivityGroupNameListByIdList(Lists.newArrayList(request.getActivityTemplateId()));
        if (CollectionUtil.isNotEmpty(activityRecordBaseInfoVOList)) {
            ActivityRecordBaseInfoVO activityRecordBaseInfoVO = activityRecordBaseInfoVOList.iterator().next();
            if (activityRecordBaseInfoVO.getGroupingMode() == 1) {
                response.setCode(BaseExceptionCodes.UNABLE_TO_MANUALLY_JOIN_GROUP_ERROR);
                response.setMsg(ActivityGroupConstant.UNABLE_TO_MANUALLY_JOIN_GROUP_ERROR_STR);
                return response;
            }
        }
        List<PatientVO> patientList = patientFacadePlus.selectPatientListByUcUserIdList(request.getUcPatientIds());;

        //查询已入群的患者
        List<ActivityGroupPatientDetail> checkFailPatientList = getAlreadyJoinActivityGroupPatientList(request.getUcPatientIds());

        List<Long> checkFailPatientIdList = checkFailPatientList.stream().map(ActivityGroupPatientDetail::getPatientId).collect(Collectors.toList());

        //如果有已经入群的患者则patientList过滤并写入到repeatPatientNameList
        if (CollUtil.isNotEmpty(checkFailPatientList)) {
            patientList = patientList.stream().filter(item -> !checkFailPatientIdList.contains(item.getId())).collect(Collectors.toList());
        }

        //如果有需要入群的患者则进行入群操作
        if (CollUtil.isNotEmpty(patientList)) {
            List<Long> patientIdList = patientList.stream().map(PatientVO::getId).collect(Collectors.toList());
            List<PatientActGroupRelavantRecomInfoVO> recomList = recomFeginClient.getPatientActGroupRelavantRecomList(request.getActivityTemplateId(), patientIdList, doctorVo.getId());
            List<ActivityGroupPatientDetail> batchInsertDetailList = new ArrayList<>();
            patientList.forEach(l -> {
                String key = RedisKeyGenerator.genDoctorActivityJoinGroupKey(l.getId());
                Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
                redisTemplate.expire(key, 3, TimeUnit.SECONDS);
                if (absent == null || !absent) {
                    log.error("当前患者有其他人员操作入组：{}", l.getId());
                    checkFailPatientIdList.add(l.getId());
                } else if (Boolean.TRUE.equals(checkActivityGroupCanIn(request.getActivityTemplateId(), doctorVo.getUcUserId(), l.getUcUserId()))){
                    try {
                        ActivityGroupPatientDetail entity = new ActivityGroupPatientDetail();
                        entity.setActivityTemplateId(request.getActivityTemplateId());
                        entity.setSerialNumber(getPatientSerialNumber(l.getId(), recomList));
                        entity.setPatientId(l.getId());
                        entity.setUcPatientId(l.getUcUserId());
                        entity.setDoctorId(doctorVo.getId());
                        entity.setUcDoctorId(doctorVo.getUcUserId());
                        entity.setCreatedBy(request.getOperUcUserId());
                        entity.setJoinGroupAt(new Date());
                        batchInsertDetailList.add(entity);
                    } catch (Exception e) {
                        checkFailPatientIdList.add(l.getId());
                    }
                } else {
                    checkFailPatientIdList.add(l.getId());
                }
            });
            if (CollUtil.isNotEmpty(batchInsertDetailList)) {
                super.saveBatch(batchInsertDetailList);
            }
        }

        //如果有重复入组的患者，构建返回提示
        if (CollUtil.isNotEmpty(checkFailPatientIdList)) {
            List<String> cantJoinGroupPatientNameList = new ArrayList<>();
            Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorVo.getId());
            List<Patient> patientInfoList = patientMybatisService.selectList(checkFailPatientIdList);
            patientInfoList.forEach(l -> cantJoinGroupPatientNameList.add(patientNameDeal(remarkInfoMap.get(l.getId()), l)));
            String groupName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            String repeatPatientName = StringUtils.join(cantJoinGroupPatientNameList, "、");
            GroupUtil.buildPatientCantJoinGroupResponse(repeatPatientName, groupName, checkIsAllPatientCantJoin(request.getUcPatientIds(), cantJoinGroupPatientNameList), response);
        }
        return response;
    }

    /**
     * 检查患者是否全部都无法加入组
     * todo 4.3 重构
     * @param ucPatientIds
     * @param repeatPatientNameList
     * @return
     */
    private Boolean checkIsAllPatientCantJoin(List<Long> ucPatientIds, List<String> repeatPatientNameList) {
        if ((ucPatientIds.size() == 1) || (ucPatientIds.size() == repeatPatientNameList.size())) {
            return Boolean.TRUE;
        } else {
            return Boolean.FALSE;
        }
    }

    /**
     * 获取患者的临观处方笺编号
     * todo 4.3 重构
     * @param id
     * @param recomList
     * @return
     */
    private String getPatientSerialNumber(Long id, List<PatientActGroupRelavantRecomInfoVO> recomList) {
        String serialNumber = "";
        if (CollUtil.isNotEmpty(recomList)) {
            List<PatientActGroupRelavantRecomInfoVO> list = recomList.stream().filter(item -> Objects.equals(id, item.getPatientId())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(list)) {
                serialNumber = list.get(0).getSerialNumber();
            }
        }
        return serialNumber;
    }

    /**
     * 根据患者用户中心id获取已经入群的患者
     * todo 4.3 重构
     * @param ucPatientIdList
     * @return
     */
    private List<ActivityGroupPatientDetail> getAlreadyJoinActivityGroupPatientList(List<Long> ucPatientIdList) {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .in(ActivityGroupPatientDetail::getUcPatientId, ucPatientIdList);
        return activityGroupPatientDetailMapper.selectList(wrapper);
    }

    /**
     * 校验患者是否可以加入临观组
     * @param activityId
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    private Boolean checkActivityGroupCanIn(Long activityId, Long ucDoctorId, Long ucPatientId) {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                .eq(ActivityGroupPatientDetail::getUcPatientId, ucPatientId);
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(wrapper);
        return null == detail ? Boolean.TRUE : Boolean.FALSE;
    }

    /**
     * 校验患者是否可以退出临观组
     * @param activityId
     * @param ucDoctorId
     * @param patientId
     * @return
     */
    private Boolean checkActivityGroupCanOut(Long activityId, Long ucDoctorId, Long patientId) {
        Wrapper<ActivityGroupPatientDetail> wrapper;
        if (Objects.equals(activityId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                    .eq(ActivityGroupPatientDetail::getPatientId, patientId);
        } else {
            wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                    .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                    .eq(ActivityGroupPatientDetail::getPatientId, patientId);
        }
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(wrapper);
        return null == detail ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    public List<GroupPatientVO> queryGroupListByActivityIdAndDoctorId(Long activityId, Long doctorId) {
        List<ActivityGroupPatientDetail> list = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                .eq(ActivityGroupPatientDetail::getDoctorId, doctorId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));
        List<GroupPatientVO> returnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            List<Long> patientIdList = list.stream().map(ActivityGroupPatientDetail::getPatientId).collect(Collectors.toList());
            Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorId);
            List<Patient> patientInfoList = patientMybatisService.selectList(patientIdList);
            patientInfoList.forEach(l -> {
                GroupPatientVO patientVo = new GroupPatientVO();
                patientVo.setPatientId(l.getId());
                patientVo.setUcPatientId(l.getUcUserId());
                patientVo.setName(patientNameDeal(remarkInfoMap.get(l.getId()), l));
                patientVo.setGender(l.getGender());
                patientVo.setPatientIcon(l.getHeadUrl());
                returnList.add(patientVo);
            });
        }
        return returnList;
    }

    /**
     * 患者姓名处理 realName > name
     * @param remarkInfo
     * @param patient
     * @return
     */
    private String patientNameDeal(DrPatientRemarkname remarkInfo, Patient patient) {
        String realName = StringUtils.isNotBlank(patient.getName()) ? patient.getName() : StringUtils.isEmpty(patient.getNickName()) ? AccountTypeEnum.PATIENT.getDescription() + patient.getId() : patient.getNickName();
        if (StringUtils.isBlank(realName)) {
            return PatientUtil.getPatientName(patient, remarkInfo);
        }
        return realName;
    }

    /**
     * 校验患者是否在医生的临观组内
     * 返回结果：0-患者不存在临观组，当前医生可以操作
     * -1-患者存在临观组，当前医生不可操作
     * 其他id-患者存在临观组，当前医生可操作
     * @param doctorId
     * @param patientId
     * @return
     */
    @Override
    public Long checkPatientGroup(Long doctorId, Long patientId) {
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getPatientId, patientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));
        Long groupId = ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID;
        if (detail != null) {
            // 如果患者所在组不属于当前医生，groupId返回-1
            if (Objects.equals(detail.getDoctorId(), doctorId)) {
                groupId = detail.getActivityTemplateId();
            } else {
                groupId = ActivityGroupConstant.CANT_OPERATE_ACTIVITY_TEMPLATE_ID;
            }
        }
        return groupId;
    }

    @Override
    public String getGroupNameByUserId(Long doctorId, Long patientId) {
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getDoctorId, doctorId)
                .eq(ActivityGroupPatientDetail::getPatientId, patientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));
        String groupName = null;
        if (detail != null) {
            groupName = recomFeginClient.getActivityGroupNameById(detail.getActivityTemplateId());
        }
        return groupName;
    }

    /**
     * 根据 医生 id 和患者 id 查询临观组名称
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @author liuqiuyi
     * @date 2024/6/18 10:52
     */
    @Override
    public String getGroupNameByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            log.error("根据用户id查询临观组参数为空,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            return null;
        }
        List<ActivityGroupPatientDetail> activityGroupPatientDetailList = lambdaQuery()
                .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                .eq(ActivityGroupPatientDetail::getUcPatientId, ucPatientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .list();
        if (CollUtil.isEmpty(activityGroupPatientDetailList)) {
            return null;
        }
        Long activityTemplateId = activityGroupPatientDetailList.get(0).getActivityTemplateId();
        // FIXME 这里的领域划分有点奇怪,分散在 doctor 和 recommend 中,以后有机会可以修改
        return recomFeginClient.getActivityGroupNameById(activityTemplateId);
    }

    @Override
    public ResponseVO<Void> checkAndOperateGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, Long activityGroupId) {
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(activityGroupId, doctorId))) {
            String activityName = recomFeginClient.getActivityGroupNameById(activityGroupId);
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }
        // 判断患者是否在组，查出患者所在当前医生临观组id
        Long alreadyInGroupId = checkPatientGroup(doctorId, patientId);
        log.info("对比患者所在组信息，原临观组id为：{}，操作临观组id为：{}", alreadyInGroupId, activityGroupId);
        // 已在组和入组groupId相同则判定为没有做操作
        if (Objects.equals(activityGroupId, alreadyInGroupId) ||
                (Objects.equals(activityGroupId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID) && Objects.equals(alreadyInGroupId, ActivityGroupConstant.CANT_OPERATE_ACTIVITY_TEMPLATE_ID))) {
        } else if (Objects.equals(alreadyInGroupId, ActivityGroupConstant.CANT_OPERATE_ACTIVITY_TEMPLATE_ID)) {
            String groupName = recomFeginClient.getActivityGroupNameById(activityGroupId);
            Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorId);
            Wrapper<Patient> wrapper = Wrappers.<Patient>lambdaQuery().eq(Patient::getId, patientId);
            Patient patient = patientMybatisService.getOne(wrapper);
            GroupUtil.buildPatientCantJoinGroupResponse(patientNameDeal(remarkInfoMap.get(patientId), patient), groupName, Boolean.TRUE, response);
        // 退组
        } else if (Objects.equals(activityGroupId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            SinglePatientExitGroupRequest request = buildSinglePatientExitGroupRequest(operType, operUcUserId, doctorId, patientId, alreadyInGroupId);
            response = operateSinglePatientExitGroup(request);
        // 入组
        } else if (Objects.equals(alreadyInGroupId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            SinglePatientJoinGroupRequest request = buildSinglePatientJoinGroupRequest(operType, operUcUserId, doctorId, patientId, activityGroupId);
            response = operateSinglePatientJoinGroup(request);
        // 换组提示
        } else {
            String oldGroupName = recomFeginClient.getActivityGroupNameById(alreadyInGroupId);
            String newGroupName = recomFeginClient.getActivityGroupNameById(activityGroupId);
            GroupUtil.buildPatientChangeGroupRemindResponse(operType, oldGroupName, newGroupName, response);
        }
        return response;
    }

    /**
     * 构建单个患者退组请求实体类
     * @param operType
     * @param operUcUserId
     * @param doctorId
     * @param patientId
     * @param alreadyInGroupId
     * @return
     */
    private SinglePatientExitGroupRequest buildSinglePatientExitGroupRequest(Integer operType, Long operUcUserId, Long doctorId, Long patientId, Long alreadyInGroupId) {
        SinglePatientExitGroupRequest request = new SinglePatientExitGroupRequest();
        request.setActivityTemplateId(alreadyInGroupId);
        DoctorVO doctorVo = doctorFacadePlus.selectDoctorById(doctorId);
        request.setDoctorId(doctorId);
        request.setUcDoctorId(doctorVo.getUcUserId());
        PatientVO patientVo = patientFacadePlus.selectPatientById(patientId);
        request.setPatientId(patientId);
        request.setUcPatientId(patientVo.getUcUserId());
        request.setOperType(operType);
        request.setOperUcUserId(operUcUserId == null ? doctorVo.getUcUserId() : operUcUserId);
        request.setGroupStatus(GroupUtil.getQuitGroupStatusByOperType(operType));
        return request;
    }

    /**
     * 构建单个患者入组请求实体类
     * @param operType
     * @param operUcUserId
     * @param doctorId
     * @param patientId
     * @param activityGroupId
     * @return
     */
    private SinglePatientJoinGroupRequest buildSinglePatientJoinGroupRequest(Integer operType, Long operUcUserId, Long doctorId, Long patientId, Long activityGroupId) {
        SinglePatientJoinGroupRequest request = new SinglePatientJoinGroupRequest();
        request.setActivityTemplateId(activityGroupId);
        request.setDoctorId(doctorId);
        DoctorVO doctorVo = doctorFacadePlus.selectDoctorById(doctorId);
        request.setUcDoctorId(doctorVo.getUcUserId());
        request.setPatientId(patientId);
        PatientVO patientVo = patientFacadePlus.selectPatientById(patientId);
        request.setUcPatientId(patientVo.getUcUserId());
        request.setOperType(operType);
        request.setOperUcUserId(operUcUserId == null ? doctorVo.getUcUserId() : operUcUserId);
        return request;
    }


    /**
     * 单个患者入组
     * 1.判断临观活动状态，结束提醒，不做组操作
     * 2.根据患者id校验患者是否已经入临观组
     * @param request
     * @return
     */
    public ResponseVO<Void> operateSinglePatientJoinGroup(SinglePatientJoinGroupRequest request) {
        log.info("单个患者入组，角色：{}，id为：{}，拉患者：{}入id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getUcPatientId(), request.getActivityTemplateId());

        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);

        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(request.getActivityTemplateId(), request.getDoctorId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }

        Boolean flag = checkPatientRepeat(request.getPatientId());
        if (Boolean.TRUE.equals(flag)) {
            Long patientId = request.getPatientId();
            String key = RedisKeyGenerator.genDoctorActivityJoinGroupKey(patientId);
            Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
            redisTemplate.expire(key, 3, TimeUnit.SECONDS);

            if (absent == null || !absent) {
                log.error("当前患者有其他人员操作入组：{}", patientId);
            } else if (Boolean.TRUE.equals(checkActivityGroupCanIn(request.getActivityTemplateId(), request.getUcDoctorId(), request.getUcPatientId()))) {
                ActivityGroupPatientDetail entity = new ActivityGroupPatientDetail();
                BeanUtil.copyProperties(request, entity);
                entity.setCreatedBy(request.getOperUcUserId());
                String serialNumber = getRelavantSerialNumber(request.getActivityTemplateId(), patientId, request.getDoctorId());
                entity.setSerialNumber(serialNumber);
                entity.setJoinGroupAt(new Date());
                activityGroupPatientDetailMapper.insert(entity);
            }
        }
        return response;
    }

    private String getRelavantSerialNumber(Long activityId, Long patientId, Long doctorId) {
        return recomFeginClient.getPatientJoinActGroupRelavantRecom(activityId, patientId, doctorId);
    }

    @Override
    public void patientAutoEnterGroup(PatientAutoEnterGroupReq patientAutoEnterGroupReq) {
        //检查临观活动是否是进行中的状态
        Boolean flag = recomFeginClient.checkActivityIsCommon(patientAutoEnterGroupReq.getActivityTemplateId());
        if (!flag) {
            log.warn("临观活动不在进行中,临观活动ID:{}", patientAutoEnterGroupReq.getActivityTemplateId());
            return;
        }
        LambdaQueryWrapper<ActivityGroupPatientDetail> queryWrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                .eq(ActivityGroupPatientDetail::getUcPatientId, patientAutoEnterGroupReq.getUcPatientId());
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(queryWrapper);
        if (Objects.nonNull(detail)) {
            List<ActivityRecordBaseInfoVO> activityGroupNameListByIdList = recomFeginClient.getActivityGroupNameListByIdList(Lists.newArrayList(detail.getActivityTemplateId()));
            if(CollectionUtil.isNotEmpty(activityGroupNameListByIdList)){
                if (activityGroupNameListByIdList.iterator().next().getBeginTime().getTime() < System.currentTimeMillis() && activityGroupNameListByIdList.iterator().next().getEndTime().getTime() > System.currentTimeMillis()) {
                    log.warn("患者当前正处于进行中的临观活动:{},", JSON.toJSON(detail));
                    return;
                }
            }
            if (Objects.nonNull(detail.getSerialNumber())) {
                //取消随访计划
                followupServiceApi.batchDaCancelFollowUpPlan(Lists.newArrayList(detail.getSerialNumber()));
            }
            //退组
            Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getUcPatientId, patientAutoEnterGroupReq.getUcPatientId())
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .set(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.DOCTOR_EXIT_GROUP_STATUS)
                    .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                    .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                    .set(ActivityGroupPatientDetail::getChangedBy, patientAutoEnterGroupReq.getUserId());
            activityGroupPatientDetailMapper.update(null, wrapper);
        }
        //入组
        Doctor doctor = doctorServiceImpl.getDoctorByUcId(patientAutoEnterGroupReq.getUcDoctorId());
        List<Patient> patient = patientMybatisService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getUcUserId, patientAutoEnterGroupReq.getUcPatientId()));
        ActivityGroupPatientDetail entity = new ActivityGroupPatientDetail();
        entity.setPatientId(patient.iterator().next().getId());
        entity.setUcPatientId(patientAutoEnterGroupReq.getUcPatientId());
        entity.setUcDoctorId(patientAutoEnterGroupReq.getUcDoctorId());
        entity.setDoctorId(doctor.getId());
        entity.setActivityTemplateId(patientAutoEnterGroupReq.getActivityTemplateId());
        entity.setSerialNumber(patientAutoEnterGroupReq.getSerialNumber());
        entity.setJoinGroupAt(new Date());
        entity.setGroupingMode(1);
        entity.setCreatedBy(patientAutoEnterGroupReq.getUserId());
        entity.setChangedBy(patientAutoEnterGroupReq.getUserId());
        activityGroupPatientDetailMapper.insert(entity);
    }

    @Override
    public ResponseVO<Void> operateSinglePatientExitGroup(SinglePatientExitGroupRequest request) {
        log.info("单个患者退组，角色：{}，id为：{}，拉患者：{}入id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getUcPatientId(), request.getActivityTemplateId());
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);

        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(request.getActivityTemplateId(), request.getDoctorId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }

        String key = RedisKeyGenerator.genDoctorActivityExitGroupKey(request.getPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
        redisTemplate.expire(key, 3, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前患者有其他人员操作出组：{}", request.getPatientId());
        } else if (Boolean.TRUE.equals(checkActivityGroupCanOut(request.getActivityTemplateId(), request.getUcDoctorId(), request.getPatientId()))) {

            List<ActivityGroupPatientDetail> activityGroupPatientDetailList = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getPatientId, request.getPatientId())
                    .eq(ActivityGroupPatientDetail::getUcPatientId, request.getUcPatientId())
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS));

            List<String> serialNumberList = activityGroupPatientDetailList.stream().map(ActivityGroupPatientDetail::getSerialNumber).collect(Collectors.toList());
            followupServiceApi.batchDaCancelFollowUpPlan(serialNumberList);

            Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getPatientId, request.getPatientId())
                    .eq(ActivityGroupPatientDetail::getUcPatientId, request.getUcPatientId())
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .set(ActivityGroupPatientDetail::getGroupStatus, request.getGroupStatus())
                    .set(ActivityGroupPatientDetail::getQuitGroupAt, new Date())
                    .set(ActivityGroupPatientDetail::getPushFlag, ActivityGroupConstant.NOT_PUSH)
                    .set(ActivityGroupPatientDetail::getChangedBy, request.getOperUcUserId());
            activityGroupPatientDetailMapper.update(null, wrapper);
        }

        return response;
    }

    /**
     * 根据临观活动id查询活动是否结束
     * 活动结束如果医生没有发送过提示则发送提示
     * @param activityId
     * @param doctorId
     * @return
     */
    private Boolean singleActivityDisbandRemindCheck(Long activityId, Long doctorId) {
        // 如果activityId入参为0则直接返回进行下一步
        if (Objects.equals(activityId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            return Boolean.TRUE;
        }
        //检查临观活动是否是进行中的状态
        Boolean flag = recomFeginClient.checkActivityIsCommon(activityId);
        if (Boolean.FALSE.equals(flag)) {
            //查询医生是否提示过，如果没有则提示并修改状态并返回False，如果提示过则直接返回False
            ActivityGroupDisbandRemind entity = activityGroupDisbandRemindMapper.selectOne(Wrappers.<ActivityGroupDisbandRemind>lambdaUpdate()
                    .eq(ActivityGroupDisbandRemind::getDoctorId, doctorId)
                    .eq(ActivityGroupDisbandRemind::getActivityTemplateId, activityId)
                    .eq(ActivityGroupDisbandRemind::getRemindFlag, ActivityGroupConstant.DISBAND_NOT_REMIND));
            if (entity != null) {
                Wrapper<ActivityGroupDisbandRemind> wrapper = Wrappers.<ActivityGroupDisbandRemind>lambdaUpdate()
                        .in(ActivityGroupDisbandRemind::getId, entity.getId())
                        .set(ActivityGroupDisbandRemind::getRemindFlag, ActivityGroupConstant.DISBAND_REMIND);
                activityGroupDisbandRemindMapper.update(null, wrapper);
            }
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Void> operateSinglePatientChangeGroup(SinglePatientChangeGroupRequest request) {
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        log.info("单个患者换组，角色：{}，id为：{}，拉患者：{}入id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getPatientId(), request.getNewActivityTemplateId());
        PatientVO patientVo = patientFacadePlus.selectPatientById(request.getPatientId());
        request.setUcPatientId(patientVo.getUcUserId());
        SinglePatientExitGroupRequest exitGroupRequest = new SinglePatientExitGroupRequest();
        BeanUtils.copyProperties(request, exitGroupRequest);
        exitGroupRequest.setGroupStatus(GroupUtil.getQuitGroupStatusByOperType(request.getOperType()));
        exitGroupRequest.setActivityTemplateId(ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID);
        ResponseVO<Void> response = operateSinglePatientExitGroup(exitGroupRequest);
        if (Objects.equals(response.getCode(), ExceptionCodes.SUCCESS)) {
            SinglePatientJoinGroupRequest joinGroupRequest = new SinglePatientJoinGroupRequest();
            BeanUtils.copyProperties(request, joinGroupRequest);
            joinGroupRequest.setActivityTemplateId(request.getNewActivityTemplateId());
            response = operateSinglePatientJoinGroup(joinGroupRequest);
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Void> checkGroupIsDisband(Long doctorId) {
        log.info("根据医生id：{}查询组是否解散，是否提示", doctorId);
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        List<ActivityGroupDisbandRemind> list = activityGroupDisbandRemindMapper.selectList(Wrappers.<ActivityGroupDisbandRemind>lambdaUpdate()
                .eq(ActivityGroupDisbandRemind::getDoctorId, doctorId)
                .eq(ActivityGroupDisbandRemind::getRemindFlag, ActivityGroupConstant.DISBAND_NOT_REMIND));
        if (CollUtil.isNotEmpty(list)) {
            log.info("客户端提示医生id：{}组解散", list);
            List<Long> idList = list.stream().map(ActivityGroupDisbandRemind::getId).collect(Collectors.toList());
            Wrapper<ActivityGroupDisbandRemind> wrapper = Wrappers.<ActivityGroupDisbandRemind>lambdaUpdate()
                    .in(ActivityGroupDisbandRemind::getId, idList)
                    .set(ActivityGroupDisbandRemind::getRemindFlag, ActivityGroupConstant.DISBAND_REMIND);
            activityGroupDisbandRemindMapper.update(null, wrapper);
            List<Long> activityId = list.stream().map(ActivityGroupDisbandRemind::getActivityTemplateId).collect(Collectors.toList());
            List<ActivityRecordBaseInfoVO> activityList = recomFeginClient.getActivityGroupNameListByIdList(activityId);
            List<String> activityGroupNameList = activityList.stream().map(ActivityRecordBaseInfoVO::getActivityGroupName).collect(Collectors.toList());
            String activityName = StringUtils.join(activityGroupNameList, "组，");
            GroupUtil.buildGroupDisbandResponse(activityName, response);
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Void> checkPatientQuitGroupTip(Long doctorId) {
        log.info("根据医生id：{}查询是否有患者退组需要提示", doctorId);
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        List<ActivityGroupPatientDetail> list = activityGroupPatientDetailMapper.selectList(Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                .eq(ActivityGroupPatientDetail::getDoctorId, doctorId)
                .in(ActivityGroupPatientDetail::getGroupStatus, Arrays.asList(ActivityGroupConstant.POSTSALE_EXIT_GROUP_STATUS, ActivityGroupConstant.CMS_EXIT_GROUP_STATUS))
                .eq(ActivityGroupPatientDetail::getRemindType, ActivityGroupConstant.NOT_REMIND));
        if (CollUtil.isNotEmpty(list)) {
            log.info("客户端提示医生有患者退组需要提示：{}", list);
            List<Long> idList = list.stream().map(ActivityGroupPatientDetail::getId).collect(Collectors.toList());
            Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .in(ActivityGroupPatientDetail::getId, idList)
                    .set(ActivityGroupPatientDetail::getRemindType, ActivityGroupConstant.REMIND);
            activityGroupPatientDetailMapper.update(null, wrapper);
            List<Long> activityIdList = list.stream().map(ActivityGroupPatientDetail::getActivityTemplateId).distinct().collect(Collectors.toList());
            List<ActivityRecordBaseInfoVO> activityList = recomFeginClient.getActivityGroupNameListByIdList(activityIdList);
            Map<Long, List<ActivityGroupPatientDetail>> groupMap = list.stream().collect(Collectors.groupingBy(ActivityGroupPatientDetail::getActivityTemplateId));
            List<Long> patientIdList = list.stream().map(ActivityGroupPatientDetail::getPatientId).collect(Collectors.toList());
            List<GroupPatientVO> patientInfoList = getPatientInfoListByDoctorIdAndPatientIdList(doctorId, patientIdList);
            StringBuilder sb = new StringBuilder();
            activityIdList.forEach(l -> {
                List<ActivityGroupPatientDetail> detailList = groupMap.get(l);
                String activityGroupName = activityList.stream().filter(item -> Objects.equals(l, item.getActivityId())).collect(Collectors.toList()).get(0).getActivityGroupName();
                buildQuitGroupTip(sb, activityGroupName, detailList, patientInfoList);
                log.info("构建提示：{}", sb);
            });
            GroupUtil.buildPatientQuitGroupTip(sb.toString(), response);
        }
        return response;
    }

    private List<GroupPatientVO> getPatientInfoListByDoctorIdAndPatientIdList(Long doctorId, List<Long> patientIdList) {
        List<GroupPatientVO> returnList = new ArrayList<>();
        Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorId);
        List<Patient> patientInfoList = patientMybatisService.selectList(patientIdList);
        patientInfoList.forEach(l -> {
            GroupPatientVO patientVo = new GroupPatientVO();
            patientVo.setPatientId(l.getId());
            patientVo.setUcPatientId(l.getUcUserId());
            patientVo.setName(patientNameDeal(remarkInfoMap.get(l.getId()), l));
            patientVo.setGender(l.getGender());
            patientVo.setPatientIcon(l.getHeadUrl());
            returnList.add(patientVo);
        });
        return returnList;
    }

    private void buildQuitGroupTip(StringBuilder tipStr, String activityGroupName, List<ActivityGroupPatientDetail> detailList, List<GroupPatientVO> patientInfoList) {
        Map<Integer, List<ActivityGroupPatientDetail>> groupStatusMap = detailList.stream().collect(Collectors.groupingBy(ActivityGroupPatientDetail::getGroupStatus));
        groupStatusMap.keySet().forEach(l -> {
            List<ActivityGroupPatientDetail> list = groupStatusMap.get(l);
            List<Long> patientIdList = list.stream().map(ActivityGroupPatientDetail::getPatientId).distinct().collect(Collectors.toList());
            if (Objects.equals(l, ActivityGroupConstant.POSTSALE_EXIT_GROUP_STATUS)) {
                List<String> patientNameList = getPatientNameList(patientInfoList, patientIdList);
                String patientName = StringUtils.join(patientNameList, "患者、") + "患者";
                tipStr.append(String.format(ActivityGroupConstant.PATIENT_POSTSALE_EXIT_GROUP_STR, patientName, activityGroupName));
            } else if (Objects.equals(l, ActivityGroupConstant.CMS_EXIT_GROUP_STATUS)) {
                List<String> patientNameList = getPatientNameList(patientInfoList, patientIdList);
                String patientName = StringUtils.join(patientNameList, "患者、") + "患者";
                tipStr.append(String.format(ActivityGroupConstant.PATIENT_CMS_EXIT_GROUP_STR, patientName, activityGroupName));
            }
        });
    }

    private static List<String> getPatientNameList(List<GroupPatientVO> patientInfoList, List<Long> patientIdList) {
        List<String> patientNameList = new ArrayList<>();
        patientIdList.forEach(patientId -> {
            GroupPatientVO vo = patientInfoList.stream().filter(item -> Objects.equals(item.getPatientId(), patientId)).findFirst().orElseThrow(() -> new BusinessException(ExceptionCodes.PATIENT_ERROR));;
            patientNameList.add(vo.getName());
        });
        return patientNameList;
    }

    @Override
    public List<ActivityGroupCountDTO> getPatientCountInGroupByDoctorIdAndPatientIdList(Long doctorId, List<Long> patientIdList) {
        return activityGroupPatientDetailMapper.getPatientCountInGroupByDoctorIdAndPatientIdList(doctorId, new Date(), patientIdList);
    }

    @Override
    public List<ActivityPatientGroupDTO> getPatientDtoInGroupByDoctorId(Long doctorId) {
        return activityGroupPatientDetailMapper.getPatientGroupListByDoctorId(doctorId, new Date());
    }

    @Override
    public List<ActivityPatientGroupDTO> getPatientDtoInHistoryGroupByDoctorIdAndActivityTemplateId(Long doctorId, Long activityTemplateId) {
        return activityGroupPatientDetailMapper.getPatientHistoryGroupListByDoctorId(doctorId, activityTemplateId);
    }

    @Override
    public List<Long> getPatientIdListInGroup() {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        List<ActivityGroupPatientDetail> list = activityGroupPatientDetailMapper.selectList(wrapper);
        return list.stream().map(ActivityGroupPatientDetail::getPatientId).collect(Collectors.toList());
    }

    @Override
    public Boolean checkCanInGroupByPatientId(Long patientId) {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getPatientId, patientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        List<ActivityGroupPatientDetail> list = activityGroupPatientDetailMapper.selectList(wrapper);
        return CollUtil.isNotEmpty(list) ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    public List<Long> queryGroupIdListByDoctorId(Long doctorId) {
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getDoctorId, doctorId);
        List<ActivityGroupPatientDetail> list = activityGroupPatientDetailMapper.selectList(wrapper);
        List<Long> groupIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            groupIdList = list.stream().map(ActivityGroupPatientDetail::getActivityTemplateId).collect(Collectors.toList());
        }
        return groupIdList;
    }

    @Override
    public void maintainGroupSerialNumber(SingleJoinGroupRequest request) {
        log.info("维护临观组内处方编号，入参为：{}", request);
        Wrapper<ActivityGroupPatientDetail> queryWrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getActivityTemplateId, request.getActivityTemplateId())
                .eq(ActivityGroupPatientDetail::getDoctorId, request.getDoctorId())
                .eq(ActivityGroupPatientDetail::getPatientId, request.getPatientId())
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(queryWrapper);
        if (detail != null && StringUtils.isBlank(detail.getSerialNumber())) {
            Wrapper<ActivityGroupPatientDetail> updateWrapper = Wrappers.<ActivityGroupPatientDetail>lambdaUpdate()
                    .eq(ActivityGroupPatientDetail::getId, detail.getId())
                    .set(ActivityGroupPatientDetail::getSerialNumber, request.getSerialNumber());
            activityGroupPatientDetailMapper.update(null, updateWrapper);
        }
    }

    @Override
    public void uploadMedicalRecordMaintainGroupSerialNumber(String serialNumber, Long doctorId, Long patientId) {
        //根据处方编号获取临观活动id
        Long activityId = recomFeginClient.getActivityIdBySerialNumber(serialNumber);
        if (!(null == activityId || Objects.equals(ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID, activityId))) {
            SingleJoinGroupRequest request = new SingleJoinGroupRequest();
            request.setActivityTemplateId(activityId);
            request.setSerialNumber(serialNumber);
            request.setDoctorId(doctorId);
            request.setPatientId(patientId);
            maintainGroupSerialNumber(request);
        }
    }

    @Override
    public ResponseVO<Void> singlePatientGroupDeal(SinglePatientGroupDealRequest request) {
        log.info("单个患者组操作，角色：{}，id为：{}，组操作：{}，组id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getDealType(), request.getActivityTemplateId());
        ResponseVO<Void> response = PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        if (Objects.equals(request.getDealType(), YesNoEnum.YES.getValue())) {
            //判断临观活动状态，结束提醒，不做组操作
            if (Boolean.FALSE.equals(singleActivityDisbandRemindCheck(request.getActivityTemplateId(), request.getDoctorId()))) {
                GroupUtil.buildActivityHaveEndResponse(response);
                return response;
            }

            Boolean flag = checkPatientRepeat(request.getPatientId());
            if (Boolean.TRUE.equals(flag)) {
                Long patientId = request.getPatientId();
                String key = RedisKeyGenerator.genDoctorActivityJoinGroupKey(patientId);
                Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
                redisTemplate.expire(key, 3, TimeUnit.SECONDS);

                if (absent == null || !absent) {
                    log.error("当前患者有其他人员操作入组：{}", patientId);
                } else if (Boolean.TRUE.equals(checkActivityGroupCanIn(request.getActivityTemplateId(), request.getUcDoctorId(), request.getUcPatientId()))) {
                    ActivityGroupPatientDetail entity = new ActivityGroupPatientDetail();
                    BeanUtil.copyProperties(request, entity);
                    entity.setCreatedBy(request.getOperUcUserId());
                    String serialNumber = getRelavantSerialNumber(request.getActivityTemplateId(), patientId, request.getDoctorId());
                    entity.setSerialNumber(serialNumber);
                    entity.setJoinGroupAt(new Date());
                    activityGroupPatientDetailMapper.insert(entity);
                }
                String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
                GroupUtil.buildPatientJoinGroupResponse(activityName, response);
            } else {
                GroupUtil.buildPatientHaveInOtherResponse(response);
            }
        }
        imServiceApi.operateSuggestJoinGroup(request.getMsgId());
        return response;
    }

    @Override
    public Boolean checkPatientRepeatJoinActivityGroup(Long ucPatientId) {
        Boolean flag = Boolean.FALSE;
        Wrapper<ActivityGroupPatientDetail> wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                .eq(ActivityGroupPatientDetail::getUcPatientId, ucPatientId)
                .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS);
        ActivityGroupPatientDetail entity = activityGroupPatientDetailMapper.selectOne(wrapper);
        if (entity != null) {
            log.info("入组校验：用户中心id为{}的患者已入{}临观组", ucPatientId, entity.getActivityTemplateId());
            flag = Boolean.TRUE;
        }
        return flag;
    }

}
