package com.naiterui.ehp.bs.recommend.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.CombinationPrescriptionCategoryEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.doctor.DoctorDiagnosisInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.domain.DrHistoryDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionCategoryEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.IDrStandardDiagnosisDao;
import com.naiterui.ehp.bs.recommend.mapper.DrHistoryDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IDrHistoryDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionCategoryService;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.CommonlyUseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisDTO;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisHistoryVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.HistoryDiagnosisParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生历史诊断
 * </p>
 *
 * @author xushaohua
 * @since 2021-12-08
 */
@Slf4j
@Service
public class DrHistoryDiagnosisServiceImpl extends ServiceImpl<DrHistoryDiagnosisMapper, DrHistoryDiagnosis> implements IDrHistoryDiagnosisService {

    /**
     * 不区分诊断类型
     */
    public static final int NO_IDENTIFY_TYPE = -1;


    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Resource
    DiagnosisManageService diagnosisManageService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private ICombinationPrescriptionCategoryService combinationPrescriptionCategoryService;

    @Resource
    private IDrStandardDiagnosisDao standardDiagnosisDao;

    @Value("${doctor.diagnosis.query.time.limit:12}")
    private Integer queryTimeLimit;

    @Value("${doctor.diagnosis.query.default.limit:20}")
    private Integer queryDefaultLimit;

    @Value("#{${doctor.diagnosis.query.limit.map:new java.util.HashMap()}}")
    private Map<Long, Integer> queryLimitMap;

    @Override
    public void saveDrHistoryDiagnosis(Long doctorId, Long ucDoctorId, List<DrMedicationRecomDiagnosis> diagnoses, int medicationType, String serialNumber) {
        // 参数校验  此处报错不抛异常
        if ((medicationType != MedicationRecom.RECOM_TYPE_CHINESE && medicationType != MedicationRecom.RECOM_TYPE_WESTERN)
                || doctorId == null || ucDoctorId == null || CollectionUtils.isEmpty(diagnoses)) {
            log.error("保存历史记录参数为空");
            return;
        }
        try {
            if (StrUtil.isNotEmpty(serialNumber)) {
                PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(serialNumber);
                String parentSn = Optional.ofNullable(prescriptionInstanceRelation).map(PrescriptionInstanceRelation::getParentSn).orElse(StrUtil.EMPTY);
                if (StrUtil.isNotEmpty(parentSn)) {
                    if (Boolean.TRUE.equals(redisTemplate.hasKey(parentSn))) {
                        return;
                    }
                    String redisKey = RedisKeyGenerator.genSavePreInstanceServicePolicyLock(parentSn);
                    redisTemplate.opsForValue().set(redisKey, 1, 10, TimeUnit.MINUTES);
                }
            }
            // 查下有无历史记录
            Date now = new Date();
            for (DrMedicationRecomDiagnosis diagnosis : diagnoses) {
                Integer diagnosisType = diagnosis.getDiagnosisType();
                if (ObjectUtil.isNull(diagnosisType) || ObjectUtil.equals(0, diagnosisType)) {
                    diagnosisType = medicationType;
                }
                List<DrHistoryDiagnosis> list = this.list(Wrappers.<DrHistoryDiagnosis>lambdaQuery()
                        .eq(DrHistoryDiagnosis::getDoctorId, doctorId)
                        .eq(DrHistoryDiagnosis::getDiagnosisType, diagnosisType)
                        .eq(DrHistoryDiagnosis::getDiagnosisId, diagnosis.getDiagnosisId()));
                if (CollectionUtils.isEmpty(list)) {
                    // 查无时新增
                    DrHistoryDiagnosis historyDiagnosis = new DrHistoryDiagnosis();
                    historyDiagnosis.setDoctorId(doctorId).setUcDoctorId(ucDoctorId).setDiagnosisType(diagnosisType)
                            .setDiagnosisId(diagnosis.getDiagnosisId()).setDiagnosisName(diagnosis.getName())
                            .setUserRole(AccountTypeEnum.DOCTOR.getValue()).setBusinessId(ucDoctorId)
                            .setChangedAt(now).setChangedAt(now);
                    this.save(historyDiagnosis);
                } else {
                    // 有值时 更新
                    DrHistoryDiagnosis historyDiagnosis = list.get(0);
                    historyDiagnosis.setChangedAt(now);
                    this.updateById(historyDiagnosis);
                    if (list.size() > 1) {
                        // 删除脏数据
                        list.remove(0);
                        List<Long> repeatIds = list.stream().map(DrHistoryDiagnosis::getId).collect(Collectors.toList());
                        this.removeByIds(repeatIds);
                    }
                }
            }
        } catch (Exception e) {
            log.error("保存历史诊断异常", e);
        }
    }

    @Override
    public void saveDoctorHistoryDiagnosis(HistoryDiagnosisParam param) {
        Long ucDoctorId = param.getBusinessId();
        // 获取医生id
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder().ucDoctorId(ucDoctorId).build());
        Long doctorId = Optional.ofNullable(businessUserIdVOResult).map(Result::getData).map(BusinessUserIdVO::getDoctorId).orElse(null);
        if (doctorId == null) {
            log.error("医生端上传线下病历时保存历史诊断,转换doctorId异常,param={}", param);
        }

        List<DiagnosisDTO> westDiagnosis = param.getWestDiagnosis();
        List<DiagnosisDTO> chineseDiagnosis = param.getChineseDiagnosis();
        if (!CollectionUtils.isEmpty(westDiagnosis)){
            List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnoses = westDiagnosis.stream()
                    .map(this::buildDrMedicationRecomDiagnosis)
                    .collect(Collectors.toList());
            saveDrHistoryDiagnosis(doctorId, ucDoctorId, drMedicationRecomDiagnoses, MedicationRecom.RECOM_TYPE_WESTERN, StrUtil.EMPTY);
        }
        if (!CollectionUtils.isEmpty(chineseDiagnosis)){
            List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnoses = chineseDiagnosis.stream()
                    .map(this::buildDrMedicationRecomDiagnosis)
                    .collect(Collectors.toList());
            saveDrHistoryDiagnosis(doctorId, ucDoctorId, drMedicationRecomDiagnoses, MedicationRecom.RECOM_TYPE_CHINESE, StrUtil.EMPTY);
        }
    }
    private DrMedicationRecomDiagnosis buildDrMedicationRecomDiagnosis(DiagnosisDTO diagnosisDTO){
        DrMedicationRecomDiagnosis result = new DrMedicationRecomDiagnosis();
        result.setRemark(diagnosisDTO.getDiagnosisName());
        result.setDiagnosisId(diagnosisDTO.getDiagnosisId());
        result.setName(diagnosisDTO.getDiagnosisName());
        return result;
    }

    @Override
    public void saveDrHistoryDiagnosisByRole(Long userId, List<DiagnosisDTO> diagnoses, Integer medicationType, Integer role) {
        // 参数校验  此处报错不抛异常
        if (Objects.isNull(medicationType) || Objects.isNull(userId) || CollectionUtils.isEmpty(diagnoses)) {
            log.error("保存历史记录参数为空");
            return;
        }
        // 查下有无历史记录
        Date now = new Date();
        for (DiagnosisDTO diagnosis : diagnoses) {
            List<DrHistoryDiagnosis> list = this.list(Wrappers.<DrHistoryDiagnosis>lambdaQuery()
                    .eq(DrHistoryDiagnosis::getBusinessId, userId)
                    .eq(DrHistoryDiagnosis::getUserRole, role)
                    .eq(DrHistoryDiagnosis::getDiagnosisType, medicationType)
                    .eq(DrHistoryDiagnosis::getDiagnosisId, diagnosis.getDiagnosisId()));
            if (CollectionUtils.isEmpty(list)) {
                // 查无时新增
                DrHistoryDiagnosis historyDiagnosis = new DrHistoryDiagnosis();
                historyDiagnosis.setDiagnosisType(medicationType)
                        .setDiagnosisId(diagnosis.getDiagnosisId())
                        .setDiagnosisName(diagnosis.getDiagnosisName())
                        .setDiagnosisRemark(diagnosis.getDiagnosisRemark())
                        .setUserRole(role).setBusinessId(userId)
                        .setChangedAt(now).setChangedAt(now);
                this.save(historyDiagnosis);
            } else {
                // 有值时 更新
                DrHistoryDiagnosis historyDiagnosis = list.get(0);
                historyDiagnosis.setChangedAt(now);
                this.updateById(historyDiagnosis);
                if (list.size() > 1) {
                    // 删除脏数据
                    list.remove(0);
                    List<Long> repeatIds = list.stream().map(DrHistoryDiagnosis::getId).collect(Collectors.toList());
                    this.removeByIds(repeatIds);
                }
            }
        }
    }

    @Override
    public List<DiagnosisHistoryVO> getDiagnosisHistoryList(Long doctorId, Integer medicationType) {
        List<DiagnosisHistoryVO> vos = new ArrayList<>();
        QueryWrapper<DrHistoryDiagnosis> queryWrapper = buildDiagnosisHistoryQueryWrapper(null, medicationType, null, doctorId);
        // 获取医生历史诊断列表  取前20
        List<DrHistoryDiagnosis> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            Map<Long, String> chineseDiagnosisGroup = new HashMap<>();
            boolean isGb21Diagnosis = MedicationRecom.RECOM_TYPE_CHINESE == medicationType;
            if(isGb21Diagnosis){
                Set<Long> ids = list.stream().map(DrHistoryDiagnosis::getDiagnosisId).collect(Collectors.toSet());
                List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(ids);
                chineseDiagnosisGroup = chineseDiagnoses.stream().collect(Collectors.toMap(ChineseDiagnosis::getId, ChineseDiagnosis::getGb21Name));
            }
            Map<Long, String> finalChineseDiagnosisGroup = chineseDiagnosisGroup;
            list.forEach(i-> {
                DiagnosisHistoryVO vo = new DiagnosisHistoryVO();
                vo.setHistoryDiagnosisId(i.getId());
                vo.setDiagnosisId(i.getDiagnosisId());
                vo.setDiagnosisName(isGb21Diagnosis ? finalChineseDiagnosisGroup.get(i.getDiagnosisId()) : i.getDiagnosisName());
                vo.setDiagnosisType(i.getDiagnosisType());
                vo.setDiagnosisRemark(i.getDiagnosisRemark());
                vos.add(vo);
            });
        }
        return vos;
    }

    @Override
    public List<DiagnosisHistoryVO> getDiagnosisHistoryListByRole(Long userId, Integer medicationType, Integer role) {
        List<DiagnosisHistoryVO> vos = new ArrayList<>();
        QueryWrapper<DrHistoryDiagnosis> queryWrapper = buildDiagnosisHistoryQueryWrapper(userId, medicationType, role, null);
        // 获取医生历史诊断列表  取前20
        List<DrHistoryDiagnosis> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            list.forEach(i-> {
                DiagnosisHistoryVO vo = new DiagnosisHistoryVO();
                vo.setHistoryDiagnosisId(i.getId());
                vo.setDiagnosisId(i.getDiagnosisId());
                vo.setDiagnosisName(i.getDiagnosisName());
                vo.setDiagnosisType(i.getDiagnosisType());
                vo.setDiagnosisRemark(i.getDiagnosisRemark());
                vos.add(vo);
            });
        }
        return vos;
    }

    private QueryWrapper<DrHistoryDiagnosis> buildDiagnosisHistoryQueryWrapper(Long userId, Integer medicationType, Integer role, Long doctorId){
        QueryWrapper<DrHistoryDiagnosis> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("DISTINCT id,diagnosis_id,diagnosis_name,diagnosis_type,diagnosis_remark");
        if (doctorId != null) {
            // 医生端查询逻辑
            queryWrapper.eq("doctor_id", doctorId);
        }else {
            // 非医生端查询逻辑
            queryWrapper.eq("business_id", userId);
            queryWrapper.eq("user_role", role);
        }
        queryWrapper.eq(medicationType != NO_IDENTIFY_TYPE, "diagnosis_type", medicationType);
        queryWrapper.orderByDesc("changed_at");
        queryWrapper.last(" limit 20");
        return queryWrapper;
    }

    @Override
    public void clearDiagnosisHistory(Long doctorId, Integer medicationType) {
        LambdaQueryWrapper<DrHistoryDiagnosis> queryWrapper = Wrappers.<DrHistoryDiagnosis>lambdaQuery()
                .eq(DrHistoryDiagnosis::getDoctorId, doctorId);
//                .eq(DrHistoryDiagnosis::getDiagnosisType, medicationType)
        //区分中西医时  拼接类型参数
        if (medicationType != NO_IDENTIFY_TYPE){
            queryWrapper.eq(DrHistoryDiagnosis::getDiagnosisType, medicationType);
        }
        this.remove(queryWrapper);
    }

    @Override
    public void clearDiagnosisHistoryByRole(Long userId, Integer medicationType, Integer role) {
        LambdaQueryWrapper<DrHistoryDiagnosis> queryWrapper = Wrappers.<DrHistoryDiagnosis>lambdaQuery().eq(DrHistoryDiagnosis::getBusinessId, userId)
//                .eq(DrHistoryDiagnosis::getDiagnosisType, medicationType)
                .eq(DrHistoryDiagnosis::getUserRole, role);

        //区分中西医时  拼接类型参数
        if (medicationType != NO_IDENTIFY_TYPE){
            queryWrapper.eq(DrHistoryDiagnosis::getDiagnosisType, medicationType);
        }
        this.remove(queryWrapper);
    }

    /**
     * 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
     *
     * @param vos
     * @author liuqiuyi
     * @date 2023/5/18 19:51
     */
    @Override
    public void replaceWesternDiagnosisId(List<DiagnosisHistoryVO> vos) {
        if (CollectionUtil.isEmpty(vos)) {
            return;
        }
        // 1.筛选出西医的诊断
        Set<Long> westernDiagnosisIdList = vos.stream()
                .filter(diagnosisHistoryVO -> Objects.equals(diagnosisHistoryVO.getDiagnosisType(), MedicationRecom.RECOM_TYPE_WESTERN))
                .map(DiagnosisHistoryVO::getDiagnosisId)
                .collect(Collectors.toSet());
        // 2.校验是否为最新的ICD-10的西药诊断
        Map<String, Long> latestWesternDiagnosisMap = diagnosisManageService.queryLatestWesternDiagnosisByIds(westernDiagnosisIdList);
        if (CollectionUtil.isEmpty(latestWesternDiagnosisMap)) {
            return;
        }
        // 3.如果存在最新的ICD-10的西医编码，更新历史诊断数据，将id更新为最新的
        vos.forEach(diagnosisHistoryVO -> {
            if (Objects.equals(diagnosisHistoryVO.getDiagnosisType(), MedicationRecom.RECOM_TYPE_WESTERN)
                    && latestWesternDiagnosisMap.containsKey(diagnosisHistoryVO.getDiagnosisName())) {
                // 记录老的诊断信息
                Long oldDiagnosisId = diagnosisHistoryVO.getDiagnosisId();
                Long newDiagnosisId = latestWesternDiagnosisMap.get(diagnosisHistoryVO.getDiagnosisName());
                if (ObjectUtil.notEqual(oldDiagnosisId, newDiagnosisId)) {
                    DrHistoryDiagnosis drHistoryDiagnosis = new DrHistoryDiagnosis();
                    drHistoryDiagnosis.setId(diagnosisHistoryVO.getHistoryDiagnosisId());
                    drHistoryDiagnosis.setDiagnosisId(newDiagnosisId);
                    drHistoryDiagnosis.setChangedBy("system");
                    drHistoryDiagnosis.setChangedAt(new Date());
                    baseMapper.updateById(drHistoryDiagnosis);
                    diagnosisHistoryVO.setDiagnosisId(newDiagnosisId);
                    log.info("历史诊断信息接口，系统已经将西医诊断： {} 的诊断id由 {} 变更为 {}", diagnosisHistoryVO.getDiagnosisName(), oldDiagnosisId, newDiagnosisId);
                }
            }
        });
    }

    @Override
    public List<CommonlyUseDiagnosisVO> getCommonlyUseDiagnosisList(Long doctorId, Integer medicationType) {
        log.info("getCommonlyUseDiagnosisList doctorId:{}--medicationType:{}", doctorId, medicationType);
        // 查询近一年的诊断/证型记录
        List<DiagnosisVO> doctorCommonlyUseDiagnosisIds = getDoctorCommonlyUseDiagnosis(doctorId, medicationType);

        // 查询科室关联常用诊断/证型
        List<DiagnosisVO> deptCommonlyUseDiagnosis = getDeptCommonlyUseDiagnosis(doctorId, medicationType);

        // 排序规则
        return dynamicCalcDiagnosis(doctorCommonlyUseDiagnosisIds, deptCommonlyUseDiagnosis, medicationType);
    }

    private List<CommonlyUseDiagnosisVO> getCommonlyChineseDiagnosis(Set<Long> diagnosisSet) {
        if (CollUtil.isEmpty(diagnosisSet)){
            return Lists.newArrayList();
        }
        List<CommonlyUseDiagnosisVO> commonlyUseDiagnosisVos;
        List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(diagnosisSet);
        commonlyUseDiagnosisVos = chineseDiagnoses.stream().map(c -> {
            CommonlyUseDiagnosisVO commonlyUseDiagnosisVO = new CommonlyUseDiagnosisVO();
            commonlyUseDiagnosisVO.setDiagnosisId(c.getId());
            commonlyUseDiagnosisVO.setDiagnosisName(c.getGb21Name());
            commonlyUseDiagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            commonlyUseDiagnosisVO.setCode(c.getGb21Code());
            return commonlyUseDiagnosisVO;
        }).collect(Collectors.toList());

        //再排序
        List<CommonlyUseDiagnosisVO> orderCommonlyUseDiagnosisVos = new ArrayList<>();
        diagnosisSet.forEach(diagnosisId -> {
            for (CommonlyUseDiagnosisVO commonlyUseDiagnosisVO : commonlyUseDiagnosisVos) {
                if (Objects.equals(commonlyUseDiagnosisVO.getDiagnosisId(), diagnosisId)) {
                    orderCommonlyUseDiagnosisVos.add(commonlyUseDiagnosisVO);
                    break;
                }
            }
        });
        return orderCommonlyUseDiagnosisVos;
    }

    private List<CommonlyUseDiagnosisVO> getCommonlyDiagnosis(Set<Long> diagnosisSet) {
        if (CollUtil.isEmpty(diagnosisSet)){
            return Lists.newArrayList();
        }
        List<CommonlyUseDiagnosisVO> commonlyUseDiagnosisVos;
        List<DrStandardDiagnosis> standardDiagnoses = standardDiagnosisDao.findByIds(diagnosisSet);
        commonlyUseDiagnosisVos = standardDiagnoses.stream().map(s -> {
            CommonlyUseDiagnosisVO commonlyUseDiagnosisVO = new CommonlyUseDiagnosisVO();
            commonlyUseDiagnosisVO.setDiagnosisId(s.getId());
            commonlyUseDiagnosisVO.setDiagnosisName(s.getName());
            commonlyUseDiagnosisVO.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            commonlyUseDiagnosisVO.setCode(s.getMainCode());
            return commonlyUseDiagnosisVO;
        }).collect(Collectors.toList());
        //再排序
        List<CommonlyUseDiagnosisVO> orderCommonlyUseDiagnosisVos = new ArrayList<>();
        diagnosisSet.forEach(diagnosisId -> {
            for (CommonlyUseDiagnosisVO commonlyUseDiagnosisVO : commonlyUseDiagnosisVos) {
                if (Objects.equals(commonlyUseDiagnosisVO.getDiagnosisId(), diagnosisId)) {
                    orderCommonlyUseDiagnosisVos.add(commonlyUseDiagnosisVO);
                    break;
                }
            }
        });
        return orderCommonlyUseDiagnosisVos;
    }

    private List<DiagnosisVO> getDoctorCommonlyUseDiagnosis(Long doctorId, Integer medicationType) {
        Date recordTime = DateUtil.offsetMonth(new Date(), -queryTimeLimit);
        String queryTime = DateUtil.beginOfDay(recordTime).toString();
        List<DoctorDiagnosisInfoVO> diagnosisInfoVOS = medicationRecomService.getHistoryDiagnosisRecord(doctorId, medicationType, queryTime);
        return diagnosisInfoVOS.stream().map(d -> {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(d.getDiagnosisId());
            diagnosisVO.setName(d.getDiagnosisName());
            diagnosisVO.setDiagnosisType(d.getDiagnosisType());
            return diagnosisVO;
        }).collect(Collectors.toList());
    }

    private List<CommonlyUseDiagnosisVO> dynamicCalcDiagnosis(List<DiagnosisVO> doctorCommonlyUseDiagnosisIds, List<DiagnosisVO> deptCommonlyUseDiagnosis, Integer medicationType) {

        List<DiagnosisVO> margeDiagnosis = new ArrayList<>();
        margeDiagnosis.addAll(doctorCommonlyUseDiagnosisIds);
        margeDiagnosis.addAll(deptCommonlyUseDiagnosis);

        List<CommonlyUseDiagnosisVO> commonlyUseDiagnosisVOS = new ArrayList<>();
        if (Objects.equals(medicationType, DiagnosisConstant.DIAGNOSIS)) {
            List<Long> diagnosisSet = margeDiagnosis.stream().map(DiagnosisVO::getId).collect(Collectors.toList());
            commonlyUseDiagnosisVOS = getCommonlyDiagnosis(new LinkedHashSet<>(diagnosisSet));
        } else if (Objects.equals(medicationType, DiagnosisConstant.CHINESE_DIAGNOSIS)) {
            List<Long> diagnosisSet = margeDiagnosis.stream().map(DiagnosisVO::getId).collect(Collectors.toList());
            commonlyUseDiagnosisVOS = getCommonlyChineseDiagnosis(new LinkedHashSet<>(diagnosisSet));
        } else {
            Set<Long> diagnosisSet = margeDiagnosis.stream().filter(diagnosisVO -> Objects.equals(diagnosisVO.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS)).map(DiagnosisVO::getId).collect(Collectors.toSet());
            Set<Long> chineseDiagnosisSet = margeDiagnosis.stream().filter(diagnosisVO -> Objects.equals(diagnosisVO.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS)).map(DiagnosisVO::getId).collect(Collectors.toSet());
            List<CommonlyUseDiagnosisVO> commonlyDiagnosis = getCommonlyDiagnosis(diagnosisSet);
            List<CommonlyUseDiagnosisVO> commonlyChineseDiagnosis = getCommonlyChineseDiagnosis(chineseDiagnosisSet);
            commonlyUseDiagnosisVOS.addAll(commonlyDiagnosis);
            commonlyUseDiagnosisVOS.addAll(commonlyChineseDiagnosis);
        }

        //commonlyUseDiagnosisVOS中如果是诊断，找出MainCode相同的诊断的id，如果是中文诊断，找出Gb21Code相同的诊断的id
        duplicateDataDeal(doctorCommonlyUseDiagnosisIds, deptCommonlyUseDiagnosis, commonlyUseDiagnosisVOS);


        Set<Pair<Long, Integer>> deptSet = deptCommonlyUseDiagnosis.stream()
                .map(dvo -> Pair.of(dvo.getId(), dvo.getDiagnosisType()))
                .collect(Collectors.toSet());

        List<DiagnosisVO> filteredDoctor = doctorCommonlyUseDiagnosisIds.stream()
                .filter(dvo -> !deptSet.contains(Pair.of(dvo.getId(), dvo.getDiagnosisType())))
                .collect(Collectors.toList());





        //获取医生查询诊断数量限制
        Integer num = queryLimitMap.get(UserUtil.getUserId());
        if (Objects.isNull(num)) {
            num = queryDefaultLimit;
        }

        // 计算配额（总数不超过默认值）
        int deptQuota = deptCommonlyUseDiagnosis.size();
        int personalMax = Math.min(filteredDoctor.size(), num - deptQuota);

        // 构建结果
        List<DiagnosisVO> result = new ArrayList<>();
        result.addAll(deptCommonlyUseDiagnosis.subList(0, deptQuota));
        result.addAll(filteredDoctor.subList(0, personalMax));


        //再排序
        List<CommonlyUseDiagnosisVO> orderCommonlyUseDiagnosisVOS = new ArrayList<>();
        for (DiagnosisVO d : result) {
            for (CommonlyUseDiagnosisVO commonlyUseDiagnosisVO : commonlyUseDiagnosisVOS) {
                if (Objects.equals(commonlyUseDiagnosisVO.getDiagnosisId(), d.getId())) {
                    orderCommonlyUseDiagnosisVOS.add(commonlyUseDiagnosisVO);
                    break;
                }
            }
        }
        return orderCommonlyUseDiagnosisVOS;
    }

    private void duplicateDataDeal(List<DiagnosisVO> doctorCommonlyUseDiagnosisIds, List<DiagnosisVO> deptCommonlyUseDiagnosis, List<CommonlyUseDiagnosisVO> commonlyUseDiagnosisVOS) {

        Map<String, List<CommonlyUseDiagnosisVO>> map = commonlyUseDiagnosisVOS.stream()
                .collect(Collectors.groupingBy(CommonlyUseDiagnosisVO::getCode, LinkedHashMap::new, Collectors.toList()));

        map.forEach((k, v) -> {
            if (v.size() > 1) {
                //取出除了第一个的全部数据
                List<CommonlyUseDiagnosisVO> removeDiagnosis = v.subList(1, v.size());
                List<Long> diagnosisIds = removeDiagnosis.stream().map(CommonlyUseDiagnosisVO::getDiagnosisId).collect(Collectors.toList());
                //移出doctorCommonlyUseDiagnosisIds和deptCommonlyUseDiagnosis中id为diagnosisIds中的数据
                doctorCommonlyUseDiagnosisIds.removeIf(diagnosisVO -> diagnosisIds.contains(diagnosisVO.getId()));
                deptCommonlyUseDiagnosis.removeIf(diagnosisVO -> diagnosisIds.contains(diagnosisVO.getId()));
            }
        });
    }

    private List<DiagnosisVO> getDeptCommonlyUseDiagnosis(Long doctorId, Integer medicationType) {
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        if (Objects.isNull(doctorVO)) {
            throw new BusinessException("查询不到医生信息");
        }
        Integer num = queryLimitMap.get(UserUtil.getUserId());
        if (Objects.isNull(num)) {
            num = queryDefaultLimit;
        }
        LambdaQueryWrapper<CombinationPrescriptionCategoryEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CombinationPrescriptionCategoryEntity::getBusinessId, doctorVO.getDepartmentId())
                .in(CombinationPrescriptionCategoryEntity::getClassificationType, Objects.equals(medicationType, DiagnosisConstant.DIAGNOSIS) ?
                        CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS.getCode() :
                        Objects.equals(medicationType, DiagnosisConstant.CHINESE_DIAGNOSIS) ? CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_CHINESE_DIAGNOSIS.getCode() :
                                CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS.getCode(), CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_CHINESE_DIAGNOSIS.getCode())
                .eq(CombinationPrescriptionCategoryEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CombinationPrescriptionCategoryEntity::getSort)
                .last("limit " + num);
        List<CombinationPrescriptionCategoryEntity> list = combinationPrescriptionCategoryService.list(queryWrapper);
        return list.stream().map(l -> {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(l.getAssociationId());
            //表中无名称
            diagnosisVO.setDiagnosisType(CombinationPrescriptionCategoryEnum.DEPARTMENT_ASSOCIATED_COMMON_DIAGNOSIS.getCode().equals(l.getClassificationType()) ? DiagnosisConstant.DIAGNOSIS : DiagnosisConstant.CHINESE_DIAGNOSIS);
            return diagnosisVO;
        }).collect(Collectors.toList());
    }
}
