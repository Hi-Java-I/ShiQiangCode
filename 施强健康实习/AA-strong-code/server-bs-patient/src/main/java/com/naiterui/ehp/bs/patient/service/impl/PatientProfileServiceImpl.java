package com.naiterui.ehp.bs.patient.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.RemarkConstant;
import com.drstrong.health.common.dto.patient.*;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.vo.patient.PatientProfileInfoVO;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.exception.AssertUtils;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.City;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import com.naiterui.ehp.bs.patient.api.HuaweiCloudApi;
import com.naiterui.ehp.bs.patient.dao.ICityDao;
import com.naiterui.ehp.bs.patient.domain.PatientProfile;
import com.naiterui.ehp.bs.patient.dto.cure.SimpleConsultInfoDTO;
import com.naiterui.ehp.bs.patient.mapper.PatientProfileMapper;
import com.naiterui.ehp.bs.patient.mq.handler.PatientProfileSynHandler;
import com.naiterui.ehp.bs.patient.mq.service.PatientMqService;
import com.naiterui.ehp.bs.patient.plus.UserFeignClientPlus;
import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import com.naiterui.ehp.bs.patient.service.IPatientProfileService;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PatientProfileServiceImpl extends ServiceImpl<PatientProfileMapper, PatientProfile> implements IPatientProfileService {

    @Value("${patient.profile.count.limit:10}")
    private Integer patientProfileCountLimit;

    @Value("${patient.profile.select.count.limit:2000}")
    private Integer patientProfileSearchCountLimit;

    @Autowired
    private PatientProfileSynHandler patientProfileSynHandler;

    @Autowired
    private IPatientMybatisService patientMybatisService;

    @Autowired
    private HuaweiCloudApi huaweiCloudApi;

    @Autowired
    private ICityDao cityDao;

    @Resource
    private UserFeignClientPlus userFeignClientPlus;

    @Autowired
    PatientMqService patientMqService;

    @Override
    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto) {
        log.info("公共方法批量查询就诊人列表 listPatientProfileCommonBatch dto: {}", dto);

        List<PatientProfile> allProfiles = this.list(Wrappers.<PatientProfile>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(dto.getUcPatientIds()), PatientProfile::getUcPatientId, dto.getUcPatientIds())
                .in(CollectionUtil.isNotEmpty(dto.getPatientProfileIds()), PatientProfile::getId, dto.getPatientProfileIds())
                .eq(dto.getProfileStatus() != null, PatientProfile::getProfileStatus, dto.getProfileStatus())
                .eq(dto.getRelation() != null, PatientProfile::getRelation, dto.getRelation())
                .orderByAsc(PatientProfile::getId).last("limit " + (dto.getLimit() == null ? patientProfileSearchCountLimit : dto.getLimit())));

        if (CollectionUtil.isEmpty(allProfiles)) {
            return Lists.newArrayList();
        }

        return allProfiles.stream().map(this::transEntityToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void patientProfileAdd(PatientProfileCommonDTO dto) {
        log.info("添加就诊人参数 patientProfileAdd : {}", dto);
        // 校验权限
        checkPatientProfilePermission(dto);

        // 校验参数  及处理数据
        checkPatientProfileParam(dto);

        // 构建就诊人实体类 并保存
        PatientProfile patientProfile = buildPatientProfile(dto);
        save(patientProfile);

        // 同步到患者信息
        synToPatient(dto);
    }

    @Override
    @Transactional
    public void patientProfileUpdate(PatientProfileCommonDTO dto) {
        log.info("更新就诊人参数 patientProfileUpdate : {}", dto);
        // 校验权限
        checkPatientProfilePermission(dto);

        // 校验参数  及处理数据
        checkPatientProfileParamUpdate(dto);

        // 更新数据
        PatientProfile patientProfile = buildPatientProfile(dto);
        this.updateById(patientProfile);

        // 同步到患者信息
        synToPatient(dto);
    }

    @Override
    public void patientProfileDel(PatientProfileDelDTO dto) {
        log.info("删除就诊人参数 patientProfileDel : {}", dto);
        // 校验权限
        PatientProfile profile = this.getById(dto.getPatientProfileId());
        checkDelPatientProfilePermission(dto, profile);

        // 处理删除  设置状态为禁用
        this.update(Wrappers.<PatientProfile>lambdaUpdate().eq(PatientProfile::getId, dto.getPatientProfileId())
                .set(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_DELETED)
                .set(PatientProfile::getChangedBy, dto.getUserId())
                .set(PatientProfile::getChangedAt, new Date()));
    }

    @Override
    public List<PatientProfile> listEffectPatientProfileByUcPatientId(Long ucPatientId, Boolean profileStatusNormal) {
        return this.list(Wrappers.<PatientProfile>lambdaQuery()
                .eq(PatientProfile::getUcPatientId, ucPatientId)
                .eq(profileStatusNormal, PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL)
                .orderByAsc(PatientProfile::getId));
    }

    @Override
    public PatientProfileCommonVO patientProfileDetail(Long patientProfileId) {
        log.info("查询就诊人详情 patientProfileDetail patientProfileId: {}", patientProfileId);
        PatientProfile profile = this.getById(patientProfileId);
        AssertUtils.notTrue(profile == null, "未查询到该就诊人");

        return transEntityToVO(profile);
    }

    /**
     * 查询就诊人列表：只会返回正常状态的结果
     *
     * @param dto
     * @return
     */
    @Override
    public List<PatientProfileCommonVO> patientProfileList(PatientProfileListDTO dto) {
        log.info("查询就诊人列表 patientProfileList dto: {}", dto);
        doHandlePatientProfileListParamFormat(dto);
        List<PatientProfile> allProfiles = this.list(Wrappers.<PatientProfile>lambdaQuery().eq(PatientProfile::getUcPatientId, dto.getUcPatientId())
                .eq(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL).orderByAsc(PatientProfile::getId));

        if (CollectionUtil.isEmpty(allProfiles)) {
            return Lists.newArrayList();
        }

        // 处理排序 List<PatientProfile> allProfiles  第一优先级取本人 即 relation = 0, 第二优先级取默认 即 default_profile = 1  第三优先级按id正序
        sortPatientProfile(allProfiles);

        return allProfiles.stream().map(this::transEntityToVO).collect(Collectors.toList());
    }

    private void doHandlePatientProfileListParamFormat(PatientProfileListDTO dto) {
        if (dto.getUcPatientId() == null && dto.getPatientId() != null) {
            Patient patient = patientMybatisService.getById(dto.getPatientId());
            AssertUtils.notTrue(patient == null, "未查询到该患者");
            dto.setUcPatientId(patient.getUcUserId());
        }
        AssertUtils.notTrue(dto.getUcPatientId() == null, "患者信息不能为空");
    }

    @Override
    public List<PatientProfileInfoVO> patientProfileListDa(PatientProfileListDaDTO dto) {
        log.info("健管端查询业务就诊人列表 patientProfileListDa dto: {}", dto);
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientProfileList(BeanUtil.copyProperties(dto, PatientProfileListDTO.class));
        if (CollectionUtil.isEmpty(patientProfileCommonVOS)) {
            return Lists.newArrayList();
        }

        // 查询最近一次问诊的就诊人
        PatientProfileBusinessDTO request = new PatientProfileBusinessDTO().setUcPatientId(dto.getUcPatientId()).setUcDoctorId(dto.getUcDoctorId());
        SimpleConsultInfoDTO cureInfo = this.baseMapper.getLatestCureConsultPatientProfile(request);
        Long patientProfileId = cureInfo == null ? null : cureInfo.getPatientProfileId();

        // 查询备注信息
        List<PatientRemarkVO> remarklist = userFeignClientPlus.getRemarklist(new QueryRemarkRequest()
                .setBusinessId(dto.getUcDoctorId())
//                .setRemarkPersonType(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)
                .setBeRemarkPersonType(RemarkConstant.BE_REMARK_PERSON_TYPE_PATIENT)
                .setBeRemarkType(RemarkConstant.BE_REMARK_TYPE_TOGETHER)
                .setRemarkId(0L).setBeRemarkUcUserIdList(Collections.singletonList(dto.getUcPatientId())));
        Map<Long, List<PatientRemarkVO>> map = remarklist.stream().filter(Objects::nonNull).filter(remarkVO -> remarkVO.getPatientProfileId() != null).collect(Collectors.groupingBy(PatientRemarkVO::getPatientProfileId));

        List<PatientProfileInfoVO> patientProfileInfoVOS = new ArrayList<>();
        for (PatientProfileCommonVO patientProfileCommonVO : patientProfileCommonVOS) {
            PatientProfileInfoVO patientProfileInfoVO = new PatientProfileInfoVO().setUcPatientId(dto.getUcPatientId())
                    .setUcDoctorId(dto.getUcDoctorId()).setPatientProfileCommonVO(patientProfileCommonVO);

            // 设置协同备注
            List<PatientRemarkVO> patientRemarkVOS = map.get(patientProfileCommonVO.getPatientProfileId());
            if (CollectionUtil.isNotEmpty(patientRemarkVOS)) {
                // 匹配时 取第一个
                patientProfileInfoVO.setPatientRemark(patientRemarkVOS.get(0).getBeRemarkContent());
            }
            if (StrUtil.isEmpty(patientProfileInfoVO.getPatientRemark()) && CollectionUtil.isNotEmpty(map.get(0L))) {
                patientProfileInfoVO.setPatientRemark(map.get(0L).get(0).getBeRemarkContent());
            }

            // 设置默认选中就诊人
            if (patientProfileId != null && patientProfileId.equals(patientProfileCommonVO.getPatientProfileId())) {
                patientProfileInfoVO.setSelected(YesNoEnum.YES.getValue());
            }
            patientProfileInfoVOS.add(patientProfileInfoVO);
        }

        return patientProfileInfoVOS;
    }

    private static void sortPatientProfile(List<PatientProfile> allProfiles) {
        allProfiles.sort(Comparator
                // 第一优先级：本人就诊人（relation=0）
                .comparingInt((PatientProfile p) -> Objects.equals(p.getRelation(), PatientProfileRelationTypeEnum.SELF.getCode()) ? 0 : 1)
                // 第二优先级：默认就诊人（default_profile=1）
                .thenComparingInt(p -> Objects.equals(p.getDefaultProfile(), YesNoEnum.YES.getValue()) ? 0 : 1)
                // 第三优先级：按ID升序
                .thenComparingLong(PatientProfile::getId)
        );
    }

    @Override
    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        log.info("start invoke listPatientProfileInfo,patientProfileIds:{}", patientProfileIds);
        if (CollectionUtil.isNotEmpty(patientProfileIds)) {
            List<PatientProfile> profiles = this.listByIds(patientProfileIds);
            if (CollectionUtil.isNotEmpty(profiles)) {
                return profiles.stream().map(this::transEntityToVO).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(List<Long> ucPatientIds) {
        log.info("start invoke listPatientProfileInfoByUcPatientIds, ucPatientIds:{}", ucPatientIds);
        if (CollectionUtil.isNotEmpty(ucPatientIds)) {
            List<PatientProfile> profiles = this.getSelfProfiles(ucPatientIds);
            if (CollectionUtil.isNotEmpty(profiles)) {
                return profiles.stream().map(this::transEntityToVO).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto) {
        log.info("start invoke searchPatientProfileIds, dto:{}", dto);

        // 参数校验
        if (!validateSearchParams(dto)) {
            log.warn("searchPatientProfileIds 搜索参数无效 就诊人搜索接口 查询结果数量={}, dto={}, ", 0, dto);
            return Collections.emptyList();
        }

        // 格式化搜索参数
        formatSearchParams(dto);

        // 构建查询条件
        LambdaQueryWrapper<PatientProfile> queryWrapper = buildSearchQueryWrapper(dto);

        // 执行查询
        List<PatientProfile> profiles = this.list(queryWrapper);

        log.info("searchPatientProfileIds 就诊人搜索接口 查询结果数量={}, dto={}, ", profiles.size(), dto);

        // 提取ID列表
        return profiles.stream()
                .map(PatientProfile::getId)
                .collect(Collectors.toList());
    }

    /**
     * 验证搜索参数
     */
    private boolean validateSearchParams(PatientProfileSearchDTO dto) {
        // 如果所有参数都为空，则拒绝查询（防止全表扫描）
        if (dto.getUcPatientId() == null &&
                dto.getUcDoctorId() == null &&
                dto.getPatientId() == null &&
                CollectionUtil.isEmpty(dto.getUcDoctorIds()) &&
                CollectionUtil.isEmpty(dto.getUcPatientIds()) &&
                StringUtils.isBlank(dto.getPatientProfileSearchKey())) {
            return false;
        }
        return true;
    }

    /**
     * 格式化搜索参数
     */
    private void formatSearchParams(PatientProfileSearchDTO dto) {

        if (CollectionUtil.isEmpty(dto.getUcDoctorIds())) {
            dto.setUcDoctorIds(new ArrayList<>());
        }
        if (dto.getUcDoctorId() != null && dto.getUcDoctorId() > 0) {
            dto.getUcDoctorIds().add(dto.getUcDoctorId());
        }

        if (CollectionUtil.isEmpty(dto.getUcPatientIds())) {
            dto.setUcPatientIds(new ArrayList<>());
        }

        // 当ucPatientId没有赋值且patientId有值时，查询患者id对应的用户中心id并赋值
        Long ucPatientId = getUcPatientIdByPatientId(dto.getPatientId(), dto.getUcPatientId());
        dto.setUcPatientId(ucPatientId);
        if (ucPatientId != null && ucPatientId > 0) {
            dto.getUcPatientIds().add(ucPatientId);
        }

        // 处理搜索关键字，去除首尾空格
        if (StringUtils.isNotBlank(dto.getPatientProfileSearchKey())) {
            dto.setPatientProfileSearchKey(dto.getPatientProfileSearchKey().trim());
        }
        if (dto.getLimit() == null) {
            dto.setLimit(patientProfileSearchCountLimit);
        }

        // 限制最大查询数量，防止过度查询
        if (dto.getLimit() != null && dto.getLimit() > patientProfileSearchCountLimit) {
            dto.setLimit(patientProfileSearchCountLimit);
            log.warn("查询限制超过最大值，已自动设置为{}", patientProfileSearchCountLimit);
        }
    }

    /**
     * 构建查询条件
     */
    /**
     * 构建查询条件（使用 LambdaQueryWrapper）
     */
    private LambdaQueryWrapper<PatientProfile> buildSearchQueryWrapper(PatientProfileSearchDTO dto) {
        LambdaQueryWrapper<PatientProfile> queryWrapper = Wrappers.<PatientProfile>lambdaQuery()
                .eq(PatientProfile::getDelFlag, 0)
                .in(CollectionUtil.isNotEmpty(dto.getUcPatientIds()),
                        PatientProfile::getUcPatientId, dto.getUcPatientIds())
                .and(CollectionUtil.isNotEmpty(dto.getUcDoctorIds()),
                        wrapper -> wrapper.inSql(PatientProfile::getUcPatientId,
                                "SELECT DISTINCT uc_patient_id FROM patient_personal_doctor " +
                                        "WHERE uc_doctor_id IN (" + String.join(",",
                                        dto.getUcDoctorIds().stream()
                                                .map(String::valueOf)
                                                .collect(Collectors.toList())) + ") "));

        // 添加搜索关键字条件
        if (StringUtils.isNotBlank(dto.getPatientProfileSearchKey())) {
            String searchKey = dto.getPatientProfileSearchKey();

            queryWrapper.and(wrapper -> wrapper
                    .like(PatientProfile::getPatientProfileName, searchKey)
                    .or()
                    .like(PatientProfile::getFirstNamePinyin, searchKey.toUpperCase())
                    .or()
                    .like(PatientProfile::getFullNamePinyin, searchKey)
            );
        }

        // 设置查询限制
        queryWrapper.last("LIMIT " + dto.getLimit());

        // 按ID降序排列
        queryWrapper.orderByAsc(PatientProfile::getId);
        return queryWrapper;
    }

    @Override
    public PatientProfile getSelfProfile(Long ucPatientId) {
        if (ucPatientId == null || ucPatientId <= 0) {
            log.error("getSelfProfile ucPatientId参数错误 ucPatientId:{}", ucPatientId);
            return null;
        }

        return this.getOne(Wrappers.<PatientProfile>lambdaQuery()
                .eq(PatientProfile::getUcPatientId, ucPatientId)
                .eq(PatientProfile::getRelation, PatientProfileRelationTypeEnum.SELF.getCode())
//                .eq(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL)
                .last("limit 1"));
    }

    @Override
    public List<PatientProfile> getSelfProfiles(List<Long> ucPatientIds) {
        if (CollectionUtil.isEmpty(ucPatientIds)) {
            log.error("getSelfProfiles ucPatientIds参数为空 ucPatientIds:{}", ucPatientIds);
            return Lists.newArrayList();
        }

        return this.list(Wrappers.<PatientProfile>lambdaQuery()
                .in(PatientProfile::getUcPatientId, ucPatientIds)
                .eq(PatientProfile::getRelation, PatientProfileRelationTypeEnum.SELF.getCode())
//                .eq(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL)
        );
    }

    @Override
    public void initPatientProfile(PatientProfileSaveOrUpdateMqMsg msg) {
        if (msg.getPatientSynSimple() != null) {
            // 同步处理就诊人创建  根据传进来的参数
            log.info("同步处理就诊人创建  根据传进来的参数 initPatientProfile msg: {}", msg);
            patientMqService.patientProfileSaveOrUpdate(msg);
            return;
        }

        log.info("异步处理就诊人创建 initPatientProfile msg: {}", msg);
        patientProfileSynHandler.delaySyncPatientProfile(msg.getUcPatientIds());
    }

    /**
     * 查询业务就诊人列表：处理补充诊疗记录时  有可能出现已删除的就诊人情况（最近一次问诊 进行中时）
     *
     * @param dto
     * @return
     */
    @Override
    public List<PatientProfileCommonVO> listBusinessPatientProfile(PatientProfileBusinessListDTO dto) {
        // 格式化搜索参数
        formatListBusinessPatientProfileParams(dto);
        log.info("查询业务就诊人列表 listBusinessPatientProfile dto: {}", dto);
        if (dto.getUcPatientId() == null || dto.getUcPatientId() <= 0) {
            return Collections.emptyList();
        }
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientProfileList(BeanUtil.copyProperties(dto, PatientProfileListDTO.class));
        if (PatientProfileBusinessListDTO.BUSINESS_MEDICAL_RECORD != dto.getBusinessType() && patientProfileCommonVOS.size() <= 1) {
            // 如果不是补充诊疗记录  并且只有一个返回值  快速return
            return patientProfileCommonVOS;
        }

        switch (dto.getBusinessType()) {
            case PatientProfileBusinessListDTO.BUSINESS_MEDICAL_RECORD:
            case PatientProfileBusinessListDTO.BUSINESS_APPOINTMENT:
                return doHandleBusinessMedicalRecord(dto, patientProfileCommonVOS);
            case PatientProfileBusinessListDTO.BUSINESS_TREATMENT_ADVISE:
            case PatientProfileBusinessListDTO.BUSINESS_SCALE_CENTER_CONFIRM_INFORMATION:
            case PatientProfileBusinessListDTO.BUSINESS_CONSULT_PATIENT_START:
            case PatientProfileBusinessListDTO.BUSINESS_RESERVE_PATIENT:
                return setDefaultSelectedCommonSortDefaultFirst(dto, patientProfileCommonVOS);
            case PatientProfileBusinessListDTO.BUSINESS_CONSULT_DOCTOR_START:
            case PatientProfileBusinessListDTO.BUSINESS_RESERVE_HELPER:
                return setDefaultSelectedCommonSortSelfFirst(dto, patientProfileCommonVOS);
            default:
                throw new BusinessException(-1, "不支持的业务类型");
        }

    }

    private void formatListBusinessPatientProfileParams(PatientProfileBusinessListDTO dto) {
        // 当ucPatientId没有赋值且patientId有值时，查询患者id对应的用户中心id并赋值
        Long ucPatientId = getUcPatientIdByPatientId(dto.getPatientId(), dto.getUcPatientId());
        dto.setUcPatientId(ucPatientId);
    }

    private Long getUcPatientIdByPatientId(Long patientId, Long ucPatientId) {
        if (ucPatientId != null && ucPatientId > 0) {
            return ucPatientId;
        }
        if (patientId != null && patientId > 0) {
            Patient patient = patientMybatisService.getById(patientId);
            if (patient != null) {
                return patient.getUcUserId();
            }
        }
        return null;
    }

    private List<PatientProfileCommonVO> setDefaultSelectedCommonSortDefaultFirst(PatientProfileBusinessListDTO dto, List<PatientProfileCommonVO> patientProfileCommonVOS) {
        // 优先选中默认  其次才是本人
        return setDefaultSelectedCommonSort(dto, patientProfileCommonVOS, 1);
    }

    private List<PatientProfileCommonVO> setDefaultSelectedCommonSortSelfFirst(PatientProfileBusinessListDTO dto, List<PatientProfileCommonVO> patientProfileCommonVOS) {
        // 优先获取本人  其次默认
        return setDefaultSelectedCommonSort(dto, patientProfileCommonVOS, 0);
    }

    private List<PatientProfileCommonVO> setDefaultSelectedCommonSort(PatientProfileBusinessListDTO dto, List<PatientProfileCommonVO> patientProfileCommonVOS, Integer defaultFirst) {
        // 只有一条数据快速return
        if (CollectionUtil.isEmpty(patientProfileCommonVOS) || patientProfileCommonVOS.size() <= 1) {
            setDefaultSelected(patientProfileCommonVOS, defaultFirst);
            return patientProfileCommonVOS;
        }

        // 查询最近一次问诊的就诊人
        PatientProfileBusinessDTO request = new PatientProfileBusinessDTO().setUcPatientId(dto.getUcPatientId()).setUcDoctorId(dto.getUcDoctorId());
        SimpleConsultInfoDTO cureInfo = this.baseMapper.getLatestCureConsultPatientProfile(request);
        if (cureInfo != null) {
            // 兜底逻辑  赋值本人就诊人
            Long selfProfileId = getSelfProfileIdFromVO(patientProfileCommonVOS);
            Long patientProfileId = (cureInfo.getPatientProfileId() == null || cureInfo.getPatientProfileId() <= 0)
                    ? selfProfileId : cureInfo.getPatientProfileId();

            List<Long> effectProfileIds = patientProfileCommonVOS.stream().map(PatientProfileCommonVO::getPatientProfileId).collect(Collectors.toList());
            if (effectProfileIds.contains(patientProfileId)) {
                filterAndSetDefaultSelected(patientProfileCommonVOS, patientProfileId);
                return patientProfileCommonVOS;
            }
        }

        // 兜底逻辑  赋值本人就诊人
        setDefaultSelected(patientProfileCommonVOS, defaultFirst);
        return patientProfileCommonVOS;
    }

    private List<PatientProfileCommonVO> doHandleBusinessMedicalRecord(PatientProfileBusinessListDTO dto, List<PatientProfileCommonVO> patientProfileCommonVOS) {
        Long selfProfileId = getSelfProfileIdFromVO(patientProfileCommonVOS);
        List<Long> effectProfileIds = patientProfileCommonVOS.stream().map(PatientProfileCommonVO::getPatientProfileId).collect(Collectors.toList());

        // 查询最近一次问诊的就诊人
        PatientProfileBusinessDTO request = new PatientProfileBusinessDTO().setUcPatientId(dto.getUcPatientId()).setUcDoctorId(dto.getUcDoctorId());
        SimpleConsultInfoDTO cureInfo = this.baseMapper.getLatestCureConsultPatientProfile(request);
        if (cureInfo != null) {
            // 兜底逻辑  赋值本人就诊人
            Long patientProfileId = (cureInfo.getPatientProfileId() == null || cureInfo.getPatientProfileId() <= 0) ? selfProfileId : cureInfo.getPatientProfileId();

            // 如果是进行中  则只返回这一条数据 不允许选择其他 （不管该数据是否在有效数据里面）
            if (cureInfo.getConsultStatus() == 1) {
                PatientProfileCommonVO vo = this.patientProfileDetail(patientProfileId);
                vo.setDefaultSelected(YesNoEnum.YES.getValue());
                return Lists.newArrayList(vo);
            }

            // 非进行中时  如果有效就诊人中包含  则设置默认选中 结束
            if (effectProfileIds.contains(patientProfileId)) {
                filterAndSetDefaultSelected(patientProfileCommonVOS, patientProfileId);
                return patientProfileCommonVOS;
            }
        }

        // 兜底逻辑  赋值本人就诊人
        setDefaultSelected(patientProfileCommonVOS, 0);
        return patientProfileCommonVOS;
    }

    private void setDefaultSelected(List<PatientProfileCommonVO> patientProfileCommonVOS, Integer defaultFirst) {
        if (CollectionUtil.isEmpty(patientProfileCommonVOS)) {
            return;
        }
        // 只有一条记录直接设置选中
        if (patientProfileCommonVOS.size() == 1) {
            patientProfileCommonVOS.get(0).setDefaultSelected(YesNoEnum.YES.getValue());
            return;
        }

        // 没有默认选中标识时才处理
        if (patientProfileCommonVOS.stream().noneMatch(vo -> Objects.equals(vo.getDefaultSelected(), YesNoEnum.YES.getValue()))) {
            // 优先匹配默认就诊人
            if (defaultFirst > 0) {
                List<PatientProfileCommonVO> defaultFirstVO = patientProfileCommonVOS.stream().filter(vo -> Objects.equals(vo.getDefaultProfile(), YesNoEnum.YES.getValue())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(defaultFirstVO)) {
                    defaultFirstVO.get(0).setDefaultSelected(YesNoEnum.YES.getValue());
                    return;
                }
            }
            // 优先匹配主账号就诊人
            List<PatientProfileCommonVO> collect = patientProfileCommonVOS.stream().filter(vo -> Objects.equals(vo.getRelation(), PatientProfileRelationTypeEnum.SELF.getCode())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(collect)) {
                collect.get(0).setDefaultSelected(YesNoEnum.YES.getValue());
            } else {
                patientProfileCommonVOS.get(0).setDefaultSelected(YesNoEnum.YES.getValue());
            }
        }
    }

    private void filterAndSetDefaultSelected(List<PatientProfileCommonVO> patientProfileCommonVOS, Long patientProfileId) {
        patientProfileCommonVOS.stream().filter(vo -> vo.getPatientProfileId().equals(patientProfileId)).forEach(vo -> vo.setDefaultSelected(YesNoEnum.YES.getValue()));
    }

    @Override
    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        log.info("start invoke getBusinessPatientProfileInfo,dto:{}", dto);

        Long ucPatientId = getUcPatientIdByPatientId(dto.getPatientId(), dto.getUcPatientId());
        dto.setUcPatientId(ucPatientId);
        if (dto.getUcPatientId() == null) {
            log.error("患者信息不能为空, 请检查参数 dto={}", dto);
            return null;
        }
        if (dto.getSortType() == null) {
            dto.setSortType(0);
        }
        if (dto.getUcDoctorId() == null || dto.getUcDoctorId() <= 0) {
            log.info("未传医生id, 按查询本人就诊人 sortType=2 处理 dto={}", dto);
            dto.setSortType(PatientProfileBusinessDTO.SORT_TYPE_SELF);
        }

        // 取值排序类型(不区分状态)： 0-默认场景 先问诊 再预约单 最后本人  1-先问诊中 再问诊结束 最后主账号  2 取主账号 本人
        switch (dto.getSortType()) {
            case PatientProfileBusinessDTO.SORT_TYPE_DEFAULT:
                return getBusinessPatientProfileInfoSortCommon(dto);
            case PatientProfileBusinessDTO.SORT_TYPE_ALL:
                return getBusinessPatientProfileInfoSortConsultFirst(dto);
            case PatientProfileBusinessDTO.SORT_TYPE_SELF:
                return getBusinessPatientProfileInfoSortSelf(dto);
            default:
                log.error("未找到匹配的排序类型");
                return getBusinessPatientProfileInfoSortCommon(dto);
        }
    }

    private PatientProfileCommonVO getBusinessPatientProfileInfoSortSelf(PatientProfileBusinessDTO request) {
        PatientProfile selfProfile = getSelfProfile(request.getUcPatientId());
        return this.transEntityToVO(selfProfile);
    }

    private PatientProfileCommonVO getBusinessPatientProfileInfoSortConsultFirst(PatientProfileBusinessDTO request) {

        List<PatientProfile> profiles = this.listEffectPatientProfileByUcPatientId(request.getUcPatientId(), false);
        List<Long> effectProfileIds = profiles.stream().map(PatientProfile::getId).collect(Collectors.toList());
        Long selfProfileId = 0L;
        PatientProfile selfProfile = profiles.stream().filter(vo -> Objects.equals(vo.getRelation(), PatientProfileRelationTypeEnum.SELF.getCode())).findAny().orElse(null);
        if (selfProfile != null) {
            selfProfileId = selfProfile.getId();
        }

        // 查询最近一次问诊的就诊人
        SimpleConsultInfoDTO cureInfo = this.baseMapper.getLatestCureConsultPatientProfile(request);
        if (cureInfo != null) {
            // 兜底逻辑  赋值本人就诊人
            Long patientProfileId = (cureInfo.getPatientProfileId() == null || cureInfo.getPatientProfileId() <= 0) ? selfProfileId : cureInfo.getPatientProfileId();

            // 如果是该患者的就诊人（不区分状态是否被删除） 则返回该患者
            if (effectProfileIds.contains(patientProfileId)) {
                List<PatientProfileCommonVO> vos = profiles.stream().filter(vo -> vo.getId().equals(patientProfileId)).map(this::transEntityToVO).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(vos)) {
                    return vos.get(0);
                }
            }
        }

        // 最后取本人
        return this.transEntityToVO(selfProfile);
    }

    private PatientProfileCommonVO getBusinessPatientProfileInfoSortCommon(PatientProfileBusinessDTO dto) {
        List<PatientProfile> profiles = this.listEffectPatientProfileByUcPatientId(dto.getUcPatientId(), false);
        if (CollectionUtil.isEmpty(profiles)) {
            return null;
        }
        if (profiles.size() == 1) {
            return transEntityToVO(profiles.get(0));
        }
        // 存在多个时, 需要先获取最近一次问诊的就诊人, 未取到时，再获取最近一次复诊预约单的就诊人，最后取本人
        Long businessPatientProfileId = getBusinessPatientProfileId(dto, profiles);
        List<PatientProfile> businessProfiles = profiles.stream().filter(profile -> profile.getId().equals(businessPatientProfileId)).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(businessProfiles)) {
            return transEntityToVO(businessProfiles.get(0));
        }
        return null;
    }


    private void checkDelPatientProfilePermission(PatientProfileDelDTO dto, PatientProfile profile) {
        AssertUtils.notTrue(profile == null, "就诊人不存在");
        AssertUtils.notTrue(!profile.getProfileStatus().equals(PatientProfile.PROFILE_STATUS_NORMAL), "未查询到该就诊人信息");

        AssertUtils.notTrue(!Objects.equals(dto.getRole(), AccountTypeEnum.PATIENT.getValue()), "无操作权限");
        AssertUtils.notTrue(!Objects.equals(dto.getUserId(), profile.getUcPatientId()), "您无操作权限");
        AssertUtils.notTrue(Objects.equals(PatientProfileRelationTypeEnum.SELF.getCode(), profile.getRelation()), "暂不支持删除本人");
    }

    private void checkPatientProfilePermission(PatientProfileCommonDTO dto) {
        AssertUtils.notTrue(!Objects.equals(dto.getRole(), AccountTypeEnum.PATIENT.getValue()), "无操作权限");
        AssertUtils.notTrue(!Objects.equals(dto.getUserId(), dto.getUcPatientId()), "您无操作权限");
    }

    private long getSameIdCardCount(String idCard, List<PatientProfile> allProfiles, Long profileId) {
        if (StrUtil.isEmpty(idCard)) {
            return 0;
        }
        return allProfiles.stream().filter(i -> Objects.equals(i.getIdCard(), idCard)
                && (profileId == null || !Objects.equals(i.getId(), profileId))).count();
    }

    private void checkPatientProfileParamUpdate(PatientProfileCommonDTO dto) {
        PatientProfile profile = this.getById(dto.getPatientProfileId());
        AssertUtils.notTrue(profile == null, "就诊人不存在");
        AssertUtils.notTrue(!profile.getProfileStatus().equals(PatientProfile.PROFILE_STATUS_NORMAL), "未查询到该就诊人信息");
        if (profile.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())) {
            AssertUtils.notTrue(!Objects.equals(dto.getRelation(), profile.getRelation()), "本人就诊人不允许修改关系");
        } else {
            AssertUtils.notTrue(dto.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode()), "不能修改关系为本人");
        }
//        AssertUtils.notTrue(!Objects.equals(dto.getRelation(), profile.getRelation()) && profile.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode()), "本人就诊人不允许修改关系");
        AssertUtils.notTrue(!Objects.equals(dto.getUcPatientId(), profile.getUcPatientId()), "参数异常, 就诊人主账号信息不匹配");

        // 数据处理  根据身份证号处理年龄和性别
        checkIdCardParamUpdate(dto, profile);

        List<PatientProfile> allProfiles = this.list(Wrappers.<PatientProfile>lambdaQuery().eq(PatientProfile::getUcPatientId, dto.getUcPatientId())
                .eq(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL));

        allProfiles = allProfiles.stream().filter(i -> !Objects.equals(i.getId(), profile.getId())).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(allProfiles)) {
            return;
        }

        checkSameIdCardAndSameName(dto, allProfiles);

        // 处理设置默认就诊人时  需要取消其他就诊人的默认
        doHandleSingleDefaultProfile(dto, allProfiles);

    }

    private void checkPatientProfileParam(PatientProfileCommonDTO dto) {
        dto.setPatientProfileId(null);
        // 校验  如本人只能有一个  校验重复  手机号+姓名  设置默认就诊人
        AssertUtils.notTrue(PatientProfileRelationTypeEnum.SELF.getCode().equals(dto.getRelation()), "不能添加关系为本人的就诊人");

        // 数据处理  根据身份证号处理年龄和性别
        checkIdCardParamSave(dto);

        List<PatientProfile> allProfiles = this.list(Wrappers.<PatientProfile>lambdaQuery().eq(PatientProfile::getUcPatientId, dto.getUcPatientId())
                .eq(PatientProfile::getProfileStatus, PatientProfile.PROFILE_STATUS_NORMAL));
        if (CollectionUtil.isEmpty(allProfiles)) {
            // 为空时  不需要校验（正常都会有一个为本人的就诊人  但是数据异常  需要记录日志）
            log.error("未查询到就诊人信息: ucPatientId = {}", dto.getUcPatientId());
            return;
        }

        // 数量上限校验
        AssertUtils.notTrue(allProfiles.size() >= patientProfileCountLimit, "就诊人数量已达上限：" + patientProfileCountLimit);

        // 再校验身份证号是否重复，若重复，toast提示：已存在同身份证号就诊人  校验姓名是否重复，若重复，toast提示：已存在同名就诊人
        checkSameIdCardAndSameName(dto, allProfiles);

        // 处理设置默认就诊人时  需要取消其他就诊人的默认
        doHandleSingleDefaultProfile(dto, allProfiles);
    }

    private void doHandleSingleDefaultProfile(PatientProfileCommonDTO dto, List<PatientProfile> allProfiles) {
        if (dto.getDefaultProfile() == PatientProfile.DEFAULT_PROFILE_YES) {
            // 保证只有一个默认就诊人  当设置就诊人时先把其他默认就诊人更新掉
            List<PatientProfile> defaultProfile = allProfiles.stream().filter(profile -> profile.getDefaultProfile() == PatientProfile.DEFAULT_PROFILE_YES).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(defaultProfile)) {
                List<Long> defaultProfileIds = defaultProfile.stream().map(PatientProfile::getId).collect(Collectors.toList());
                if (dto.getPatientProfileId() != null) {
                    defaultProfileIds.remove(dto.getPatientProfileId());
                }
                if (CollectionUtil.isNotEmpty(defaultProfileIds)) {
                    this.update(Wrappers.<PatientProfile>lambdaUpdate()
                            .in(PatientProfile::getId, defaultProfileIds)
                            .eq(PatientProfile::getDefaultProfile, PatientProfile.DEFAULT_PROFILE_YES)
                            .set(PatientProfile::getDefaultProfile, PatientProfile.DEFAULT_PROFILE_NO)
                            .set(PatientProfile::getChangedBy, dto.getUserId())
                            .set(PatientProfile::getChangedAt, new Date()));
                    log.info("保证只有一个默认就诊人 新增默认就诊人时 取消默认就诊人 defaultProfileIds : {}", defaultProfileIds);
                }
            }
        }
    }

    private void checkSameIdCardAndSameName(PatientProfileCommonDTO dto, List<PatientProfile> allProfiles) {
        long sameIdCardCount = getSameIdCardCount(dto.getIdCard(), allProfiles, dto.getPatientProfileId());
        AssertUtils.notTrue(sameIdCardCount > 0, "已存在同身份证号就诊人");

        long sameNameCount = allProfiles.stream().filter(i -> Objects.equals(i.getPatientProfileName(), dto.getPatientProfileName())
                && (dto.getPatientProfileId() == null || !Objects.equals(i.getId(), dto.getPatientProfileId()))).count();
        AssertUtils.notTrue(sameNameCount > 0, "已存在同名就诊人");
    }

    private void checkIdCardParamUpdate(PatientProfileCommonDTO dto, PatientProfile profile) {
        // 编辑时：已实名认证的不支持修改  更新性别年龄字段
        if (StrUtil.isNotEmpty(profile.getIdCard())) {
            AssertUtils.notTrue(!Objects.equals(dto.getIdCard(), profile.getIdCard()), "实名认证后不支持修改身份信息");
            AssertUtils.notTrue(!Objects.equals(dto.getPatientProfileName(), profile.getPatientProfileName()), "实名认证后不支持修改姓名");

            // 更新年龄 性别
            if (!IdcardUtils.validateCard(dto.getIdCard())) {
                log.error("解析身份信息异常, idCard={}", dto.getIdCard());
            } else {
                // 更新年龄 性别
                setGenderAndAgeByIdCard(dto);
            }
            return;
        }

        // 未实名认证的  本次新增了实名认证的  需要校验
        checkIdCardParamSave(dto);
    }

    private void checkIdCardParamSave(PatientProfileCommonDTO dto) {
        if (StrUtil.isNotEmpty(dto.getIdCard())) {
            // 末尾为*的替换成X
            if (dto.getIdCard().length() == 18 && dto.getIdCard().toUpperCase().endsWith("*")) {
                dto.setIdCard((dto.getIdCard().substring(0, 17) + "X"));
            }

            // 先校验身份证号
            AssertUtils.notTrue(!IdcardUtils.validateCard(dto.getIdCard()), "无效身份证号");
            String genderStr = IdcardUtils.getGenderByIdCard(dto.getIdCard());
            dto.setGender(PatientConstant.GENDER_MALE_M.equals(genderStr) ? Patient.GENDER_MALE : Patient.GENDER_FEMALE);
            dto.setAge(IdcardUtils.getAgeByIdCard(dto.getIdCard()));

            // 校验身份证 和姓名  实名认证
            huaweiCloudApi.idCardVerification(dto.getUcPatientId(), dto.getIdCard(), dto.getPatientProfileName());
        }
    }

    private void synToPatient(PatientProfileCommonDTO dto) {
        if (Objects.equals(PatientProfileRelationTypeEnum.SELF.getCode(), dto.getRelation())) {
            try {
                // 当本人就诊人信息变更时  需要同步到患者信息
                Date birthday = null;
                if (StrUtil.isNotEmpty(dto.getIdCard())) {
                    String birthStr = IdcardUtils.getBirthByIdCard(dto.getIdCard());
                    birthday = DateUtil.parseStrToCustomPatternDate(birthStr, DateUtil.DAY_TIME_FORMAT);
                }
                ImproveInformationRequest improveInformationRequest = new ImproveInformationRequest();
                improveInformationRequest.setName(dto.getPatientProfileName());
                improveInformationRequest.setGender(dto.getGender());
                improveInformationRequest.setUcPatientId(dto.getUcPatientId());
                improveInformationRequest.setAge(dto.getAge());
                improveInformationRequest.setBirthday(birthday);
                improveInformationRequest.setIdCard(dto.getIdCard());
                improveInformationRequest.setBirthday(birthday);
                userFeignClientPlus.improveInformationFromProfile(improveInformationRequest);
                log.info("本人就诊人信息修改时同步到患者信息完成 ucPatientId = {}, improveInformationRequest={}", dto.getUcPatientId(), improveInformationRequest);
            } catch (Exception e) {
                log.error("本人就诊人信息修改时同步到患者信息失败, 处理异常", e);
            }
        }
    }

    public void synPatientToProfileSelf(PatientProfileCommonDTO dto) {
        log.info("开始同步患者信息到本人就诊人 ucPatientId = {}, dto={}", dto.getUcPatientId(), dto);
        if (dto.getUcPatientId() == null) {
            return;
        }
        // 同步到本人就诊人信息 (支持更新非本人)
        boolean update = this.update(Wrappers.<PatientProfile>lambdaUpdate()
                .eq(PatientProfile::getUcPatientId, dto.getUcPatientId())
                .eq(dto.getPatientProfileId() != null, PatientProfile::getId, dto.getPatientProfileId())
                .eq(dto.getPatientProfileId() == null, PatientProfile::getRelation, PatientProfileRelationTypeEnum.SELF.getCode())
                .set(StrUtil.isNotEmpty(dto.getIdCard()), PatientProfile::getIdCard, dto.getIdCard())
                .set(StrUtil.isNotEmpty(dto.getPatientProfileName()), PatientProfile::getPatientProfileName, dto.getPatientProfileName())
                .set(dto.getGender() != null, PatientProfile::getGender, dto.getGender())
                .set(dto.getCityId() != null, PatientProfile::getCityId, dto.getCityId())
                .set(dto.getAge() != null && dto.getAge() > 0, PatientProfile::getAge, dto.getAge())
                .set(StrUtil.isNotEmpty(dto.getPatientProfileName()), PatientProfile::getFirstNamePinyin, PinyinUtil.getFirstLetter(dto.getPatientProfileName(), "").toUpperCase())
                .set(StrUtil.isNotEmpty(dto.getPatientProfileName()), PatientProfile::getFullNamePinyin, PinyinUtil.getPinyin(dto.getPatientProfileName()).replaceAll(" ", ""))
                .set(PatientProfile::getChangedAt, new Date())
        );
        log.info("患者信息修改时同步到本人就诊人 ucPatientId = {}, updateFlag = {}", dto.getUcPatientId(), update);
    }

    private void setGenderAndAgeByIdCard(PatientProfileCommonDTO dto) {
        String genderStr = IdcardUtils.getGenderByIdCard(dto.getIdCard());
        dto.setGender(PatientConstant.GENDER_MALE_M.equals(genderStr) ? Patient.GENDER_MALE : Patient.GENDER_FEMALE);
        dto.setAge(IdcardUtils.getAgeByIdCard(dto.getIdCard()));
    }

    private PatientProfile buildPatientProfile(PatientProfileCommonDTO dto) {
        PatientProfile patientProfile = BeanUtil.copyProperties(dto, PatientProfile.class);
        // 设置拼音字段
        patientProfile.setFirstNamePinyin(PinyinUtil.getFirstLetter(patientProfile.getPatientProfileName(), "").toUpperCase());
        patientProfile.setFullNamePinyin(PinyinUtil.getPinyin(patientProfile.getPatientProfileName()).replaceAll(" ", ""));

        if (patientProfile.getCityId() != null) {
            City city = cityDao.get(patientProfile.getCityId());
            if (city != null) {
                patientProfile.setCityName(city.getName());
            }
        }
        patientProfile.setId(dto.getPatientProfileId()).setProfileStatus(PatientProfile.PROFILE_STATUS_NORMAL);
        if (dto.getPatientProfileId() == null) {
            patientProfile.setCreatedBy(dto.getUserId()).setCreatedAt(new Date());
        } else {
            patientProfile.setChangedBy(dto.getUserId()).setChangedAt(new Date());
        }
        return patientProfile;
    }

    private PatientProfileCommonVO transEntityToVO(PatientProfile profile) {
        if (profile == null) {
            return null;
        }
        PatientProfileCommonVO vo = BeanUtil.copyProperties(profile, PatientProfileCommonVO.class);
        vo.setPatientProfileId(profile.getId());
        return vo;
    }

    /**
     * 优先级顺序
     * 先查询最近一条问诊记录  如果就诊人是未被删除的 则取该就诊人
     * 再查询最近一条预约记录  如果就诊人是未被删除的 则取该就诊人
     * 否则  取本人
     */
    private Long getBusinessPatientProfileId(PatientProfileBusinessDTO dto, List<PatientProfile> profiles) {
        List<Long> effectProfileIds = profiles.stream().map(PatientProfile::getId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(effectProfileIds)) {
            return null;
        }

        Long selfProfileId = getSelfProfileId(profiles);
        // 查询最近一条问诊记录
        SimpleConsultInfoDTO cureInfo = this.baseMapper.getLatestCureConsultPatientProfile(dto);
        if (cureInfo != null) {
            if (cureInfo.getPatientProfileId() <= 0) {
                cureInfo.setPatientProfileId(selfProfileId);
            }
            if (effectProfileIds.contains(cureInfo.getPatientProfileId())) {
                log.info("业务就诊人取值: 取最近一次问诊就诊人id  dto = {}, patientProfileId = {}, cureInfoId={}", dto, cureInfo.getPatientProfileId(), cureInfo.getCureConsultId());
                return cureInfo.getPatientProfileId();
            }
        }

        // 查询最近一条预约记录
        Long reserveProfileId = this.baseMapper.getLatestReservePatientProfile(dto);
        if (reserveProfileId != null) {
            if (reserveProfileId <= 0) {
                reserveProfileId = selfProfileId;
            }
            if (effectProfileIds.contains(reserveProfileId)) {
                log.info("业务就诊人取值: 取最近一次预约就诊人id  dto = {}, patientProfileId = {}", dto, reserveProfileId);
                return reserveProfileId;
            }
        }
        if (selfProfileId != null) {
            log.info("业务就诊人取值: 取本人  dto = {}, patientProfileId = {}", dto, selfProfileId);
            return selfProfileId;
        }
        return effectProfileIds.get(0);
    }

    private Long getSelfProfileId(List<PatientProfile> profiles) {
        List<Long> selfProfileIds = profiles.stream().filter(profile -> profile.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode()))
                .map(PatientProfile::getId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(selfProfileIds)) {
            return selfProfileIds.get(0);
        }
        return null;
    }

    private Long getSelfProfileIdFromVO(List<PatientProfileCommonVO> profiles) {
        List<Long> selfProfileIds = profiles.stream().filter(profile -> profile.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode()))
                .map(PatientProfileCommonVO::getPatientProfileId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(selfProfileIds)) {
            return selfProfileIds.get(0);
        }
        return null;
    }
}
