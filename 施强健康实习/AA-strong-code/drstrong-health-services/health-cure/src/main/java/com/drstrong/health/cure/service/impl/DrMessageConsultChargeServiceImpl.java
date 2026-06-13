package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.dto.DoctorChargeDTO;
import com.drstrong.health.cure.entity.DrMessageConsultCharge;
import com.drstrong.health.cure.entity.PatientPersonalDoctor;
import com.drstrong.health.cure.facade.ConsultFeeConfigFacade;
import com.drstrong.health.cure.mapper.DrMessageConsultChargeMapper;
import com.drstrong.health.cure.service.IDrMessageConsultChargeService;
import com.drstrong.health.cure.service.IPatientPersonalDoctorService;
import com.drstrong.health.cure.vo.consult.SimpleConsultChargeVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生图文咨询收费设置表 服务实现类
 * </p>
 *
 * @author lixing
 * @since 2021-09-08
 */
@Deprecated
@Service
@Slf4j
public class DrMessageConsultChargeServiceImpl extends ServiceImpl<DrMessageConsultChargeMapper, DrMessageConsultCharge> implements IDrMessageConsultChargeService {


    /**
     * 全局诊费患者id
     */
    public static final Long GLOBAL_CHARGE_PATIENT_ID = 0L;

    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    PatientFacade patientFacade;

    @Autowired
    DrMessageConsultChargeMapper consultChargeMapper;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Autowired
    private ConsultFeeConfigFacade consultFeeConfigFacade;

    @Override
    public CommonResponse setDoctorGlobalCharge(Long doctorId, Integer price) {
        // 根据医生旧id获取医生用户中心id
        Result<UcUserIdVO> doctorResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build());
        if (!doctorResult.isSuccess() && Objects.nonNull(doctorResult.getData())) {
            throw new BusinessException("获取医生用户中心id失败");
        }
        Long ucDoctorId = doctorResult.getData().getUcDoctorId();
        DrMessageConsultCharge consultCharge = DrMessageConsultCharge.builder()
                .doctorId(doctorId)
                .patientId(GLOBAL_CHARGE_PATIENT_ID)
                .charge(price)
                .createdBy(String.valueOf(doctorId))
                .changedBy(String.valueOf(doctorId))
                .ucDoctorId(ucDoctorId)
                .ucPatientId(GLOBAL_CHARGE_PATIENT_ID)
                .build();
        List<DrMessageConsultCharge> consultCharges = new ArrayList<>();
        consultCharges.add(consultCharge);
        consultChargeMapper.batchSaveOrUpdate(consultCharges);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse setDoctorPatientCharge(DoctorChargeDTO doctorChargeDTO) {
        Long doctorId = doctorChargeDTO.getDoctorId();
        List<Long> patientIds = doctorChargeDTO.getPatientIds();
        Integer price = doctorChargeDTO.getPrice();

        // 根据医生旧id获取医生用户中心id
        Result<UcUserIdVO> doctorResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build());
        if (!doctorResult.isSuccess()) {
            throw new BusinessException("获取医生用户中心id失败");
        }
        Long ucDoctorId = doctorResult.getData().getUcDoctorId();
        // 根据患者旧id获取患者用户中心id
        Result<List<PatientVO>> patientIdsResult = patientFacade.selectPatientByPatientIds(patientIds);
        if (!patientIdsResult.isSuccess() && Objects.nonNull(patientIdsResult.getData())) {
            throw new BusinessException("获取患者信息失败");
        }
        List<PatientVO> patientVOS = patientIdsResult.getData();
        if (CollectionUtils.isEmpty(patientVOS)) {
            return CommonResponse.fail("未查询到对应的患者信息");
        }
        int size = patientVOS.size();
        if (size == 1) {
            PatientVO patientVO = patientVOS.get(0);
            String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, patientVO.getUcUserId());
            if (Boolean.TRUE.equals(redisTemplate.hasKey(consultKey))) {
                Integer consultStatus = ((Integer) redisTemplate.opsForHash().get(consultKey, ConsultConstant.CONSULT_STATUS_KEY));
                if (BusinessConstant.ConsultStatus.TO_BE_CONSULTED == consultStatus) {
                    return CommonResponse.fail("该患者存在未支付的问诊，不可修改诊费");
                }
                if (BusinessConstant.ConsultStatus.CONSULTING == consultStatus || BusinessConstant.ConsultStatus.TO_BE_ACCEPTED == consultStatus) {
                    return CommonResponse.fail("问诊中，不可修改诊费");
                }
            }
        }
        // 过滤掉正在问诊的患者
        List<PatientVO> patientVOList = patientVOS.stream().filter(patientVO -> !redisTemplate.hasKey(RedisKeyGenerator.genConsultKey(ucDoctorId, patientVO.getUcUserId()))).collect(Collectors.toList());
        List<DrMessageConsultCharge> consultCharges = new ArrayList<>();
        for (PatientVO patientVO : patientVOList) {
            DrMessageConsultCharge consultCharge = new DrMessageConsultCharge();
            consultCharge.setPatientId(patientVO.getId());
            consultCharge.setDoctorId(doctorId);
            consultCharge.setCharge(price);
            consultCharge.setCreatedBy(String.valueOf(doctorId));
            consultCharge.setChangedBy(String.valueOf(doctorId));
            consultCharge.setUcDoctorId(ucDoctorId);
            consultCharge.setUcPatientId(patientVO.getUcUserId());
            consultCharges.add(consultCharge);
        }
        if (consultCharges.size() > 0) {
            // 必须判断，如果list个数是0会抛异常
            // nested exception is org.apache.ibatis.executor.ExecutorException: Error preparing statement.
            // Cause: java.lang.StringIndexOutOfBoundsException: String index out of range: 96
            consultChargeMapper.batchSaveOrUpdate(consultCharges);
        }

        CommonResponse response = CommonResponse.success();
        String tip = "发起问诊后的患者，诊费修改不生效";
        if (size > patientVOList.size()) {
            response.setMsg(tip);
        }
        return response;
    }

    @Override
    public SimpleConsultChargeVO getDoctorFee(Long doctorId, Long patientId) {
        //查询诊费
        Integer price = 0;
        Wrapper<DrMessageConsultCharge> chargerWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getDoctorId, doctorId)
                .eq(DrMessageConsultCharge::getPatientId, patientId)
                .select(DrMessageConsultCharge::getCharge);
        DrMessageConsultCharge drMessageConsultCharge = this.getOne(chargerWrapper);

        if (drMessageConsultCharge != null) {
            price = drMessageConsultCharge.getCharge();
        } else {
            //查询医生的全局诊费
            Wrapper<DrMessageConsultCharge> globalWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                    .eq(DrMessageConsultCharge::getDoctorId, doctorId)
                    .eq(DrMessageConsultCharge::getPatientId, GLOBAL_CHARGE_PATIENT_ID).select(DrMessageConsultCharge::getCharge);
            DrMessageConsultCharge globalCharge = this.getOne(globalWrapper);
            if (globalCharge != null) {
                price = globalCharge.getCharge();
            }
        }
        // 查询是否被拉黑
        SimpleConsultChargeVO vo = SimpleConsultChargeVO.builder().doctorId(doctorId).patientId(patientId).charge(price).build();
        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getDoctorId, doctorId).eq(PatientPersonalDoctor::getPatientId, patientId));
        if (CollectionUtils.isNotEmpty(list)) {
            Integer relationFlag = list.get(0).getRelationFlag();
            vo.setBlockFlag(relationFlag == 1);
        }

        return vo;
    }

    @Override
    public SimpleConsultChargeVO getDoctorFeeByUcId(Long ucDoctorId, Long ucPatientId) {
        //查询诊费
        Integer price = 0;
        Wrapper<DrMessageConsultCharge> chargerWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                .eq(DrMessageConsultCharge::getUcPatientId, ucPatientId);
        List<DrMessageConsultCharge> drMessageConsultCharges = this.list(chargerWrapper);

        if (!CollectionUtils.isEmpty(drMessageConsultCharges)) {
            if (drMessageConsultCharges.size() > 1) {
                // 获取绑定医患关系对应的患者id。如果同时绑定了海南和桐庐取桐庐；如果只绑定了一个，就取当前这一个
                Result<Long> result = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
                if (result.isSuccess()) {
                    Long patientId = result.getData();
                    Optional<DrMessageConsultCharge> first = drMessageConsultCharges.stream()
                            .filter(drMessageConsultCharge -> patientId.equals(drMessageConsultCharge.getPatientId()))
                            .findFirst();
                    if (first.isPresent()) {
                        price = first.get().getCharge();
                    }
                }
            }else {
                price = drMessageConsultCharges.get(0).getCharge();
            }
        } else {
            //查询医生的全局诊费
            Wrapper<DrMessageConsultCharge> globalWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                    .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                    .eq(DrMessageConsultCharge::getUcPatientId, GLOBAL_CHARGE_PATIENT_ID)
                    .eq(DrMessageConsultCharge::getPatientId, GLOBAL_CHARGE_PATIENT_ID)
                    .select(DrMessageConsultCharge::getCharge);
            DrMessageConsultCharge globalCharge = this.getOne(globalWrapper);
            if (globalCharge != null) {
                price = globalCharge.getCharge();
            }
        }
        return SimpleConsultChargeVO.builder().doctorId(ucDoctorId).patientId(ucPatientId).charge(price).build();
    }

    @Override
    public List<SimpleConsultChargeVO> batchGetConsultChargeByDoctorIdsAndPatientIds(List<SimpleConsultChargeVO> list) {
        List<SimpleConsultChargeVO> resultList = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)){
            return resultList;
        }

        // 获取医患诊费map
        List<Long> patientIds = list.stream().map(SimpleConsultChargeVO::getPatientId).collect(Collectors.toList());
        Wrapper<DrMessageConsultCharge> patientWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .in(DrMessageConsultCharge::getPatientId, patientIds)
                .select(DrMessageConsultCharge::getDoctorId, DrMessageConsultCharge::getPatientId, DrMessageConsultCharge::getCharge);
        List<DrMessageConsultCharge> patientCharges = this.list(patientWrapper);
        if (CollectionUtils.isEmpty(patientCharges)) {
            return resultList;
        }
        Map<String, DrMessageConsultCharge> chargeMap = patientCharges.stream()
                .collect(Collectors.toMap(charge -> charge.getDoctorId() + ":" + charge.getPatientId(), Function.identity(), (v1, v2) -> v1));

        // 获取医生的全局诊费map
        List<Long> doctorIds = list.stream().map(SimpleConsultChargeVO::getDoctorId).collect(Collectors.toList());
        Wrapper<DrMessageConsultCharge> globalWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .in(DrMessageConsultCharge::getDoctorId, doctorIds)
                .eq(DrMessageConsultCharge::getPatientId, GLOBAL_CHARGE_PATIENT_ID)
                .select(DrMessageConsultCharge::getDoctorId, DrMessageConsultCharge::getPatientId, DrMessageConsultCharge::getCharge);
        List<DrMessageConsultCharge> globalCharges = this.list(globalWrapper);
        Map<Long, Integer> globalMap = null;
        if (!CollectionUtils.isEmpty(globalCharges)) {
            globalMap = globalCharges.stream()
                    .collect(Collectors.toMap(DrMessageConsultCharge::getDoctorId, DrMessageConsultCharge::getCharge, (v1, v2) -> v1));
        }

        for (SimpleConsultChargeVO vo : list) {
            String key = vo.getDoctorId() + ":" + vo.getPatientId();
            DrMessageConsultCharge drMessageConsultCharge = chargeMap.get(key);
            if (drMessageConsultCharge != null) {
                vo.setCharge(drMessageConsultCharge.getCharge());
            }else {
                // 如果医生没有给患者单独设置过诊费，则取医生的全局诊费
                if (!CollectionUtils.isEmpty(globalMap) ) {
                    Integer globalPrice = Optional.ofNullable(globalMap.get(vo.getDoctorId())).orElse(0);
                    vo.setCharge(globalPrice);
                }else {
                    vo.setCharge(0);
                }
            }
            resultList.add(vo);
        }
        return resultList;
    }

    @Override
    public Integer getDoctorFeeOrDefaultByUcId(Long ucDoctorId, Long ucPatientId) {
        log.info("getDoctorFeeOrDefaultByUcId 入参为：ucDoctorId: {}, ucPatientId: {}", ucDoctorId, ucPatientId);
        //查询诊费
        Integer price = 0;
        Wrapper<DrMessageConsultCharge> chargerWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                .eq(DrMessageConsultCharge::getUcPatientId, ucPatientId);
        List<DrMessageConsultCharge> drMessageConsultCharges = this.list(chargerWrapper);

        if (!CollectionUtils.isEmpty(drMessageConsultCharges)) {
            price = drMessageConsultCharges.get(0).getCharge();
        } else {
            //查询医生的全局诊费
            Wrapper<DrMessageConsultCharge> globalWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                    .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                    .eq(DrMessageConsultCharge::getUcPatientId, GLOBAL_CHARGE_PATIENT_ID)
                    .eq(DrMessageConsultCharge::getPatientId, GLOBAL_CHARGE_PATIENT_ID)
                    .select(DrMessageConsultCharge::getCharge);
            DrMessageConsultCharge globalCharge = this.getOne(globalWrapper);
            if (globalCharge != null) {
                price = globalCharge.getCharge();
            }
        }
        return price;
    }

    @Override
    public Map<Long, Integer> getDoctorFeeOrDefaultListByUcId(Long ucDoctorId, Set<Long> ucPatientIds) {
        log.info("getDoctorFeeOrDefaultListByUcId 入参为：ucDoctorId: {}, ucPatientIds: {}", ucDoctorId, ucPatientIds);
        Map<Long, Integer> map = new HashMap<>();
        Map<Long, List<DrMessageConsultCharge>> chargeMap = new HashMap<>();
        Wrapper<DrMessageConsultCharge> chargerWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                .in(DrMessageConsultCharge::getUcPatientId, ucPatientIds);
        List<DrMessageConsultCharge> drMessageConsultCharges = this.list(chargerWrapper);
        //查询医生的全局诊费
        Wrapper<DrMessageConsultCharge> globalWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                .eq(DrMessageConsultCharge::getUcPatientId, GLOBAL_CHARGE_PATIENT_ID)
                .eq(DrMessageConsultCharge::getPatientId, GLOBAL_CHARGE_PATIENT_ID)
                .select(DrMessageConsultCharge::getCharge);
        DrMessageConsultCharge globalCharge = this.getOne(globalWrapper);
        if (CollectionUtil.isNotEmpty(drMessageConsultCharges)) {
            chargeMap = drMessageConsultCharges.stream().collect(Collectors.groupingBy(DrMessageConsultCharge::getUcPatientId));
        }
        for (Long ucPatientId : ucPatientIds) {
            List<DrMessageConsultCharge> innerDrMessageConsultCharges = Collections.emptyList();
            //查询诊费
            Integer price = 0;
            if (CollectionUtil.isNotEmpty(chargeMap)) {
                innerDrMessageConsultCharges = chargeMap.get(ucPatientId);
            }
            if (CollectionUtil.isNotEmpty(innerDrMessageConsultCharges)) {
                price = innerDrMessageConsultCharges.get(0).getCharge();
            } else {
                // 全局诊费
                if (globalCharge != null) {
                    price = globalCharge.getCharge();
                }
            }
            map.put(ucPatientId, price);
        }
        return map;
    }

    @Override
    public Map<Long, List<CureConsultFeeResponse>> getDoctorFeeOrDefaultListByUcIdNew(Long ucDoctorId, Set<Long> ucPatientIds) {
        try {
            log.info("getDoctorFeeOrDefaultListByUcIdNew 入参为：ucDoctorIds: {}, ucPatientIds: {}", ucDoctorId, ucPatientIds);
            CureChargeFeeRequest request = CureChargeFeeRequest.builder()
                    .ucDoctorId(ucDoctorId)
                    .ucPatientIds(ucPatientIds)
                    .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                    .build();
            List<CureConsultFeeResponse> cureConsultFeeResponses = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorId(request);
            // 根据患者ucid进行区分
            Map<Long, List<CureConsultFeeResponse>> patientIdMap = CollectionUtils.isEmpty(cureConsultFeeResponses) ? Maps.newHashMap() : cureConsultFeeResponses.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
            if (!patientIdMap.isEmpty()) {
                return patientIdMap;
            }
            // 医生初始配置
            CureChargeFeeRequest requestDoctor = CureChargeFeeRequest.builder()
                    .ucDoctorId(ucDoctorId)
                    .ucPatientId(GLOBAL_CHARGE_PATIENT_ID)
                    .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                    .build();
            List<CureConsultFeeResponse> doctorDefaultList = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorId(requestDoctor);
            Map<Long, List<CureConsultFeeResponse>> doctorDefault = CollectionUtils.isEmpty(doctorDefaultList) ? Maps.newHashMap() : doctorDefaultList.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
            if (!doctorDefault.isEmpty()) {
                return doctorDefault;
            }
            // 全局配置
            CureChargeFeeRequest globalRequest = CureChargeFeeRequest.builder()
                    .ucDoctorId(GLOBAL_CHARGE_PATIENT_ID)
                    .ucPatientId(GLOBAL_CHARGE_PATIENT_ID)
                    .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                    .build();
            List<CureConsultFeeResponse> globalList = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorId(globalRequest);
            return CollectionUtils.isEmpty(globalList) ? Maps.newHashMap() : globalList.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
        } catch (Exception e) {
            log.error("getDoctorFeeOrDefaultListByUcIdNew 获取患者咨询费错误, ucDoctorId: {}, ucPatientIds: {}, error:{}", ucDoctorId, ucPatientIds, e);
            return Maps.newHashMap();
        }
    }

    @Override
    public Map<Long, List<CureConsultFeeResponse>> getDoctorFeeListByUcIdNew(Long ucDoctorId, Set<Long> ucPatientIds) {
        try {
            log.info("getDoctorFeeOrDefaultListByUcIdNew 入参为：ucDoctorId: {}, ucPatientIds: {}", ucDoctorId, ucPatientIds);
            CureChargeFeeRequest request = CureChargeFeeRequest.builder()
                    .ucDoctorId(ucDoctorId)
                    .ucPatientIds(ucPatientIds)
                    .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                    .build();
            List<CureConsultFeeResponse> cureConsultFeeResponses = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorId(request);
            // 根据患者ucid进行区分
            return CollectionUtils.isEmpty(cureConsultFeeResponses) ? Maps.newHashMap() : cureConsultFeeResponses.stream().collect(Collectors.groupingBy(CureConsultFeeResponse::getUcPatientId));
        } catch (Exception e) {
            log.error("getDoctorFeeOrDefaultListByUcIdNew 获取患者咨询费错误, ucDoctorId: {}, ucPatientIds: {}, error:{}", ucDoctorId, ucPatientIds, e);
            return Maps.newHashMap();
        }
    }

    @Override
    public Map<Long, Integer> getChargeSetDefaultOrDoctor(Long ucDoctorId, Set<Long> ucPatientIds) {
        log.info("getChargeSetDefaultOrDoctor 入参为：ucDoctorId: {}, ucPatientIds: {}", ucDoctorId, ucPatientIds);
        Map<Long, Integer> map = Maps.newHashMap();
        Map<Long, List<DrMessageConsultCharge>> chargeMap = Maps.newHashMap();
        Wrapper<DrMessageConsultCharge> chargerWrapper = Wrappers.<DrMessageConsultCharge>lambdaQuery()
                .eq(DrMessageConsultCharge::getUcDoctorId, ucDoctorId)
                .in(DrMessageConsultCharge::getUcPatientId, ucPatientIds);
        List<DrMessageConsultCharge> drMessageConsultCharges = this.list(chargerWrapper);
        if (CollectionUtil.isNotEmpty(drMessageConsultCharges)) {
            chargeMap = drMessageConsultCharges.stream().collect(Collectors.groupingBy(DrMessageConsultCharge::getUcPatientId));
        }
        for (Long ucPatientId : ucPatientIds) {
            //查询诊费来源 0默认，1医生设置
            int chargeSource = 0;
            List<DrMessageConsultCharge> consultCharges = chargeMap.get(ucPatientId);
            // 只要查询到记录，那就说明医生有设置过，那就是医生设置的金额
            if (CollectionUtil.isNotEmpty(consultCharges)) {
                chargeSource = 1;
            }
            map.put(ucPatientId, chargeSource);
        }
        return map;
    }
}
