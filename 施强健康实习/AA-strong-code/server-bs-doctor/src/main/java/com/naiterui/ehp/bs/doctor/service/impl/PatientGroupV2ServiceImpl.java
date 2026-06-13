/**
 *
 */
package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.constants.ActivityGroupConstant;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityGroupCountDTO;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityPatientGroupDTO;
import com.naiterui.ehp.bs.doctor.enums.SearchContactsEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.utils.CollectionUtil;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import com.naiterui.ehp.bs.doctor.vo.JoinAndOutActivityGroupRecordVO;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientUserGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 概述
 */
@Service
@Slf4j
public class PatientGroupV2ServiceImpl implements IPatientGroupV2Service {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientGroupV2ServiceImpl.class);

    @Autowired
    private IPatientGroupDao patientGroupDao;
    @Autowired
    private IPatientService patientService;

    @Autowired
    private IPatientV2Service patientV2Service;
    @Autowired
    private IDrPatientGroupDetailDao drPatientGroupDetailDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private IDoctorRecordRelationDao doctorRecordRelationDao;

    /**
     * Title: findPatientGroupByDoctorId
     * @param doctorId
     * @return
     * @throws BusinessException
     * @see IPatientGroupService#findPatientGroupByDoctorId(Long)
     */
    @Override
    public List<PatientGroupVo> findPatientGroupByDoctorId(Long doctorId) {
        return this.findPatientGroupByDoctorId(doctorId, false);
    }

    /**
     * findPatientGroupByDoctorId
     * @since
     * @param doctorId 医生ID
     * @param filterEmpty 是否过滤掉空分组
     * @return
     * @History 2017年6月28日 by wangchuan
     * @see IPatientGroupService#findPatientGroupByDoctorId(Long,
     *      boolean)
     */
    @Override
    public List<PatientGroupVo> findPatientGroupByDoctorId(Long doctorId, boolean filterEmpty) {
        List<PatientGroup> list = this.patientGroupDao.getPatientGroupList(doctorId);
        List<PatientGroupVo> voList = new ArrayList<>();
        // 分组下的患者计数map
        Map<Long, Long> patientCountInGroup = this.drPatientGroupDetailDao.getPatientCountInGroupUserCenter(doctorId);
        for (PatientGroup group : list) {
            Long groupId = group.getId();
            // 分组内患者计数
            Long patientCount = patientCountInGroup.get(groupId);
            long count = patientCount == null ? 0 : patientCount;
            // 过滤空分组
            if (filterEmpty && count <= 0) {
                continue;
            }

            PatientGroupVo vo = new PatientGroupVo();
            vo.setGroupName(group.getName());
            vo.setId(groupId);
            vo.setGroupCount(count);
            voList.add(vo);
        }
        return voList;
    }

    //todo 4.3 重构
    @Override
    public void saveGroup(Long doctorId, String name) {
        // 创建新分组
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);

        PatientGroup group = new PatientGroup();
        group.setName(name);
        group.setUcDoctorId(Optional.ofNullable(doctor).map(Doctor::getUcUserId).orElse(0L));
        group.setDoctorId(doctorId);
        group.setCreatedAt(new Date());
        group.setChangedAt(new Date());
        group.setCreatedBy("doctorSystem");
        group.setChangedBy("doctorSystem");
        this.patientGroupDao.save(group);
    }

    //todo 4.3 重构
    @Override
    public void updateGroup(Long doctorId, Long groupId, String name) throws BusinessException {
        // 修改分组
        PatientGroup group = this.patientGroupDao.get(groupId);
        if (group == null) {
            LOGGER.info("患者分组{}不存在", groupId);
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_NULL);
        }

        // 分组名有改动
        if (!name.equals(group.getName())) {
            if (this.findExsitGroupName(doctorId, name, groupId)) {
                LOGGER.info("患者分组{}已经存在", groupId);
                throw new BusinessException(ExceptionCodes.PATIENT_GROUP_EXSIT);
            }
            group.setName(name);
            group.setChangedAt(new Date());
            this.patientGroupDao.saveOrUpdate(group);
        }
    }

    //todo 4.3 重构
    @Override
    public void deleteGroup(Long groupId) {
        // 删除分组
        this.patientGroupDao.removeById(groupId);
        // 删除分组成员
        this.removeGroupDetail(groupId, null);
    }

    @Override
    public List<PatientUserGroupVo> findListUserGroup(Long groupId, Long doctorId) throws Exception {
        // 修改分组
        PatientGroup group = this.patientGroupDao.get(groupId);
        if (group == null) {
            LOGGER.info("患者分组不存在,分组id为:{}", groupId);
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_NULL);
        }

        // 分组下所有患者ID列表
        List<Long> patientIdList = this.drPatientGroupDetailDao.getPatientIdsByGroupId(groupId, doctorId);
        if (patientIdList.isEmpty()) {
            LOGGER.info("患者分组为空");
            return new ArrayList<>();
        }

        // 去除海南患者
        patientIdList = patientV2Service.removeHaiNanPatientId(patientIdList, doctorId);

        // 患者信息
        List<PatientVo> patientList = this.patientService.getPatientsByDoctorId(doctorId, patientIdList);
        Map<Long, PatientVo> resultList = patientList.stream()
                .collect(Collectors.groupingBy(PatientVo::getUcUserId, Collectors.collectingAndThen(Collectors.toList(), PatientUtil::getLatestPatient)));
        patientList = Lists.newArrayList(resultList.values());


        return patientList.stream().map(vo -> PatientUserGroupVo.builder().groupId(groupId)
                        .patientId(vo.getId())
                        .name(vo.getName())
                        .patientIcon(vo.getPatientIcon())
                        .remarkName(vo.getRemarkName())
                        .ucPatientId(vo.getUcPatientId())
                        .realName(vo.getRealName())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<PatientVo> listUserListInGroup(Long doctorId, Long groupId) {
        //1.该分组下所有患者ID列表
        List<DrPatientGroupDetail> drPatientGroupDetailList = this.drPatientGroupDetailDao.getPatientIdsPageByGroupId(groupId, doctorId);
        List<Long> patientIdList = drPatientGroupDetailList.stream().map(DrPatientGroupDetail::getPatientId).collect(Collectors.toList());
        Map<Long, Date> dateMap = drPatientGroupDetailList.stream().collect(Collectors.toMap(DrPatientGroupDetail::getPatientId, DrPatientGroupDetail::getCreatedAt, (x, y) -> x));
        log.info("医生分组中的患者id:{}", patientIdList);

        //2.查询患者详情，会设置患者的屏蔽屏蔽属性，前端负责是否展示
        return patientV2Service.getSimplePatientVoListByUcDoctorIdAndUcPatientIdListAndTime(doctorId, patientIdList, SearchContactsEnum.CREATE_TIME.getType(), dateMap);
    }

    @Override
    public PageResult<PatientVo> listUserListNotInGroup(Long doctorId, Long groupId, PageParamVO pageParamVO) {
        //1.该分组下所有患者ID列表
        List<Long> patientIdList = this.drPatientGroupDetailDao.getPatientIdsByGroupId(groupId, doctorId);
        //2.分页查询患者id，排除掉分组下的患者
        Page<PatientPersonDoctor> page = patientPersonDoctorDao.findPatientPageListByDoctorId(doctorId, patientIdList, pageParamVO);
        patientIdList = page.getResult().stream().map(PatientPersonDoctor::getPersonPK)
                .map(PatientPersonDoctorPK::getPatientId).collect(Collectors.toList());
        Map<Long, Date> dateMap = page.getResult().stream().collect(Collectors.toMap(x -> x.getPersonPK().getPatientId(), PatientPersonDoctor::getCreateAt, (x, y) -> x));
        log.info("分页查询不在分组中的患者id:{}", patientIdList);
        //3.查询患者详情
        List<PatientVo> patientVoList = patientV2Service.getSimplePatientVoListByUcDoctorIdAndUcPatientIdListAndTime(doctorId, patientIdList, SearchContactsEnum.REGISTER_TIME.getType(), dateMap);

        return new PageResult<>(patientVoList, (int) page.getTotalCount(), page.getPageSize(), page.getPageNo());
    }

    @Override
    public PageResult<PatientVo> listUserListNotInAllGroup(Long doctorId, Long groupId, Boolean systemGroupFlag, PageParamVO pageParamVO) {
        List<Long> patientIdList;
        //1.该分组下所有患者ID列表
        if (Boolean.TRUE.equals(systemGroupFlag)) {
            patientIdList = activityGroupPatientDetailService.getPatientIdListInGroup();
        } else {
            patientIdList = this.drPatientGroupDetailDao.getPatientIdsByGroupId(groupId, doctorId);
        }

        //2.分页查询患者id，排除掉分组下的患者
        Page<PatientPersonDoctor> page = patientPersonDoctorDao.findPatientPageListByDoctorId(doctorId, patientIdList, pageParamVO);
        patientIdList = page.getResult().stream().map(PatientPersonDoctor::getPersonPK)
                .map(PatientPersonDoctorPK::getPatientId).collect(Collectors.toList());
        Map<Long, Date> dateMap = page.getResult().stream().collect(Collectors.toMap(x -> x.getPersonPK().getPatientId(), PatientPersonDoctor::getCreateAt, (x, y) -> x));
        log.info("分页查询不在分组中的患者id:{}", patientIdList);
        //3.查询患者详情
        List<PatientVo> patientVoList = patientV2Service.getSimplePatientVoListByUcDoctorIdAndUcPatientIdListAndTime(doctorId, patientIdList, SearchContactsEnum.REGISTER_TIME.getType(), dateMap);

        return new PageResult<>(patientVoList, (int) page.getTotalCount(), page.getPageSize(), page.getPageNo());
    }

    @Override
    public List<Long> inGroupPatientIdList(Long doctorId, Long groupId, Boolean systemGroupFlag) {
        List<Long> inGroupPatientIdList;
        //该分组下所有患者ID列表
        if (Boolean.TRUE.equals(systemGroupFlag)) {
            inGroupPatientIdList = activityGroupPatientDetailService.getPatientIdListInGroup();
        } else {
            inGroupPatientIdList = this.drPatientGroupDetailDao.getPatientIdsByGroupId(groupId, doctorId);
        }
        return inGroupPatientIdList;
    }

    //todo 4.3 重构
    @Override
    public void saveUser2Group(Long groupId, String patientIds) throws BusinessException {
        // 修改分组
        PatientGroup group = this.patientGroupDao.get(groupId);
        if (group == null) {
            LOGGER.info("分组不存在,分组id为:{}", groupId);
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_NULL);
        }

        List<Long> patientList = StringUtil.convertLongStr2List(patientIds, ",");
        // 操作分组详情表
        this.addGroupDetail(group.getId(), group.getDoctorId(), patientList);
    }

    //todo 4.3 重构
    @Override
    public void deleteUser2Group(Long groupId, String patientIds) throws BusinessException {
        // 删除分组
        PatientGroup group = this.patientGroupDao.get(groupId);
        if (group == null) {
            LOGGER.info("患者分组不存在,分组id为:" + groupId);
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_NULL);
        }

        List<Long> patientList = StringUtil.convertLongStr2List(patientIds, ",");
        // 操作分组详情表
        this.removeGroupDetail(group.getId(), patientList);
    }

    //todo 4.3 重构
    @Override
    public boolean findExsitGroupName(Long doctorId, String groupName, Long groupId) {
        return this.patientGroupDao.findExistNameByDoctorId(doctorId, groupName, groupId);
    }

    /**
     * 向分组内添加患者
     * PatientGroupServiceImpl.addGroupDetail()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param groupId
     * @param doctorId
     * @param patientIds
     */
    //todo 4.3 重构
    private void addGroupDetail(Long groupId, Long doctorId, List<Long> patientIds) {
        this.drPatientGroupDetailDao.savePatientsByGroupIdUserCenter(groupId, doctorId, patientIds);
    }

    /**
     * 从分组移除患者
     * PatientGroupServiceImpl.removeGroupDetail()
     * @Author guoyongxiang
     * @Date 2017年4月2日
     * @since 2.7.0
     * @param groupId
     * @param patientIds
     */
    //todo 4.3 重构
    private void removeGroupDetail(Long groupId, List<Long> patientIds) {
        this.drPatientGroupDetailDao.removePatientsByGroupId(groupId, patientIds);
    }

    // todo
    @Override
    public List<PatientGroupVo> getGroupListByPatient(Long doctorId, Long patientId) {
        // 患者所在的分组列表，基本信息
        List<PatientGroup> patientGroupList = this.patientGroupDao.getGroupListByPatient(doctorId, patientId);
        List<PatientGroupVo> patientGroupVOList = new ArrayList<>();
        if (patientGroupList != null) {
            // 只显示分组名
            patientGroupList.forEach(group -> {
                PatientGroupVo groupVO = new PatientGroupVo();
                groupVO.setGroupName(group.getName());
                patientGroupVOList.add(groupVO);
            });
        }
        return patientGroupVOList;
    }

    @Override
    public List<PatientGroupVo> getAllGroupListByPatient(Long doctorId, Long patientId) {
        List<PatientGroupVo> patientGroupVOList = new ArrayList<>();
        // 2023-04-18 全病程4.2 增加临观组信息
        String activityGroupName = activityGroupPatientDetailService.getGroupNameByUserId(doctorId, patientId);
        if (activityGroupName != null) {
            PatientGroupVo groupVO = new PatientGroupVo();
            groupVO.setSystemGroupFlag(Boolean.TRUE);
            groupVO.setGroupName(activityGroupName);
            patientGroupVOList.add(groupVO);
        }

        // 患者所在的分组列表，基本信息
        List<PatientGroup> patientGroupList = this.patientGroupDao.getGroupListByPatient(doctorId, patientId);
        if (patientGroupList != null) {
            // 只显示分组名
            patientGroupList.forEach(group -> {
                PatientGroupVo groupVO = new PatientGroupVo();
                groupVO.setSystemGroupFlag(Boolean.FALSE);
                groupVO.setGroupName(group.getName());
                patientGroupVOList.add(groupVO);
            });
        }
        return patientGroupVOList;
    }

    @Override
    public List<PatientGroupVo> getGroupListByDoctor(Long doctorId, Long patientId) {
        // 组装分组vo，并做标记
        List<PatientGroupVo> groupVOList = new ArrayList<>();
        // 医生所有的分组
        List<PatientGroup> allGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        if (allGroupList == null) {
            LOGGER.info("医生{}没有分组", doctorId);
            return groupVOList;
        }

        // 患者所在分组的id
        Set<Long> groupIds = new HashSet<>();
        if (patientId != null) {
            // 患者所在的分组列表，基本信息
            List<PatientGroup> patientGroupList = this.patientGroupDao.getGroupListByPatient(doctorId, patientId);
            if (patientGroupList != null) {
                groupIds = patientGroupList.stream().map(PatientGroup::getId).collect(Collectors.toSet());
            }
        }

        // 如果患者id为空，则groupIds为空，不做（患者是否在分组中的）标记处理

        for (PatientGroup group : allGroupList) {
            PatientGroupVo groupVO = new PatientGroupVo();
            Long groupId = group.getId();
            groupVO.setId(groupId);
            groupVO.setGroupName(group.getName());
            // 标记出患者所在的分组
            if (groupIds.contains(groupId)) {
                groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_TRUE);
            } else {
                groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_FALSE);
            }
            groupVOList.add(groupVO);
        }
        return groupVOList;
    }

    @Override
    public List<PatientGroupVo> getAllGroupListByDoctor(Long doctorId, Long patientId) {
        // 组装分组vo，并做标记
        List<PatientGroupVo> groupVOList = new ArrayList<>();
        // 医生所有的分组
        List<PatientGroup> commonGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        if (commonGroupList == null) {
            LOGGER.info("医生{}没有分组", doctorId);
            return groupVOList;
        }

        // 患者所在分组的id
        Set<Long> groupIds = new HashSet<>();
        if (patientId != null) {
            // 患者所在的分组列表，基本信息
            List<PatientGroup> patientGroupList = this.patientGroupDao.getGroupListByPatient(doctorId, patientId);
            if (patientGroupList != null) {
                groupIds = patientGroupList.stream().map(PatientGroup::getId).collect(Collectors.toSet());
            }
        }

        // 分组下的患者计数map
        Map<Long, Long> patientCountInGroup = this.drPatientGroupDetailDao.getPatientCountInGroupUserCenter(doctorId);
        // 如果患者id为空，则groupIds为空，不做（患者是否在分组中的）标记处理
        for (PatientGroup group : commonGroupList) {
            Long groupId = group.getId();
            // 分组内患者计数
            Long patientCount = patientCountInGroup.get(groupId);
            long count = patientCount == null ? 0 : patientCount;

            PatientGroupVo groupVO = new PatientGroupVo();
            groupVO.setId(groupId);
            groupVO.setGroupName(group.getName());
            groupVO.setSystemGroupFlag(Boolean.FALSE);
            groupVO.setGroupCount(count);
            // 标记出患者所在的分组
            if (groupIds.contains(groupId)) {
                groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_TRUE);
            } else {
                groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_FALSE);
            }
            groupVOList.add(groupVO);
        }

        // 获取医生备案机构是桐庐还是海南
        DrRecordRelation recordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);

        if (null == recordRelation) {
            return groupVOList;
        }

        // 所有平台组信息
        List<ActivityRecordBaseInfoVO> activityGroupList = recomFeginClient.getActivityRecordList(recordRelation.getAgencyId());
        if (CollUtil.isNotEmpty(activityGroupList)) {
            // 平台组患者数
            List<ActivityGroupCountDTO> activityGroupPatientCountList = activityGroupPatientDetailService.getPatientCountInGroupByDoctorIdAndPatientIdList(doctorId, null);
            Long activityTemplateId = activityGroupPatientDetailService.checkPatientGroup(doctorId, patientId);
            for (ActivityRecordBaseInfoVO group : activityGroupList) {
                Long groupId = group.getActivityId();
                ActivityGroupCountDTO dto = activityGroupPatientCountList.stream().filter(item -> Objects.equals(item.getActivityId(), groupId)).findFirst().orElse(null);
                Long count = dto == null ? 0 : dto.getPatientCount();
                PatientGroupVo groupVO = new PatientGroupVo();
                groupVO.setId(groupId);
                groupVO.setGroupName(group.getActivityGroupName());
                groupVO.setActivityGroupIntroduction(group.getActivityGroupIntroduction());
                groupVO.setBeginTime(group.getBeginTime());
                groupVO.setEndTime(group.getEndTime());
                groupVO.setSystemGroupFlag(Boolean.TRUE);
                groupVO.setGroupingMode(group.getGroupingMode());
                groupVO.setGroupCount(count);
                // 标记出患者所在的分组
                if (Objects.equals(activityTemplateId, groupId)) {
                    groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_TRUE);
                } else {
                    groupVO.setIncluded(PatientGroupVo.PATIENT_INCLUDED_FALSE);
                }
                groupVOList.add(groupVO);
            }
            groupVOList = groupVOList.stream().sorted(Comparator.comparing(PatientGroupVo::getSystemGroupFlag).reversed()).collect(Collectors.toList());
        }
        return groupVOList;
    }

    //todo 4.3 重构
    @Override
    public void updatePatientIncluded(Long doctorId, Long patientId, String groupIds) throws BusinessException {
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build());
        if (ucUserIdVOResult.isSuccess() && null != ucUserIdVOResult.getData()) {
            Long ucPatientId = ucUserIdVOResult.getData().getUcPatientId();
            Long ucDoctorId = ucUserIdVOResult.getData().getUcDoctorId();
            // 最终患者所在的分组集合
            List<Long> groupIdList = StringUtil.convertLongStr2List(groupIds, ",");
            Set<Long> groupIdSet = new HashSet<>(groupIdList);
            LOGGER.info("医生{}操作患者{}分组，最终目标：{}", doctorId, patientId, groupIdSet);

            // 数据库中，患者所在分组的id
            Set<Long> patientGroupIdSet = new HashSet<>();
            // 患者所在的分组列表，基本信息
            List<PatientGroup> patientGroupList = this.patientGroupDao.getGroupListByPatient(doctorId, patientId);
            if (patientGroupList != null) {
                patientGroupIdSet = patientGroupList.stream().map(PatientGroup::getId).collect(Collectors.toSet());
            }
            LOGGER.info("医生{}操作患者{}分组，db：{}", doctorId, patientId, patientGroupIdSet);

            if (groupIdSet.isEmpty() && patientGroupIdSet.isEmpty()) {
                LOGGER.info("医生{}操作患者{}分组，患者没有在任何分组！", doctorId, patientId);
                return;
            }

            // 需要添加该患者的分组
            Set<Long> addIds = CollectionUtil.diffCollections(groupIdSet, patientGroupIdSet);
            LOGGER.debug("医生{}操作患者{}分组，add：{}", doctorId, patientId, addIds);
            if (!addIds.isEmpty()) {
                // 判断所有的分组是否存在
                long count = this.patientGroupDao.getGroupsCount(addIds);
                if (addIds.size() > count) {
                    LOGGER.info("某些分组不存在，不能添加进分组详情！");
                    throw new BusinessException(ExceptionCodes.PATIENT_SOME_GROUP_NOT_EXIST);
                }
                // 执行添加操作
                this.drPatientGroupDetailDao.savePatientByGroupIdsUserCenter(doctorId, ucDoctorId, patientId, ucPatientId, addIds);
            }

            // 需要从中移除的分组
            Set<Long> removeIds = CollectionUtil.diffCollections(patientGroupIdSet, groupIdSet);
            LOGGER.debug("医生{}操作患者{}分组，remove：{}", doctorId, patientId, removeIds);
            if (!removeIds.isEmpty()) {
                // 执行移除操作
                this.drPatientGroupDetailDao.removePatientFromGroupIds(patientId, removeIds);
            }
        }

    }

    @Override
    public Map<Long, List<String>> getGroupNameByDoctorIdAndPatientIds(Long doctorId, List<Long> patientIds) {
        List<PatientGroup> patientGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        Map<Long, String> groupName = patientGroupList.stream()
                                                      .collect(Collectors.toMap(PatientGroup::getId,
                                                              PatientGroup::getName));
        List<DrPatientGroupDetail> patientGroupDetails = this.drPatientGroupDetailDao.getDetailByDoctorId(doctorId,
                patientIds);
        Map<Long, List<String>> patientGroupName = patientIds.stream()
                                                             .collect(Collectors.toMap(e -> e, e -> new ArrayList<>()));
        patientGroupDetails.forEach(patientGroupDetail -> {
            Long patientId = patientGroupDetail.getPatientId();
            List<String> gorupNames = patientGroupName.get(patientId);
            gorupNames.add(groupName.get(patientGroupDetail.getGroupId()));
            patientGroupName.put(patientId, gorupNames);
        });
        return patientGroupName;
    }

    @Override
    public List<PatientGroupVo> getPatientGroupListByDoctorId(Long doctorId) {
        //1.根据医生查询所有患者信息
        List<Long> patientIdList = patientPersonDoctorDao.getPatientIdsByDoctorId(doctorId);
        //2.查询医生分组信息
        List<PatientGroup> patientGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        //3.分组下的患者计数
        Map<Long, Long> groupPatientCountMap = this.drPatientGroupDetailDao.getPatientCountInGroupByDoctorIdAndPatientIdList(doctorId, patientIdList);
        //4.组装对象
        return PatientGroupVo.buildPatientGroupVoListByPatientGroupListAndGroupPatientCountMap(patientGroupList, groupPatientCountMap);
    }

    @Override
    public List<PatientGroupVo> getAllPatientGroupListByDoctorId(Long doctorId) {
        //1.根据医生查询所有患者信息
        List<Long> patientIdList = patientPersonDoctorDao.getPatientIdsByDoctorId(doctorId);
        //2.查询医生分组信息
        List<PatientGroup> patientGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        //3.分组下的患者计数
        Map<Long, Long> groupPatientCountMap = this.drPatientGroupDetailDao.getPatientCountInGroupByDoctorIdAndPatientIdList(doctorId, patientIdList);
        //4.组装对象
        List<PatientGroupVo> list = PatientGroupVo.buildPatientGroupVoListByPatientGroupListAndGroupPatientCountMap(patientGroupList, groupPatientCountMap);

        // 获取医生备案机构是桐庐还是海南
        DrRecordRelation recordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
        if (null == recordRelation) {
            return list;
        }

        //5.查询医生临观分组信息
        List<ActivityRecordBaseInfoVO> groupSimpleInfoList = recomFeginClient.getActivityRecordList(recordRelation.getAgencyId());
        //6.临观分组下的患者计数
        List<ActivityGroupCountDTO> activityGroupPatientCountList = activityGroupPatientDetailService.getPatientCountInGroupByDoctorIdAndPatientIdList(doctorId, patientIdList);
        //7.组装临观分组对象
        List<PatientGroupVo> activityList = buildPatientActivityGroupVoList(groupSimpleInfoList, activityGroupPatientCountList);
        activityList.addAll(list);

        return activityList;
    }

    /**
     * 构建医生简单分组信息，分组中无患者
     */
    public List<PatientGroupVo> buildPatientActivityGroupVoList(List<ActivityRecordBaseInfoVO> groupSimpleInfoList, List<ActivityGroupCountDTO> activityGroupPatientCountList) {
        List<PatientGroupVo> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(groupSimpleInfoList)) {
            groupSimpleInfoList.forEach(patientGroup -> {
                Long groupId = patientGroup.getActivityId();
                // 分组内患者计数
                ActivityGroupCountDTO dto = activityGroupPatientCountList.stream().filter(item -> Objects.equals(item.getActivityId(), groupId)).findFirst().orElse(null);
                Long count = dto == null ? 0 : dto.getPatientCount();
                PatientGroupVo vo = new PatientGroupVo()
                        .setGroupName(patientGroup.getActivityGroupName())
                        .setId(groupId)
                        .setBeginTime(patientGroup.getBeginTime())
                        .setEndTime(patientGroup.getEndTime())
                        .setGroupingMode(patientGroup.getGroupingMode())
                        .setActivityGroupIntroduction(patientGroup.getActivityGroupIntroduction())
                        .setSystemGroupFlag(Boolean.TRUE)
                        .setGroupCount(count);
                list.add(vo);
            });
        }
        return list;
    }

    @Override
    public List<PatientGroupUserDetailVO> listUserAllGroup(Long doctorId) {
        //1.根据医生查询所有患者信息
        List<PatientVo> patientVoList = patientV2Service.getPatientVoListByUcDoctorId(doctorId);
        //2.获取医生的分组详情
        List<PatientGroupUserDetailVO> patientGroupUserDetailVOList = this.findPatientGroupDetailByDoctorId(doctorId);
        //3.组装分组结果
        PatientGroupUserDetailVO.buildByPatientVoListAndPatientGroupUserDetailVOList(patientVoList, patientGroupUserDetailVOList);

        return patientGroupUserDetailVOList;
    }

    @Override
    public List<PatientGroupUserDetailVO> listUserAllGroupAndPatient(Long doctorId) {
        //1.根据医生查询所有患者信息
        List<PatientVo> patientVoList = patientV2Service.getPatientVoListByUcDoctorId(doctorId);
        //2.获取医生的分组详情
        List<PatientGroupUserDetailVO> patientGroupUserDetailVOList = this.findPatientGroupDetailByDoctorId(doctorId);
        //3.获取医生的临观分组详情
        List<PatientGroupUserDetailVO> patientActivityGroupUserDetailVOList = this.findActivityPatientGroupDetailByDoctorIdAndActivityId(doctorId, null);
        patientGroupUserDetailVOList.addAll(patientActivityGroupUserDetailVOList);
        //4.组装分组结果
        PatientGroupUserDetailVO.buildByPatientVoListAndPatientGroupUserDetailVOList(patientVoList, patientGroupUserDetailVOList);

        return patientGroupUserDetailVOList;
    }

    @Override
    public PatientGroupUserDetailVO findActivityGroupDetailByDoctorIdAndActivityId(Long doctorId, Long activityId) {
        PatientGroupUserDetailVO vo = new PatientGroupUserDetailVO();
        List<PatientGroupUserDetailVO> list = findActivityPatientGroupDetailByDoctorIdAndActivityId(doctorId, activityId);
        if (CollUtil.isNotEmpty(list)) {
            vo = list.get(0);
        } else {
            return vo;
        }
        //根据医生查询所有患者信息
        List<PatientVo> patientVoList = patientV2Service.getPatientVoListByUcDoctorId(doctorId);
        //组装分组结果
        PatientGroupUserDetailVO.buildByPatientVoListAndPatientGroupUserDetailVO(patientVoList, vo);
        return vo;
    }

    @Override
    public PatientGroupUserDetailVO findActivityGroupHistoryDetailByDoctorIdAndActivityId(Long doctorId, Long activityId) {
        List<ActivityPatientGroupDTO> activityGroupPatientList = activityGroupPatientDetailService.getPatientDtoInHistoryGroupByDoctorIdAndActivityTemplateId(doctorId, activityId);
        PatientGroupUserDetailVO vo = findActivityPatientGroupHistoryDetailByDoctorIdAndActivityId(activityId, activityGroupPatientList);
        //根据医生查询所有患者信息
        List<PatientVo> patientVoList = patientV2Service.getPatientVoListByUcDoctorId(doctorId);
        //组装分组结果
        PatientGroupUserDetailVO.buildByPatientVoListAndPatientGroupUserDetailVO(patientVoList, vo);
        patientVoGroupInfoHandler(activityGroupPatientList, vo);
        return vo;
    }

    private void patientVoGroupInfoHandler(List<ActivityPatientGroupDTO> activityGroupPatientList, PatientGroupUserDetailVO vo) {
        Map<Long, List<ActivityPatientGroupDTO>> dtoMap = activityGroupPatientList.stream().collect(Collectors.groupingBy(ActivityPatientGroupDTO::getPatientId));
        List<PatientVo> groupPatientList = vo.getPatientVoList();
        if (CollUtil.isNotEmpty(groupPatientList)) {
            groupPatientList.forEach(patientVo -> {
                List<ActivityPatientGroupDTO> patientActivityGroupList = dtoMap.get(patientVo.getId());
                if (CollUtil.isNotEmpty(patientActivityGroupList)) {
                    List<JoinAndOutActivityGroupRecordVO> voList = new ArrayList<>();
                    patientActivityGroupList = patientActivityGroupList.stream().sorted(Comparator.comparing(ActivityPatientGroupDTO::getJoinGroupAt)).collect(Collectors.toList());
                    patientActivityGroupList.forEach(groupInfo -> {
                        JoinAndOutActivityGroupRecordVO joinVo = new JoinAndOutActivityGroupRecordVO();
                        joinVo.setOperateDate(groupInfo.getJoinGroupAt());
                        joinVo.setOperateStr(ActivityGroupConstant.COMMON_GROUP_STATUS_STR);
                        voList.add(joinVo);
                        JoinAndOutActivityGroupRecordVO outVo = new JoinAndOutActivityGroupRecordVO();
                        outVo.setOperateDate(groupInfo.getQuitGroupAt());
                        outVo.setOperateStr(GroupUtil.buildPatientOutActivityGroupStr(groupInfo.getGroupStatus()));
                        voList.add(outVo);
                    });
                    patientVo.setRecordList(voList);
                    ActivityPatientGroupDTO firstDto = patientActivityGroupList.get(patientActivityGroupList.size() - 1);
                    patientVo.setEffective(firstDto.getEffective());
                    patientVo.setCaseStatus(firstDto.getCaseStatus());
                    ActivityPatientGroupDTO lastDto = patientActivityGroupList.get(0);
                    //这里使用commonTime作为排序字段，不做展示
                    patientVo.setCommonTime(lastDto.getJoinGroupAt());
                }
            });
            groupPatientList = groupPatientList.stream().sorted(Comparator.comparing(PatientVo::getCommonTime)).collect(Collectors.toList());
            vo.setPatientVoList(groupPatientList);
        }
    }

    /**
     * 获取患者临观历史分组详情
     */
    private PatientGroupUserDetailVO findActivityPatientGroupHistoryDetailByDoctorIdAndActivityId(Long activityId, List<ActivityPatientGroupDTO> activityGroupPatientList) {
        //1.查询历史临观分组
        ActivityRecordBaseInfoVO vo = recomFeginClient.getActivityHistoryRecordById(activityId);
        if (vo != null) {
            Set<Long> patientIdSet = activityGroupPatientList.stream().map(ActivityPatientGroupDTO::getPatientId).collect(Collectors.toSet());
            List<PatientVo> patientVoList = patientIdSet.stream().map(patientId -> PatientVo.builder().id(patientId).build()).collect(Collectors.toList());
            return new PatientGroupUserDetailVO()
                    .setId(activityId)
                    .setSystemGroupFlag(Boolean.TRUE)
                    .setActivityGroupIntroduction(vo.getActivityGroupIntroduction())
                    .setBeginTime(vo.getBeginTime())
                    .setEndTime(vo.getEndTime())
                    .setGroupName(vo.getActivityGroupName())
                    .setGroupCount(patientVoList.size())
                    .setPatientVoList(patientVoList);
        } else {
            return new PatientGroupUserDetailVO();
        }
    }

    /**
     * 获取患者分组详情
     */
    private List<PatientGroupUserDetailVO> findPatientGroupDetailByDoctorId(Long doctorId) {
        //1.查询医生建的分组
        List<PatientGroup> patientGroupList = this.patientGroupDao.getPatientGroupList(doctorId);
        //2.获取分组患者
        Map<Long, List<DrPatientGroupDetail>> groupIdMap = this.drPatientGroupDetailDao.getPatientUserGroupVoByDoctorId(doctorId);
        //3.封装成PatientGroupUserDetailVO集合对象
        return patientGroupList.stream().map(patientGroup -> {
            Long groupId = patientGroup.getId();
            List<PatientVo> patientVoList = Optional.ofNullable(groupIdMap.get(groupId))
                    .map(patientIdList -> patientIdList.stream().distinct().map(drPatientGroupDetail -> PatientVo.builder()
                            .id(drPatientGroupDetail.getPatientId()).build()).collect(Collectors.toList()))
                    .orElse(new ArrayList<>());
            return new PatientGroupUserDetailVO()
                    .setId(groupId)
                    .setSystemGroupFlag(Boolean.FALSE)
                    .setGroupName(patientGroup.getName())
                    .setGroupCount(patientVoList.size())
                    .setPatientVoList(patientVoList);
        }).collect(Collectors.toList());
    }

    /**
     * 获取患者临观分组详情
     */
    private List<PatientGroupUserDetailVO> findActivityPatientGroupDetailByDoctorIdAndActivityId(Long doctorId, Long activityId) {
        // 获取医生备案机构是桐庐还是海南
        DrRecordRelation recordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
        if (null == recordRelation) {
            return new ArrayList<>();
        }
        //1.查询临观分组
        List<ActivityRecordBaseInfoVO> groupSimpleInfoList = recomFeginClient.getActivityRecordList(recordRelation.getAgencyId());
        if (CollUtil.isNotEmpty(groupSimpleInfoList)) {
            if (activityId != null) {
                groupSimpleInfoList = groupSimpleInfoList.stream().filter(item -> Objects.equals(item.getActivityId(), activityId)).collect(Collectors.toList());
            }
            //2.获取分组患者
            List<ActivityPatientGroupDTO> activityGroupPatientList = activityGroupPatientDetailService.getPatientDtoInGroupByDoctorId(doctorId);
            Map<Long, List<DrPatientGroupDetail>> groupIdMap = new HashMap<>();
            if (CollUtil.isNotEmpty(activityGroupPatientList)) {
                activityGroupPatientList.forEach(l -> {
                    Long groupId = l.getActivityId();
                    Long patientId = l.getPatientId();
                    Date createAt = l.getJoinGroupAt();
                    List<DrPatientGroupDetail> patientIdList = Optional.ofNullable(groupIdMap.get(groupId))
                            .orElse(new ArrayList<>());
                    DrPatientGroupDetail drPatientGroupDetail = new DrPatientGroupDetail();
                    drPatientGroupDetail.setGroupId(groupId);
                    drPatientGroupDetail.setPatientId(patientId);
                    drPatientGroupDetail.setCreatedAt(createAt);
                    patientIdList.add(drPatientGroupDetail);
                    groupIdMap.put(groupId, patientIdList);
                });
            }

            //3.封装成PatientGroupUserDetailVO集合对象
            return groupSimpleInfoList.stream().map(patientGroup -> {
                Long groupId = patientGroup.getActivityId();
                List<PatientVo> patientVoList = Optional.ofNullable(groupIdMap.get(groupId))
                        .map(patientIdList -> patientIdList.stream().distinct().map(drPatientGroupDetail -> PatientVo.builder()
                                .id(drPatientGroupDetail.getPatientId()).build()).collect(Collectors.toList()))
                        .orElse(new ArrayList<>());
                return new PatientGroupUserDetailVO()
                        .setId(groupId)
                        .setSystemGroupFlag(Boolean.TRUE)
                        .setActivityGroupIntroduction(patientGroup.getActivityGroupIntroduction())
                        .setBeginTime(patientGroup.getBeginTime())
                        .setEndTime(patientGroup.getEndTime())
                        .setGroupName(patientGroup.getActivityGroupName())
                        .setGroupCount(patientVoList.size())
                        .setPatientVoList(patientVoList)
                        .setGroupingMode(patientGroup.getGroupingMode());
            }).collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }

    }

}
