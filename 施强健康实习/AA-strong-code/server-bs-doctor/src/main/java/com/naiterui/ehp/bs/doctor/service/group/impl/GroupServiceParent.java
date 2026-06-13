package com.naiterui.ehp.bs.doctor.service.group.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientGroup;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.BatchJoinGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.SinglePatientExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.SinglePatientJoinGroupRequest;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientGroupDetailDao;
import com.naiterui.ehp.bs.doctor.dao.IPatientGroupDao;
import com.naiterui.ehp.bs.doctor.domain.activity.ActivityGroupDisbandRemind;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.mapper.ActivityGroupDisbandRemindMapper;
import com.naiterui.ehp.bs.doctor.mapper.ActivityGroupPatientDetailMapper;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.PatientFacadePlus;
import com.naiterui.ehp.bs.doctor.service.IDrPatientRemarkService;
import com.naiterui.ehp.bs.doctor.service.IPatientMybatisService;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.utils.CollectionUtil;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2023/6/1
 */
@Slf4j
public class GroupServiceParent {

    @Autowired
    private IPatientGroupDao patientGroupDao;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private IDrPatientGroupDetailDao drPatientGroupDetailDao;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Autowired
    private IPatientMybatisService patientMybatisService;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    private ActivityGroupDisbandRemindMapper activityGroupDisbandRemindMapper;

    @Resource
    private ActivityGroupPatientDetailMapper activityGroupPatientDetailMapper;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    /**
     * 新增普通分组
     * @param doctorId
     * @param groupName
     */
    protected void addCommonGroup(Long doctorId, String groupName) {
        // 组名校验
        checkCommonGroupName(doctorId, groupName);
        // 保存组信息
        saveCommonGroup(doctorId, groupName);
    }

    /**
     * 删除普通分组
     * @param groupId
     */
    protected void removeCommonGroup(Long groupId) {
        patientGroupDao.removeById(groupId);
        removeGroupPatientByGroupIdAndPatientIdList(groupId, null);
    }

    /**
     * 修改普通分组
     * @param doctorId
     * @param groupId
     * @param groupName
     */
    protected void modifyCommonGroup(Long doctorId, Long groupId, String groupName) {
        checkCommonGroupName(doctorId, groupName);
        PatientGroup group = patientGroupDao.get(groupId);
        if (group == null) {
            log.info("患者分组{}不存在", groupId);
            throw new BusinessException(BaseExceptionCodes.PATIENT_GROUP_NULL);
        }
        if (!Objects.equals(groupName, group.getName())) {
            group.setName(groupName);
            group.setChangedAt(DateUtil.getCurrentDate());
            patientGroupDao.saveOrUpdate(group);
        }
    }

    /**
     * 向常规分组中批量添加患者
     * @param groupId
     * @param patientIds
     * @return
     */
    protected ResponseVO<Void> batchAddPatientToCommonGroup(Long groupId, String patientIds) {
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
        PatientGroup group = checkCommonGroupIsExistById(groupId);
        List<Long> patientIdList = StringUtil.convertLongStr2List(patientIds, ",");
        drPatientGroupDetailDao.savePatientsByGroupIdUserCenter(group.getId(), group.getDoctorId(), patientIdList);
        return response;
    }

    /**
     * 向临观分组中批量添加患者
     * @param request
     * @return
     */
    protected ResponseVO<Void> batchAddPatientToActivityGroup(BatchJoinGroupRequest request) {
        log.info("批量进临观组操作，操作人id：{}，操作人类型：{}，医生用户中心id：{}，临观组id：{}，患者用户中心集合：{}", request.getOperUcUserId(), OperateTypeEnum.getValueByCode(request.getOperType()), request.getUcDoctorId(), request.getActivityTemplateId(), request.getUcPatientIds());
        //参数校验
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getActivityTemplateId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcPatientIds()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        DoctorVO doctorVo = doctorFacadePlus.selectDoctorByUcUserId(request.getUcDoctorId());

        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);

        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(activityDisbandRemindCheck(request.getActivityTemplateId(), doctorVo.getId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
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
                activityGroupPatientDetailService.saveBatch(batchInsertDetailList);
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
     * 从常规分组中批量移出患者
     * @param groupId
     * @param patientIds
     * @return
     */
    protected ResponseVO<Void> batchRemovePatientFromCommonGroup(Long groupId, String patientIds) {
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
        PatientGroup group = checkCommonGroupIsExistById(groupId);
        List<Long> patientIdList = StringUtil.convertLongStr2List(patientIds, ",");
        drPatientGroupDetailDao.removePatientsByGroupId(group.getId(), patientIdList);
        return response;
    }

    /**
     * 从临观分组中批量移出患者
     * @param request
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    protected ResponseVO<Void> batchRemovePatientFromActivityGroup(BatchExitGroupRequest request) {
        log.info("批量出临观组操作，操作人id：{}，操作人类型：{}，医生用户中心id：{}，临观组id：{}，患者用户中心集合：{}", request.getOperUcUserId(), OperateTypeEnum.getValueByCode(request.getOperType()), request.getUcDoctorId(), request.getActivityTemplateId(), request.getUcPatientIds());
        //参数校验
        Ensure.that(request.getOperType()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getOperUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getActivityTemplateId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getUcPatientIds()).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        DoctorVO doctorVo = doctorFacadePlus.selectDoctorByUcUserId(request.getUcDoctorId());
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);

        //检查活动是否结束，结束则构造返回结果并return
        if (Boolean.FALSE.equals(activityDisbandRemindCheck(request.getActivityTemplateId(), doctorVo.getId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }

        List<PatientVO> patientList = patientFacadePlus.selectPatientListByUcUserIdList(request.getUcPatientIds());
        request.setGroupStatus(GroupUtil.getQuitGroupStatusByOperType(request.getOperType()));

        //查询有正在进行临观随访的患者用户中心id集合（注释，后面优化可能会用到）
//        List<Long> haveFollowUpUcPatientIdList = recomFeginClient.getPatientsActivityFollowUp(request.getActivityTemplateId(), request.getUcDoctorId(), request.getUcPatientIds());
        List<Long> cantOutGroupPatienIdList = new ArrayList<>();

        //如果有正在进行随访的患者，从patientList中移除，并且记录下名称，返回给客户端 （注释，后面优化可能会用到）
//        if (CollUtil.isNotEmpty(haveFollowUpUcPatientIdList)) {
//            List<PatientVO> haveFollowUpPatientList = patientList.stream().filter(item -> haveFollowUpUcPatientIdList.contains(item.getUcUserId())).collect(Collectors.toList());;
//            patientList.removeAll(haveFollowUpPatientList);
//            List<Long> haveFollowUpPatientIdList = haveFollowUpPatientList.stream().map(PatientVO::getId).collect(Collectors.toList());
//            Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctorVo.getId());
//            List<Patient> patientInfoList = patientMybatisService.selectList(haveFollowUpPatientIdList);
//            patientInfoList.forEach(l -> cantOutGroupPatientNameList.add(patientNameDeal(remarkInfoMap.get(l.getId()), l)));
//        }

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

    /**
     * 修改单个患者分组（常规组，临观组共用）
     * @param operType
     * @param operUcUserId
     * @param doctorId
     * @param patientId
     * @param groupIds
     * @param activityGroupId
     * @return
     */
    protected ResponseVO<Void> singlePatientModifyGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, String groupIds, Long activityGroupId) {
        singlePatientModifyCommonGroup(doctorId, patientId, groupIds);
        return singlePatientModifyActivityGroup(operType, operUcUserId, doctorId, patientId, activityGroupId);
    }

    /**
     * 删除分组成员
     * @param groupId
     * @param patientIdList
     */
    private void removeGroupPatientByGroupIdAndPatientIdList(Long groupId, List<Long> patientIdList) {
        drPatientGroupDetailDao.removePatientsByGroupId(groupId, patientIdList);
    }

    /**
     * 组名校验
     * @param doctorId
     * @param groupName
     */
    private void checkCommonGroupName(Long doctorId, String groupName) {
        // 2.2.0 分组名称逻辑变更：不能为空
        groupName = GroupUtil.handleName(groupName);

        GroupUtil.checkGroupNameIsBlank(groupName);
        // V2.5.0 统一校验长度
        GroupUtil.checkGroupNameLength(groupName);
        // 2.3 分组名称判断输入格式
        GroupUtil.checkGroupNameFormat(groupName);

        if (findExistNameByDoctorId(doctorId, groupName)) {
            throw new BusinessException(BaseExceptionCodes.PATIENT_GROUP_EXSIT);
        }
    }

    /**
     * 校验当前医生下是否存在同名的组
     * @param doctorId
     * @param groupName
     * @return
     */
    private boolean findExistNameByDoctorId(Long doctorId, String groupName) {
        return patientGroupDao.findExistNameByDoctorId(doctorId, groupName, null);
    }

    /**
     * 创建新分组，保存组信息
     * @param doctorId
     * @param groupName
     */
    private void saveCommonGroup(Long doctorId, String groupName) {
        Doctor doctor = doctorMapper.selectById(doctorId);
        PatientGroup group = new PatientGroup();
        Date current = DateUtil.getCurrentDate();
        group.setName(groupName);
        group.setUcDoctorId(Optional.ofNullable(doctor).map(Doctor::getUcUserId).orElse(0L));
        group.setDoctorId(doctorId);
        group.setCreatedAt(current);
        group.setChangedAt(current);
        group.setCreatedBy("doctorSystem");
        group.setChangedBy("doctorSystem");
        patientGroupDao.save(group);
    }

    /**
     * 校验常规分组是否存在
     * @param groupId
     * @return
     */
    private PatientGroup checkCommonGroupIsExistById(Long groupId) {
        PatientGroup group = patientGroupDao.get(groupId);
        if (group == null) {
            log.error("分组不存在,分组id为:{}", groupId);
            throw new BusinessException(BaseExceptionCodes.PATIENT_GROUP_NULL);
        }
        return group;
    }

    /**
     * 根据临观活动id查询活动是否结束
     * 活动结束如果医生没有发送过提示则发送提示
     * @param activityId
     * @param doctorId
     * @return
     */
    private Boolean activityDisbandRemindCheck(Long activityId, Long doctorId) {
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

    /**
     * 根据患者用户中心id获取已经入群的患者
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
     * 获取患者的临观处方笺编号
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
     * 检查患者是否全部都无法加入组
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
     * 校验患者是否可以退出临观组
     * @param activityId
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    private Boolean checkActivityGroupCanOut(Long activityId, Long ucDoctorId, Long ucPatientId) {
        Wrapper<ActivityGroupPatientDetail> wrapper;
        if (Objects.equals(activityId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                    .eq(ActivityGroupPatientDetail::getUcPatientId, ucPatientId);
        } else {
            wrapper = Wrappers.<ActivityGroupPatientDetail>lambdaQuery()
                    .eq(ActivityGroupPatientDetail::getGroupStatus, ActivityGroupConstant.COMMON_GROUP_STATUS)
                    .eq(ActivityGroupPatientDetail::getActivityTemplateId, activityId)
                    .eq(ActivityGroupPatientDetail::getUcDoctorId, ucDoctorId)
                    .eq(ActivityGroupPatientDetail::getUcPatientId, ucPatientId);
        }
        ActivityGroupPatientDetail detail = activityGroupPatientDetailMapper.selectOne(wrapper);
        return null == detail ? Boolean.FALSE : Boolean.TRUE;
    }

    /**
     * 修改单个患者分组（常规组）
     * @param doctorId
     * @param patientId
     * @param groupIds
     */
    private void singlePatientModifyCommonGroup(Long doctorId, Long patientId, String groupIds) {
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build());
        if (ucUserIdVOResult.isSuccess() && null != ucUserIdVOResult.getData()) {
            Long ucPatientId = ucUserIdVOResult.getData().getUcPatientId();
            Long ucDoctorId = ucUserIdVOResult.getData().getUcDoctorId();
            // 最终患者所在的分组集合
            List<Long> groupIdList = StringUtil.convertLongStr2List(groupIds, ",");
            Set<Long> groupIdSet = new HashSet<>(groupIdList);
            log.info("医生{}操作患者{}分组，最终目标：{}", doctorId, patientId, groupIdSet);

            // 数据库中，患者所在分组的id
            Set<Long> patientGroupIdSet = new HashSet<>();
            // 患者所在的分组列表，基本信息
            List<PatientGroup> patientGroupList = patientGroupDao.getGroupListByPatient(doctorId, patientId);
            if (patientGroupList != null) {
                patientGroupIdSet = patientGroupList.stream().map(PatientGroup::getId).collect(Collectors.toSet());
            }
            log.info("医生{}操作患者{}分组，db：{}", doctorId, patientId, patientGroupIdSet);

            if (groupIdSet.isEmpty() && patientGroupIdSet.isEmpty()) {
                log.info("医生{}操作患者{}分组，患者没有在任何分组！", doctorId, patientId);
                return;
            }

            // 需要添加该患者的分组
            Set<Long> addIds = CollectionUtil.diffCollections(groupIdSet, patientGroupIdSet);
            log.debug("医生{}操作患者{}分组，add：{}", doctorId, patientId, addIds);
            if (!addIds.isEmpty()) {
                // 判断所有的分组是否存在
                long count = patientGroupDao.getGroupsCount(addIds);
                if (addIds.size() > count) {
                    log.info("某些分组不存在，不能添加进分组详情！");
                    throw new BusinessException(BaseExceptionCodes.PATIENT_SOME_GROUP_NOT_EXIST);
                }
                // 执行添加操作
                drPatientGroupDetailDao.savePatientByGroupIdsUserCenter(doctorId, ucDoctorId, patientId, ucPatientId, addIds);
            }

            // 需要从中移除的分组
            Set<Long> removeIds = CollectionUtil.diffCollections(patientGroupIdSet, groupIdSet);
            log.debug("医生{}操作患者{}分组，remove：{}", doctorId, patientId, removeIds);
            if (!removeIds.isEmpty()) {
                // 执行移除操作
                drPatientGroupDetailDao.removePatientFromGroupIds(patientId, removeIds);
            }
        }
    }

    /**
     * 修改单个患者分组（临观组）
     * @param operType
     * @param operUcUserId
     * @param doctorId
     * @param patientId
     * @param activityGroupId
     * @return
     */
    private ResponseVO<Void> singlePatientModifyActivityGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, Long activityGroupId) {
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(activityDisbandRemindCheck(activityGroupId, doctorId))) {
            String activityName = recomFeginClient.getActivityGroupNameById(activityGroupId);
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }
        // 判断患者是否在组，查出患者所在当前医生临观组id
        Long alreadyInGroupId = checkPatientActivityGroup(doctorId, patientId);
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
            response = singlePatientExitActivityGroup(request);
            // 入组
        } else if (Objects.equals(alreadyInGroupId, ActivityGroupConstant.DEFAULT_NO_ACTIVITY_TEMPLATE_ID)) {
            SinglePatientJoinGroupRequest request = buildSinglePatientJoinGroupRequest(operType, operUcUserId, doctorId, patientId, activityGroupId);
            response = singlePatientJoinActivityGroup(request);
            // 换组提示
        } else {
            String oldGroupName = recomFeginClient.getActivityGroupNameById(alreadyInGroupId);
            String newGroupName = recomFeginClient.getActivityGroupNameById(activityGroupId);
            GroupUtil.buildPatientChangeGroupRemindResponse(operType, oldGroupName, newGroupName, response);
        }
        return response;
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
    public Long checkPatientActivityGroup(Long doctorId, Long patientId) {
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
     * 单个患者退出临观组
     * @param request
     * @return
     */
    public ResponseVO<Void> singlePatientExitActivityGroup(SinglePatientExitGroupRequest request) {
        log.info("单个患者退组，角色：{}，id为：{}，踢出患者：{} id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getUcPatientId(), request.getActivityTemplateId());
        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(activityDisbandRemindCheck(request.getActivityTemplateId(), request.getDoctorId()))) {
            String activityName = recomFeginClient.getActivityGroupNameById(request.getActivityTemplateId());
            GroupUtil.buildGroupDisbandResponse(activityName, response);
            return response;
        }
        String key = RedisKeyGenerator.genDoctorActivityExitGroupKey(request.getPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1");
        redisTemplate.expire(key, 3, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前患者有其他人员操作出组：{}", request.getPatientId());
        } else if (Boolean.TRUE.equals(checkActivityGroupCanOut(request.getActivityTemplateId(), request.getUcDoctorId(), request.getUcPatientId()))) {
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
    public ResponseVO<Void> singlePatientJoinActivityGroup(SinglePatientJoinGroupRequest request) {
        log.info("单个患者入组，角色：{}，id为：{}，拉患者：{}入id为：{}的临观组", request.getOperType(), request.getOperUcUserId(), request.getUcPatientId(), request.getActivityTemplateId());

        ResponseVO<Void> response = PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);

        //判断临观活动状态，结束提醒，不做组操作
        if (Boolean.FALSE.equals(activityDisbandRemindCheck(request.getActivityTemplateId(), request.getDoctorId()))) {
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

    /**
     * 获取关联处方笺编号
     * @param activityId
     * @param patientId
     * @param doctorId
     * @return
     */
    private String getRelavantSerialNumber(Long activityId, Long patientId, Long doctorId) {
        return recomFeginClient.getPatientJoinActGroupRelavantRecom(activityId, patientId, doctorId);
    }

}
