/**
 *
 */
package com.naiterui.ehp.bs.doctor.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.ConsultInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.dao.IPatientPersonDoctorDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientGroupDetailDao;
import com.naiterui.ehp.bs.doctor.dao.IPatientGroupDao;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.utils.CollectionUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientUserGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;

/**
 * @Description 概述
 */
@Service
@Slf4j
public class PatientGroupServiceImpl implements IPatientGroupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientGroupServiceImpl.class);

    @Autowired
    private IPatientGroupDao patientGroupDao;
    @Autowired
    private IPatientService patientService;
    @Autowired
    private IDrPatientGroupDetailDao drPatientGroupDetailDao;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IBsUserInfoDao bsUserInfoDao;

    @Autowired
    @Lazy
    private IDrMessageConsultChargeService drMessageConsultChargeService;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;

    @Resource
    CureFeignPlus cureFeignPlus;

    /**
     * Title: findPatientGroupByDoctorId
     * @param doctorId
     * @return
     * @throws BusinessException
     * @see IPatientGroupService#findPatientGroupByDoctorId(java.lang.Long)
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
     * @see IPatientGroupService#findPatientGroupByDoctorId(java.lang.Long,
     *      boolean)
     */
    @Override
    public List<PatientGroupVo> findPatientGroupByDoctorId(Long doctorId, boolean filterEmpty) {
        List<PatientGroup> list = this.patientGroupDao.getPatientGroupList(doctorId);
        List<PatientGroupVo> voList = new ArrayList<>();
        // 分组下的患者计数map
        Map<Long, Long> patientCountInGroup = this.drPatientGroupDetailDao.getPatientCountInGroup(doctorId);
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

    @Override
    public void saveGroup(Long doctorId, String name) {
        // 创建新分组
        PatientGroup group = new PatientGroup();
        group.setName(name);
        group.setDoctorId(doctorId);
        group.setCreatedAt(new Date());
        group.setChangedAt(new Date());
        group.setCreatedBy("doctorSystem");
        group.setChangedBy("doctorSystem");
        this.patientGroupDao.save(group);
    }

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

        // 患者信息
        List<PatientVo> patientList = this.patientService.getPatientsByDoctorId(doctorId, patientIdList);
        List<PatientUserGroupVo> list = patientList.stream()
                .map(vo -> new PatientUserGroupVo(groupId, vo.getId(),
                        vo.getName(), vo.getPatientIcon(), vo.getRemarkName()))
                .collect(Collectors.toList());
        return list;
    }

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
    private void addGroupDetail(Long groupId, Long doctorId, List<Long> patientIds) {
        this.drPatientGroupDetailDao.savePatientsByGroupId(groupId, doctorId, patientIds);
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
    private void removeGroupDetail(Long groupId, List<Long> patientIds) {
        this.drPatientGroupDetailDao.removePatientsByGroupId(groupId, patientIds);
    }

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
    public void updatePatientIncluded(Long doctorId, Long patientId, String groupIds) throws BusinessException {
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
            this.drPatientGroupDetailDao.savePatientByGroupIds(doctorId, patientId, addIds);
        }

        // 需要从中移除的分组
        Set<Long> removeIds = CollectionUtil.diffCollections(patientGroupIdSet, groupIdSet);
        LOGGER.debug("医生{}操作患者{}分组，remove：{}", doctorId, patientId, removeIds);
        if (!removeIds.isEmpty()) {
            // 执行移除操作
            this.drPatientGroupDetailDao.removePatientFromGroupIds(patientId, removeIds);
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
                .distinct()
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
    public CommonResponse<GroupMemberVO> getGroupMembersInfo(String groupId) {
        Long userId = UserUtil.getUserId();
        Integer identityType = UserUtil.getIdentityTypeDefaultDoctor();
        LOGGER.info("获取群成员包括群主的基本信息：groupId = {}, userId = {}", groupId, userId);

        CommonResponse<GroupMemberVO> response = imServiceApi.getGroupMembersInfo(groupId, userId, identityType);
        GroupMemberVO vo = response.getData();
        if (response.isSuccess()) {
            // 补充医生信息
            GroupMemberInfoVO ownerInfo = vo.getOwnerInfo();
            Doctor doctor = doctorService.getDoctorByUcId(Long.valueOf(ownerInfo.getUserId()));
            ownerInfo.setGender(doctor.getGender());
            ownerInfo.setBusinessId(doctor.getId());

            // 补充患者信息
            GroupMemberInfoVO patientInfo = vo.getPatientInfo();
            patientInfo.setRealName(patientInfo.getUsername());
            Long ucPatientId = Long.valueOf(patientInfo.getUserId().substring(1));
            patientInfo.setUcUserId(ucPatientId);
            List<Patient> patients = patientService.getPatientByUcId(ucPatientId);
            log.info("获取群成员患者信息: ucPatientId:{}, patients:{}", ucPatientId, patients);
            Patient patient = getBindPatient(patients, identityType, userId, ucPatientId);
            log.info("获取群成员患者信息: patient:{}", patient);
            if (patient != null) {
                patientInfo.setBusinessId(patient.getId());
                patientInfo.setAge(patient.getAge());
                // 实名认证了才展示性别
                if (patient.getStatus() == 1) {
                    patientInfo.setGender(patient.getGender());
                }
                String name = StringUtils.isNotBlank(patient.getName()) ? patient.getName()
                        : StringUtils.isEmpty(patient.getNickName()) ? AccountTypeEnum.PATIENT.getDescription() + patient.getId() : patient.getNickName();
                patientInfo.setRealName(name);
                // 查询医生对患者的备注  设置备注名
                Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctor.getId());
                DrPatientRemarkname drPatientRemarkname = remarkInfoMap.get(patient.getId());
                if (drPatientRemarkname != null && StringUtils.isNotEmpty(drPatientRemarkname.getRemarkName())) {
                    patientInfo.setUsername(drPatientRemarkname.getRemarkName())
                            .setRemarkName(drPatientRemarkname.getRemarkName());
                }
            }

            // 补充医生助理信息
            GroupMemberInfoVO assistantInfo = vo.getAssistantInfo();
            if (assistantInfo.getUserId() != null) {
                BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(Long.valueOf(assistantInfo.getUserId().substring(1)));
                assistantInfo.setBusinessId(bsUserInfo == null ? null : bsUserInfo.getId());
            }
            // 补充医生设置的诊费信息  如果当前存在问诊，直接取问诊的价格就好  保持一致
            if (vo.getConsultInfo() != null && StringUtils.isNotEmpty(vo.getConsultInfo().getConsultPrice())) {
                ConsultInfoVO consultInfo = vo.getConsultInfo();
                vo.setCharge(consultInfo.getConsultPrice());
                CureConsultResponse cureConsultResponse = cureFeignPlus.getCureConsultById(Long.valueOf(consultInfo.getConsultId()));
                vo.setOriginalTimes(cureConsultResponse.getOriginalTimes().intValue());
                vo.setRemainTimes(cureConsultResponse.getRemainTimes().intValue());
            } else {
                CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder()
                        .ucDoctorId(doctor.getUcUserId())
                        .ucPatientId(ucPatientId)
                        .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                        .build();
                CureConsultFeeResponse consultFeeResponse = cureFeignPlus.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest).get(0);
                vo.setCharge(String.valueOf(consultFeeResponse.getCharge()));
                vo.setOriginalTimes(consultFeeResponse.getTimes().intValue());
                vo.setConsultFeeConfigId(consultFeeResponse.getConsultFeeConfigId());
            }
        }
        return CommonResponse.success(vo);
    }


    private Patient getBindPatient(List<Patient> patients, Integer identityType, Long userId, Long ucPatientId) {
        if (CollectionUtils.isEmpty(patients)) {
            return null;
        }
        if (patients.size() == 1) {
            return patients.get(0);
        }
        // 当为医生时 优先取绑定关系  其次桐庐
        if (GroupMemberContant.DOCTOR == identityType) {
            List<PatientPersonDoctor> relations = patientPersonDoctorDao.getPatientPersonDoctorByUserCenter(userId, ucPatientId);
            // 不为空  并且只有一个的绑定关系的时候 并且patientId能对上 取绑定关系的id
            if (!CollectionUtils.isEmpty(relations) && relations.size() == 1) {
                Long patientId = relations.get(0).getPersonPK().getPatientId();
                List<Patient> collect = patients.stream().filter(i -> i.getId().equals(patientId)).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(collect)) {
                    return collect.get(0);
                }
            }
        }
        return patients.stream().filter(i -> i.getAgencyId() == AgencyContant.TONGLU_AGENCY).findFirst().get();
    }
}
