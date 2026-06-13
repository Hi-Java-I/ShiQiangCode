package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.DoctorUtil;
import com.drstrong.health.log.vo.HealthLogVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.domain.DrHospital;
import com.naiterui.ehp.bs.doctor.domain.DrOutpatientInfo;
import com.naiterui.ehp.bs.doctor.domain.HospitalDoctorMapping;
import com.naiterui.ehp.bs.doctor.dto.*;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.LogFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.PatientNoticeRecordHandler;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.DrHospitalMapper;
import com.naiterui.ehp.bs.doctor.mapper.DrOutpatientInfoMapper;
import com.naiterui.ehp.bs.doctor.request.HospitalMappingRequest;
import com.naiterui.ehp.bs.doctor.service.DrOutpatientInfoService;
import com.naiterui.ehp.bs.doctor.service.HospitalDoctorMappingService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.ILogService;
import com.naiterui.ehp.bs.doctor.utils.ScheduleConflictChecker;
import com.naiterui.ehp.bs.doctor.vo.DrOutpatientInfoOperationRecordVO;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DrOutpatientInfoServiceImpl extends ServiceImpl<DrOutpatientInfoMapper, DrOutpatientInfo> implements DrOutpatientInfoService {

    @Resource
    private IDoctorService doctorService;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private ILogService logService;

    @Resource
    private DrHospitalMapper drHospitalMapper;

    @Resource
    private HospitalDoctorMappingService hospitalDoctorMappingService;

    @Resource
    private LogFeignPlus logFeignPlus;

    @Resource
    private PatientNoticeRecordHandler patientNoticeRecordHandler;

    @Value("${doctor.out.patient.limit:5}")
    private Integer drOutpatientLimit;

    /**
     * 默认出诊时间 空
     */
//    public static final String DEFAULT_CONSULTATION_TIME = "{\"1\":[0,0,0],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}";

    @Override
    @Transactional
    public DrOutpatientInfoVO drOutpatientInfoAdd(DrOutpatientInfoAddDTO request) {
        // 1. 校验前置条件
        validateAddParam(request);

        // 2. 保存数据
        DrOutpatientInfo drOutpatientInfo = DrOutpatientInfo.buildDefault();
        drOutpatientInfo.setDoctorId(request.getDoctor().getId());
        drOutpatientInfo.setHospitalId(request.getHospitalId());
        drOutpatientInfo.setSimpleHospitalName(request.getSimpleHospitalName());
        drOutpatientInfo.setUcDoctorId(request.getUcDoctorId());
        drOutpatientInfo.setConsultationTime(DoctorUtil.NOT_SET_CONSULTATIONTIME);
        drOutpatientInfo.setRegisterFlag(DrOutpatientInfo.DEFAULT_REGISTER_FLAG);
        drOutpatientInfo.setCreatedBy(request.getUcUserId());
        this.save(drOutpatientInfo);

        // 3. 记录日志
        DrOutpatientInfoLogDTO drOutpatientInfoLogDTO = BeanUtil.toBean(request, DrOutpatientInfoLogDTO.class);
        drOutpatientInfoLogDTO.setOperation(HealthLogConstant.ACTION_ADD);
        logService.pushDrOutpatientInfoLog(drOutpatientInfoLogDTO);

        DrOutpatientInfo entity = this.getById(drOutpatientInfo.getId());

        // 构建返回体
        DrHospital drHospital = drHospitalMapper.selectById(entity.getHospitalId());
        DrOutpatientInfoVO vo = buildOutpatientInfoHospitalVO(request.getUcRole(), request.getUcUserId(), entity, drHospital);

        List<Long> relationHospitalIds = selectHospitalMappingIds(request.getUcDoctorId(), null);
        setHospitalSourceType(vo, relationHospitalIds);
        return vo;
    }

    @Override
    @Transactional
    public void drOutpatientInfoUpdate(List<DrOutpatientInfoDTO> request) {
        if (CollUtil.isEmpty(request)) {
            return;
        }

        // 1.校验参数
        Doctor doctor = validateEditParam(request);

        // 2.批量更新
        updateBatch(request, doctor);

        // 3. 记录日志
        DrOutpatientInfoLogDTO drOutpatientInfoLogDTO = BeanUtil.toBean(request.get(0), DrOutpatientInfoLogDTO.class);
        drOutpatientInfoLogDTO.setOperation(HealthLogConstant.ACTION_AUDIT);
        logService.pushDrOutpatientInfoLog(drOutpatientInfoLogDTO);

        // 发送mq 生成患者通知
        patientNoticeRecordHandler.patientNoticeRecordOutpatient(request.get(0).getUcDoctorId(), doctor, request.get(0).getUcUserId(), request.get(0).getUcRole());

    }

    @Override
    @Transactional
    public void drOutpatientInfoRemove(DrOutpatientInfoCommonDTO request) {
        // 校验权限
        checkPermissions(request.getUcDoctorId(), request.getUcUserId(), request.getUcRole());

        // 校验删除
        checkRemove(request);

        // 删除操作
        this.removeById(request.getDrOutpatientInfoId());

        // 记录日志
        DrOutpatientInfoLogDTO drOutpatientInfoLogDTO = BeanUtil.toBean(request, DrOutpatientInfoLogDTO.class);
        drOutpatientInfoLogDTO.setOperation(HealthLogConstant.ACTION_DELETE);
        logService.pushDrOutpatientInfoLog(drOutpatientInfoLogDTO);
    }

    private void checkRemove(DrOutpatientInfoCommonDTO request) {
        if (request.getDrOutpatientInfoId() == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "坐诊机构ID不能为空");
        }

        DrOutpatientInfo outpatientInfo = this.getById(request.getDrOutpatientInfoId());
        if (outpatientInfo == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "未查询到该坐诊机构");
        }
        if (!Objects.equals(outpatientInfo.getUcDoctorId(), request.getUcDoctorId())) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "医生ucId和坐诊机构不匹配");
        }
        if (Objects.equals(outpatientInfo.getFirstHospitalFlag(), YesNoEnum.YES.getValue())) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "第一执业医院不支持删除");
        }
    }

    @Override
    public DrOutpatientInfoVO drOutpatientInfoDetail(DrOutpatientInfoCommonDTO request) {
        if (request.getDrOutpatientInfoId() == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "坐诊机构ID不能为空");
        }

        Doctor doctor = doctorService.getDoctorByUcId(request.getUcDoctorId());
        if (doctor == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "医生不存在");
        }

        if (request.getDrOutpatientInfoId() <= 0) {
            // 处理查询第一执业医院信息
            if (doctor.getHospitalId() == null) {
                log.error("医生没有设置第一执业医院, doctorId={}", doctor.getId());
                return new DrOutpatientInfoVO();
            }
            DrHospital drHospital = drHospitalMapper.selectById(doctor.getHospitalId());
            return buildFirstHospitalVO(request, drHospital, doctor);
        }

        // 大于0时查询坐诊机构表
        DrOutpatientInfo drOutpatientInfo = this.getById(request.getDrOutpatientInfoId());
        if (drOutpatientInfo == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "未查询到该坐诊机构");
        }
        if (!drOutpatientInfo.getUcDoctorId().equals(request.getUcDoctorId())) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "参数不匹配");
        }

        // 构建返回体
        DrHospital drHospital = drHospitalMapper.selectById(drOutpatientInfo.getHospitalId());
        DrOutpatientInfoVO vo = buildOutpatientInfoHospitalVO(request.getUcRole(), request.getUcUserId(), drOutpatientInfo, drHospital);

        List<Long> relationHospitalIds = selectHospitalMappingIds(request.getUcDoctorId(), null);
        setHospitalSourceType(vo, relationHospitalIds);

        return vo;
    }

    @Override
    public List<DrOutpatientInfoVO> drOutpatientInfoList(DrOutpatientInfoCommonDTO request) {
        // 查询医生坐诊机构
        List<DrOutpatientInfo> drOutpatientInfos = this.selectByUcDoctorId(request.getUcDoctorId());
        Set<Long> outPatientHospitalIds = drOutpatientInfos.stream().map(DrOutpatientInfo::getHospitalId).collect(Collectors.toSet());

        // 查询医生信息  第一执业机构
        Doctor doctor = doctorService.getDoctorByUcId(request.getUcDoctorId());
        if (doctor == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "医生不存在");
        }

        // 处理空医院
        if (doctor.getHospitalId() == null) {
            return Collections.emptyList();
        }

        // 批量查询医院信息
        Map<Long, DrHospital> hospitalMap = getDrHospitalInfoMap(doctor.getHospitalId().longValue(), outPatientHospitalIds);

        // 优先处理坐诊机构信息
        List<DrOutpatientInfoVO> result = new ArrayList<>();
        fillOutpatientInfoHospital(request.getUcRole(), request.getUcUserId(), outPatientHospitalIds, drOutpatientInfos, hospitalMap, result);

        // 处理第一执业机构信息(如果坐诊机构中无 则需要补充  兼容坐诊机构中有和无第一执业医院两种情况)
        fillFirstHospital(request, result, doctor, hospitalMap);

        // 查询是否有his源数据
        List<Long> relationHospitalIds = selectHospitalMappingIds(request.getUcDoctorId(), null);
        result.forEach(i -> setHospitalSourceType(i, relationHospitalIds));
        return result;
    }

    private void setHospitalSourceType(DrOutpatientInfoVO vo, List<Long> relationHospitalIds) {
        vo.setSourceType(YesNoEnum.NO.getValue());
        if (CollectionUtil.isNotEmpty(relationHospitalIds) && relationHospitalIds.contains(vo.getHospitalId())) {
            vo.setSourceType(YesNoEnum.YES.getValue());
        }
    }

    private List<Long> selectHospitalMappingIds(Long ucDoctorId, Long doctorId) {
        List<Long> relationHospitalIds = new ArrayList<>();
        HospitalMappingRequest hospitalMappingRequest = new HospitalMappingRequest();
        hospitalMappingRequest.setUcDoctorId(ucDoctorId.toString());
        hospitalMappingRequest.setDoctorId(doctorId == null ? null : doctorId.toString());
        List<HospitalDoctorMapping> hospitalDoctorMappings = hospitalDoctorMappingService.queryHospitalMapping(hospitalMappingRequest);
        if (CollectionUtil.isNotEmpty(hospitalDoctorMappings)) {
            relationHospitalIds = hospitalDoctorMappings.stream().map(HospitalDoctorMapping::getHospitalId).distinct().collect(Collectors.toList());
            log.info("查询HIS医生和医院映射关系结果：ucDoctorId={}, doctorId={}, hospitalIds={}", ucDoctorId, doctorId, relationHospitalIds);
        }
        return relationHospitalIds;
    }

    private void fillFirstHospital(DrOutpatientInfoCommonDTO request, List<DrOutpatientInfoVO> result, Doctor doctor, Map<Long, DrHospital> hospitalMap) {
        Optional<DrOutpatientInfoVO> existRepeat = result.stream().filter(x -> x.getHospitalId() == doctor.getHospitalId().longValue()).findAny();
        if (!existRepeat.isPresent()) {
            DrHospital drHospital = hospitalMap.get(doctor.getHospitalId().longValue());
            DrOutpatientInfoVO vo = buildFirstHospitalVO(request, drHospital, doctor);
            result.add(0, vo);
        }
    }

    private DrOutpatientInfoVO buildFirstHospitalVO(DrOutpatientInfoCommonDTO request, DrHospital drHospital, Doctor doctor) {
        DrOutpatientInfoVO vo = new DrOutpatientInfoVO().setFirstHospitalFlag(YesNoEnum.YES.getValue())
                .setDoctorId(doctor.getId()).setUcDoctorId(doctor.getUcUserId()).setConsultationTime(doctor.getConsultationTime())
                .setDrOutpatientInfoId(0L).setRegisterFlag(doctor.getRegisterFlag()).setUcRole(request.getUcRole()).setUcUserId(request.getUcUserId());
        setHospitalInfoVO(drHospital, vo);
        return vo;
    }

    private void fillOutpatientInfoHospital(Integer role, Long ucUserId, Set<Long> outPatientHospitalIds, List<DrOutpatientInfo> drOutpatientInfos,
                                            Map<Long, DrHospital> hospitalMap, List<DrOutpatientInfoVO> result) {
        if (CollectionUtil.isNotEmpty(outPatientHospitalIds)) {
            drOutpatientInfos.forEach(drOutpatientInfo -> {
                DrHospital drHospital = hospitalMap.get(drOutpatientInfo.getHospitalId());
                if (Objects.nonNull(drHospital)) {
                    DrOutpatientInfoVO vo = buildOutpatientInfoHospitalVO(role, ucUserId, drOutpatientInfo, drHospital);
                    result.add(vo);
                }
            });
        }
    }

    private DrOutpatientInfoVO buildOutpatientInfoHospitalVO(Integer role, Long ucUserId, DrOutpatientInfo x, DrHospital drHospital) {
        DrOutpatientInfoVO vo = new DrOutpatientInfoVO();
        BeanUtil.copyProperties(x, vo);
        vo.setDrOutpatientInfoId(x.getId()).setUcRole(role).setUcUserId(ucUserId);
        setHospitalInfoVO(drHospital, vo);
        return vo;
    }

    private Map<Long, DrHospital> getDrHospitalInfoMap(Long firstHospitalId, Set<Long> outPatientHospitalIds) {
        Set<Long> allHospitalIds = new HashSet<>();
        allHospitalIds.add(firstHospitalId);
        if (CollectionUtil.isNotEmpty(outPatientHospitalIds)) {
            allHospitalIds.addAll(outPatientHospitalIds);
        }
        return getDrHospitalInfoMap(allHospitalIds);
    }

    private Map<Long, DrHospital> getDrHospitalInfoMap(Set<Long> allHospitalIds) {
        List<DrHospital> drHospitals = drHospitalMapper.selectList(Wrappers.<DrHospital>lambdaQuery().in(DrHospital::getId, allHospitalIds));
        return drHospitals.stream().collect(Collectors.toMap(DrHospital::getId, Function.identity(), (a, b) -> a));
    }

    private void setHospitalInfoVO(DrHospital drHospital, DrOutpatientInfoVO vo) {
        vo.setHospitalId(drHospital.getId()).setHospitalName(drHospital.getName())
                // sourceType 需要查询 hospital_doctor_mapping 表找到医生和医院映射关系
                .setSourceType(YesNoEnum.NO.getValue())
                .setHospitalAddress(drHospital.getAddress()).setCoordinate(drHospital.getCoordinate());
    }

    @Override
    public DrOutpatientInfoOperationRecordVO drOutpatientInfoLatestOperationRecord(DrOutpatientInfoOperationRecordDTO request) {
        List<HealthLogVO> healthLogVOS = logFeignPlus.queryLogEntry(HealthLogConstant.DR_OUT_PATIENT_INFO, request.getUcDoctorId().toString());

        if (CollectionUtil.isEmpty(healthLogVOS)) {
            return null;
        }
        healthLogVOS.sort(Comparator.comparing(HealthLogVO::getCreatedAt).reversed());
        HealthLogVO healthLogVO = healthLogVOS.get(0);
        DrOutpatientInfoOperationRecordVO operationRecordVO = BeanUtil.copyProperties(healthLogVO, DrOutpatientInfoOperationRecordVO.class);
        operationRecordVO.setOperationRole(healthLogVO.getUploaderType()).setOperationUcId(healthLogVO.getCreatedById())
                .setOperationTime(healthLogVO.getCreatedAt()).setOperationName(healthLogVO.getCreatedBy())
                .setOperation(healthLogVO.getContentMaps().get("operation")).setUcDoctorId(Long.valueOf(healthLogVO.getBusinessId()));
        operationRecordVO.setFormatOperationString(String.format("%s 由 %s-%s 更新", DateUtil.format(operationRecordVO.getOperationTime(), DatePattern.NORM_DATETIME_MINUTE_PATTERN),
                getAccountNameByCode(operationRecordVO.getOperationRole()), operationRecordVO.getOperationName()));
        return operationRecordVO;
    }

    private String getAccountNameByCode(Integer operationRole) {
        if (AccountTypeEnum.isDoctor(operationRole)) {
            return "医生";
        }
        if (AccountTypeEnum.isAssistant(operationRole)) {
            return "BD";
        }
        if (AccountTypeEnum.isDoctorAssistant(operationRole)) {
            return "健管";
        }
        return null;
    }

    /**
     * 查询非第一执业机构
     *
     * @param ucDoctorId
     * @return
     */
    @Override
    public List<DrOutpatientInfo> selectByUcDoctorId(Long ucDoctorId) {
        if (null == ucDoctorId) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<DrOutpatientInfo> queryWrapper = Wrappers.<DrOutpatientInfo>lambdaQuery()
                .in(DrOutpatientInfo::getUcDoctorId, ucDoctorId)
                .eq(DrOutpatientInfo::getDelFlag, YesNoEnum.NO.getValue());
        return list(queryWrapper);
    }


    private void updateBatch(List<DrOutpatientInfoDTO> request, Doctor doctor) {
        if (CollectionUtil.isEmpty(request)) {
            return;
        }

        request.forEach(dto -> {
            if (dto.getDrOutpatientInfoId() == null || dto.getDrOutpatientInfoId() <= 0) {
                LambdaUpdateWrapper<Doctor> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.in(Doctor::getId, doctor.getId());
                updateWrapper.set(Doctor::getConsultationTime, dto.getConsultationTime());
                updateWrapper.set(Doctor::getRegisterFlag, dto.getRegisterFlag());
                doctorMapper.update(null, updateWrapper);
                return;
            }

            LambdaUpdateWrapper<DrOutpatientInfo> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.in(DrOutpatientInfo::getId, dto.getDrOutpatientInfoId());
            updateWrapper.set(DrOutpatientInfo::getConsultationTime, dto.getConsultationTime());
            updateWrapper.set(DrOutpatientInfo::getRegisterFlag, dto.getRegisterFlag());
            updateWrapper.set(DrOutpatientInfo::getChangedBy, dto.getUcUserId());
            this.baseMapper.update(null, updateWrapper);
        });
    }

    private Doctor validateEditParam(List<DrOutpatientInfoDTO> request) {
        // 校验医生ID  不能一次性编辑多个医生
        List<Long> ucDoctorIds = request.stream().map(DrOutpatientInfoDTO::getUcDoctorId).distinct().collect(Collectors.toList());
        if (ucDoctorIds.size() > 1) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "医生id信息异常");
        }
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorIds.get(0));
        if (doctor == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "医生不存在");
        }

        // 校验权限
        checkPermissions(request.get(0).getUcDoctorId(), request.get(0).getUcUserId(), request.get(0).getUcRole());

//        request.forEach(dto -> {
//            if (StrUtil.isEmpty(dto.getConsultationTime()) || dto.getConsultationTime().equals("{}")) {
//                dto.setRegisterFlag(DrOutpatientInfo.DEFAULT_REGISTER_FLAG);
//            }
//        });

        // 校验 排班冲突
        boolean conflictFlag = ScheduleConflictChecker.checkScheduleConflict(request.stream().map(DrOutpatientInfoDTO::getConsultationTime).collect(Collectors.toList()));
//        boolean conflictFlag = ConsultationTimeUtil.hasTimeConflict(JSON.toJSONString(request.stream().map(DrOutpatientInfoDTO::getConsultationTime).collect(Collectors.toList())));

        if (Boolean.TRUE.equals(conflictFlag)) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "存在排班冲突，请检查");
        }

        return doctor;
    }

    public int removeById(Long id) {
        LambdaUpdateWrapper<DrOutpatientInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(DrOutpatientInfo::getId, id);
        updateWrapper.set(DrOutpatientInfo::getDelFlag, DelFlagEnum.YES.getValue());
        return this.baseMapper.update(null, updateWrapper);
    }

    @Override
    public List<DrOutpatientInfoVO> commonListOutpatientInfo(DrOutpatientInfoListDTO dto) {
        if (dto.getDrOutpatientInfoId() == null && dto.getHospitalId() == null && dto.getUcDoctorId() == null && CollectionUtil.isEmpty(dto.getDoctorIds())) {
            log.error("参数为空异常 会全表查询 直接返回空");
            return Collections.emptyList();
        }
        if (dto.getLimit() == null) {
            dto.setLimit(100);
        }
        List<DrOutpatientInfo> drOutpatientInfos = this.baseMapper.selectList(Wrappers.<DrOutpatientInfo>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(dto.getDoctorIds()), DrOutpatientInfo::getDoctorId, dto.getDoctorIds())
                .eq(dto.getDrOutpatientInfoId() != null, DrOutpatientInfo::getId, dto.getDrOutpatientInfoId())
                .eq(dto.getHospitalId() != null, DrOutpatientInfo::getHospitalId, dto.getHospitalId())
                .eq(dto.getUcDoctorId() != null, DrOutpatientInfo::getUcDoctorId, dto.getUcDoctorId())
                .last("LIMIT " + dto.getLimit())
        );

        if (CollectionUtil.isEmpty(drOutpatientInfos)) {
            return Collections.emptyList();
        }

        Set<Long> allHospitalIds = drOutpatientInfos.stream().map(DrOutpatientInfo::getHospitalId).collect(Collectors.toSet());
        Map<Long, DrHospital> hospitalMap = getDrHospitalInfoMap(allHospitalIds);

        List<DrOutpatientInfoVO> result = new ArrayList<>();
        fillOutpatientInfoHospital(null, null, allHospitalIds, drOutpatientInfos, hospitalMap, result);

        Map<Long, List<DrOutpatientInfoVO>> doctorMap = result.stream().collect(Collectors.groupingBy(DrOutpatientInfoVO::getUcDoctorId));
        for (Long ucDoctorId : doctorMap.keySet()) {
            // 查询是否有his源数据
            List<Long> relationHospitalIds = selectHospitalMappingIds(ucDoctorId, null);
            List<DrOutpatientInfoVO> drOutpatientInfoVOS = doctorMap.get(ucDoctorId);
            drOutpatientInfoVOS.forEach(i -> setHospitalSourceType(i, relationHospitalIds));
        }
        return result;
    }

    @Override
    public List<DrOutpatientInfo> listByHospitalIds(Collection<Long> hospitalIds) {
        if (CollectionUtil.isEmpty(hospitalIds)) {
            return new ArrayList<>();
        }
        return this.list(Wrappers.<DrOutpatientInfo>lambdaQuery().in(DrOutpatientInfo::getHospitalId, hospitalIds));
    }


    private void validateAddParam(DrOutpatientInfoAddDTO request) {
        // 校验权限
        checkPermissions(request.getUcDoctorId(), request.getUcUserId(), request.getUcRole());

        // 校验是否已添加机构
        validateHospital(request);
    }

    private void validateHospital(DrOutpatientInfoAddDTO request) {
        List<DrOutpatientInfo> drOutpatientInfos = this.selectByUcDoctorId(request.getUcDoctorId());
        Set<Long> hospitalIds = drOutpatientInfos.stream().map(DrOutpatientInfo::getHospitalId).collect(Collectors.toSet());
        Doctor doctor = doctorService.getDoctorByUcId(request.getUcDoctorId());
        if (doctor.getHospitalId() == null) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "请先完成备案再添加坐诊机构");
        }
        request.setDoctor(doctor);
        hospitalIds.add(doctor.getHospitalId().longValue());

        if (hospitalIds.contains(request.getHospitalId())) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "该机构已存在，无法提交！");
        }

        if (CollUtil.isNotEmpty(drOutpatientInfos) && hospitalIds.size() >= drOutpatientLimit) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "坐诊机构数量已达限制");
        }
    }

    private void checkPermissions(Long ucDoctorId, Long currentId, Integer userRole) {
        // 校验用户权限  1. 医生BD健管可编辑  其他人不行  2.医生编辑自己的  BD编辑绑定医生的  健管都可以
        if (!AccountTypeEnum.isDoctor(userRole) && !AccountTypeEnum.isAssistant(userRole) && !AccountTypeEnum.isDoctorAssistant(userRole)) {
            throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "暂无权限");
        }

        if (AccountTypeEnum.isDoctor(userRole)) {
            if (!Objects.equals(ucDoctorId, currentId)) {
                throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "暂无权限");
            }
        }

        if (AccountTypeEnum.isAssistant(userRole)) {
            BsUserInfo doctorBindBd = doctorService.getDoctorBindBd(ucDoctorId);
            if (!Objects.equals(currentId, doctorBindBd.getUcUserId())) {
                throw new com.naiterui.ehp.bp.support.exception.BusinessException(ExceptionCodes.FAILED, "暂无权限");
            }
        }
    }

}