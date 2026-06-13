package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.dto.prescription.AddInstanceRelationDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.MedicationRecommendationMessage;
import com.drstrong.health.common.im.PrescriptionInstanceMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.HealthPresciptionSendItem;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.RelationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.bo.SavePrescriptionParamCacheBO;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.HealthSendVO;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.dto.XuFangRemindBacklogDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.MallPrescriptionHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.impl.HealthPrescriptionServiceImpl;
import com.naiterui.ehp.bs.recommend.service.prescription.IChinesePrescriptionInfoService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.MedicationPlanVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

/**
 * <p>
 * 处方实例关联表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-21
 */
@Service
@Slf4j
public class IPrescriptionInstanceRelationServiceImpl extends ServiceImpl<PrescriptionInstanceRelationMapper, PrescriptionInstanceRelation> implements IPrescriptionInstanceRelationService {

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    RedisTemplate<String, Integer> integerRedisTemplate;

    @Resource
    private IMedicationRecomDiagnosisDao recomDiagnosisDao;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Resource
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IPrescriptionBusinessRelationService businessRelationService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private IMedicationRecomDao medicationRecomDao;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private IDrMedicationRecomOfflineService medicationRecomOfflineService;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private IDrHealthPrescriptionDetailDao healthDetailsDao;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private IDrMedicationRecomDiagnosisService diagnosisService;

    @Resource
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private HealthPrescriptionServiceImpl healthPrescriptionServiceImpl;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Resource
    private IRecomCreaterService recomCreaterService;

    @Resource
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private ImServiceApi imServiceApi;

    @Autowired
    private MallPrescriptionHandler mallPrescriptionHandler;

    @Resource
    private RecomUtil recomUtil;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private IRecomAuditLogDao recomAuditLogDao;

    @Resource
    private ILogService logService;

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Override
    public List<PrescriptionInstanceRelation> listByParentSn(String parentInstanceSn) {
        if (StrUtil.isBlank(parentInstanceSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> otherWrapperThis = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, parentInstanceSn)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(otherWrapperThis);
    }

    @Override
    public List<PrescriptionInstanceRelation> listByParentSn(Set<String> parentInstanceSnList) {
        if (CollUtil.isEmpty(parentInstanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> otherWrapperThis = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, parentInstanceSnList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(otherWrapperThis);
    }

    @Override
    public List<PrescriptionInstanceRelation> listParentByParentSn(Set<String> parentInstanceSnList) {
        if (CollUtil.isEmpty(parentInstanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> otherWrapperThis = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, parentInstanceSnList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(otherWrapperThis);
    }

    @Override
    public List<PrescriptionInstanceRelation> queryOtherSonInstanceBySn(String instanceSn) {
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapperThis = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceSn, instanceSn)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .last("LIMIT 1");
        PrescriptionInstanceRelation thisInstanceSn = this.getOne(queryWrapperThis);
        Assert.isTrue(Objects.nonNull(thisInstanceSn), () -> new com.drstrong.health.common.exception.BusinessException("查询不到实例"));
        if (StringUtils.isBlank(thisInstanceSn.getParentSn())) {
            return Collections.singletonList(thisInstanceSn);
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> otherWrapperThis = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, thisInstanceSn.getParentSn())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(otherWrapperThis);
    }

    @Override
    public Boolean allSend(String instanceSn) {
        PrescriptionInstanceRelation thisInstanceSn = this.getOne(
                Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                        .eq(PrescriptionInstanceRelation::getInstanceSn, instanceSn)
                        .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                        .last("LIMIT 1")
        );
        Assert.isTrue(Objects.nonNull(thisInstanceSn), () -> new com.drstrong.health.common.exception.BusinessException("查询不到实例"));
        if (StringUtils.isBlank(thisInstanceSn.getParentSn())) {
            return Objects.equals(thisInstanceSn.getSendState(), 1) ? Boolean.TRUE : Boolean.FALSE;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> fatherQuery = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, thisInstanceSn.getParentSn())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .last("LIMIT 1");
        PrescriptionInstanceRelation father = this.getOne(fatherQuery);
        return Objects.nonNull(father) && Objects.equals(father.getSendState(), 1) ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    public PrescriptionInstanceRelation queryByInstanceId(Long instanceId) {
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceId, instanceId)
                .ne(PrescriptionInstanceRelation::getInstanceBusinessType, PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
        return this.getOne(queryWrapper);
    }

    /**
     * 查询处方实例
     *
     * @param instanceId
     * @param instanceType
     * @return
     */
    @Override
    public PrescriptionInstanceRelation queryByInstanceIdAndInstanceType(Long instanceId, Integer instanceType) {
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceId, instanceId)
                .eq(PrescriptionInstanceRelation::getInstanceType, instanceType)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(queryWrapper);
    }

    @Override
    public List<PrescriptionInstanceRelation> queryByInstanceIdsAndInstanceTypes(Set<Long> instanceIds, Set<Integer> instanceTypes, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(instanceIds) || CollectionUtil.isEmpty(instanceTypes)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> lambdaQueryWrapper = new LambdaQueryWrapper<PrescriptionInstanceRelation>().in(PrescriptionInstanceRelation::getInstanceId, instanceIds)
                .in(PrescriptionInstanceRelation::getInstanceType, instanceTypes)
                .eq(ObjectUtil.isNotNull(ucDoctorId), PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.baseMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public PrescriptionInstanceRelation queryByInstanceSn(String instanceSn) {
        if (StringUtils.isBlank(instanceSn)) {
            return null;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceSn, instanceSn);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<PrescriptionInstanceRelationResponse> queryParentByInstanceSns(Set<String> instanceSns) {
        log.info("查询处方实例关联表，参数为：{}", JSONUtil.toJsonStr(instanceSns));
        List<PrescriptionInstanceRelationResponse> response = Lists.newArrayList();
        if (CollectionUtil.isEmpty(instanceSns)) {
            return response;
        }
        List<PrescriptionInstanceRelation> list = this.list(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, instanceSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, YesNoEnum.NO.getValue()));
        if (CollectionUtil.isNotEmpty(list)) {
            Set<String> parentSns = list.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toSet());
            if (CollectionUtil.isNotEmpty(parentSns)) {
                List<PrescriptionInstanceRelation> parentRelations = this.list(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                        .in(PrescriptionInstanceRelation::getInstanceSn, parentSns)
                        .eq(PrescriptionInstanceRelation::getInstanceType, 0)
                        .eq(PrescriptionInstanceRelation::getDelFlag, YesNoEnum.NO.getValue()));

                if (CollectionUtil.isNotEmpty(parentRelations)) {
                    response = BeanUtil.copyToList(parentRelations, PrescriptionInstanceRelationResponse.class);
                }
            }
        }
        log.info("查询处方实例关联表，参数为：{}, response={}", JSONUtil.toJsonStr(instanceSns), response);
        return response;
    }

    @Override
    public Map<String, Long> batchQueryParentSnTime(Set<String> instanceSns) {
        log.info("查询处方的父处方开方时间, 参数为：{}", JSONUtil.toJsonStr(instanceSns));
        Map<String, Long> response = Maps.newHashMap();
        if (CollectionUtil.isEmpty(instanceSns)) {
            return response;
        }
        List<PrescriptionInstanceRelation> list = this.list(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, instanceSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, YesNoEnum.NO.getValue()));
        Map<String, String> instanceToParentSnMap = list.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, PrescriptionInstanceRelation::getParentSn));
        Map<String, PrescriptionInstanceRelation> parentMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(list)) {
            Set<String> parentSns = list.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toSet());
            if (CollectionUtil.isNotEmpty(parentSns)) {
                List<PrescriptionInstanceRelation> parentRelations = this.list(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                        .in(PrescriptionInstanceRelation::getInstanceSn, parentSns)
                        .eq(PrescriptionInstanceRelation::getInstanceType, 0)
                        .eq(PrescriptionInstanceRelation::getDelFlag, YesNoEnum.NO.getValue()));
                parentMap = parentRelations.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, Function.identity(), (a, b) -> a));

            }
        }
        for (String instanceSn : instanceSns) {
            String parentSn = instanceToParentSnMap.get(instanceSn);
            if (StrUtil.isNotEmpty(parentSn)) {
                PrescriptionInstanceRelation instanceRelation = parentMap.get(parentSn);
                if (instanceRelation != null) {
                    Long timestamp = instanceRelation.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    response.put(instanceSn, timestamp);
                }
            }
        }
        log.info("查询处方的父处方开方时间，参数为：{}, response={}", JSONUtil.toJsonStr(instanceSns), response);
        return response;

    }

    /**
     * 根据父编号查询子处方列表
     *
     * @param parentInstanceSn
     * @return
     */
    @Override
    public List<PrescriptionInstanceRelation> queryByParentInstanceSn(String parentInstanceSn) {
        if (StrUtil.isBlank(parentInstanceSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getParentSn, parentInstanceSn);
        return this.list(queryWrapper);
    }


    @Override
    public List<PrescriptionInstanceRelation> queryByPrescriptionSns(List<String> prescriptionSns) {
        if (CollUtil.isEmpty(prescriptionSns)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getPrescriptionSn, prescriptionSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    @Override
    public List<PrescriptionInstanceRelation> queryByInstanceSns(List<String> instanceSns) {
        if (CollUtil.isEmpty(instanceSns)) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, instanceSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    @Override
    public List<PrescriptionInstanceRelation> queryByInstanceSnsAndSend(List<String> instanceSns) {
        if (CollUtil.isEmpty(instanceSns)) {
            return Lists.newArrayList();
        }

        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, instanceSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    /**
     * 获取处方状态（包含中西药处方、健康用品）
     *
     * @param querySimpleByInstanceIdRequest
     * @author liuqiuyi
     * @date 2024/8/24 15:42
     */
    @Override
    public List<PrescriptionSimpleInstanceBO> queryAllSimpleByInstanceId(QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest) {
        log.info("获取处方实例关联信息的入参为：{}", JSONUtil.toJsonStr(querySimpleByInstanceIdRequest));
        // 查询中西药处方的实例
        Map<Long, PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOMap = querySimpleByInstanceId(querySimpleByInstanceIdRequest.getPrescriptionInstanceIdList());
        // 查询健康用品的处方实例信息
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = queryHealthSimpleByInstanceId(querySimpleByInstanceIdRequest.getHealthInstanceIdList());
        prescriptionSimpleInstanceBOList.addAll(prescriptionSimpleInstanceBOMap.values());
        return prescriptionSimpleInstanceBOList;
    }

    private List<PrescriptionSimpleInstanceBO> queryHealthSimpleByInstanceId(List<Long> healthInstanceIdList) {
        if (CollectionUtil.isEmpty(healthInstanceIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceId, healthInstanceIdList)
                .eq(PrescriptionInstanceRelation::getInstanceType, PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return list(queryWrapper).stream().map(prescriptionInstanceRelation -> BeanUtil.toBean(prescriptionInstanceRelation, PrescriptionSimpleInstanceBO.class))
                .collect(toList());
    }

    @Override
    public Map<String, Long> queryConsultIdByInstanceSn(List<String> instanceSnList) {
        Map<String, Long> result = Maps.newHashMap();
        if (CollUtil.isEmpty(instanceSnList)) {
            return result;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, instanceSnList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionInstanceRelation> relations = list(queryWrapper);

        // 查询处方Sn和Id
        List<Long> recommendIdList = relations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
        List<Long> healthRecommendIdList = relations.stream().filter(s -> s.getInstanceType().equals(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
        if (CollectionUtil.isNotEmpty(recommendIdList)) {
            List<MedicationRecom> medicationRecomInfos = drMedicationRecomService.getMedicationRecomInfos(recommendIdList);
            result.putAll(medicationRecomInfos.stream().collect(toMap(MedicationRecom::getSerialNumber, MedicationRecom::getSessionId)));
        }
        if (CollectionUtil.isNotEmpty(healthRecommendIdList)) {
            List<DrHealthPrescription> healthPrescriptionList = healthPrescriptionServiceImpl.queryBySnOrIds(healthRecommendIdList.stream().collect(toSet()), null);
            result.putAll(healthPrescriptionList.stream().collect(toMap(DrHealthPrescription::getSerialNumber, s -> Objects.isNull(s.getSessionId()) ? 0L : s.getSessionId())));
        }
        return result;
    }

    @Override
    public Map<Long, PrescriptionSimpleInstanceBO> querySimpleByInstanceId(List<Long> instanceIdList) {
        Map<Long, PrescriptionSimpleInstanceBO> result = Maps.newHashMap();
        if (CollUtil.isEmpty(instanceIdList)) {
            return result;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceId, instanceIdList)
                .ne(PrescriptionInstanceRelation::getInstanceType, PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());

        List<PrescriptionInstanceRelation> relations = list(queryWrapper);

        // 查询处方Sn和Id
        List<String> prescriptionSnList = relations.stream().map(PrescriptionInstanceRelation::getPrescriptionSn).collect(toList());
        List<Long> recommendIdList = relations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toList());

        // 查询处方表
        List<MedicationRecom> medicationRecomInfos = drMedicationRecomService.getMedicationRecomInfos(recommendIdList);
        Map<Long, MedicationRecom> recommendMap = medicationRecomInfos.stream().collect(Collectors.toMap(MedicationRecom::getId, v -> v, (v1, v2) -> v1));

        //
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(prescriptionSnList);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, v -> v, (v1, v2) -> v1));

        // 查询中药处方表
        List<ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntities = chinesePrescriptionInfoService.queryByPrescriptionSnList(prescriptionSnList);
        Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoEntities.stream().collect(Collectors.toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, v -> v, (v1, v2) -> v1));

        fillPrescriptionData(result, relations, recommendMap, chinesePrescriptionInfoEntityMap, prescriptionEntityMap);
        return result;
    }

    private void fillPrescriptionData(Map<Long, PrescriptionSimpleInstanceBO> result, List<PrescriptionInstanceRelation> relations, Map<Long, MedicationRecom> recommendMap, Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap, Map<String, PrescriptionEntity> prescriptionEntityMap) {
        relations.forEach(x -> {
            PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = BeanUtil.toBean(x, PrescriptionSimpleInstanceBO.class);
            prescriptionSimpleInstanceBO.setPrescriptionName(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getRecomName).orElse(CharSequenceUtil.EMPTY));
            prescriptionSimpleInstanceBO.setPrescriptionAmount(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getPrescriptionAmount).orElse(0L));
            prescriptionSimpleInstanceBO.setPostNum(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getPostsNum).orElse(0));
            prescriptionSimpleInstanceBO.setDosageType(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getDosageType).orElse(0));
            prescriptionSimpleInstanceBO.setPrice(Optional.ofNullable(chinesePrescriptionInfoEntityMap.get(x.getPrescriptionSn())).map(ChinesePrescriptionInfoEntity::getPrice).orElse(0L));
            prescriptionSimpleInstanceBO.setConsultId(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getSessionId).orElse(0L));
            prescriptionSimpleInstanceBO.setStatus(Optional.ofNullable(prescriptionEntityMap.get(x.getPrescriptionSn())).map(PrescriptionEntity::getUseState).orElse(0));
            prescriptionSimpleInstanceBO.setZbProductCode(Optional.ofNullable(prescriptionEntityMap.get(x.getPrescriptionSn())).map(PrescriptionEntity::getZbProductCode).orElse(""));

            try {
                MedicationRecom medicationRecom = recommendMap.get(x.getInstanceId());
                if (null != medicationRecom) {
                    String dosage = Optional.of(medicationRecom).map(MedicationRecom::getUsageDosage).orElse(CharSequenceUtil.EMPTY);
                    if (CharSequenceUtil.isNotEmpty(dosage)) {
                        Usage usage = JSON.parseObject(dosage, Usage.class);
                        prescriptionSimpleInstanceBO.setDosageDesc(formatUsageDosage(usage));
                        prescriptionSimpleInstanceBO.setDosageCycle(formatUsageDosageCycle(usage, medicationRecom));
                    }
                }
                prescriptionSimpleInstanceBO.setAdvice(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getAdvice).orElse(CharSequenceUtil.EMPTY) + Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getTaboo).orElse(CharSequenceUtil.EMPTY));
                prescriptionSimpleInstanceBO.setPharmacyRemark(Optional.ofNullable(recommendMap.get(x.getInstanceId())).map(MedicationRecom::getPharmacyRemark).orElse(CharSequenceUtil.EMPTY));
            } catch (Exception e) {
                log.error("填充用药周期失败", e);
            }

            result.put(x.getInstanceId(), prescriptionSimpleInstanceBO);
        });
    }

    /**
     * 生成用法用量文案+用药周期文案
     *
     * @return 用法用量文案+用药周期文案
     */
    public static String formatUsageDosage(Usage usage) {
        if (usage == null) {
            return "";
        }
        String usageMethod = usage.getMode() != null ? usage.getMode() + usage.getUsageMethodRemark() : "N/A";
        String takeMode = CharSequenceUtil.isNotEmpty(usage.getTakeMode()) ? usage.getTakeMode() : "N/A";
        String usageTime = usage.getTakeTime() != null ? usage.getTakeTime() + usage.getUsageTimeRemark() : "N/A";
        return String.format("%s；%s；%s", usageMethod, takeMode, usageTime);
    }

    /**
     * 生成用法用量文案+用药周期文案
     *
     * @return 用法用量文案+用药周期文案
     */
    public static String formatUsageDosageCycle(Usage usage, MedicationRecom medicationRecom) {
        if (usage == null) {
            return "";
        }

        String cycle = usage.getCycle() != null ? NumberUtil.toStr(usage.getCycle()) : "N/A";
        String cycleUnit = usage.getCycleUnit() != null ? usage.getCycleUnit() : "N/A";
        return String.format("%s%s", cycle, cycleUnit);
    }

    @Override
    public String savePrescriptionParentInstance(AddInstanceRelationDTO dto) {
        String instanceSn = dto.getInstanceSn();
        if (ObjectUtil.equals(dto.getInstanceType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()) && StrUtil.isEmpty(dto.getInstanceSn())) {
            instanceSn = SerialNumberUtil.genRecomNumber(PropertyValueConstants.RECOMMEND_PRESCRIPTION_SN_PRE, dto.getDepartmentId());
        }
        PrescriptionInstanceRelation relation = BeanUtil.copyProperties(dto, PrescriptionInstanceRelation.class);
        relation.setInstanceSn(instanceSn);
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(dto.getDoctorId());
        relation.setDoctorTeamId(teamId);

        // 处理就诊人
        recomUtil.doHandlePatientProfileId(dto, relation);

        this.save(relation);
        return relation.getInstanceSn();
    }

    @Override
    public String saveDefaultPrescriptionParentInstance(AddInstanceRelationDTO dto) {
        PrescriptionInstanceRelation relation = new PrescriptionInstanceRelation();

        // 处理就诊人
        recomUtil.doHandlePatientProfileId(dto, relation);

        relation.setInstanceSn(SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, dto.getDepartmentId()));
        relation.setInstanceType(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue());
        relation.setInstanceBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue());
        relation.setDoctorId(dto.getDoctorId());
        relation.setUcDoctorId(dto.getUcDoctorId());
        relation.setPatientId(dto.getPatientId());
        relation.setUcPatientId(dto.getUcPatientId());
        relation.setInstanceNum(1);
        relation.setAgencyId(dto.getAgencyId());
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(dto.getDoctorId());
        relation.setDoctorTeamId(teamId);
        boolean save = this.save(relation);
        if (!BooleanUtil.isFalse(save)) {
            log.error("处方父处方实例保存失败");
            throw new BusinessException(-1, "处方父处方实例保存失败");
        }
        return relation.getInstanceSn();
    }

    @Override
    public void savePrescriptionInstanceRelation(MedicationRecom recom, Integer instanceBusinessType, String prescriptionSn, String parentSn, Integer instanceNum) {
        log.info("保存处方实例关联关系param,recom:{},instanceBusinessType:{},prescriptionSn:{}", recom, instanceBusinessType, prescriptionSn);
        if (ObjectUtil.isNull(recom)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "处方实例不能为空");
        }
        //同一父实例下相同的协定方只能有一个
        if (ObjectUtil.equals(instanceBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()) && StrUtil.isNotEmpty(parentSn)) {
            Integer count = getByPrescriptionSnAndParentSn(prescriptionSn, parentSn);
            if (count > 0) {
                throw new BusinessException(-1, "已存在协定方实例");
            }
        }
        if (ObjectUtil.isNull(instanceNum) || ObjectUtil.isNull(instanceBusinessType)) {
            instanceNum = 1;
        }
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(recom.getDoctorId());
        AddInstanceRelationDTO relationDTO = buildRelationDTO(recom, recom.getSerialNumber(), parentSn, recom.getRecomType(), instanceBusinessType, prescriptionSn, teamId, instanceNum);
        AssertUtils.notTrue(ObjectUtil.isNull(relationDTO), "处方实例不能为空");
        PrescriptionInstanceRelation prescriptionInstanceRelations = BeanUtil.copyProperties(relationDTO, PrescriptionInstanceRelation.class);
        this.save(prescriptionInstanceRelations);
    }

    private Integer getByPrescriptionSnAndParentSn(String prescriptionSn, String parentSn) {
        log.info("查询父实例下处方编号对应的处方实例数量,prescriptionSn:{},parentSn:{}", prescriptionSn, parentSn);
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionInstanceRelation::getParentSn, parentSn)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.count(queryWrapper);
    }

    @Override
    public PrescriptionInstanceInfoVO queryInstanceInfoByInstanceId(Long instanceId) {
        PrescriptionInstanceInfoVO instanceInfoVO = this.baseMapper.queryInstanceInfo(instanceId);
        if (ObjectUtil.isNotNull(instanceInfoVO)) {
            List<DrMedicationRecomDiagnosis> recomDiagnosisList = recomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(instanceId);
            if (CollUtil.isEmpty(recomDiagnosisList)) {
                return instanceInfoVO;
            }
            List<DiagnosisVO> chineseDiagnosisList = new ArrayList<>();
            List<DiagnosisVO> westernDiagnosisList = new ArrayList<>();
            recomDiagnosisList.forEach(diagnosis -> {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(diagnosis.getDiagnosisId());
                diagnosisVO.setName(diagnosis.getName());
                if (ObjectUtil.equals(0, diagnosis.getDiagnosisType())) {
                    if (ObjectUtil.equals(instanceInfoVO.getRecommendType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                        diagnosisVO.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
                        westernDiagnosisList.add(diagnosisVO);
                    } else {
                        diagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
                        chineseDiagnosisList.add(diagnosisVO);
                    }
                } else {
                    diagnosisVO.setDiagnosisType(diagnosis.getDiagnosisType());
                    if (ObjectUtil.equals(DiagnosisConstant.DIAGNOSIS, diagnosis.getDiagnosisType())) {
                        westernDiagnosisList.add(diagnosisVO);
                    } else if (ObjectUtil.equals(DiagnosisConstant.CHINESE_DIAGNOSIS, diagnosis.getDiagnosisType())) {
                        chineseDiagnosisList.add(diagnosisVO);
                    }
                }
            });
            instanceInfoVO.setChineseDiagnosis(chineseDiagnosisList);
            instanceInfoVO.setWesternDiagnosis(westernDiagnosisList);
        }
        return instanceInfoVO;
    }

    /**
     * 处方实例诊断信息
     *
     * @param instanceIdList
     * @author liuqiuyi
     * @date 2024/9/3 19:38
     */
    @Override
    public List<PrescriptionInstanceInfoVO> queryInstanceInfoByInstanceId(List<Long> instanceIdList) {
        List<PrescriptionInstanceInfoVO> instanceInfoVOList = this.baseMapper.listInstanceInfo(instanceIdList);
        if (CollUtil.isEmpty(instanceInfoVOList)) {
            log.info("未获取到处方关联的信息，入参为：{}", JSONUtil.toJsonStr(instanceIdList));
            return Lists.newArrayList();
        }
        List<DrMedicationRecomDiagnosis> medicationRecomDiagnosisList = recomDiagnosisDao.findByRecommendIdIn(instanceIdList);
        if (CollUtil.isEmpty(medicationRecomDiagnosisList)) {
            log.warn("根据处方未获取到诊断信息，不处理，请求的参数为：{}", JSONUtil.toJsonStr(instanceIdList));
            return Lists.newArrayList();
        }
        Map<Long, List<DrMedicationRecomDiagnosis>> recommendIdDiagnosisListMap = medicationRecomDiagnosisList.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        // 设置处方实例的诊断信息，参照之前的代码
        instanceInfoVOList.forEach(prescriptionInstanceInfoVO -> {
            if (!recommendIdDiagnosisListMap.containsKey(prescriptionInstanceInfoVO.getRecommendId())) {
                return;
            }
            List<DrMedicationRecomDiagnosis> recomDiagnosisList = recommendIdDiagnosisListMap.get(prescriptionInstanceInfoVO.getRecommendId());
            List<DiagnosisVO> chineseDiagnosisList = new ArrayList<>();
            List<DiagnosisVO> westernDiagnosisList = new ArrayList<>();
            recomDiagnosisList.forEach(diagnosis -> {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(diagnosis.getDiagnosisId());
                diagnosisVO.setName(diagnosis.getName());
                if (ObjectUtil.equals(0, diagnosis.getDiagnosisType())) {
                    if (ObjectUtil.equals(prescriptionInstanceInfoVO.getRecommendType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                        diagnosisVO.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
                        westernDiagnosisList.add(diagnosisVO);
                    } else {
                        diagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
                        chineseDiagnosisList.add(diagnosisVO);
                    }
                } else {
                    diagnosisVO.setDiagnosisType(diagnosis.getDiagnosisType());
                    if (ObjectUtil.equals(DiagnosisConstant.DIAGNOSIS, diagnosis.getDiagnosisType())) {
                        westernDiagnosisList.add(diagnosisVO);
                    } else if (ObjectUtil.equals(DiagnosisConstant.CHINESE_DIAGNOSIS, diagnosis.getDiagnosisType())) {
                        chineseDiagnosisList.add(diagnosisVO);
                    }
                }
            });
            prescriptionInstanceInfoVO.setChineseDiagnosis(chineseDiagnosisList);
            prescriptionInstanceInfoVO.setWesternDiagnosis(westernDiagnosisList);
        });
        return instanceInfoVOList;
    }

    @Override
    @Deprecated
    public void updateSendStateByInstanceId(Long instanceId) {
        log.info("修改处方实例发送状态instanceId:{}", instanceId);
        if (instanceId < 1) {
            return;
        }
        PrescriptionInstanceRelation instanceRelation = queryByInstanceId(instanceId);
        if (ObjectUtil.isNotNull(instanceRelation)) {
            instanceRelation.setSendState(1);
            instanceRelation.setChangedAt(LocalDateTime.now());
        }
        this.updateById(instanceRelation);

        //开具次数增+1(联合处方只增加推荐处方开具次数)
        if (StrUtil.isNotEmpty(instanceRelation.getPrescriptionSn()) && StrUtil.isEmpty(instanceRelation.getParentSn())) {
            log.info("协定方开具次数+1,prescriptionSn:{}", instanceRelation.getPrescriptionSn());
            prescriptionService.addPrescriptionFrequency(instanceRelation.getPrescriptionSn());
        }
        String parentSn = instanceRelation.getParentSn();

        PrescriptionInstanceRelation relation = queryByInstanceSn(parentSn);
        if (ObjectUtil.isNull(relation)) {
            return;
        }

        // 这里暂时不考虑健康辅助方发送状态，只考虑中西医子处方实例是否发送完毕
        String combinationPrescriptionKey = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentSn);
        if (!BooleanUtil.isTrue(RedisUtils.existsKey(combinationPrescriptionKey))) {
            relation.setSendState(1);
            relation.setChangedAt(LocalDateTime.now());
            log.info("联合处方全部发送完成状态修改,parentSn:{}", parentSn);
            this.updateById(relation);
        }
    }

    @Override
    public Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> updateSendStateByInstanceSn(String instanceSn) {
        log.info("修改处方实例发送状态instanceSn:{}", instanceSn);
        if (StrUtil.isEmpty(instanceSn)) {
            return null;
        }
        PrescriptionInstanceRelation instanceRelation = queryByInstanceSn(instanceSn);
        if (ObjectUtil.isNotNull(instanceRelation)) {
            instanceRelation.setSendState(1);
            instanceRelation.setChangedAt(LocalDateTime.now());
        }
        this.updateById(instanceRelation);

        String prescriptionSn = instanceRelation.getPrescriptionSn();
        String parentSn = instanceRelation.getParentSn();
        if (StrUtil.isEmpty(parentSn)) {
            log.error("处方实例不存在父实例,instanceSn:{}", instanceSn);
            return Pair.of(null, instanceRelation);
        }

        if (StrUtil.isNotEmpty(prescriptionSn) && ObjectUtil.equals(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            log.info("协定方开具次数+1,prescriptionSn:{}", prescriptionSn);
            prescriptionService.addPrescriptionFrequency(prescriptionSn);
        }

        PrescriptionInstanceRelation relation = queryByInstanceSn(parentSn);
        if (ObjectUtil.isNull(relation)) {
            return Pair.of(null, instanceRelation);
        }

        String combinationPrescriptionKey = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentSn);
        String recomPrescriptionParamKey = RedisKeyGenerator.genCombinationPrescriptionRecomPrescriptionParam(parentSn);
        if (BooleanUtil.isFalse(RedisUtils.existsKey(combinationPrescriptionKey)) && BooleanUtil.isFalse(RedisUtils.existsKey(recomPrescriptionParamKey))) {
            relation.setSendState(1);
            relation.setChangedAt(LocalDateTime.now());
            log.info("联合处方全部发送完成状态修改,parentSn:{}", parentSn);
            this.updateById(relation);
        }
        redisTemplate.delete(String.format("consultIdForXuFang:%s:%s", instanceRelation.getUcDoctorId(), instanceRelation.getUcPatientId()));
        return Pair.of(relation, instanceRelation);
    }

    @Override
    @Deprecated
    public void combinationPrescriptionSend(Long instanceId) {
        //查询处方实例关联的父实例
        PrescriptionInstanceRelation relation = this.baseMapper.queryParentInstanceByInstanceId(instanceId);
        if (ObjectUtil.isNull(relation)) {
            log.info("处方实例不存在父实例instanceId:{}", instanceId);
            return;
        }
        //推荐处方虚拟父实例生成的唯一编码
        String parentSn = relation.getInstanceSn();
        //西药的prescriptionSn是推荐处方编码
        String prescriptionSn = relation.getPrescriptionSn();
        List<RelationPrescriptionBO> prescriptionBOList = businessRelationService.queryRecommendPrescriptionRelationPrescription(prescriptionSn);
        if (CollUtil.isEmpty(prescriptionBOList)) {
            log.info("无关联协定方prescriptionSn:{}", prescriptionSn);
            return;
        }
        //取关联的一个协定方，从缓存查询协定方保存参数，调协定方保存发送接口
        for (RelationPrescriptionBO prescriptionBO : prescriptionBOList) {
            //协定方编码
            String xdfSn = prescriptionBO.getPrescriptionSn();
            String combinationPrescriptionKey = RedisKeyGenerator.genCombinationPrescriptionParam(prescriptionSn, parentSn, xdfSn);
            Object param = null;
            try {
                param = redisTemplate.opsForValue().get(combinationPrescriptionKey);
                log.info("西药内部调发送协定方逻辑参数param:{}", param);
                if (ObjectUtil.isNull(param)) {
                    continue;
                }
            } catch (Exception e) {
                log.error("联合处方参数获取异常e:{}", e);
            } finally {
                Boolean deleteKey = redisTemplate.delete(combinationPrescriptionKey);
                log.info("联合处方缓存key删除状态,deleteKey:{}, key:{}", deleteKey, combinationPrescriptionKey);
            }
            //取完删除缓存参数
            ChineseMedicinePrescriptionAddVO addVO = JSONUtil.toBean(String.valueOf(param), ChineseMedicinePrescriptionAddVO.class);
            log.info("中药协定方处方保存发送参数param:{}", addVO);
            chineseMedicinePrescriptionService.saveProtocolPrescription(addVO);
            return;
        }
    }

    @Override
    public List<PrescriptionInstanceRelation> queryPrescriptionByParentSn(List<String> parentSnList) {
        if (CollUtil.isEmpty(parentSnList)) {
            return Lists.newArrayList();
        }
        parentSnList = parentSnList.stream().filter(s -> StrUtil.isNotEmpty(s) && s.startsWith("L")).collect(toList());
        if (CollUtil.isEmpty(parentSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, parentSnList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    @Override
    public Map<String, List<PrescriptionSimpleInstanceBO>> querySimpleByParentSn(List<String> parentSn) {
        if (CollUtil.isEmpty(parentSn)) {
            return Maps.newHashMap();
        }

        List<String> parentSnList = parentSn.stream().filter(CharSequenceUtil::isNotEmpty).collect(toList());
        if (CollUtil.isEmpty(parentSnList)) {
            return Maps.newHashMap();
        }


        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getParentSn, parentSnList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionInstanceRelation> list = this.list(queryWrapper);

        if (CollUtil.isEmpty(list)) {
            return Maps.newHashMap();
        }
        Map<String, List<PrescriptionInstanceRelation>> map = list.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));


        Map<String, List<PrescriptionSimpleInstanceBO>> result = Maps.newHashMap();

        map.forEach((key, value) -> result.put(key, value.stream().map(x -> BeanUtil.toBean(x, PrescriptionSimpleInstanceBO.class)).collect(toList())));
        return result;
    }

    @Override
    public Map<String, List<PrescriptionSimpleInstanceBO>> queryAllUnionPrescriptionByInstantIds(List<Long> instantIds) {
        if (CollUtil.isEmpty(instantIds)) {
            return Maps.newHashMap();
        }

        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceId, instantIds)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionInstanceRelation> instantIdList = this.list(queryWrapper);

        List<String> parentSnList = instantIdList.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toList());
        return querySimpleByParentSn(parentSnList);
    }

    @Override
    public Map<Long, PrescriptionSimpleInstanceBO> queryByInstance(List<Long> instanceIds) {
        Map<Long, PrescriptionSimpleInstanceBO> result = Maps.newHashMap();
        if (CollUtil.isEmpty(instanceIds)) {
            return result;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceId, instanceIds)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());

        List<PrescriptionInstanceRelation> relations = list(queryWrapper);

        relations.forEach(x -> {
            PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = BeanUtil.toBean(x, PrescriptionSimpleInstanceBO.class);
            result.put(x.getInstanceId(), prescriptionSimpleInstanceBO);
        });
        return result;

    }

    @Override
    public void updateBuyStateByInstanceIdList(Set<Long> instanceIdList) {
        if (CollectionUtil.isEmpty(instanceIdList)) {
            return;
        }
        LambdaUpdateWrapper<PrescriptionInstanceRelation> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionInstanceRelation>()
                .in(PrescriptionInstanceRelation::getInstanceId, instanceIdList)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .set(PrescriptionInstanceRelation::getBuyState, InstanceBuyStateEnum.ALL_PURCHASE.getValue());
        this.update(lambdaUpdateWrapper);
    }

    /**
     * 处方状态修改统一走订单触发的逻辑,这里不在处理
     */
    @Override
    @Deprecated
    public PrescriptionInstanceRelation updateBuyStateByInstanceSn(String instanceSn) {
        List<PrescriptionInstanceRelation> instanceRelationList = queryOtherSonInstanceBySn(instanceSn);
        if (CollUtil.isEmpty(instanceRelationList)) {
            return null;
        }
        Optional<PrescriptionInstanceRelation> result = instanceRelationList.stream().filter(i -> ObjectUtil.equals(i.getInstanceSn(), instanceSn)).findFirst();
        return result.orElse(null);
    }

    @Override
    public void updatePostSaleStateByInstanceSn(String instanceSn, Integer refundStatus) {
        log.info("通过处方实例编号更新售后状态,instanceSn:{}, refundStatus:{}", instanceSn, refundStatus);
        PrescriptionInstanceRelation instanceRelation = queryByInstanceSn(instanceSn);
        updatePostSaleState(instanceRelation, refundStatus);
    }

    @Override
    public void updatePostSaleStateByInstanceId(Long instanceId, Integer refundStatus) {
        log.info("通过处方实例ID更新售后状态,instanceId:{}, refundStatus:{}", instanceId, refundStatus);
        PrescriptionInstanceRelation instanceRelation = queryByInstanceId(instanceId);
        updatePostSaleState(instanceRelation, refundStatus);
    }

    @Override
    public void updatePrescriptionInstanceByPrescriptionSn(String prescriptionSn) {
        List<MedicationRecom> medicationRecoms = this.baseMapper.queryEffectiveXdfInstance(prescriptionSn, null);
        if (CollUtil.isEmpty(medicationRecoms)) {
            log.info("协定方修改,未购处方实例不存在prescriptionSn:{}", prescriptionSn);
            return;
        }
        updateMedicationRecoms(medicationRecoms);
    }

    @Override
    public void updatePrescriptionInstanceByInstanceIds(Set<Long> instanceIds) {
        if (CollUtil.isEmpty(instanceIds)) {
            return;
        }
        List<MedicationRecom> medicationRecoms = this.baseMapper.queryEffectiveXdfInstance(null, instanceIds);
        if (CollUtil.isEmpty(medicationRecoms)) {
            log.info("取消订单更新协定方实例信息instanceIds:{}", instanceIds);
            return;
        }
        updateMedicationRecoms(medicationRecoms);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMedicationRecoms(List<MedicationRecom> medicationRecoms) {
        if (CollUtil.isEmpty(medicationRecoms)) {
            return;
        }
        medicationRecoms.forEach(m -> {
            //协定方贴数
            Integer postsNum = m.getPostsNum();
            //查询协定方信息
            PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(m.getPrescriptionSn(), Boolean.FALSE);
            //删除处方实例药品关联，重新插入
            drMedicationRecomDetailService.removeByPresIdAndType(m.getId(), PrescriptionConstant.PRES_ONLINE);
            List<PrescriptionSkuVO> skuList = prescriptionVO.getPrescriptionSkuList();
            Map<String, PrescriptionSkuVO> skuListMap = skuList.stream().collect(Collectors.toMap(PrescriptionSkuVO::getSkuCode, v -> v, (v1, v2) -> v1));
            List<MedicationRecomDetail> details = Lists.newArrayListWithCapacity(skuList.size());
            Set<String> skuCodeSet = skuList.stream().map(PrescriptionSkuVO::getSkuCode).collect(Collectors.toSet());
            List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeSet);
            chineseSkuInfoVOS.forEach(chineseSkuInfoVO -> {
                //中药材数量(毫克)
                Integer skuNum = Optional.ofNullable(skuListMap.get(chineseSkuInfoVO.getSkuCode()))
                        .map(PrescriptionSkuVO::getSkuNum)
                        .map(num -> num.multiply(NumberUtil.toBigDecimal(100)).intValue())
                        .orElse(0);
                MedicationRecomDetail detail = new MedicationRecomDetail(m.getId(), null, chineseSkuInfoVO.getMedicineId(), chineseSkuInfoVO.getSkuName(),
                        null, null, skuNum, null, null, null, null,
                        null, null, null, null, null,
                        null, null, null, StrUtil.EMPTY, null, null);
                detail.setSalePrice(0);
                details.add(detail);
            });
            // 批量保存药品信息
            medicationRecomMapper.insertDrMedicationRecomDetailBatch(details);
            m.setRecomName(prescriptionVO.getPrescriptionName());
            BigDecimal prescriptionAmount = Optional.ofNullable(prescriptionVO.getChinesePrescriptionInfo())
                    .map(ChinesePrescriptionInfoVO::getPrice)
                    .map(price -> BigDecimalUtil.Y2FDecimal(price).multiply(NumberUtil.toBigDecimal(postsNum)))
                    .orElse(BigDecimal.ZERO);
            m.setPrescriptionAmount(prescriptionAmount.longValue());
            m.setOrderAmount(prescriptionAmount.intValue());
            m.setSummation(JSONObject.toJSONString(buildSummation(prescriptionVO)));
            medicationRecomDao.update(m);
        });
    }

    @Override
    public PageResult<UnifiedPrescriptionInstanceInfoVO> getPatientPreInstancePageList(PrescriptionInstanceRequest request) {
        Integer searchType = request.getSearchType();
        AssertUtils.notNull(searchType, "处方实例类型不能为空");
        PageResult pageResult = new PageResult();
        switch (searchType) {
            case 1:
                //线上处方
                pageResult = getOnlinePreInstance(request);
                break;
            case 2:
                //线下处方
                pageResult = getOfflinePreInstance(request);
                break;
            case 3:
                //健康辅助方
                pageResult = getHealthPreInstance(request);
                break;
            default:
                break;
        }
        return pageResult;
    }

    private PageResult<UnifiedPrescriptionInstanceInfoVO> getOnlinePreInstance(PrescriptionInstanceRequest request) {
        IPage<UnifiedPrescriptionInstanceInfoVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<UnifiedPrescriptionInstanceInfoVO> pageResult = this.baseMapper.getPatientPreInstancePageList(page, request);
        List<UnifiedPrescriptionInstanceInfoVO> records = pageResult.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        }
        Map<Boolean, List<UnifiedPrescriptionInstanceInfoVO>> booleanInstanceInfoListMap = records.stream().collect(Collectors.groupingBy(s -> s.getPrescriptionInstanceType() == 0));
        List<UnifiedPrescriptionInstanceInfoVO> unitePrescriptionInstanceInfoVOS = booleanInstanceInfoListMap.get(Boolean.TRUE);
        List<UnifiedPrescriptionInstanceInfoVO> prescriptionInstanceInfoVOS = booleanInstanceInfoListMap.get(Boolean.FALSE);
        Set<Long> instanceIdList = Sets.newHashSet();
        Set<Long> healthInstanceIdList = Sets.newHashSet();
        Set<String> prescriptionSnList = Sets.newHashSet();
        Map<String, List<PrescriptionInstanceRelation>> parentInstanceRelationMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(unitePrescriptionInstanceInfoVOS)) {
            List<PrescriptionInstanceRelation> relations = listByParentSn(unitePrescriptionInstanceInfoVOS.stream().map(UnifiedPrescriptionInstanceInfoVO::getSerialNumber).collect(toSet()));
            parentInstanceRelationMap.putAll(relations.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn)));
            instanceIdList.addAll(relations.stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            healthInstanceIdList.addAll(relations.stream().filter(s -> PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            prescriptionSnList.addAll(relations.stream().filter(s -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType()) && s.getInstanceBusinessType() == 1).map(PrescriptionInstanceRelation::getPrescriptionSn).collect(toList()));
        }
        if (CollectionUtil.isNotEmpty(prescriptionInstanceInfoVOS)) {
            List<PrescriptionInstanceRelation> relationList = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>().in(PrescriptionInstanceRelation::getInstanceId, prescriptionInstanceInfoVOS.stream().map(UnifiedPrescriptionInstanceInfoVO::getPrescriptionInstanceId).collect(toList())));
            instanceIdList.addAll(relationList.stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            healthInstanceIdList.addAll(relationList.stream().filter(s -> PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            prescriptionSnList.addAll(relationList.stream().filter(s -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType()) && s.getInstanceBusinessType() == 1).map(PrescriptionInstanceRelation::getPrescriptionSn).collect(toList()));
        }
        Map<Long, MedicationRecom> medicationRecomMap = Maps.newHashMap();
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(instanceIdList)) {
            medicationRecomMap.putAll(medicationRecomDao.getMedicationRecomByIds(instanceIdList).stream().collect(toMap(MedicationRecom::getId, Function.identity())));
            medicationRecomDetailMap.putAll(drMedicationRecomDetailService.getSpuNamesByPresIdAndType(instanceIdList.stream().collect(toList()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
        }
        Map<Long, List<DrHealthPrescriptionDetail>> healthPrescriptionDetailMap = Maps.newHashMap();
        Map<Long, DrHealthPrescription> drHealthPrescriptionMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(healthInstanceIdList)) {
            healthPrescriptionDetailMap.putAll(drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(healthInstanceIdList).stream().collect(Collectors.groupingBy(DrHealthPrescriptionDetail::getPrescriptionId)));
            drHealthPrescriptionMap.putAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>().in(DrHealthPrescription::getId, healthInstanceIdList)).stream().collect(toMap(DrHealthPrescription::getId, Function.identity())));
        }
        Map<Long, List<DrMedicationRecomDiagnosis>> recomDiagnosisMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(instanceIdList)) {
            recomDiagnosisMap.putAll(diagnosisService.listByPresIdsAndType(instanceIdList, PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId)));
        }
        Map<String, PrescriptionEntity> prescriptionEntityMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            prescriptionEntityMap.putAll(prescriptionService.selectBySnList(prescriptionSnList).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, Function.identity())));
        }
        for (UnifiedPrescriptionInstanceInfoVO record : records) {
            if (record.getPrescriptionInstanceType() == 0) {
                //联合处方
                List<PrescriptionInstanceRelation> prescriptionInstanceRelations = parentInstanceRelationMap.get(record.getSerialNumber());
                List<String> outpatientDiagnosis = Lists.newArrayList();
                List<String> chineseDiagnosis = Lists.newArrayList();
                List<UnifiedSkuVO> medicineDetailList = Lists.newArrayList();
                for (PrescriptionInstanceRelation prescriptionInstanceRelation : prescriptionInstanceRelations) {
                    outpatientDiagnosis.addAll(CollectionUtil.isNotEmpty(recomDiagnosisMap.get(prescriptionInstanceRelation.getInstanceId())) ? recomDiagnosisMap.get(prescriptionInstanceRelation.getInstanceId()).stream().filter(s -> s.getDiagnosisType() == 1).map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toSet()) : Lists.newArrayList());
                    chineseDiagnosis.addAll(CollectionUtil.isNotEmpty(recomDiagnosisMap.get(prescriptionInstanceRelation.getInstanceId())) ? recomDiagnosisMap.get(prescriptionInstanceRelation.getInstanceId()).stream().filter(s -> s.getDiagnosisType() == 2).map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toSet()) : Lists.newArrayList());
                    if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType())) {
                        medicineDetailList.addAll(Optional.ofNullable(healthPrescriptionDetailMap.get(prescriptionInstanceRelation.getInstanceId())).orElse(Lists.newArrayList()).stream().map(s -> {
                            UnifiedSkuVO skuVO = new UnifiedSkuVO();
                            skuVO.setSkuId(s.getSkuId());
                            skuVO.setSkuName(s.getSkuName());
                            skuVO.setNum(BigDecimal.valueOf(s.getQuantity()));
                            return skuVO;
                        }).collect(toList()));
                        record.setInvalidStatus(drHealthPrescriptionMap.get(prescriptionInstanceRelation.getInstanceId()).getInvalid());
                        record.setExpireStatus(drHealthPrescriptionMap.get(prescriptionInstanceRelation.getInstanceId()).getExpireAt().getTime() > System.currentTimeMillis() ? 0 : 1);
                    } else {
                        record.setInvalidStatus(medicationRecomMap.get(prescriptionInstanceRelation.getInstanceId()).getInvalid());
                        record.setExpireStatus(medicationRecomMap.get(prescriptionInstanceRelation.getInstanceId()).getExpireAt().getTime() > System.currentTimeMillis() ? 0 : 1);
                        if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType()) && prescriptionInstanceRelation.getInstanceBusinessType() == 1) {
                            PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(prescriptionInstanceRelation.getPrescriptionSn());
                            if (Objects.nonNull(prescriptionEntity)) {
                                UnifiedSkuVO skuVO = new UnifiedSkuVO();
                                skuVO.setSkuName(prescriptionEntity.getPrescriptionName());
                                skuVO.setSkuCode(prescriptionEntity.getPrescriptionSn());
                                medicineDetailList.add(skuVO);
                            }
                        } else {
                            medicineDetailList.addAll(Optional.ofNullable(medicationRecomDetailMap.get(prescriptionInstanceRelation.getInstanceId())).orElse(Lists.newArrayList()).stream().map(s -> {
                                UnifiedSkuVO skuVO = new UnifiedSkuVO();
                                skuVO.setSkuId(s.getSkuId());
                                skuVO.setSkuName(s.getName());
                                if (prescriptionInstanceRelation.getInstanceBusinessType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                                    skuVO.setNum(BigDecimal.valueOf(s.getQuantity()));
                                } else {
                                    skuVO.setNum(BigDecimalUtil.mg2g(BigDecimal.valueOf(s.getQuantity() / 10)));
                                }
                                return skuVO;
                            }).collect(toList()));
                        }
                    }

                }
                record.setChineseDiagnosis(chineseDiagnosis.stream().distinct().collect(toList()));
                record.setOutpatientDiagnosis(outpatientDiagnosis.stream().distinct().collect(toList()));
                record.setMedicineDetailList(medicineDetailList);
            } else {
                //子处方
                if (PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(record.getPrescriptionInstanceType())) {
                    record.setBuyStatus(drHealthPrescriptionMap.get(record.getPrescriptionInstanceId()).getStatus());
                    record.setInvalidStatus(drHealthPrescriptionMap.get(record.getPrescriptionInstanceId()).getInvalid());
                    record.setExpireStatus(drHealthPrescriptionMap.get(record.getPrescriptionInstanceId()).getExpireAt().getTime() > System.currentTimeMillis() ? 0 : 1);
                    record.setMedicineDetailList(Optional.ofNullable(healthPrescriptionDetailMap.get(record.getPrescriptionInstanceId())).orElse(Lists.newArrayList()).stream().map(s -> {
                                UnifiedSkuVO skuVO = new UnifiedSkuVO();
                                skuVO.setSkuId(s.getSkuId());
                                skuVO.setSkuName(s.getSkuName());
                                skuVO.setNum(BigDecimal.valueOf(s.getQuantity()));
                                return skuVO;
                            }
                    ).collect(toList()));
                } else {
                    record.setBuyStatus(medicationRecomMap.get(record.getPrescriptionInstanceId()).getStatus());
                    record.setInvalidStatus(medicationRecomMap.get(record.getPrescriptionInstanceId()).getInvalid());
                    record.setExpireStatus(medicationRecomMap.get(record.getPrescriptionInstanceId()).getExpireAt().getTime() > System.currentTimeMillis() ? 0 : 1);
                    if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(record.getPrescriptionInstanceType()) && record.getPrescriptionBusinessType() == 1) {
                        PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(record.getPrescriptionSn());
                        if (Objects.nonNull(prescriptionEntity)) {
                            UnifiedSkuVO skuVO = new UnifiedSkuVO();
                            skuVO.setSkuName(prescriptionEntity.getPrescriptionName());
                            record.setMedicineDetailList(Lists.newArrayList(skuVO));
                        }
                    } else {
                        record.setMedicineDetailList(Optional.ofNullable(medicationRecomDetailMap.get(record.getPrescriptionInstanceId())).orElse(Lists.newArrayList()).stream().map(s -> {
                                    UnifiedSkuVO skuVO = new UnifiedSkuVO();
                                    skuVO.setSkuId(s.getSkuId());
                                    skuVO.setSkuName(s.getName());
                                    skuVO.setNum(BigDecimal.valueOf(s.getQuantity()));
                                    return skuVO;
                                }
                        ).collect(toList()));
                    }
                }
                record.setOutpatientDiagnosis(CollectionUtil.isNotEmpty(recomDiagnosisMap.get(record.getPrescriptionInstanceId())) ? recomDiagnosisMap.get(record.getPrescriptionInstanceId()).stream().filter(s -> s.getDiagnosisType() == 1).map(DrMedicationRecomDiagnosis::getName).distinct().collect(toList()) : Lists.newArrayList());
                record.setChineseDiagnosis(CollectionUtil.isNotEmpty(recomDiagnosisMap.get(record.getPrescriptionInstanceId())) ? recomDiagnosisMap.get(record.getPrescriptionInstanceId()).stream().filter(s -> s.getDiagnosisType() == 2).map(DrMedicationRecomDiagnosis::getName).distinct().collect(toList()) : Lists.newArrayList());
            }
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = records.stream().map(UnifiedPrescriptionInstanceInfoVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        records.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    private PageResult<UnifiedPrescriptionInstanceInfoVO> getOfflinePreInstance(PrescriptionInstanceRequest request) {
        List<UnifiedPrescriptionInstanceInfoVO> instanceInfoVOS = new ArrayList<>();

        PrescriptionDTO prescriptionDTO = new PrescriptionDTO();
        prescriptionDTO.setUcDoctorId(request.getUcDoctorId());
        prescriptionDTO.setUcPatientId(request.getUcPatientId());

        PageVO<OfflinePrescriptionVO> offlinePrePage = medicationRecomOfflineService.getOfflinePrescriptionList(prescriptionDTO, new PageParamVO(request.getPageNo(), request.getPageSize()));
        List<OfflinePrescriptionVO> result = offlinePrePage.getResult();

        if (CollUtil.isNotEmpty(result)) {
            for (OfflinePrescriptionVO offlinePreVO : result) {
                UnifiedPrescriptionInstanceInfoVO infoVO = new UnifiedPrescriptionInstanceInfoVO();
                infoVO.setPatientProfileId(offlinePreVO.getPatientProfileId());
                infoVO.setUcPatientId(offlinePreVO.getUcPatientId());
                infoVO.setPrescriptionInstanceId(offlinePreVO.getId());
                infoVO.setPrescriptionInstanceType(5);
                infoVO.setSerialNumber(offlinePreVO.getSerialNumber());
                infoVO.setOutpatientDiagnosis(offlinePreVO.getDiagnosisList());
                infoVO.setMedicineDetailList(Lists.newArrayList());
                infoVO.setClinicalPrescriptionFlag(offlinePreVO.getActivityFlag());
                infoVO.setTreatmentResult(offlinePreVO.getCureStatus());
                infoVO.setCreatedAt(offlinePreVO.getCreatedAt());
                List<MedicationPlanVO.OfflineMedicine> offlineMedicineList = offlinePreVO.getOfflineMedicineList();
                if (CollUtil.isNotEmpty(offlineMedicineList)) {
                    List<UnifiedSkuVO> medicineDetailList = Lists.newArrayListWithCapacity(offlineMedicineList.size());
                    for (MedicationPlanVO.OfflineMedicine offlineMedicine : offlineMedicineList) {
                        UnifiedSkuVO statusVO = new UnifiedSkuVO();
                        statusVO.setSkuName(offlineMedicine.getName());
                        medicineDetailList.add(statusVO);
                    }
                    infoVO.setMedicineDetailList(medicineDetailList);
                }
                instanceInfoVOS.add(infoVO);
            }
        }


        // 处理就诊人  列表
        List<Long> ucPatientIds = instanceInfoVOS.stream().map(UnifiedPrescriptionInstanceInfoVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        instanceInfoVOS.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(instanceInfoVOS, offlinePrePage.getTotalCount(), offlinePrePage.getPageSize(), offlinePrePage.getPageNo());
    }


    private PageResult<UnifiedPrescriptionInstanceInfoVO> getHealthPreInstance(PrescriptionInstanceRequest request) {
        List<UnifiedPrescriptionInstanceInfoVO> instanceInfoVOS = new ArrayList<>();
        PrescriptionDTO prescriptionDTO = new PrescriptionDTO();
        prescriptionDTO.setUcPatientId(request.getUcPatientId());
        prescriptionDTO.setUcDoctorId(request.getUcDoctorId());
        PageParamVO pageParamVO = new PageParamVO(request.getPageNo(), request.getPageSize());
        PageVO<HealthPrescriptionProductVO> healthPrePage = healthPrescriptionService.getHealthPrescriptionListByPatientAndDoctor(prescriptionDTO, pageParamVO);
        List<HealthPrescriptionProductVO> prescriptionProductVOS = healthPrePage.getResult();
        if (CollUtil.isNotEmpty(prescriptionProductVOS)) {
            Set<Long> preIds = prescriptionProductVOS.stream().map(HealthPrescriptionProductVO::getId).collect(Collectors.toSet());
            Map<Long, List<DrHealthPrescriptionDetail>> healthDetails = healthDetailsDao.getHealthDetails(preIds);
            for (HealthPrescriptionProductVO productVO : prescriptionProductVOS) {
                UnifiedPrescriptionInstanceInfoVO infoVO = new UnifiedPrescriptionInstanceInfoVO();
                infoVO.setParentInstanceSn(productVO.getParentInstanceSn());
                infoVO.setPrescriptionInstanceId(productVO.getId());
                infoVO.setPrescriptionInstanceType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                infoVO.setSerialNumber(productVO.getSerialNumber());
                infoVO.setAgencyId(infoVO.getAgencyId());
                infoVO.setPrescriptionType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                infoVO.setBuyStatus(productVO.getStatus());
                infoVO.setRefundStatus(productVO.getRefundStatus());
                infoVO.setMedicineDetailList(Lists.newArrayList());
                infoVO.setCreatedAt(productVO.getCreatedAt());
                infoVO.setUcPatientId(productVO.getUcPatientId());
                infoVO.setUcDoctorId(productVO.getUcDoctorId());
                infoVO.setInvalidStatus(productVO.getInvalid());
                infoVO.setExpireStatus(productVO.getExpireAt().getTime() > System.currentTimeMillis() ? 0 : 1);
                List<DrHealthPrescriptionDetail> drHealthPrescriptionDetails = healthDetails.get(productVO.getId());
                if (CollUtil.isNotEmpty(drHealthPrescriptionDetails)) {
                    List<UnifiedSkuVO> medicineDetailList = Lists.newArrayListWithCapacity(drHealthPrescriptionDetails.size());
                    for (DrHealthPrescriptionDetail detail : drHealthPrescriptionDetails) {
                        UnifiedSkuVO skuVO = new UnifiedSkuVO();
                        skuVO.setSkuId(detail.getSkuId());
                        skuVO.setSkuName(detail.getSkuName());
                        skuVO.setNum(NumberUtil.toBigDecimal(detail.getQuantity()));
                        medicineDetailList.add(skuVO);
                    }
                    infoVO.setMedicineDetailList(medicineDetailList);
                }

                // 处理就诊人
                infoVO.setPatientProfileId(productVO.getPatientProfileId());
                infoVO.setPatientProfileCommonVO(productVO.getPatientProfileCommonVO());
                instanceInfoVOS.add(infoVO);
            }
        }
        return new PageResult<>(instanceInfoVOS, healthPrePage.getTotalCount(), healthPrePage.getPageSize(), healthPrePage.getPageNo());
    }

    private Summation buildSummation(PrescriptionVO prescriptionVO) {
        ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
        List<PrescriptionSkuVO> prescriptionSkuList = prescriptionVO.getPrescriptionSkuList();
        Summation summation = new Summation();
        summation.setNum(prescriptionSkuList.size());
        BigDecimal total = prescriptionSkuList.stream()
                .map(PrescriptionSkuVO::getSkuNum)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summation.setPrices(chinesePrescriptionInfo.getPrice());
        summation.setGrams(total);
        log.info("协定方小计参数构建summation:{}", summation);
        return summation;
    }

    private void updatePostSaleState(PrescriptionInstanceRelation relation, Integer refundStatus) {
        if (ObjectUtil.hasEmpty(relation, refundStatus)) {
            return;
        }
        relation.setPostsaleState(refundStatus);
        relation.setChangedAt(LocalDateTimeUtil.now());
        if (refundStatus > MedicationRecom.REFUND_STATUS_ING) {
            relation.setRefundAt(LocalDateTimeUtil.now());
        }
        List<PrescriptionInstanceRelation> updateList = Lists.newArrayListWithCapacity(2);
        updateList.add(relation);
        if (ObjectUtil.equals(relation.getInstanceBusinessType(), 0) || StrUtil.isEmpty(relation.getParentSn())) {
            //不存在父处方，普通实例直接修改状态
            updateById(relation);
            return;
        } else {
            PrescriptionInstanceRelation parent = queryByInstanceSn(relation.getParentSn());
            //包含的所有子处方实例
            Set<Integer> refundStatusSet = this.baseMapper.queryMedicationRecomRefundStatus(parent.getInstanceSn());
            boolean allPurchase = refundStatusSet.stream().allMatch(number -> number > MedicationRecom.REFUND_STATUS_APART);
            boolean allNoPurchase = refundStatusSet.stream().allMatch(number -> number < MedicationRecom.REFUND_STATUS_APART);
            boolean noPurchase = refundStatusSet.stream().anyMatch(number -> number < MedicationRecom.REFUND_STATUS_APART);
            boolean hasPurchase = refundStatusSet.stream().anyMatch(number -> number > MedicationRecom.REFUND_STATUS_ING);
            if (allPurchase) {
                //子实例全部售后
                parent.setPostsaleState(InstancePostSaleStateEnum.ALL_PURCHASE.getValue());
                updateList.add(parent);
            } else if (allNoPurchase) {
                //未售后
                parent.setPostsaleState(InstancePostSaleStateEnum.UN_PURCHASED.getValue());
                updateList.add(parent);
            } else if (refundStatusSet.contains(MedicationRecom.REFUND_STATUS_APART) || (noPurchase && hasPurchase)) {
                //部分售后
                parent.setPostsaleState(InstancePostSaleStateEnum.PARTIAL_PURCHASE.getValue());
                updateList.add(parent);
            }
            if (ObjectUtil.isNull(parent.getRefundAt())) {
                parent.setRefundAt(LocalDateTimeUtil.now());
            }
            parent.setChangedAt(LocalDateTime.now());
            log.info("联合处方售后状态变更,updateList:{}", JSONArray.toJSONString(updateList));
            updateBatchById(updateList);
            return;
        }
    }

    private AddInstanceRelationDTO buildRelationDTO(MedicationRecom recom, String instanceSn, String parentSn,
                                                    Integer instanceType, Integer instanceBusinessType,
                                                    String prescriptionSn, Long teamId, Integer instanceNum) {
        return AddInstanceRelationDTO.builder()
                .instanceId(recom.getId())
                .instanceSn(instanceSn)
                .instanceType(instanceType)
                .doctorId(recom.getDoctorId())
                .ucDoctorId(recom.getUcDoctorId())
                .patientId(recom.getPatientId())
                .ucPatientId(recom.getUcPatientId())
                .instanceBusinessType(instanceBusinessType)
                .prescriptionSn(prescriptionSn)
                .doctorTeamId(teamId)
                .parentSn(parentSn)
                .instanceNum(instanceNum)
                .agencyId(recom.getAgencyId())
                .build();
    }

    private Map<Long, Map<String, SkuBaseDetailInfoResponse>> getSkuLabel(List<UnifiedPrescriptionInstanceInfoVO> records, Map<Long, List<MedicationRecomDetail>> detailMap) {

        List<QueryAgencySkuRequest> requests = new ArrayList<>();

        for (UnifiedPrescriptionInstanceInfoVO record : records) {
            if (ObjectUtil.notEqual(record.getPrescriptionInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                continue;
            }
            List<MedicationRecomDetail> detailList = detailMap.get(record.getPrescriptionInstanceId());
            if (CollUtil.isEmpty(detailList)) {
                log.error("西药处方实例药品为空,处方实例ID:{}", record.getPrescriptionInstanceId());
                continue;
            }
            for (MedicationRecomDetail recomDetail : detailList) {
                QueryAgencySkuRequest skuRequest = new QueryAgencySkuRequest();
                skuRequest.setSkuId(recomDetail.getSkuId());
                skuRequest.setAgencyId(Long.valueOf(record.getAgencyId()));
                skuRequest.setRecommendType(MedicationRecom.RECOM_TYPE_WESTERN);
                requests.add(skuRequest);
            }
        }
        if (CollUtil.isEmpty(requests)) {
            return MapUtil.empty();
        }
        List<SkuBaseDetailInfoResponse> responses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(requests);

        if (CollUtil.isNotEmpty(responses)) {
            Map<String, SkuBaseDetailInfoResponse> oldSkuMap = responses.stream()
                    .collect(toMap(response -> response.getOldSkuId() + "_" + response.getAgencyId(), c -> c, (k1, k2) -> k2));
            Map<String, SkuBaseDetailInfoResponse> skuMap = responses.stream()
                    .collect(toMap(response -> response.getSkuId() + "_" + response.getAgencyId(), c -> c, (k1, k2) -> k2));

            Map<Long, Map<String, SkuBaseDetailInfoResponse>> result = new HashMap<>();
            for (UnifiedPrescriptionInstanceInfoVO record : records) {
                Long prescriptionInstanceId = record.getPrescriptionInstanceId();
                Map<String, SkuBaseDetailInfoResponse> combinedMap = new HashMap<>();
                combinedMap.putAll(oldSkuMap);
                combinedMap.putAll(skuMap);
                result.put(prescriptionInstanceId, combinedMap);
            }
            return result;
        }
        return MapUtil.empty();
    }

    @Override
    public List<String> listParentInstanceRelation(ListRecommendByParamDTO listRecommendByParamDTO) {
        return baseMapper.listParentInstanceRelation(listRecommendByParamDTO);
    }

    @Override
    public Map<String, Integer> getDoctorUseNumProtocolByPrescriptionSnBatch(List<String> prescriptionSns) {
        log.info("批量获取协定方医生使用人数 prescriptionSns:{}", prescriptionSns);
        if (CollUtil.isEmpty(prescriptionSns)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PrescriptionInstanceRelation::getPrescriptionSn, prescriptionSns);
        wrapper.eq(PrescriptionInstanceRelation::getInstanceBusinessType, 1);
        wrapper.eq(PrescriptionInstanceRelation::getInstanceType, 2);
        wrapper.eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue());
        wrapper.select(PrescriptionInstanceRelation::getPrescriptionSn, PrescriptionInstanceRelation::getDoctorId);
        List<PrescriptionInstanceRelation> list = this.list(wrapper);

        return list.stream()
                .collect(Collectors.groupingBy(
                        PrescriptionInstanceRelation::getPrescriptionSn,  // 按照 prescriptionSn 分组
                        Collectors.mapping(PrescriptionInstanceRelation::getDoctorId, Collectors.toSet())  // 获取唯一的 doctorId 集合
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,  // 键为 prescriptionSn
                        entry -> entry.getValue().size()  // 值为医生数量，即 doctorId 的集合大小
                ));
    }

    @Override
    public PrescriptionInstanceRelation queryParentInstanceByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(ucPatientId)) {
            return null;
        }
        return this.getOne(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getUcPatientId, ucPatientId)
                .eq(PrescriptionInstanceRelation::getInstanceId, -1)
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(PrescriptionInstanceRelation::getId)
                .last("limit 1"));
    }

    @Override
    public PrescriptionInstanceRelation getParentInstanceByAdvanceMedicalRecordId(Long advanceMedicalRecordId) {
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByAdvanceMedicalRecordId(advanceMedicalRecordId, AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE);
        if (ObjectUtil.isNull(amrRelationPrescription)) {
            return null;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceSn, amrRelationPrescription.getPrescriptionSn())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public void updatePatientIdByInstanceSns(List<String> instanceSns, Long patientId, Long ucPatientId, Long patientProfileId) {
        LambdaUpdateWrapper<PrescriptionInstanceRelation> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionInstanceRelation>()
                .in(PrescriptionInstanceRelation::getInstanceSn, instanceSns)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .set(PrescriptionInstanceRelation::getPatientId, patientId)
                .set(PrescriptionInstanceRelation::getUcPatientId, ucPatientId)
                .set(patientProfileId != null, PrescriptionInstanceRelation::getPatientProfileId, patientProfileId)
                .set(PrescriptionInstanceRelation::getChangedAt, LocalDateTime.now());
        this.update(lambdaUpdateWrapper);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> patientReceivePrescription(PatientCommonHandleReq req) {
        log.info("患者认领治疗方案参数,req:{}", JSONUtil.toJsonStr(req));
        Integer source = req.getSource();
        if (ObjectUtil.notEqual(source, UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue())
                && ObjectUtil.notEqual(source, UcUserSourceEnum.BD_PAYMENT_LINK.getValue())
                && ObjectUtil.notEqual(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(), source)
                && ObjectUtil.notEqual(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(), source)
                && ObjectUtil.notEqual(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue(), source)) {
            return Result.failed(ResultStatus.FAIL);
        }

        String prescriptionSn = req.getPrescriptionSn();
        Long patientUcUserId = req.getPatientUcUserId();
        if (StrUtil.isEmpty(prescriptionSn) || ObjectUtil.isNull(patientUcUserId)) {
            return Result.failed(ResultStatus.FAIL);
        }

        AmrRelationPrescription relationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        if (ObjectUtil.isNull(relationPrescription)) {
            log.error("治疗方案未关联预病历,prescriptionSn:{}", prescriptionSn);
            return Result.failed("治疗方案未关联预病历");
        }

        if (ObjectUtil.equals(relationPrescription.getReceiveState(), AdvanceMedicalRecordConstant.ARM_ALREADY_RECEIVE_STATE)) {
            log.warn("治疗方案已被认领,prescriptionSn:{}", prescriptionSn);
            return Result.failed("治疗方案已被认领");
        }

        PrescriptionInstanceRelation prescriptionInstanceRelation = queryByInstanceSn(prescriptionSn);
        if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
            log.warn("认领治疗方案不存在,prescriptionSn:{}", prescriptionSn);
            return Result.failed("认领治疗方案不存在");
        }
        // 校验父处方状态，是否审核完毕
        if (ObjectUtil.notEqual(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.YES_SEND_STATE, prescriptionInstanceRelation.getSendState())) {
            log.warn("认领治疗方案，该治疗方案未审核完毕，prescriptionSn:{}", prescriptionSn);
            return Result.failed("治疗方案未审核完毕，无法认领");
        }
        Long ucPatientId = prescriptionInstanceRelation.getUcPatientId();
        if (ObjectUtil.isNotNull(ucPatientId) && !NumberUtil.equals(BigDecimal.ZERO, NumberUtil.toBigDecimal(ucPatientId)) && ObjectUtil.notEqual(ucPatientId, patientUcUserId)) {
            log.warn("治疗方案不属于该患者，无法认领,ucPatientId:{},patientUcUserId:{}", ucPatientId, patientUcUserId);
            return Result.failed("治疗方案不属于该患者，无法认领");
        }
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = ucUserFacadePlus.selectDoctorPatientBinding(patientUcUserId, req.getDoctorUcId());
        // 不去校验医生屏蔽患者状态，放开权限，让患者认领
        Boolean pdBinding = ObjectUtil.isNotNull(patientPersonalDoctorDTO) /*&& ObjectUtil.equals(patientPersonalDoctorDTO.getRelationFlag(), 0)*/;
        if (!BooleanUtil.isTrue(pdBinding)) {
            log.error("医患未绑定，无法认领治疗方案");
            return Result.failed("医患未绑定，无法认领治疗方案");
        }

        PatientVO patientVO = patientFacadePlus.selectByUcUserId(patientUcUserId);
        if (ObjectUtil.isNull(patientVO)) {
            log.error("患者不存在,ucUserId:{}", patientUcUserId);
            return Result.failed("患者不存在");
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("医生不存在,ucUserId:{}", req.getDoctorUcId());
            return Result.failed("医生不存在");
        }
        Integer checkUnionPrescriptionInnerType = recomUtil.checkUnionPrescriptionInnerType(prescriptionSn);
        if (ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), checkUnionPrescriptionInnerType)) {
            // 用药建议作废判断
            UnitePrescriptionDetailVO unitePrescriptionDetailVO = prescriptionService.unitePrescriptionDetail(prescriptionSn, null, null);
            if (ObjectUtil.isNull(unitePrescriptionDetailVO)) {
                log.error("查询不到该用药建议 prescriptionSn:{}", prescriptionSn);
                return Result.failed("查询不到该用药建议");
            }
            if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getInvalid())) {
                log.warn("该用药建议已作废，无法认领 prescriptionSn:{}", prescriptionSn);
                return Result.failed("该用药建议已作废，无法认领");
            }
            if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getExpireStatus())) {
                log.warn("该用药建议已失效，无法认领 prescriptionSn:{}", prescriptionSn);
                return Result.failed("该用药建议已失效，无法认领");
            }
        }

        // 处理就诊人
        Long patientProfileId = prescriptionInstanceRelation.getPatientProfileId();
        if (prescriptionInstanceRelation.getPatientProfileId() == null || prescriptionInstanceRelation.getPatientProfileId() <= 0) {
            patientProfileId = recomUtil.getPatientProfileId(doctorVO.getUcUserId(), patientVO.getId(), patientVO.getUcUserId());
            prescriptionInstanceRelation.setPatientProfileId(patientProfileId);
        }

        // 用药建议绑定判断
        String patientName = "";
        Integer patientAge = 0;
        Integer patientGender = 2;
        Boolean patientInfoFlag = Boolean.FALSE;
        Long patientId = patientVO.getId();
        Long consultId;
        //发起免费问诊，获取问诊id
        if (ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), checkUnionPrescriptionInnerType)) {
            // 智能处方问诊
            consultId = cureConsultFeignClient.getConsultIdForXuFangV2(doctorVO.getUcUserId(), patientVO.getUcUserId(), ConsultSourceEnum.INTELLIGENT_PRESCRIPTION.getValue(), prescriptionInstanceRelation.getPatientProfileId());
        } else {
            // 预病历问诊
            consultId = cureConsultFeignClient.getConsultIdForXuFangV2(doctorVO.getUcUserId(), patientVO.getUcUserId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), prescriptionInstanceRelation.getPatientProfileId());
        }
        log.info("getConsultId consultIdForXuFang:{}", consultId);

        if (ObjectUtil.equals(UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue(), source)
                || ObjectUtil.equals(UcUserSourceEnum.BD_PAYMENT_LINK.getValue(), source)) {
            // 查询一下BD陪诊记录
            AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(relationPrescription.getAdvanceMedicalRecordId());
            Long accompanyPatientsRecordId = advanceMedicalRecord.getAccompanyPatientsRecordId();
            BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyByIdV2(accompanyPatientsRecordId);
            String tempPatientName = "";
            if (ObjectUtil.isNotEmpty(bdAccompanyQueryRes)) {
                tempPatientName = bdAccompanyQueryRes.getPatientName();
            }
            // 更新BD陪诊患者列表对应患者记录
            if (ObjectUtil.equals(YesNoEnum.NO.getValue(), patientVO.getStatus())
                    && ObjectUtil.equals(PatientStatusEnum.NO.getValue(), patientVO.getInformationStatus())
                    && !StrUtil.equals(tempPatientName, patientVO.getNickName())) {
                // 未实名认证 and 未完善信息 and 陪诊名称和患者昵称不一致，进行同步(将bd的名称、年龄、性别同步)
                ImproveInformationRequest improveInformationRequest = new ImproveInformationRequest();
                improveInformationRequest.setName(bdAccompanyQueryRes.getPatientName());
                improveInformationRequest.setGender(bdAccompanyQueryRes.getGender());
                improveInformationRequest.setUcPatientId(patientUcUserId);
                improveInformationRequest.setAge(bdAccompanyQueryRes.getAge());
                patientFacadePlus.improveInformationNoBirthday(improveInformationRequest);
            }
        }

        if (ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(), source)
                || ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(), source)
                || ObjectUtil.equals(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue(), source)) {
            if (ObjectUtil.isNull(consultId)) {
                log.error("用药建议—发起问诊失败,ucDoctorId:{},ucPatientId:{}", req.getDoctorUcId(), patientUcUserId);
                return Result.failed("用药建议—发起问诊失败");
            }

            // 判断患者信息情况（是否完善信息）
            if (ObjectUtil.equals(YesNoEnum.YES.getValue(), patientVO.getStatus()) || ObjectUtil.equals(PatientStatusEnum.YES.getValue(), patientVO.getInformationStatus())) {
                // 已认证
                patientName = patientVO.getName();
                patientAge = patientVO.getAge();
                patientGender = patientVO.getGender();
                patientInfoFlag = Boolean.TRUE;
            }
        }
        List<PrescriptionInstanceRelation> childInstanceRelationList = listByParentSn(prescriptionSn);
        //更新治疗方案关联预病历表
        relationPrescription.setPatientId(patientVO.getId());
        relationPrescription.setUcPatientId(patientVO.getUcUserId());
        relationPrescription.setReceiveState(AdvanceMedicalRecordConstant.ARM_ALREADY_RECEIVE_STATE);
        amrRelationPrescriptionService.update(relationPrescription);

        //处方实例编号
        List<String> preSerialNumbers = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());

        //健康辅助方编号
        List<String> healthSerialNumbers = childInstanceRelationList.stream().filter(p -> ObjectUtil.equals(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());

        if (ObjectUtil.isNotEmpty(prescriptionSn)) {
            // 更新父处方实例关联表
            updatePatientIdByInstanceSns(Collections.singletonList(prescriptionSn), patientId, patientUcUserId, patientProfileId);
        }
        if (CollUtil.isNotEmpty(preSerialNumbers)) {
            //更新处方实例关联表
            updatePatientIdByInstanceSns(preSerialNumbers, patientId, patientUcUserId, patientProfileId);

            //更新处方实例表
            drMedicationRecomService.updatePatientIdBySerialNumbers(preSerialNumbers, patientId, patientUcUserId, consultId, patientProfileId);

            //更新处方信息表
            List<Long> preRecomIds = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
            medicationRecomInfoDao.updatePatientIdByRecomIds(preRecomIds, patientId, patientUcUserId, patientName, patientAge, patientGender);
        }
        if (CollUtil.isNotEmpty(healthSerialNumbers)) {
            // 更新健康辅助方的处方实例关联表
            updatePatientIdByInstanceSns(healthSerialNumbers, patientId, patientUcUserId, patientProfileId);

            //更新健康辅助方表
            healthPrescriptionMapper.updatePatientIdBySerialNumber(healthSerialNumbers.iterator().next(), patientId, patientUcUserId, consultId, patientName, patientAge, patientGender, patientProfileId);
        }

        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());

        MedicationRecom medicationRecom = null;
        DrHealthPrescription healthPrescription = null;

        List<PrescriptionInstanceRelation> recomRelations = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(toList());
        if (CollUtil.isNotEmpty(recomRelations)) {
            //处方IM卡片
            List<MedicationRecom> onlinePresInfoBySerialNumberList = drMedicationRecomService.getOnlinePresInfoBySerialNumberList(CollUtil.newHashSet(preSerialNumbers));
            medicationRecom = onlinePresInfoBySerialNumberList.iterator().next();

            Long finalConsultId = consultId;
            onlinePresInfoBySerialNumberList.forEach(r -> {
                insertTreatmentServiceFeeSettingLog(r.getId(), finalConsultId);
                //添加购物车
                if (ObjectUtil.equals(UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode(), checkUnionPrescriptionInnerType)) {
                    // 用药建议后面完善信息后再保存购物车
                    recomUtil.addToCart(r);
                }
            });
        }
        if (CollUtil.isNotEmpty(healthSerialNumbers)) {
            String healthSn = healthSerialNumbers.iterator().next();
            healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(healthSn);
            insertTreatmentServiceFeeSettingLog(healthPrescription.getId(), consultId);
            //健康用品添加购物车处理
            if (ObjectUtil.equals(UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode(), checkUnionPrescriptionInnerType)) {
                mallPrescriptionHandler.sendHealthCartMsg(healthPrescription);
            }
        }
        if (ObjectUtil.equals(UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode(), checkUnionPrescriptionInnerType)) {
            // 实名认证，变成治疗方案
            if (CollUtil.isNotEmpty(recomRelations)) {
                // 预病历在认领的时候预保存预约单，用药建议在完善信息后保存
                String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
                RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                RevisitRemindInfoBO revisitRemindInfoBO = ObjectUtil.isNotEmpty(recomParamVO.getNewRevisitRemindInfo()) ? recomParamVO.getNewRevisitRemindInfo() : recomParamVO.getRevisitRemindInfo();
                recomUtil.preSaveReserveInfo(medicationRecom, revisitRemindInfoBO, advanceMedicalRecord.getId(), advanceMedicalRecord.getMedicalRecordType());

                DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(medicationRecom.getId());
                medicationRecom.setPatientReceive(Boolean.TRUE);
                recomCreaterService.sendWesternPreInstanceImMsg(medicationRecom, recomInfo, Boolean.FALSE, StrUtil.EMPTY, Boolean.FALSE);
                recomAuditLogDao.updatePatientIdBySerialNumbers(preSerialNumbers, patientId, patientName);

                // 生成患者待支付待办 + 3天失效MQ
                patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(medicationRecom.getUcPatientId(), medicationRecom.getUcDoctorId(), prescriptionSn);

            } else if (CollUtil.isNotEmpty(healthSerialNumbers)) {
                //健康方卡片
                List<DrHealthPrescriptionDetail> healthPrescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(healthPrescription.getId());
                MsgVO msgVO = sendPrescriptionByUserCenter(healthPrescription, healthPrescriptionDetails, prescriptionSn);

                // 生成患者待支付待办 + 3天失效MQ
                patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(healthPrescription.getUcPatientId(), healthPrescription.getUcDoctorId(), prescriptionSn);
            }
            dealRecommendBusiness(medicationRecom);
        } else {
            // 发送用药建议卡片
            sendMedicationRecommendation(amrRelationPrescription);
            if (CollUtil.isNotEmpty(recomRelations)) {
                // 患者ID存在需要补充的操作
                dealPatientIdExistDataAboutMedicationAdvice(medicationRecom);
                if (patientInfoFlag) {
                    // 更新处方审核日志表（cms处方审核需要）
                    recomAuditLogDao.updatePatientIdBySerialNumbers(preSerialNumbers, patientId, patientName);
                }
            }
        }
        //注册ai场景
        log.info("处方认领注册智能体,ucPatientId:{}, ucDoctorId:{},parentSn:{}", patientUcUserId, doctorVO.getUcUserId(), prescriptionSn);
        aiAgentUtil.savePreWaitBuyAiScene(patientUcUserId, doctorVO.getUcUserId(), prescriptionSn);
        if (ObjectUtil.isNotNull(medicationRecom)) {
            logService.pushMedicationRecomLog(medicationRecom);
        }

        //开方关闭补充诊疗记录智能体
        recomUtil.doHandleCloseIntelligentSupplementMedicalRecord(doctorVO.getUcUserId(), patientVO.getUcUserId());
        return Result.success();
    }

    /**
     * 插入问诊费记录
     *
     * @param id
     * @param consultId
     */
    private void insertTreatmentServiceFeeSettingLog(Long id, Long consultId) {
        Object cache = redisTemplate.opsForValue().get(String.format(RedisKeyGenerator.genRecommendCureFreeAdd(id), id));
        if (Objects.isNull(cache)) {
            return;
        }
        TreatmentServiceFeeSettingLogAddRequest request = JSONObject.parseObject(cache.toString(), TreatmentServiceFeeSettingLogAddRequest.class);
        request.setConsultId(consultId);
        cureFeignPlus.insert(request);
    }

    private MsgVO sendPrescriptionByUserCenter(DrHealthPrescription prescription, List<DrHealthPrescriptionDetail> healthPrescriptionDetails, String parentSn) {
        HealthSendVO sendVO = HealthSendVO.builder()
                .prescriptionId(prescription.getId()).doctorId(prescription.getDoctorId())
                .patientId(prescription.getPatientId()).totalPrice(prescription.getTotalPrice())
                .invalid(0)
                .patientName(prescription.getPatientName())
                .patientAge(prescription.getPatientAge())
                .patientAgeUnit(prescription.getPatientAgeUnit())
                .patientGender(prescription.getPatientGender())
                .parentInstanceSn(parentSn)
                .build();

        List<HealthPresciptionSendItem> sendItems = new ArrayList<>();
        healthPrescriptionDetails.forEach(item -> {
            HealthPresciptionSendItem sendItem = new HealthPresciptionSendItem();
            BeanUtils.copyProperties(item, sendItem);
            sendItems.add(sendItem);
        });
        String itemString = JSONArray.parseArray(JSON.toJSONString(sendItems)).toString();
        sendVO.setItems(itemString);
        CustomMessagePatientDoctorDTO patientDoctorDTO = new CustomMessagePatientDoctorDTO();
        patientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        patientDoctorDTO.setFrom(String.valueOf(prescription.getUcDoctorId()));
        patientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        patientDoctorDTO.setPatientId(prescription.getUcPatientId());
        patientDoctorDTO.setDoctorId(prescription.getUcDoctorId());
        patientDoctorDTO.setMsgType(MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType());
        String jsonString = JSONObject.toJSONString(sendVO);
        // 添加上IM消息配置
        Map<String, Object> map = JSONObject.parseObject(jsonString, Map.class);
        Map<String, Object> settingBodyMap = recomUtil.buildSettingBodyMap();
        map.putAll(settingBodyMap);
        patientDoctorDTO.setData(map);
        patientDoctorDTO.setExtension(recomUtil.buildSettingExtMap());
        log.info("认领治疗方案调用im发送健康辅助方：from:{}, to:{}", patientDoctorDTO.getFrom(), patientDoctorDTO.getPatientId());
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(patientDoctorDTO);
        log.info("认领治疗方案im发送健康辅助方response：code:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());
        return commonResponse.getData();
    }

    /**
     * 发送用药建议卡片
     *
     * @param amrRelationPrescription
     * @return
     */
    private MsgVO sendMedicationRecommendation(AmrRelationPrescription amrRelationPrescription) {
        log.info("发送用药建议卡片，amrRelationPrescription:{}", amrRelationPrescription);
        // 用药建议信息
        if (ObjectUtil.isEmpty(amrRelationPrescription)) {
            return null;
        }
        Long ucPatientId = amrRelationPrescription.getUcPatientId();
        Long ucDoctorId = amrRelationPrescription.getUcDoctorId();
        CustomMessagePatientDoctorDTO patientDoctorDTO = new CustomMessagePatientDoctorDTO();
        patientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        patientDoctorDTO.setFrom(String.valueOf(ucDoctorId));
        patientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        patientDoctorDTO.setPatientId(ucPatientId);
        patientDoctorDTO.setDoctorId(ucDoctorId);
        patientDoctorDTO.setMsgType(MsgTypeEnum.MEDICATION_RECOMMENDATION.getBusinessType());
        MedicationRecommendationMessage medicationRecommendationMessage = new MedicationRecommendationMessage();
        medicationRecommendationMessage.setPrescriptionSn(amrRelationPrescription.getPrescriptionSn());
        medicationRecommendationMessage.setDoctorId(amrRelationPrescription.getUcDoctorId());
        medicationRecommendationMessage.setExpiredTimeDay(AdvanceMedicalRecordConstant.MEDICATION_RECOMMENDATION_EXPIRED_TIME);
        medicationRecommendationMessage.setTitle(AdvanceMedicalRecordConstant.MEDICATION_RECOMMENDATION_IM_TITLE);
        medicationRecommendationMessage.setContent(String.format(AdvanceMedicalRecordConstant.MEDICATION_RECOMMENDATION_IM_MESSAGE, AdvanceMedicalRecordConstant.MEDICATION_RECOMMENDATION_EXPIRED_TIME));
        Map<String, Object> dataMap = BeanUtil.beanToMap(medicationRecommendationMessage, false, false);
        patientDoctorDTO.setData(dataMap);
        log.info("调用im发送用药建议：from:{}, to:{}", patientDoctorDTO.getFrom(), patientDoctorDTO.getPatientId());
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(patientDoctorDTO);
        log.info("调用im发送用药建议response：code:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());

        // 生成患者待支付待办 + 3天失效MQ
        patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(ucPatientId, ucDoctorId, amrRelationPrescription.getPrescriptionSn());

        return commonResponse.getData();
    }

    /**
     * IM卡片发送后一些处方操作处理（患者ID存在需要补充的操作）
     *
     * @param recom
     */
    public void dealPatientIdExistDataAboutMedicationAdvice(MedicationRecom recom) {
        log.info("患者已经注册，更新数据，recom:{}", recom);
        if (ObjectUtil.isNull(recom)) {
            return;
        }

        // 处理用药周期相关  @Since 2025-3-17 心身临观（只有患者ID）
        recom.setPatientReceive(Boolean.TRUE);
        recomUtil.handleOnlineMedicationCyclePlan(recom);

        // 开启医患的全病程周期
        recomCreaterService.startDiseaseCourseCycle(recom, null);

        // 有效扫码审核
        recomUtil.sendEffectiveScanAuditMQ(recom);

        // 新五项数据有效扫描判定
        recomUtil.sendNewDataEffectiveScanMQ(recom);

    }

    /**
     * IM卡片发送后一些处方操作处理（患者名称、年龄、性别存在需要补充的操作）
     *
     * @param prescriptionSn
     * @param advanceMedicationRecordId
     */
    public void dealPatientNameExistDataAboutMedicationAdvice(String prescriptionSn, Long advanceMedicationRecordId) {
        log.info("患者已经完善用药建议信息，更新数据，prescriptionSn:{}, advanceMedicationRecordId:{}", prescriptionSn, advanceMedicationRecordId);
        if (StrUtil.isEmpty(prescriptionSn)) {
            return;
        }
        List<PrescriptionInstanceRelation> childInstanceRelationList = listByParentSn(prescriptionSn);
        if (CollectionUtil.isEmpty(childInstanceRelationList)) {
            return;
        }
        List<PrescriptionInstanceRelation> westernChildInstanceRelationList = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(toList());
        List<Long> healthRecomIdList = childInstanceRelationList.stream().filter(p -> ObjectUtil.equals(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
        if (CollectionUtil.isEmpty(westernChildInstanceRelationList) && CollectionUtil.isEmpty(healthRecomIdList)) {
            log.info("当前没有处方数据，不需要后续的更新数据处理");
            return;
        }
        List<Long> recomIdList = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
        List<MedicationRecom> medicationRecomList;
        if (CollectionUtil.isNotEmpty(recomIdList)) {
            medicationRecomList = drMedicationRecomService.listByIds(recomIdList);
            // 加购物车
            medicationRecomList.forEach(m -> {
                recomUtil.addToCartSync(m);
            });
        }
        // 健康用品添加购物车
        if (CollectionUtil.isNotEmpty(healthRecomIdList)) {
            List<DrHealthPrescription> drHealthPrescriptions = healthPrescriptionMapper.listByIds(new HashSet<>(healthRecomIdList));
            drHealthPrescriptions.forEach(h -> {
                mallPrescriptionHandler.sendHealthCartSync(h);
            });
        }
        if (CollectionUtil.isNotEmpty(westernChildInstanceRelationList)) {
            PrescriptionInstanceRelation instanceRelation = westernChildInstanceRelationList.iterator().next();
            String instanceSn = instanceRelation.getInstanceSn();
            MedicationRecom medicationRecom = drMedicationRecomService.getBySerialNumber(instanceSn);
            if (ObjectUtil.isNull(medicationRecom)) {
                log.error("处方记录为空，不进行处方后续的更新数据处理");
            } else {
                // 必须要有name、age、gender等字段的值
                // 发送mq处理处方开方埋点
                recomUtil.sendRecommendEventTrace(medicationRecom.getId());

                // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方（只有患者ID）
                log.info("补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方 recom={}", medicationRecom);
                recomUtil.handleSendSupplementMedicalRecordInvalidEventMqMsg(medicationRecom);

                // 处理续方时核销预约单（只有患者ID）
                recomUtil.sendReserveCheckingMq(medicationRecom);

                // 处理续方时判断生成复诊核销工单（只有患者ID）
                recomUtil.effectiveScanCodeWorkOrderCheck(medicationRecom);

                //待购工单
                recomUtil.recomNotBuyRemind(medicationRecom.getId());

                //复诊预约
                recomUtil.validateAndSendSuggestJoinGroupSystemMsg(medicationRecom);

                //处方关联病历
                recomCreaterService.relationMedicalRecord(medicationRecom, null);
            }
        }
        // 预病历ID查询对应的文件签署内容
        recomUtil.sendMedicationRecommendationEsign(prescriptionSn, advanceMedicationRecordId);
    }

    @Override
    public void updateDataForPatientImproveInformation(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        log.info("用药建议——患者完善信息更新处方信息，revisitRemindInfoAndPatientInfoDTO:{}", revisitRemindInfoAndPatientInfoDTO);
        if (ObjectUtil.isEmpty(revisitRemindInfoAndPatientInfoDTO) || StrUtil.isEmpty(revisitRemindInfoAndPatientInfoDTO.getPrescriptionSn())) {
            return;
        }
        String prescriptionSn = revisitRemindInfoAndPatientInfoDTO.getPrescriptionSn();
        String patientName = revisitRemindInfoAndPatientInfoDTO.getPatientName();
        Integer patientAge = revisitRemindInfoAndPatientInfoDTO.getPatientAge();
        Integer patientGender = revisitRemindInfoAndPatientInfoDTO.getPatientGender();
        Long ucPatientId = revisitRemindInfoAndPatientInfoDTO.getUcPatientId();
        Long patientProfileId = revisitRemindInfoAndPatientInfoDTO.getPatientProfileId();
        List<PrescriptionInstanceRelation> childInstanceRelationList = listByParentSn(prescriptionSn);
        PrescriptionInstanceRelation parentInstanceSn = this.queryByInstanceSn(prescriptionSn);
        if (patientProfileId != null && patientProfileId > 0) {
            List<Long> toUpdateIds = childInstanceRelationList.stream().map(PrescriptionInstanceRelation::getId).collect(toList());
            toUpdateIds.add(parentInstanceSn.getId());
            boolean update = this.update(Wrappers.<PrescriptionInstanceRelation>lambdaUpdate().in(PrescriptionInstanceRelation::getId, toUpdateIds)
                    .set(PrescriptionInstanceRelation::getPatientProfileId, patientProfileId));
            log.info("患者完善信息 更新 prescription_instance_relation 处方表就诊人信息 结果:{}, originalPatientProfileId={}, updatePatientProfileId={}, toUpdateIds={}", update, parentInstanceSn.getPatientProfileId(), patientProfileId, toUpdateIds);
        }
        //处方实例编号
        List<String> preSerialNumbers = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        //健康辅助方编号
        List<String> healthSerialNumbers = childInstanceRelationList.stream().filter(p -> ObjectUtil.equals(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isEmpty(patientVO)) {
            return;
        }
        Long patientId = patientVO.getId();
        if (CollUtil.isNotEmpty(preSerialNumbers)) {
            // 更新就诊人信息
            if (patientProfileId != null && patientProfileId > 0) {
                int updateResult = medicationRecomMapper.update(null, Wrappers.<MedicationRecom>lambdaUpdate().in(MedicationRecom::getSerialNumber, preSerialNumbers)
                        .set(MedicationRecom::getPatientProfileId, patientProfileId).set(MedicationRecom::getChangedAt, new Date()));
                log.info("患者完善信息 更新 dr_medication_recom 处方表就诊人信息 结果:{}, updatePatientProfileId={}, preSerialNumbers={}", updateResult, patientProfileId, preSerialNumbers);
            }

            //更新处方信息表
            List<Long> preRecomIds = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
            medicationRecomInfoDao.updatePatientIdByRecomIds(preRecomIds, patientId, ucPatientId, patientName, patientAge, patientGender);
            recomAuditLogDao.updatePatientIdBySerialNumbers(preSerialNumbers, patientId, patientName);
        }
        if (CollUtil.isNotEmpty(healthSerialNumbers)) {
            //更新健康辅助方表
            healthPrescriptionMapper.updatePatientIdBySerialNumber(healthSerialNumbers.iterator().next(), patientId, ucPatientId, null, patientName, patientAge, patientGender, patientProfileId);
        }
        AmrRelationPrescription amrRelationPrescription = null;
        if (BooleanUtil.isTrue(revisitRemindInfoAndPatientInfoDTO.getPatientInfoFlag())) {
            amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
            if (ObjectUtil.isNull(amrRelationPrescription)) {
                return;
            }
            dealPatientNameExistDataAboutMedicationAdvice(prescriptionSn, amrRelationPrescription.getAdvanceMedicalRecordId());
        }
        // 修改用药建议完善信息状态
        if (ObjectUtil.isNotNull(amrRelationPrescription)) {
            AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
            if (ObjectUtil.isNull(advanceMedicalRecord)) {
                return;
            }
            advanceMedicalRecord.setInformationState(AdvanceMedicalRecordInformationStateEnum.COMPLETED.getValue());
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
        }
    }

    @Override
    public Map<String, Integer> queryUnionPrescriptionInnerType(Set<String> parentSnList) {
        return recomUtil.queryUnionPrescriptionInnerType(parentSnList);
    }

    private void dealRecommendBusiness(MedicationRecom recom) {
        if (ObjectUtil.isNull(recom)) {
            return;
        }
        // 开启医患的全病程周期
        recomCreaterService.startDiseaseCourseCycle(recom, null);

        // 有效扫码审核
        recomUtil.sendEffectiveScanAuditMQ(recom);

        // 新五项数据有效扫描判定
        recomUtil.sendNewDataEffectiveScanMQ(recom);

        //待购工单
        recomUtil.recomNotBuyRemind(recom.getId());

        //处方关联病历
        recomCreaterService.relationMedicalRecord(recom, null);

        //复诊预约
        recomUtil.validateAndSendSuggestJoinGroupSystemMsg(recom);

    }

    @Override
    public Integer getDoctorRecomCount(BdAccompanyQueryReq req) {
        log.info("getDoctorRecomCount 根据时间查询医生开方数,req:{}", req);
        return this.baseMapper.getDoctorRecomCount(req);
    }

    @Override
    public PrescriptionSimpleInstanceBO getNewestInstance(Long ucPatientId) {
        log.info("getNewestInstance ucPatientId:{}", ucPatientId);
        if (Objects.isNull(ucPatientId) || ucPatientId <= 0) {
            return null;
        }
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PrescriptionInstanceRelation::getUcPatientId, ucPatientId)
                .eq(PrescriptionInstanceRelation::getInstanceId, -1L)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(PrescriptionInstanceRelation::getId)
                .last("limit 1");
        PrescriptionInstanceRelation prescriptionInstanceRelation = this.baseMapper.selectOne(queryWrapper);
        return BeanUtil.copyProperties(prescriptionInstanceRelation, PrescriptionSimpleInstanceBO.class);
    }

    /**
     * 用药建议——预保存预约单
     *
     * @param parentSn
     */
    @Override
    public void preSaveReserveInfoForAdvice(String parentSn) {
        // 用药建议在完善信息后保存
        log.info("患者完善用药建议信息，预保存预约单信息 parentSn:{}", parentSn);
        if (StrUtil.isEmpty(parentSn)) {
            log.error("患者完善用药建议信息，预保存预约单失败，入参为空");
            return;
        }
        MedicationRecom medicationRecom = null;
        AdvanceMedicalRecord advanceMedicalRecord = new AdvanceMedicalRecord();
        // 查询子处方
        List<PrescriptionInstanceRelation> childInstanceRelationList = listByParentSn(parentSn);
        // 处方实例编号
        List<String> preSerialNumbers = childInstanceRelationList.stream()
                .filter(p -> ObjectUtil.notEqual(p.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());

        if (CollUtil.isNotEmpty(preSerialNumbers)) {
            //处方IM卡片
            List<MedicationRecom> onlinePresInfoBySerialNumberList = drMedicationRecomService.getOnlinePresInfoBySerialNumberList(CollUtil.newHashSet(preSerialNumbers));
            medicationRecom = onlinePresInfoBySerialNumberList.iterator().next();
        }
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(parentSn);
        if (ObjectUtil.isNotEmpty(amrRelationPrescription)) {
            advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
        }
        String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
        RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
        recomUtil.preSaveReserveInfo(medicationRecom, recomParamVO.getRevisitRemindInfo(), advanceMedicalRecord.getId(), advanceMedicalRecord.getMedicalRecordType());
        // 西药处方审核通过 处理新增复诊预约卡片消息（只有患者ID）【实际保存复诊预约数据】
        recomUtil.doSaveReserveInfoForMedicationAdvice(medicationRecom);
    }

    @Override
    public MsgVO sendWesternPreInstanceInReviewImMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo) {
        if (ObjectUtil.isNull(recom)) {
            log.error("发送处方审核中IM消息实例为空");
            return null;
        }
        String serialNumber = recom.getSerialNumber();
        PrescriptionInstanceRelation prescriptionInstanceRelation = queryByInstanceSn(serialNumber);
        if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
            log.error("查询处方实例关联关系不存在,serialNumber:{}", serialNumber);
            return null;
        }
        String parentSn = prescriptionInstanceRelation.getParentSn();
        Object object = redisTemplate.opsForValue().get(String.format(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.PRESCRIPTION_PARAM_AUDIT_CACHE_KEY, parentSn));
        if (ObjectUtil.isNull(object)) {
            log.error("缓存数据不存在,serialNumber:{}", serialNumber);
            return null;
        }
        SavePrescriptionParamCacheBO paramCacheBO = JSONObject.parseObject(object.toString(), SavePrescriptionParamCacheBO.class);
        PrescriptionInstanceMessage prescriptionInstanceMessage = buildBasePrescriptionInstanceMessage(recomInfo, prescriptionInstanceRelation);
        prescriptionInstanceMessage.setExpireAt(DateUtil.parseDateToString(recom.getExpireAt(), DateUtil.DATE_TIME_FORMAT));
        if (ObjectUtil.equals(paramCacheBO.getRecommendType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
            RecomParamVO recomParamVO = paramCacheBO.getRecomParamVO();
            buildWesternPrescriptionInstanceMessage(recom, prescriptionInstanceMessage, prescriptionInstanceRelation, recomParamVO);
        } else if (ObjectUtil.equals(paramCacheBO.getRecommendType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
            ChineseMedicinePrescriptionAddVO cmPrescriptionAddVO = paramCacheBO.getChineseMedicinePrescriptionAddVO();
            buildChinesePrescriptionInstanceMessage(recom, prescriptionInstanceRelation, prescriptionInstanceMessage, cmPrescriptionAddVO);
        }
        CustomMessagePatientDoctorDTO messagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        messagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messagePatientDoctorDTO.setFrom(String.valueOf(prescriptionInstanceRelation.getUcDoctorId()));
        messagePatientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        messagePatientDoctorDTO.setPatientId(prescriptionInstanceRelation.getUcPatientId());
        messagePatientDoctorDTO.setDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        messagePatientDoctorDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE_WAIT_AUDIT.getBusinessType());
        Map<String, Object> dataMap = BeanUtil.beanToMap(prescriptionInstanceMessage, false, false);
        Map<String, Object> settingBodyMap = recomUtil.buildSettingBodyMap();
        dataMap.putAll(settingBodyMap);
        messagePatientDoctorDTO.setData(dataMap);
        messagePatientDoctorDTO.setExtension(recomUtil.buildSettingExtMap());
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(messagePatientDoctorDTO);
        log.info("联合处方IM审核中消息返回结果：commonResponse:{}", JSONUtil.toJsonStr(commonResponse));
        return commonResponse.getData();
    }

    private void buildWesternPrescriptionInstanceMessage(MedicationRecom recom, PrescriptionInstanceMessage prescriptionInstanceMessage, PrescriptionInstanceRelation prescriptionInstanceRelation, RecomParamVO recomParamVO) {

        //处理协定方
        Optional.ofNullable(recomParamVO.getAgreementPres())
                .filter(CollUtil::isNotEmpty)
                .map(list -> list.stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn).collect(toList()))
                .map(prescriptionService::selectBySnList)
                .map(list -> list.stream().map(PrescriptionEntity::getPrescriptionName).collect(toList()))
                .ifPresent(prescriptionInstanceMessage::setPrescriptionNames);

        //处理西药品
        Optional.ofNullable(recomParamVO.getItems())
                .map(list -> list.stream()
                        .map(item -> PrescriptionInstanceMessage.PrescriptionInstanceSku.builder()
                                .skuId(item.getSkuId()).skuName(item.getProductName()).build())
                        .collect(toList()))
                .ifPresent(prescriptionInstanceMessage::setSkuList);

        //处理健康用品
        Optional.ofNullable(recomParamVO.getHealthProducts())
                .map(list -> list.stream()
                        .map(hp -> PrescriptionInstanceMessage.PrescriptionInstanceSku.builder()
                                .skuId(hp.getSkuId()).skuName(hp.getSkuName()).build())
                        .collect(toList()))
                .ifPresent(prescriptionInstanceMessage::setHealthProducts);

        List<PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo> childPrescriptionInstanceInfos = new ArrayList<>();
        PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo prescriptionInstanceInfo = PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(recom.getId())
                .recomType(recom.getRecomType()).serialNumber(recom.getSerialNumber())
                .sourceType(prescriptionInstanceRelation.getInstanceBusinessType()).build();
        childPrescriptionInstanceInfos.add(prescriptionInstanceInfo);

        //子处方未保存完，查缓存
        String parentSn = prescriptionInstanceRelation.getParentSn();
        String recomPrescriptionParamKey = RedisKeyGenerator.genCombinationPrescriptionRecomPrescriptionParam(prescriptionInstanceRelation.getParentSn());
        String agreementParamKey = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentSn);
        String healthProductParamKey = RedisKeyGenerator.genCombinationPrescriptionHealthProductParam(parentSn);

        if (RedisUtils.existsKey(recomPrescriptionParamKey)) {
            List<String> westernParamStrs = RedisUtil.listOps().lrange(recomPrescriptionParamKey, 0, -1);
            westernParamStrs.forEach(s -> {
                PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(null)
                        .recomType(null).serialNumber(null)
                        .sourceType(PrescriptionBusinessTypeEnum.ORDINARY.getValue()).build();
                childPrescriptionInstanceInfos.add(prescriptionInstanceInfo);
            });
        }
        if (RedisUtils.existsKey(agreementParamKey)) {
            List<String> chineseParamStrs = RedisUtil.listOps().lrange(agreementParamKey, 0, -1);
            chineseParamStrs.forEach(s -> {
                PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(null)
                        .recomType(null).serialNumber(null).sourceType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()).build();
                childPrescriptionInstanceInfos.add(prescriptionInstanceInfo);
            });
        }
        if (RedisUtils.existsKey(healthProductParamKey)) {
            String healthProductParam = (String) RedisUtils.get(healthProductParamKey);
            if (StrUtil.isNotEmpty(healthProductParam)) {
                PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(null)
                        .recomType(null).serialNumber(null).sourceType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()).build();
                childPrescriptionInstanceInfos.add(prescriptionInstanceInfo);
            }
        }
        prescriptionInstanceMessage.setChildPrescriptionInstanceInfos(childPrescriptionInstanceInfos);
        buildRevisit(prescriptionInstanceMessage, recomParamVO.getRevisitRemindInfo());
    }

    private void buildChinesePrescriptionInstanceMessage(MedicationRecom recom, PrescriptionInstanceRelation prescriptionInstanceRelation,
                                                         PrescriptionInstanceMessage prescriptionInstanceMessage, ChineseMedicinePrescriptionAddVO cmPrescriptionAddVO) {

        List<PrescriptionInstanceMessage.PrescriptionInstanceSku> chineseMedicationItems = new ArrayList<>();
        List<String> preNames = new ArrayList<>();
        if (ObjectUtil.equal(prescriptionInstanceRelation.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && ObjectUtil.notEqual(prescriptionInstanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            List<MedicineDetail> medicineDetails = JSONObject.parseArray(recom.getMedicineDetail(), MedicineDetail.class);
            medicineDetails.forEach(r -> {
                chineseMedicationItems.add(PrescriptionInstanceMessage.PrescriptionInstanceSku.builder()
                        .skuId(r.getId()).skuName(r.getName()).skuNum(r.getDecoctionGram()).build());
            });
        } else if (ObjectUtil.equal(prescriptionInstanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            preNames.add(recom.getRecomName());
        }
        prescriptionInstanceMessage.setPrescriptionNames(preNames);
        prescriptionInstanceMessage.setChineseMedicationItems(chineseMedicationItems);

        prescriptionInstanceMessage.setSummation(recom.getSummation());
        prescriptionInstanceMessage.setUsage(recom.getUsageDosage());
        prescriptionInstanceMessage.setTaboo(recom.getTaboo());
        prescriptionInstanceMessage.setAdvice(recom.getAdvice());
//        prescriptionInstanceMessage.setPrescriptionAmount("");
        buildRevisit(prescriptionInstanceMessage, cmPrescriptionAddVO.getRevisitRemindInfo());
        PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo prescriptionInstanceInfo = PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(recom.getId())
                .recomType(recom.getRecomType()).serialNumber(recom.getSerialNumber())
                .sourceType(prescriptionInstanceRelation.getInstanceBusinessType()).build();
        prescriptionInstanceMessage.setChildPrescriptionInstanceInfos(Collections.singletonList(prescriptionInstanceInfo));
    }

    private PrescriptionInstanceMessage buildBasePrescriptionInstanceMessage(DrMedicationRecomInfo recomInfo, PrescriptionInstanceRelation prescriptionInstanceRelation) {
        PrescriptionInstanceMessage prescriptionInstanceMessage = new PrescriptionInstanceMessage();
        prescriptionInstanceMessage.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
        prescriptionInstanceMessage.setUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        prescriptionInstanceMessage.setParentInstanceSn(prescriptionInstanceRelation.getParentSn());
        prescriptionInstanceMessage.setInvalid(0);
        prescriptionInstanceMessage.setBuyFlag(0);
        prescriptionInstanceMessage.setPatientName(recomInfo.getPatientName());
        prescriptionInstanceMessage.setPatientGender(recomInfo.getPatientGender());
        prescriptionInstanceMessage.setPatientAge(recomInfo.getPatientAge());
        prescriptionInstanceMessage.setPatientAgeUnit(recomInfo.getPatientAgeUnit());
        prescriptionInstanceMessage.setAuditStatus(0);
        prescriptionInstanceMessage.setMsgShowType(MsgShowTypeEnum.PRE_WAIT_AUDIT.getCode());

        List<DrMedicationRecomDiagnosis> recomDiagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(prescriptionInstanceRelation.getInstanceId());
        List<com.drstrong.health.common.vo.recom.DiagnosisVO> diagnosisInfoList = recomDiagnosisList.stream()
                .map(d -> {
                    return com.drstrong.health.common.vo.recom.DiagnosisVO.builder()
                            .id(d.getDiagnosisId()).name(d.getName())
                            .remark(d.getRemark()).diagnosisType(d.getDiagnosisType()).build();
                }).collect(toList());

        //处理中西医诊断
        prescriptionInstanceMessage.setChineseDiagnosis(diagnosisInfoList.stream()
                .filter(d -> ObjectUtil.equal(d.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS))
                .collect(toList()));
        prescriptionInstanceMessage.setWesternDiagnosis(diagnosisInfoList.stream()
                .filter(d -> ObjectUtil.equal(d.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS))
                .collect(toList()));

        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionInstanceRelation.getParentSn());
        if (ObjectUtil.isNotNull(amrRelationPrescription)) {
            prescriptionInstanceMessage.setAdvanceMedicalRecordId(amrRelationPrescription.getAdvanceMedicalRecordId());
            prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getAdvanceMedicalRecordCardContent());
        } else {
            prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getPrescriptionCardContent());
        }
        return prescriptionInstanceMessage;
    }

    private void buildRevisit(PrescriptionInstanceMessage prescriptionInstanceMessage, RevisitRemindInfoBO revisitRemindInfo) {
        if (ObjectUtil.isNull(prescriptionInstanceMessage) || ObjectUtil.isNull(revisitRemindInfo) || BooleanUtil.isTrue(revisitRemindInfo.getNotNeedReserve())) {
            return;
        }
        //prescriptionInstanceMessage.setReserveId(reserveInfo.getReserveId());
        prescriptionInstanceMessage.setRevisitType(revisitRemindInfo.getRevisitType());
        prescriptionInstanceMessage.setReserveState(0);
//        prescriptionInstanceMessage.setDoctorConfirmType(reserveInfo.getDoctorConfirmType());
//        prescriptionInstanceMessage.setPatientConfirmType(reserveInfo.getPatientConfirmType());
        Date reverseDate = DateUtil.mergeReverseDate(revisitRemindInfo.getReserveDate(), revisitRemindInfo.getReserveDateDetail());
        prescriptionInstanceMessage.setReserveDate(DateUtil.parseDateToString(reverseDate, DateUtil.DATE_TIME_FORMAT));
        prescriptionInstanceMessage.setReserveDateStr(DateUtil.formatDate(revisitRemindInfo.getReserveDate(), DateUtil.DATE_FORMAT));
        prescriptionInstanceMessage.setReserveDateDetail(revisitRemindInfo.getReserveDateDetail());
    }

    @Override
    public String queryLastTreatmentPlanAssociatedCombination(Long ucDoctorId, Long ucPatientId, List<DiagnosisVO> diagnosisVOList, Long patientProfileId) {
        if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(ucPatientId) || CollectionUtil.isEmpty(diagnosisVOList)) {
            log.info("医患关系不存在or诊断为空，查询最近一次治疗方案关联推荐方失败, ucDoctorId:{}, ucPatientId:{}, diagnosisVOList:{}", ucDoctorId, ucPatientId, diagnosisVOList);
            return null;
        }
        List<Long> diagnosisIdList = diagnosisVOList.stream().filter(d -> ObjectUtil.equals(DiagnosisVO.DIAGNOSIS, d.getDiagnosisType())).map(DiagnosisVO::getId).distinct().collect(toList());
        List<Long> chineseDiagnosisIdList = diagnosisVOList.stream().filter(d -> ObjectUtil.equals(DiagnosisVO.CHINESE_DIAGNOSIS, d.getDiagnosisType())).map(DiagnosisVO::getId).distinct().collect(toList());
        if (CollectionUtil.isEmpty(diagnosisIdList) && CollectionUtil.isEmpty(chineseDiagnosisIdList)) {
            log.info("诊断/证型都不存在，不进行查询上一次治疗方案, diagnosisVOList:{}", JSONObject.toJSONString(diagnosisVOList));
            return null;
        }
        return prescriptionInstanceRelationMapper.queryLastTreatmentPlanAssociatedCombination(ucDoctorId, ucPatientId, diagnosisIdList, chineseDiagnosisIdList, patientProfileId);
    }

    @Override
    public Boolean checkExistByTreatment(Long ucDoctorId, Long ucPatientId) {
        if (!DoctorUtil.checkDoctorIdExist(ucDoctorId) || !PatientUtils.checkPatientIdExist(ucPatientId)) {
            log.error("查询是否存在治疗方案失败，入参错误，ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
            return Boolean.FALSE;
        }
        return prescriptionInstanceRelationMapper.checkExistByTreatment(ucDoctorId, ucPatientId);
    }

    @Override
    public List<XuFangRemindBacklogDTO> queryMedicationPeriodLessThanThreeDays(String param) {
        // 查询中药处方用药周期小于等于三天的数据
        List<XuFangRemindBacklogDTO> xuFangRemindBacklogDTOList = prescriptionInstanceRelationMapper.queryMedicationPeriodLessThanThreeDays(param);
        // 获取对应的父处方SN
        if (CollectionUtil.isEmpty(xuFangRemindBacklogDTOList)) {
            return Lists.newArrayList();
        }
        List<String> parentInstanceSnList = xuFangRemindBacklogDTOList.stream().map(XuFangRemindBacklogDTO::getParentInstanceSn).distinct().collect(Collectors.toList());
        // 分批查询订单已签收的处方父SN（获取对应的签收时间）
        Map<String, String> completeParentInstanceSnList = new HashMap<>();
        int batchSize = 1000;

        for (int i = 0; i < parentInstanceSnList.size(); i += batchSize) {
            List<String> batchList = parentInstanceSnList.subList(i, Math.min(i + batchSize, parentInstanceSnList.size()));
            Map<String, String> batchResult = mallServicePlus.queryParentInstanceSnByCompleteOrder(batchList);
            if (MapUtil.isNotEmpty(batchResult)) {
                completeParentInstanceSnList.putAll(batchResult);
            }
        }
        // 校验患者是否已经签收，需要过滤未签收的数据
        if (CollectionUtil.isEmpty(completeParentInstanceSnList)) {
            // 没有签收的
            return Lists.newArrayList();
        }

        // 获取当前时间（包含时间部分）和三天后的开始时间（00:00:00）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threeDaysLaterStart = now.toLocalDate().plusDays(3).atStartOfDay();

        // 过滤并计算最大结束时间
        return xuFangRemindBacklogDTOList.stream()
                .filter(dto -> completeParentInstanceSnList.containsKey(dto.getParentInstanceSn()) &&
                        StringUtils.isNotBlank(completeParentInstanceSnList.get(dto.getParentInstanceSn())))
                .peek(dto -> {
                    try {
                        // 解析签收时间字符串为LocalDateTime
                        String receiveTimeStr = completeParentInstanceSnList.get(dto.getParentInstanceSn());
                        LocalDateTime receiveTime = LocalDateTime.parse(receiveTimeStr, FORMATTER);

                        // 计算最大结束时间：签收时间 + 用药天数，并设置为当天的00:00:00（9.1 12:41:12 + 2天 = 9.3 12:41:12 => 9.4 00:00:00）
                        LocalDateTime maxEndLocalDateTime = receiveTime.plusDays(dto.getMaxPostsNum() + 1)
                                .toLocalDate()  // 转换为LocalDate
                                .atStartOfDay(); // 设置为当天的开始时间（00:00:00）

                        // 将LocalDateTime转换为Date
                        Date maxEndTime = Date.from(maxEndLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());

                        // 设置计算后的最大结束时间
                        dto.setMaxEndTime(maxEndTime);
                    } catch (Exception e) {
                        // 处理日期解析异常，可以根据需要记录日志或采取其他措施
                        log.error("解析签收时间失败: {}", dto.getParentInstanceSn(), e);
                        // 可以选择跳过此记录或设置默认值
                        dto.setMaxEndTime(null);
                    }
                })
                .filter(dto -> ObjectUtil.isNotNull(dto.getMaxEndTime()))
                // 最大结束时间与当前时间相差不超过3天
                .filter(dto -> {
                    LocalDateTime maxEndDateTime = dto.getMaxEndTime().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();

                    // 检查是否在 [当前时间, 三天后的00:00:00] 区间内
                    return !maxEndDateTime.isBefore(now) && !maxEndDateTime.isAfter(threeDaysLaterStart);
                })
                .collect(Collectors.toList());
    }

    /**
     * 处理关联表的子处方和父处方的状态
     *
     * @param recommendStateRequest
     * @author liuqiuyi
     * @date 2025/8/11 16:13
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> updateStateByRecommendParam(RecommendStateRequest recommendStateRequest) {
        log.info("更新处方实例关联表的购买状态，参数为：{}", JSONUtil.toJsonStr(recommendStateRequest));
        List<String> parentSnList = Lists.newArrayList();
        // 1.处理中西药处方
        if (CollectionUtil.isNotEmpty(recommendStateRequest.getRecommendIds())) {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = lambdaQuery().eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(PrescriptionInstanceRelation::getInstanceId, recommendStateRequest.getRecommendIds())
                    .ne(PrescriptionInstanceRelation::getInstanceType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                    .list();
            if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
                log.error("根据处方实例id未获取到处方数据，不处理，参数为:{}", JSONUtil.toJsonStr(recommendStateRequest));
            } else {
                List<Long> ids = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getId).collect(toList());
                lambdaUpdate().eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                        .in(PrescriptionInstanceRelation::getId, ids)
                        .set(PrescriptionInstanceRelation::getBuyState, recommendStateRequest.convertInstanceBuyState())
                        .set(PrescriptionInstanceRelation::getChangedAt, LocalDateTime.now())
                        .update();

                List<String> westernParentSnList = prescriptionInstanceRelationList.stream()
                        .map(PrescriptionInstanceRelation::getParentSn)
                        .filter(StrUtil::isNotBlank)
                        .distinct()
                        .collect(toList());
                parentSnList.addAll(westernParentSnList);
            }
        }
        // 2.处理健康处方
        if (CollectionUtil.isNotEmpty(recommendStateRequest.getHealthRecommendIds())) {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = lambdaQuery().eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(PrescriptionInstanceRelation::getInstanceId, recommendStateRequest.getHealthRecommendIds())
                    .eq(PrescriptionInstanceRelation::getInstanceType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                    .list();
            if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
                log.error("根据处方实例id未获取到处方数据，不处理，参数为:{}", JSONUtil.toJsonStr(recommendStateRequest));
            } else {
                List<Long> ids = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getId).collect(toList());
                lambdaUpdate().eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                        .in(PrescriptionInstanceRelation::getId, ids)
                        .set(PrescriptionInstanceRelation::getBuyState, recommendStateRequest.convertInstanceBuyState())
                        .set(PrescriptionInstanceRelation::getChangedAt, LocalDateTime.now())
                        .update();

                List<String> healthParentSnList = prescriptionInstanceRelationList.stream()
                        .map(PrescriptionInstanceRelation::getParentSn)
                        .filter(StrUtil::isNotBlank)
                        .distinct()
                        .collect(toList());

                parentSnList.addAll(healthParentSnList);
            }
        }
        // 3.更新父处方的购买状态
        if (CollectionUtil.isNotEmpty(parentSnList)) {
            parentSnList = CollectionUtil.distinct(parentSnList);
            lambdaUpdate().eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(PrescriptionInstanceRelation::getInstanceSn, parentSnList)
                    .set(PrescriptionInstanceRelation::getBuyState, recommendStateRequest.convertInstanceBuyState())
                    .set(PrescriptionInstanceRelation::getChangedAt, LocalDateTime.now())
                    .update();
        }
        return parentSnList;
    }

    @Override
    public Long profileIdByInstanceSn(String instanceSn) {
        log.info("根据处方实例instanceSn获取就诊人id，参数为：{}", instanceSn);
        if (StrUtil.isEmpty(instanceSn)) {
            return null;
        }
        PrescriptionInstanceRelation instanceRelation = this.getOne(Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getInstanceSn, instanceSn).last("limit 1"));

        Long patientProfileId = instanceRelation == null ? null : instanceRelation.getPatientProfileId();
        log.info("根据instanceSn获取的就诊人 patientProfileId={}", patientProfileId);
        return patientProfileId;
    }
}
