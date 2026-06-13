package com.drstrong.health.user.service.doctor.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DoctorUtil;
import com.drstrong.health.eventtrace.enums.ErrorCodeEnum;
import com.drstrong.health.user.api.RemarkInfoFacade;
import com.drstrong.health.user.dao.ActivityProjectManageDao;
import com.drstrong.health.user.dao.DoctorDao;
import com.drstrong.health.user.dto.BankCardInfoDTO;
import com.drstrong.health.user.dto.DoctorUpdatePinyinDTO;
import com.drstrong.health.user.dto.request.DoctorTeamChatRecordRequest;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.response.*;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.enums.DoctorEnum;
import com.drstrong.health.user.enums.SceneTypeEnum;
import com.drstrong.health.user.feign.CMSFeign;
import com.drstrong.health.user.remote.CMSRemotePlus;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.remote.ImRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.agreement.IContractAgreementTemplateService;
import com.drstrong.health.user.service.bs.IBsUserDoctorSerivce;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import com.drstrong.health.user.service.doctor.*;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.DoctorTeamChatRecordResponse;
import com.drstrong.health.user.vo.StatusVO;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.drstrong.health.user.vo.doctor.*;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.domain.DoctorCommonConfigItemDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service("doctorService")
@Slf4j
public class DoctorServiceImpl extends ServiceImpl<DoctorDao, DoctorEntity> implements IDoctorService {
    @Autowired
    private IDrDepartmentService drDepartmentService;

    @Autowired
    private IDrRecordRelationService drRecordRelationService;

    @Autowired
    private IDrHospitalService drHospitalService;

    @Autowired
    private IDrLicenceService drLicenceService;

    @Autowired
    private IBsUserDoctorSerivce bsUserDoctorSerivce;

    @Autowired
    private IBsUserInfoService bsUserInfoService;

    @Autowired
    private CMSFeign cmsFeign;

    @Autowired
    private RemarkInfoFacade remarkInfoFacade;

    @Autowired
    private IContractAgreementTemplateService contractAgreementTemplateService;

    @Autowired
    private IUcUserContractService ucUserContractService;

    @Value("${doctor.update.pinyin.limit:1000}")
    private Long updatePinyinLimitNum;

    @Autowired
    private ImRemotePlus imRemotePlus;

    @Autowired
    private DoctorRemotePlus doctorRemotePlus;

    @Autowired
    private IProjectPatientInfoService projectPatientInfoService;

    @Autowired
    private ActivityProjectManageDao activityProjectManageDao;

    @Autowired
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private CMSRemotePlus cmsRemotePlus;


    @Override
    public DoctorEntity getDoctorByUserId(String userId) {
        QueryWrapper<DoctorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DoctorEntity::getUserId, userId);
        return this.getOne(wrapper);
    }

    @Override
    public DoctorEntity getDoctorByPhone(String phone) {
        QueryWrapper<DoctorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DoctorEntity::getPhone, phone).last("limit 1");
        return this.getOne(wrapper);
    }

    @Override
    public Long getUcDoctorIdByDoctorId(Long doctorId) {
        QueryWrapper<DoctorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(DoctorEntity::getId, doctorId)
                .select(DoctorEntity::getUcUserId);
        DoctorEntity doctorEntity = this.getOne(wrapper);
        return doctorEntity == null ? null : doctorEntity.getUcUserId();
    }

    @Override
    public Map<Long,Long> getDoctorIdsByUcDoctorIds(List<Long> ucDoctorIds) {
        QueryWrapper<DoctorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().select(DoctorEntity::getId,DoctorEntity::getUcUserId).in(DoctorEntity::getUcUserId,ucDoctorIds);
        List<DoctorEntity> list = list(wrapper);
        return list.stream().collect(Collectors.toMap(DoctorEntity::getUcUserId, DoctorEntity::getId));
    }

    @Override
    public Long getDoctorIdByUcDoctorId(Long ucDoctorId) {
        QueryWrapper<DoctorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DoctorEntity::getUcUserId, ucDoctorId).select(DoctorEntity::getId);
        DoctorEntity doctorEntity = this.getOne(wrapper);
        return doctorEntity == null ? null : doctorEntity.getId();
    }

    @Override
    public DoctorEntity getDoctorByUcUserId(Long ucDoctorId) {
        return getBaseMapper().selectByUcUserId(ucDoctorId);
    }

    //获取医生团队马甲信息
    @Override
    public DoctorTeamVestResponse doctorTeamVest(DoctorTeamVestRequest request) {
        log.info("查询医生团队马甲信息, ucDoctorId: {}, ucPatientId: {}, groupId: {}",
                request.getUcDoctorId(), request.getUcPatientId(), request.getGroupId());
        DoctorTeamVestResponse response = new DoctorTeamVestResponse();
        if (request.getUcPatientId() == null || request.getUcDoctorId() == null) {
            //如果 groupId为空 报错
            AssertUtils.notTrue(StrUtil.isEmpty(request.getGroupId()), "参数异常");
            DoctorPatientInfoResponse doctorPatientInfo = imRemotePlus.getDoctorPatientInfo(request.getGroupId());
            if (doctorPatientInfo == null || doctorPatientInfo.getUcDoctorId() == null || doctorPatientInfo.getUcPatientId() == null) {
                //报错参数异常
                throw new BusinessException(String.valueOf(ErrorCodeEnum.PARAM_ERROR));
            }
            request.setUcDoctorId(doctorPatientInfo.getUcDoctorId());
            request.setUcPatientId(doctorPatientInfo.getUcPatientId());
        }
        Map<Long, List<Long>> ucIdMap = Maps.newHashMap();
        ucIdMap.put(request.getUcDoctorId(), Lists.newArrayList(request.getUcPatientId()));
        Map<Long, UserJoinProjectInfoVO> doctorPatientProjectLabelInfoMap = activityProjectPatientService.getDoctorPatientProjectLabelInfo(ucIdMap).getOrDefault(request.getUcDoctorId(), Maps.newHashMap());
        response.setDoctorPatientProjectLabelInfoList(Optional.ofNullable(doctorPatientProjectLabelInfoMap.get(request.getUcPatientId())).map(UserJoinProjectInfoVO::getProjectInfoVOList).orElse(null));

        ProjectPatientInfoEntity latestRecord = projectPatientInfoService.lambdaQuery()
                .eq(ProjectPatientInfoEntity::getBindType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                .eq(ProjectPatientInfoEntity::getBindUcDoctorId, request.getUcDoctorId())
                .eq(ProjectPatientInfoEntity::getUcPatientId, request.getUcPatientId())
                .orderByDesc(ProjectPatientInfoEntity::getId)
                .last("LIMIT 1")
                .one();
        if(latestRecord == null){
            return response;
        }
        //填写医生，患者信息，团队 id 信息
        response.setUcDoctorId(request.getUcDoctorId());
        response.setUcPatientId(request.getUcPatientId());
        response.setGroupId(request.getGroupId());
        response.setDoctorTeamId(latestRecord.getBindDoctorTeamId()); // 补全 doctorTeamId
        // 设置医生团队名称（自动补全“团队”后缀）
        String teamName = latestRecord.getDoctorTeamName();
        if (StringUtils.isNotBlank(teamName)) {
            //如果没有以“医生团队”结尾，调整队名
            //如果以“医生”结尾，补充“团队”后缀；如果不以“医生”结尾，则补充“医生团队”后缀；
            if (teamName.endsWith("医生")) {
                teamName = teamName + "团队";
            } else if (!teamName.endsWith("医生团队")) {
                teamName = teamName + "医生团队";
            }
            response.setDoctorTeamName(teamName);
        }
        response.setHasVest(true);
        log.info("找到医生团队绑定记录: teamId={}, teamName={}",
                latestRecord.getBindDoctorTeamId(), latestRecord.getDoctorTeamName());
        return response;
    }

    public List<DoctorTeamVestResponse> batchDoctorTeamVest(List<DoctorTeamVestRequest> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return Collections.emptyList();
        }

        // 1. 批量查询所有相关记录（一次性获取全部数据）
        List<ProjectPatientInfoEntity> records = projectPatientInfoService.lambdaQuery()
                .eq(ProjectPatientInfoEntity::getBindType, AccountTypeEnum.DOCTOR_TEAM.getValue())
                .in(ProjectPatientInfoEntity::getBindUcDoctorId,
                        requests.stream().map(DoctorTeamVestRequest::getUcDoctorId).distinct().collect(Collectors.toList()))
                .in(ProjectPatientInfoEntity::getUcPatientId,
                        requests.stream().map(DoctorTeamVestRequest::getUcPatientId).distinct().collect(Collectors.toList()))
                .list();
        Map<Long, ActivityProjectManageEntity> projectManageEntityMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(records)) {
            projectManageEntityMap.putAll(activityProjectManageDao.selectBatchIds(records.stream().map(ProjectPatientInfoEntity::getProjectId).collect(Collectors.toSet()))
                    .stream().collect(Collectors.toMap(ActivityProjectManageEntity::getId, Function.identity())));
        }

        //添加日志打印所有数据
        log.info("批量查询所有相关记录: {}", records);

        Map<Long, List<Long>> ucIdMap = Maps.newHashMap();
        requests. forEach(request -> {
            ucIdMap.put(request.getUcDoctorId(), Lists.newArrayList(request.getUcPatientId()));
        });

        Map<Long, UserJoinProjectInfoVO> doctorPatientProjectLabelInfoMap = activityProjectPatientService.getDoctorPatientProjectLabelInfo(ucIdMap).getOrDefault(requests.get(0).getUcDoctorId(), Maps.newHashMap());

        // 2. 直接按请求顺序构建响应（假设records已包含所有需要的数据）
        return requests.stream()
                .map(req -> {
                    ProjectPatientInfoEntity record = records.stream()
                            .filter(r -> r.getBindUcDoctorId().equals(req.getUcDoctorId())
                                    && r.getUcPatientId().equals(req.getUcPatientId()))
                            .max(Comparator.comparing(ProjectPatientInfoEntity::getId)) // 内存排序取最大ID
                            .orElse(null);

                    // 4. 构建响应
                    DoctorTeamVestResponse response = new DoctorTeamVestResponse();
                    response.setUcDoctorId(req.getUcDoctorId());
                    response.setUcPatientId(req.getUcPatientId());
                    response.setGroupId(req.getGroupId());
                    response.setDoctorPatientProjectLabelInfoList(Optional.ofNullable(doctorPatientProjectLabelInfoMap.get(req.getUcPatientId())).map(UserJoinProjectInfoVO::getProjectInfoVOList).orElse(null));

                    if (record != null) {
                        response.setDoctorTeamId(record.getBindDoctorTeamId());
                        response.setProjectName(Optional.ofNullable(projectManageEntityMap.get(record.getProjectId())).map(ActivityProjectManageEntity::getProjectName).orElse(null));
                        response.setDoctorTeamName(formatTeamName(record.getDoctorTeamName()));
                        response.setHasVest(true);
                    }
                    return response;
                })
                .collect(Collectors.toList());
    }

    // 格式化团队名称
    private String formatTeamName(String teamName) {
        //如果没有以“医生团队”结尾，调整队名
        //如果以“医生”结尾，补充“团队”后缀；如果不以“医生”结尾，则补充“医生团队”后缀；
        if (StringUtils.isNotBlank(teamName)) {
            //如果没有以“医生团队”结尾，调整队名
            //如果以“医生”结尾，补充“团队”后缀；如果不以“医生”结尾，则补充“医生团队”后缀；
            if (teamName.endsWith("医生")) {
                teamName = teamName + "团队";
            } else if (!teamName.endsWith("医生团队")) {
                teamName = teamName + "医生团队";
            }
        }else{
            teamName = "医生团队";
        }
        return teamName;
    }

    @Override
    public Result<List<DoctorVO>> selectByUcUserIds(List<Long> ucUserIdList) {
        if (CollUtil.isEmpty(ucUserIdList)) {
            return Result.success();
        }

        List<DoctorVO> result = getBaseMapper().selectByUcUserIds(ucUserIdList).stream().map(doctor -> BeanUtil.toBean(doctor, DoctorVO.class)).collect(Collectors.toList());
        Map<Integer, String> departmentNames = drDepartmentService.list().stream().collect(Collectors.toMap(DrDepartmentEntity::getId, DrDepartmentEntity::getName, (v1, v2) -> v1));
        result.forEach(doctorVO -> {
            if (StrUtil.isNotEmpty(doctorVO.getCommonConfigItem())) {
                DoctorCommonConfigItemDto doctorCommonConfigItemDto = JSON.parseObject(doctorVO.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                doctorVO.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
            }
            doctorVO.setDepartmentName(departmentNames.getOrDefault(doctorVO.getDepartmentId(), CharSequenceUtil.EMPTY));
            doctorVO.setAgencyId(drRecordRelationService.selectAgencyIdByDoctorId(doctorVO.getId()));
            doctorVO.setConsultationTime(DoctorUtil.getConsultationTimeByFlag(doctorVO.getRegisterFlag(), doctorVO.getConsultationTime()));
            doctorVO.setAgencyName(AgencyTypeEnum.getDescriptionByValue(Optional.ofNullable(doctorVO.getAgencyId()).orElse(AgencyTypeEnum.TONGLU.getCode())));
            if (null != doctorVO.getHospitalId()) {
                doctorVO.setHospitalName(drHospitalService.getHospitalNameById(doctorVO.getHospitalId()));
            }
        });
        return Result.success(result);
    }

    @Override
    public Map<Long, Long> getDoctorIdAndUcDoctorIdMap() {
        QueryWrapper<DoctorEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .gt(DoctorEntity::getUcUserId, GlobalConstant.DEFAULT)
                .select(DoctorEntity::getId, DoctorEntity::getUcUserId);
        List<DoctorEntity> list = this.list(wrapper);

        return list.stream().collect(Collectors.toMap(DoctorEntity::getId, DoctorEntity::getUcUserId));
    }

    @Override
    public void resetUcUserData() {
        baseMapper.resetUcUserData();
    }

    @Override
    public Result<List<DoctorVO>> selectByIds(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            return Result.success();
        }
        List<DoctorVO> result = getBaseMapper().selectByIds(doctorIds).stream().map(doctor -> BeanUtil.toBean(doctor, DoctorVO.class)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(result)) {
            return Result.success(result);
        }

        // 查询部门信息,设值部门名称
        Map<Integer, String> departmentNames = drDepartmentService.list().stream().collect(Collectors.toMap(DrDepartmentEntity::getId, DrDepartmentEntity::getName, (v1, v2) -> v1));

        // 查询医院名
        List<Integer> hospitalIds = result.stream().map(DoctorVO::getHospitalId).collect(Collectors.toList());
        if(CollUtil.isEmpty(hospitalIds)){
            hospitalIds = Collections.singletonList(0);
        }

        Map<Integer, String> hospitalNameMap = Optional.ofNullable(drHospitalService.getHospitalNameByIds(hospitalIds))
                .map(list -> list.stream().collect(Collectors.toMap(DrHospitalEntity::getId, DrHospitalEntity::getName)))
                .orElse(MapUtil.empty());
        result.forEach(doctorVO -> {
            if (StrUtil.isNotEmpty(doctorVO.getCommonConfigItem())) {
                DoctorCommonConfigItemDto doctorCommonConfigItemDto = JSON.parseObject(doctorVO.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                doctorVO.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
            }
            doctorVO.setDepartmentName(departmentNames.get(doctorVO.getDepartmentId()));
            doctorVO.setHospitalName(hospitalNameMap.getOrDefault(doctorVO.getHospitalId(), StrUtil.EMPTY));
            doctorVO.setAgencyId(drRecordRelationService.selectAgencyIdByDoctorId(doctorVO.getId()));
            if (ObjectUtil.isNotNull(doctorVO.getAgencyId())) {
                doctorVO.setAgencyName(AgencyTypeEnum.getDescriptionByValue(doctorVO.getAgencyId()));
            }
        });
        return Result.success(result);
    }

    @Override
    public Result<List<PartDoctorVO>> selectByDoctorName(String doctorName, Long ucAssistantId) {
        LambdaQueryWrapper<DoctorEntity> wrapper = Wrappers.<DoctorEntity>lambdaQuery()
                .eq(DoctorEntity::getStatus, DoctorEnum.DoctorStatusEnum.EXAMINATION_PASSED.getDoctorStatus())
                .eq(DoctorEntity::getRecordStatus, DoctorEnum.DoctorRecordStatusEnum.FILING_SUCCESSFUL.getRecordStatus())
                .likeRight(DoctorEntity::getName, doctorName);
        List<DoctorEntity> list = this.list(wrapper);
        List<PartDoctorVO> resultList = list.stream().map(doctorEntity -> BeanUtil.toBean(doctorEntity, PartDoctorVO.class)).collect(Collectors.toList());

        Map<Integer, String> departmentNames = drDepartmentService.list().stream().collect(Collectors.toMap(DrDepartmentEntity::getId, DrDepartmentEntity::getName, (v1, v2) -> v1));

        resultList.forEach(partDoctorVO -> {
            partDoctorVO.setDepartmentName(departmentNames.getOrDefault(partDoctorVO.getDepartmentId(), CharSequenceUtil.EMPTY));
            partDoctorVO.setAgencyId(drRecordRelationService.selectAgencyIdByDoctorId(partDoctorVO.getId()));
            if (null != partDoctorVO.getHospitalId()) {
                partDoctorVO.setHospitalName(drHospitalService.getHospitalNameById(partDoctorVO.getHospitalId()));
            }
        });
        return Result.success(ucAssistantId == null ? resultList : getAssistantDoctor(resultList, ucAssistantId));
    }

    @Override
    public DoctorVO selectByUcUserIdAndAccountStatus(Long ucUserId, Integer accountStatus) {
        QueryWrapper<DoctorEntity> wrapper = Wrappers.query();
        wrapper.lambda()
                .eq(DoctorEntity::getUcUserId, ucUserId)
                .eq(DoctorEntity::getAccountStatus, accountStatus);
        DoctorEntity doctorEntity = this.getOne(wrapper);
        DoctorVO vo = new DoctorVO();
        if (doctorEntity != null) {
            BeanUtils.copyProperties(doctorEntity, vo);
        }
        return vo;
    }

    @Override
    public List<Long> getUcDoctorIdListByDoctorIdAndName(Long doctorId, String doctorName) {
        LambdaQueryWrapper<DoctorEntity> wrapper = Wrappers.<DoctorEntity>lambdaQuery()
                .eq(doctorId!= null, DoctorEntity::getId, doctorId)
                .likeRight(CharSequenceUtil.isNotEmpty(doctorName), DoctorEntity::getName, doctorName)
                .select(DoctorEntity::getUcUserId);
        List<DoctorEntity> doctorEntityList = this.baseMapper.selectList(wrapper);
        return doctorEntityList.stream().map(DoctorEntity::getUcUserId).collect(Collectors.toList());
    }

    @Override
    public List<Long> selectUcUserIDsByIds(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectUcUserIDsByIds(doctorIds);
    }

    @Override
    public Map<String, List<Long>> selectDoctorUcUserIDsByIdCard(List<String> idCardList) {
        if (CollUtil.isEmpty(idCardList)) {
            return Maps.newHashMap();
        }

        List<DoctorIdCardResponse> idCardResponseList = getBaseMapper().selectDoctorIdByIdCard(idCardList);
        if (CollUtil.isEmpty(idCardResponseList)) {
            return Maps.newHashMap();
        }

        return idCardResponseList.stream().collect(Collectors.groupingBy(DoctorIdCardResponse::getIdCard, Collectors.collectingAndThen(
                Collectors.mapping(DoctorIdCardResponse::getUcDoctorId, Collectors.toList()),
                ArrayList::new)));
    }

    @Override
    public List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoByUcUserIds(List<Long> ucUserIdList) {
        if (CollUtil.isEmpty(ucUserIdList)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().selectDoctorSimpleUserInfoByUcUserId(ucUserIdList);
    }

    @Override
    public BankCardInfoDTO getBankCardInfo(Long doctorId) {
        return baseMapper.getBankCardInfo(doctorId);
    }

    public List<PartDoctorVO> getAssistantDoctor(List<PartDoctorVO> resultList, Long ucAssistantId) {
        LambdaQueryWrapper<BsUserInfoEntity> eq = Wrappers.<BsUserInfoEntity>lambdaQuery()
                .eq(BsUserInfoEntity::getUcUserId, ucAssistantId);
        BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.getOne(eq);
        LambdaQueryWrapper<BsUserDoctorEntity> wrapper = Wrappers.<BsUserDoctorEntity>lambdaQuery()
                .eq(BsUserDoctorEntity::getBusinessId, bsUserInfoEntity.getId())
                .eq(BsUserDoctorEntity::getUdStatus, DoctorEnum.DoctorUdStatusEnum.NORMAL.getUdStatus());
        List<Long> doctorIds = bsUserDoctorSerivce.list(wrapper).stream().map(BsUserDoctorEntity::getDoctorId).collect(Collectors.toList());
        return resultList.stream().filter(result -> doctorIds.contains(result.getId())).collect(Collectors.toList());
    }


    @Override
    public Result<List<DoctorCityVO>> getCityList() {
        return Result.success(cmsFeign.getCity().getData());
    }

    @Override
    public Result<List<DoctorDepartmentVO>> getDepartmentList() {
        return Result.success(cmsFeign.departmentList().getData());
    }

    @Override
    public List<DoctorDepartmentVO> getDepartmentListNew(Integer careerType) {
        return cmsFeign.departmentListNew(careerType).getData();
    }

    @Override
    public List<StatusVO> getCareerTypeList() {
        return cmsRemotePlus.getDoctorCareerTypeEnum();
    }

    @Override
    public Result<PageResult<SearchDoctorResult>> searchDoctor(SearchDoctorRequest request) {
        PageResult<SearchDoctorResult> resultPageResult = cmsFeign.searchDoctor(request).getData();
        if (CollectionUtil.isNotEmpty(resultPageResult.getList())) {
            List<DoctorRemarkVO> remarkVOList = remarkInfoFacade.getDoctorRemarkInfoList(resultPageResult.getList().stream().map(SearchDoctorResult::getUcUserId).collect(Collectors.toList())).getData();
            if (CollectionUtil.isNotEmpty(remarkVOList)) {
                Map<Long, DoctorRemarkVO> remarkVOMap = remarkVOList.stream().collect(Collectors.toMap(DoctorRemarkVO::getBeRemarkUcUserId, dto -> dto, (v1, v2) -> v1));
                for (SearchDoctorResult searchDoctorResult : resultPageResult.getList()) {
                    searchDoctorResult.setSynergyRemark(remarkVOMap.getOrDefault(searchDoctorResult.getUcUserId(), new DoctorRemarkVO()).getBeRemarkContent());
                }
            }
        }
        return Result.success(resultPageResult);
    }

    @Override
    public DoctorContractUserInfoResponse selectDoctorContractUserInfoByUcUserId(Long ucUserId) {
        List<DoctorSimpleUserInfoResponse> doctorSimpleUserInfoResponses = getBaseMapper().selectDoctorSimpleUserInfoByUcUserId(Collections.singletonList(ucUserId));
        DoctorContractUserInfoResponse doctorContractUserInfoResponse = BeanUtil.toBean(doctorSimpleUserInfoResponses.get(0), DoctorContractUserInfoResponse.class);
        List<String> templateCodeList = contractAgreementTemplateService.queryTemplateCodeListBySceneType(SceneTypeEnum.LICENSE_COOPERATION.getCode());
        List<UcUserContractEntity> contractList = ucUserContractService.getContractList(ucUserId, templateCodeList, null, AgencyIdEnum.TONG_LU_NEW.getCode());
        boolean isNewDoctor = CollectionUtil.isNotEmpty(contractList) && !contractList.stream().map(UcUserContractEntity::getTemplateCode).collect(Collectors.toList()).contains(templateCodeList.get(0));
        doctorContractUserInfoResponse.setDoctorMark(isNewDoctor ? YesNoEnum.NO.getValue() : YesNoEnum.YES.getValue());
        return doctorContractUserInfoResponse;
    }

    @Override
    public DoctorVO queryDoctorByIdOrUcUserId(Long doctorId, Long ucDoctorId) {
        List<DoctorEntity> list = this.list(Wrappers.<DoctorEntity>lambdaQuery().eq(Objects.nonNull(doctorId), DoctorEntity::getId, doctorId)
                .eq(Objects.nonNull(ucDoctorId), DoctorEntity::getUcUserId, ucDoctorId));
        if (CollectionUtil.isEmpty(list) || Objects.isNull(list.get(0))) {
            return null;
        }
        DoctorVO doctorVO = new DoctorVO();
        BeanUtils.copyProperties(list.get(0), doctorVO);
        return doctorVO;
    }

    private void buildQueryWrapper(DoctorEntity doctorEntity) {
        Wrappers.<DoctorEntity>lambdaQuery().eq(Objects.nonNull(doctorEntity.getId()), DoctorEntity::getId, doctorEntity.getId())
                .eq(Objects.nonNull(doctorEntity.getUcUserId()), DoctorEntity::getUcUserId, doctorEntity.getUcUserId());
    }

    @Override
    public Map<Long, DoctorVO> selectMapByUcUserIds(List<Long> ucUserIdList) {
        if (CollUtil.isEmpty(ucUserIdList)) {
            return Collections.emptyMap();
        }
        ucUserIdList = ucUserIdList.stream().distinct().collect(Collectors.toList());
        List<DoctorVO> result = getBaseMapper().selectByUcUserIds(ucUserIdList).stream().map(doctor -> BeanUtil.toBean(doctor, DoctorVO.class)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(result)) {
            return Collections.emptyMap();
        }
        // 查询部门信息,设值部门名称
        Map<Integer, String> departmentNames = drDepartmentService.list().stream().collect(Collectors.toMap(DrDepartmentEntity::getId, DrDepartmentEntity::getName, (v1, v2) -> v1));

        // 查询医院名
        List<Integer> hospitalIds = result.stream().map(DoctorVO::getHospitalId).collect(Collectors.toList());
        if(CollUtil.isEmpty(hospitalIds)){
            hospitalIds = Collections.singletonList(0);
        }

        Map<Integer, String> hospitalNameMap = Optional.ofNullable(drHospitalService.getHospitalNameByIds(hospitalIds))
                .map(list -> list.stream().collect(Collectors.toMap(DrHospitalEntity::getId, DrHospitalEntity::getName)))
                .orElse(MapUtil.empty());

        result.forEach(doctorVO -> {
            doctorVO.setDepartmentName(departmentNames.get(doctorVO.getDepartmentId()));
            doctorVO.setHospitalName(hospitalNameMap.getOrDefault(doctorVO.getHospitalId(), StrUtil.EMPTY));
        });
        return result.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, entity -> entity, (v1, v2) -> v1));
    }

    @Override
    public List<ActivityCMSDoctorResponse> selectCMSDoctorSimpleUserInfoByUcUserIds(List<Long> ucUserIdList) {
        if (CollUtil.isEmpty(ucUserIdList)) {
            return Lists.newArrayList();
        }
        List<ActivityCMSDoctorResponse> activityCMSDoctorResponses = getBaseMapper().selectCMSDoctorSimpleUserInfoByUcUserIds(ucUserIdList);
        Set<Integer> missingHospitalNameIds = activityCMSDoctorResponses.stream()
                .filter(r -> StrUtil.isBlank(r.getHospitalName()))
                .map(ActivityCMSDoctorResponse::getHospitalId)
                .collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(missingHospitalNameIds)) {
            List<DrHospitalEntity> hospitalNameByIds = drHospitalService.getHospitalNameByIds(new ArrayList<>(missingHospitalNameIds));
            Map<Integer, String> hospitalNameMap = hospitalNameByIds.stream().collect(Collectors.toMap(DrHospitalEntity::getId, DrHospitalEntity::getName, (v1, v2) -> v1));
            activityCMSDoctorResponses.forEach(a -> {
                if (StrUtil.isBlank(a.getHospitalName())) {
                    a.setHospitalName(hospitalNameMap.getOrDefault(a.getHospitalId(), StrUtil.EMPTY));
                }
            });
        }
        return activityCMSDoctorResponses;
    }

    @Override
    public void updatePinyin(DoctorUpdatePinyinDTO request) {
        List<Long> doctorIdList = request.getDoctorIdList();

        if (doctorIdList == null || doctorIdList.isEmpty()) {
            // 游标分页 + 只处理拼音为空的数据
            Long lastId = 0L;
            List<DoctorEntity> doctorList;
            do {
                doctorList = this.baseMapper.selectBatchByCursor(lastId, updatePinyinLimitNum);
                if (!doctorList.isEmpty()) {
                    updatePinyinForDoctors(doctorList);
                    lastId = doctorList.get(doctorList.size() - 1).getId();
                }
            } while (!doctorList.isEmpty());
        } else {
            // 指定 ID 查询（仍然只处理拼音为空的）
            List<DoctorEntity> doctorList = this.baseMapper.selectList(
                    new LambdaQueryWrapper<DoctorEntity>()
                            .select(DoctorEntity::getId, DoctorEntity::getName)
                            .in(DoctorEntity::getId, doctorIdList)
            );
            updatePinyinForDoctors(doctorList);
        }
    }

    @Override
    public DoctorTeamChatRecordResponse doctorTeamChatRecordTime(DoctorTeamChatRecordRequest request) {
        // 问诊记录的开始时间：该医生参加该团队后，通过该团队项目首次抢单该患者的首次问诊时间。
        // 该医生已退出团队：截止到退出团队前的所有与该患者的问诊记录
        // 该医生未退出团队：截止到当天的所有预该患者的问诊记录信息
        DoctorTeamPatientInfoVO doctorTeamPatientInfo = projectPatientInfoService.getDoctorTeamPatientInfo(request);
        AssertUtils.notTrue(doctorTeamPatientInfo == null, "未查询到患者入团队池信息");

        // 查询群组ID
        String groupId = imRemotePlus.getGroupIdByOwnerAndPatientId(doctorTeamPatientInfo.getBindUcDoctorId(), doctorTeamPatientInfo.getUcPatientId());
        AssertUtils.notTrue(StrUtil.isEmpty(groupId), "未查询到该医患的群组ID");

        List<DoctorTeamDetailResponse> doctorTeamDetailResponses = doctorRemotePlus.listTeamInfos(Lists.newArrayList(doctorTeamPatientInfo.getBindDoctorTeamId()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(doctorTeamDetailResponses), "未查询到团队信息");

        // 确认是否在团队 并得到时间
        Long endTime = checkDoctorInTeamAndGetEndTime(doctorTeamDetailResponses.get(0), request.getUcDoctorId());

        DoctorTeamChatRecordResponse response = BeanMapper.map(request, DoctorTeamChatRecordResponse.class);
        response.setGroupId(groupId);
        response.setStartTime(doctorTeamPatientInfo.getPickTime().getTime());
        response.setEndTime(endTime);
        return response;
    }

    private Long checkDoctorInTeamAndGetEndTime(DoctorTeamDetailResponse doctorTeamDetailResponse, Long ucDoctorId) {
        boolean isInTeam = doctorTeamDetailResponse.isDoctorInTeam(ucDoctorId);
        if (!isInTeam) {
            DoctorTeamMemberResponse memberInfo = doctorTeamDetailResponse.getDoctorTeamMemberResponse(ucDoctorId);
            if (memberInfo != null) {
                return memberInfo.getExitTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            }
        }
        return System.currentTimeMillis();
    }

    @Override
    public List<DoctorVO> selectByDoctorNameAndUcIdList(NameAndUcIdListResponse response) {
        if (Objects.isNull(response) || Objects.isNull(response.getName()) || CollectionUtils.isEmpty(response.getUcIdList())) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<DoctorEntity> wrapper = Wrappers.<DoctorEntity>lambdaQuery()
                .eq(DoctorEntity::getStatus, DoctorEnum.DoctorStatusEnum.EXAMINATION_PASSED.getDoctorStatus())
                .eq(DoctorEntity::getRecordStatus, DoctorEnum.DoctorRecordStatusEnum.FILING_SUCCESSFUL.getRecordStatus())
                .in(DoctorEntity::getUcUserId, response.getUcIdList())
                .likeRight(DoctorEntity::getName, response.getName());
        List<DoctorEntity> list = this.list(wrapper);

        return BeanUtil.copyToList(list, DoctorVO.class);
    }

    @Override
    public DoctorVO queryDoctorInfoByPhone(String phone) {
        LambdaQueryWrapper<DoctorEntity> wrapper = Wrappers.<DoctorEntity>lambdaQuery()
                .eq(DoctorEntity::getPhone, phone)
                .eq(DoctorEntity::getAccountStatus, 0);
        DoctorEntity doctorEntity = this.getOne(wrapper);
        if (doctorEntity == null) {
            return null;
        }
        DoctorVO vo = new DoctorVO();
        BeanUtils.copyProperties(doctorEntity, vo);
        return vo;
    }

    @Override
    public List<DoctorVO> queryDoctorInfoListByPhoneList(List<String> phoneList) {
        if (CollectionUtil.isEmpty(phoneList)) {
            return Collections.emptyList();
        }

        // 查询医生实体列表
        List<DoctorEntity> entities = this.list(Wrappers.<DoctorEntity>lambdaQuery()
                .in(DoctorEntity::getPhone, phoneList)
                .eq(DoctorEntity::getAccountStatus, 0));

        if (CollectionUtil.isEmpty(entities)) {
            return Collections.emptyList();
        }

        // 提取用户ID并去重
        List<Long> ucUserIds = entities.stream()
                .map(DoctorEntity::getUcUserId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询关联信息并转为Map
        Map<Long, BsUserInfoVO> bsUserInfoMap = bsUserInfoService.selectBDByDoctorIds(ucUserIds)
                .stream()
                .collect(Collectors.toMap(BsUserInfoVO::getUcDoctorId, Function.identity(), (v1, v2) -> v1));

        return BeanUtil.copyToList(entities, DoctorVO.class).stream()
                .peek(vo -> Optional.ofNullable(bsUserInfoMap.get(vo.getUcUserId()))
                        .ifPresent(info -> {
                            vo.setBdUcUserId(info.getUcUserId());
                            vo.setBdUserName(info.getUserName());
                        }))
                .collect(Collectors.toList());
    }

    private void updatePinyinForDoctors(List<DoctorEntity> doctorList) {
        if (doctorList == null || doctorList.isEmpty()) {
            return;
        }

        List<DoctorEntity> validList = new ArrayList<>();
        for (DoctorEntity doctor : doctorList) {
            String name = doctor.getName();
            if (name != null && !name.trim().isEmpty()) {
                doctor.setFirstNamePinyin(PinyinUtil.getFirstLetter(name, "").toUpperCase());
                doctor.setFullNamePinyin(PinyinUtil.getPinyin(name, ""));
                validList.add(doctor);
            } else {
                log.warn("跳过医生ID={}，原因：姓名为空，无法生成拼音", doctor.getId());
            }
        }

        if (validList.isEmpty()) {
            log.info("未找到可更新拼音的医生记录，跳过更新");
            return;
        }

        // 使用 Guava 分批更新
        for (List<DoctorEntity> batch : Lists.partition(validList, updatePinyinLimitNum.intValue())) {
            this.baseMapper.batchUpdatePinyin(batch);
        }
    }

    @Override
    public List<DoctorVO> queryDoctorByContent(String content) {
        if (StringUtils.isBlank(content)) {
            return Lists.newArrayList();
        }
        List<ActivityCMSDoctorResponse> doctors = this.baseMapper.queryDoctorByContent(content.toUpperCase());
        if (CollectionUtils.isNotEmpty(doctors)) {
            return BeanUtil.copyToList(doctors, DoctorVO.class);
        }
        return Lists.newArrayList();
    }

    @Override
    public List<DoctorHospitalVO> queryDoctorMedicalRecordHospital(List<Long> ucDoctorIds, String type) {
        if (CollectionUtil.isEmpty(ucDoctorIds) || org.apache.commons.lang.StringUtils.isEmpty(type)) {
            return Lists.newArrayList();
        }
        // 获取医生信息
        List<DoctorEntity> doctorList = getBaseMapper().selectByUcUserIds(ucDoctorIds);
        // 获取医院信息
        Set<Long> hospitalIdSet = doctorList.stream().map(item -> Long.valueOf(item.getHospitalId())).collect(Collectors.toSet());
        List<HospitalVO> hospitalsList = cmsRemotePlus.queryHospitalConfigByIdsAndType(hospitalIdSet, type);
        List<Long> hospitalIdList = hospitalsList.stream().map(HospitalVO::getId).collect(Collectors.toList());
        return doctorList.stream().map(item -> {
            if (Objects.nonNull(item.getHospitalId()) && hospitalIdList.contains(Long.valueOf(item.getHospitalId()))) {
                DoctorHospitalVO doctorHospitalVO = new DoctorHospitalVO();
                doctorHospitalVO.setUcDoctorId(item.getUcUserId());
                doctorHospitalVO.setHospitalId(Long.valueOf(item.getHospitalId()));
                doctorHospitalVO.setDoctorName(item.getName());
                return doctorHospitalVO;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public Map<Long, Long> countDoctorsByDepartmentIds(List<Long> departmentIdList) {
        if (CollectionUtil.isEmpty(departmentIdList)) {
            return Maps.newHashMap();
        }

        QueryWrapper<DoctorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("department_id, COUNT(1) as count")
                .in("department_id", departmentIdList)
                .eq("account_status", 0)
                .eq("is_cancel", 0)
                .isNotNull("department_id")
                .ne("department_id", 0)
                .groupBy("department_id");

        List<Map<String, Object>> result = getBaseMapper().selectMaps(queryWrapper);

        Map<Long, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : result) {
            try {
                Integer deptId = (Integer) row.get("department_id");
                Long count = ((Number) row.get("count")).longValue();
                countMap.put(deptId.longValue(), count);
            } catch (Exception e) {
                // 记录日志或处理异常
                log.warn("转换统计数据异常: {}", row, e);
            }
        }

        return countMap;
    }
}