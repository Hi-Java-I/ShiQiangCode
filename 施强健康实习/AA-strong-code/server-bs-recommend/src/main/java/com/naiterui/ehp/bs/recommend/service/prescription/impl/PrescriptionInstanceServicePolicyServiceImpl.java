package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.PrescriptionInstanceRelationReq;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.PrescriptionInstanceServicePolicyVO;
import com.drstrong.health.common.vo.prescription.DoctorPrescriptionRecordInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.finance.model.enums.policy.PolicyCommissionTypeEnum;
import com.drstrong.health.finance.model.request.policy.AllPolicyInfoRequest;
import com.drstrong.health.finance.model.response.policy.AllPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.product.model.dto.product.MedicinePriceInfoVO;
import com.drstrong.health.product.model.enums.EarningPolicyTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.QueryMedicinePriceReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceServicePolicyEntity;
import com.naiterui.ehp.bs.recommend.bo.AddPreServicePolicyBO;
import com.naiterui.ehp.bs.recommend.bo.RecomPrePriceCalculationBO;
import com.naiterui.ehp.bs.recommend.bo.RecomPreSkuPriceBO;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceServicePolicyMapper;
import com.naiterui.ehp.bs.recommend.remote.OrderFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.FinanceFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductRemotePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.QiWeiMessageUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

/**
 * <p>
 * 联合处方政策费用表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-01-08
 */

@Slf4j
@Service
public class PrescriptionInstanceServicePolicyServiceImpl extends ServiceImpl<PrescriptionInstanceServicePolicyMapper, PrescriptionInstanceServicePolicyEntity> implements IPrescriptionInstanceServicePolicyService {


    @Resource
    private RecomUtil recomUtil;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService medicationPolicyService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private Environment environment;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private OrderFeignClient orderFeignClient;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Override
    public List<PrescriptionInstanceServicePolicyEntity> getByInstanceSnList(List<String> instanceSnList) {
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaUpdateWrapper<PrescriptionInstanceServicePolicyEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionInstanceServicePolicyEntity>().in(PrescriptionInstanceServicePolicyEntity::getInstanceSn, instanceSnList)
                .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(lambdaUpdateWrapper);
    }

    @Override
    public TreatmentPlanPriceResponse queryTreatmentPlanPrice(TreatmentPlanPriceRequest request) {
        Long ucDoctorId = request.getUcDoctorId();
        if (ObjectUtil.isNull(ucDoctorId)) {
            ucDoctorId = UserUtil.getUserId();
        }
        log.info("医生开方治疗方案价格实时查询参数,ucDoctorId:{},param:{}", ucDoctorId, JSONUtil.toJsonStr(request));
        Long agencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        TreatmentPlanPriceResponse response = TreatmentPlanPriceResponse.builder()
                .consultationFee(BigDecimal.ZERO).servicePackageCode(StrUtil.EMPTY)
                .drugFee(BigDecimal.ZERO).courseDiseaseServiceFee(BigDecimal.ZERO).build();

        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = request.getMedicationInfos();
        if (CollUtil.isEmpty(medicationInfos)) {
            return response;
        }

        //商品价格查询
        List<MedicinePriceInfoVO> medicinePriceInfoVOs = getMedicinePriceInfoVOs(agencyId, medicationInfos);

        //推荐处方药品信息
        List<RecomPrePriceCalculationBO> preMedicinePriceInfoVOs = getRecomPreMedicinePriceInfoVOs(agencyId, medicationInfos);

        // 查询政策code
        Set<String> codes = getPolicyCodes(medicinePriceInfoVOs);
        preMedicinePriceInfoVOs.forEach(recomPrePrice -> {
            codes.add(recomPrePrice.getPrescriptionSn());
            recomPrePrice.getMedicinePriceInfoVOS().forEach(m -> codes.add(m.getSkuCode()));
        });

        // 查询政策
        Map<String, List<CommonPolicyInfoResponse>> newPolicyInfo = recomUtil.getNewPolicyInfo(codes, ucDoctorId, null);

        //总新药费、总政策费用
        getNewMedicationTotalFee(newPolicyInfo, medicinePriceInfoVOs, preMedicinePriceInfoVOs, response, agencyId, request.getLastParentSn());
        log.info("医生开方治疗方案价格实时查询参数, response:{}", JSONUtil.toJsonStr(response));
        return response;
    }

    @Override
    public PrescriptionInstanceServicePolicyEntity queryByInstanceSn(String instanceSn) {
        LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity> queryWrapper = new LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity>()
                .eq(PrescriptionInstanceServicePolicyEntity::getInstanceSn, instanceSn)
                .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return getOne(queryWrapper);
    }

    @Override
    public void savePrescriptionInstanceServicePolicy(AddPreServicePolicyBO addPreServicePolicyBO) {
        log.info("保存联合处方总政策费用表param:{}", JSONUtil.toJsonStr(addPreServicePolicyBO));
        String prescriptionSn = addPreServicePolicyBO.getParentInstanceSn();
        String servicePackageCode = addPreServicePolicyBO.getServicePackageCode();
        if (StrUtil.isEmpty(prescriptionSn)) {
            log.error("保存联合处方政策费用参数不能为空,prescriptionSn:{}, servicePackageCode:{}", prescriptionSn, servicePackageCode);
            return;
        }
        // redis锁+幂等性校验
        String lockKey = RedisKeyGenerator.genSavePreInstanceServicePolicyLock(prescriptionSn);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, prescriptionSn);
        if (absent == null || !absent) {
            return;
        }
        try {
            redisTemplate.expire(lockKey, 60, TimeUnit.SECONDS);
            LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity> queryWrapper = new LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity>()
                    .eq(PrescriptionInstanceServicePolicyEntity::getInstanceSn, prescriptionSn)
                    .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
            if (this.count(queryWrapper) > 0) {
                log.error("联合处方政策费用已存在,prescriptionSn:{}", prescriptionSn);
                return;
            }
            PrescriptionInstanceServicePolicyEntity servicePolicyEntity = new PrescriptionInstanceServicePolicyEntity();
            servicePolicyEntity.setInstanceSn(prescriptionSn);
            if (StrUtil.isEmpty(servicePackageCode)) {
                //老版本开方，政策信息特殊处理
                servicePolicyEntity.setServicePackageDetail(new ArrayList<>());
                servicePolicyEntity.setPolicyFee(BigDecimal.ZERO);
                servicePolicyEntity.setDoctorSelfSetFee(BigDecimal.ZERO);
                servicePolicyEntity.setServiceRoundOffFee(BigDecimal.ZERO);
            } else {
                ServicePackageDetailVO servicePackageDetailVO = productRemotePlus.queryPackageDetail(servicePackageCode);
                if (ObjectUtil.isNull(servicePackageDetailVO)) {
                    log.error("服务包不存在,prescriptionSn:{}, servicePackageCode:{}", prescriptionSn, servicePackageCode);
                    throw new BusinessException(ExceptionCodes.PARAM_ERROR, "服务包不存在");
                }
                servicePolicyEntity.setServicePackageCode(servicePackageCode);
                servicePolicyEntity.setServicePackageDetail(BeanUtil.copyToList(servicePackageDetailVO.getPackageServiceInfoList(), PrescriptionInstanceServicePolicyEntity.ServicePackageDetail.class));
                servicePolicyEntity.setServicePackageFee(NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(addPreServicePolicyBO.getServicePackageFee())));
                servicePolicyEntity.setDoctorSelfSetFee(NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(addPreServicePolicyBO.getDoctorSelfSetFee())));
            }
            this.save(servicePolicyEntity);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculationTreatmentPlanPrice(String prescriptionSn, Boolean repairDataFlag) {
        log.info("药品价格计算,prescriptionSn:{}, repairDataFlag:{}", prescriptionSn, repairDataFlag);
        if (StrUtil.isEmpty(prescriptionSn)) {
            log.error("联合处方编号不能为空");
            return;
        }
        PrescriptionInstanceRelation parent = prescriptionInstanceRelationService.queryByInstanceSn(prescriptionSn);
        if (ObjectUtil.isNull(parent)) {
            log.error("联合处方不存在,prescriptionSn:{}", prescriptionSn);
            return;
        }
        List<PrescriptionInstanceRelation> childPre = prescriptionInstanceRelationService.listByParentSn(prescriptionSn);
        if (CollUtil.isEmpty(childPre)) {
            log.error("子处方实例不存在,prescriptionSn:{}", prescriptionSn);
            return;
        }
        Set<String> instanceSns = childPre.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        List<PrescriptionInstanceMedicationPolicy> medicationPolicies = medicationPolicyService.getPolicyListByInstanceSnList(instanceSns);
        if (CollUtil.isEmpty(medicationPolicies)) {
            log.error("联合处方药品政策关联不存在,prescriptionSn:{}", prescriptionSn);
            return;
        }

        //查询所有商品价格
        List<MedicinePriceInfoVO> medicinePriceInfoVOS = getMedicinePriceInfoByPolicy(parent.getUcDoctorId(), medicationPolicies);
        Map<String, MedicinePriceInfoVO> medicinePriceInfoVOMap = getMedicinePriceInfoVOMap(medicinePriceInfoVOS);

        //查询所有商品政策（包含推荐处方）
        Set<String> codes = getPolicyCodes(medicinePriceInfoVOS);
        medicationPolicies.stream()
                .filter(mp -> ObjectUtil.equals(mp.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode))
                .forEach((businessCode, policies) -> {
                    codes.add(businessCode);
                    policies.forEach(p -> codes.add(p.getSkuCode()));
                });

        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(codes, parent.getUcDoctorId(), null);

        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(parent.getDoctorId());
        Long ucDoctorId = parent.getUcDoctorId();
        Long agencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        Map<String, AllPolicyInfoResponse> allPolicyMap = getAllPolicyMap(doctorVO, teamId, codes);

        //联合处方关联的服务包查询
        PrescriptionInstanceServicePolicyEntity servicePolicyEntity = queryByInstanceSn(prescriptionSn);
        if (repairDataFlag) {
            if (Objects.nonNull(servicePolicyEntity) && StrUtil.isNotEmpty(servicePolicyEntity.getServicePackageCode())) {
                log.warn("{}无需修复", servicePolicyEntity.getInstanceSn());
                return;
            }
        }

        for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
            String skuCode = medicationPolicy.getSkuCode();
            MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.get(skuCode);
            if (ObjectUtil.isNull(medicinePriceInfoVO)) {
                log.error("sku信息查询失败,skuCode:{}", skuCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "sku信息查询失败");
            }
            Integer skuNum = PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(medicationPolicy.getInstanceType()) && medicationPolicy.getBusinessType() == 0 ? medicationPolicy.getSkuNum() * medicationPolicy.getQuantity().intValue() : medicationPolicy.getSkuNum();
            AllPolicyInfoResponse allPolicyInfoResponse = allPolicyMap.get(medicationPolicy.getBusinessCode());
            medicationPolicy.setSaleFeeInfo(buildBaseSaleFeeInfo(doctorVO, teamId, medicinePriceInfoVO, allPolicyInfoResponse, skuNum, repairDataFlag));
        }

        /**
         * 新药费计算规则
         * 1.百分比政策：新药费 = 零售价*(1-政策/0.8)
         * 2.固定金额：新药费 = 零售价 - 固定金额/0.8
         * 3.无政策：新药费 = 零售价
         *
         * 政策费计算规则
         * 政策费 = 原药费 - 新药费
         *
         */
        //治疗方案总政策费用
        BigDecimal totalPolicyFee = BigDecimal.ZERO;
        //治疗方案总新药费
        BigDecimal totalMedicineFee = BigDecimal.ZERO;

        for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
            //推荐处方单独处理
            if (ObjectUtil.equals(medicationPolicy.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                continue;
            }
            if (repairDataFlag && Objects.nonNull(medicationPolicy.getSaleFeeInfo())) {
                log.warn("不匹配服务包 && 药品明细政策不为空,{}无需修复", medicationPolicy.getBusinessCode());
                continue;
            }
            String skuCode = medicationPolicy.getSkuCode();
            MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.get(skuCode);
            if (ObjectUtil.isNull(medicinePriceInfoVO)) {
                log.error("sku信息查询失败,skuCode:{}", skuCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "sku信息查询失败");
            }
            String skuPolicyCode = medicationPolicy.getBusinessCode();
            AllPolicyInfoResponse allPolicyInfoResponse = allPolicyMap.get(skuPolicyCode);

            //sku对应政策
            List<CommonPolicyInfoResponse> commonPolicyInfoResponses = policyInfoMap.get(skuPolicyCode);
            //获取政策(无政策发送告警，抛异常)
            CommonPolicyInfoResponse policyInfoResponse = checkSystemAlarm(prescriptionSn, skuCode, skuPolicyCode, commonPolicyInfoResponses);

            if (StrUtil.isEmpty(servicePolicyEntity.getServicePackageCode())) {
                //老版本开方政策数据
                PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = buildOldMedicationPolicy(medicationPolicy, medicinePriceInfoVOMap, allPolicyInfoResponse);
                saleFeeInfo.setUcDoctorId(ucDoctorId);
                saleFeeInfo.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
                saleFeeInfo.setDoctorTeamId(teamId);
                saleFeeInfo.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
                medicationPolicy.setSaleFeeInfo(saleFeeInfo);
                continue;
            }

            //sku零售单价
            BigDecimal storeFinalPrice = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice());
            //sku总价（零售价*数量）
            BigDecimal storeFinalTotalPrice = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice());

            PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = medicationPolicy.getSaleFeeInfo();

            if (ObjectUtil.equals(policyInfoResponse.getPolicyMode(), EarningPolicyTypeEnum.NONE.getCode())) {
                //常用药无政策，药费等于零售价
                saleFeeInfo.setSingleMedicineFee(storeFinalPrice);
                saleFeeInfo.setMedicineFee(storeFinalTotalPrice);
                saleFeeInfo.setPolicyFee(BigDecimal.ZERO);
                saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
                saleFeeInfo.setServiceRoundOffFee(BigDecimal.ZERO);
                totalMedicineFee = totalMedicineFee.add(storeFinalTotalPrice);
            } else {
                log.info("当前sku政策信息,skuCode:{}, policyInfoResponse:{}", skuCode, JSONUtil.toJsonStr(policyInfoResponse));
                BigDecimal quantity = NumberUtil.toBigDecimal(medicinePriceInfoVO.getQuantity());
                if (ObjectUtil.equals(medicationPolicy.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) &&
                        ObjectUtil.equals(medicationPolicy.getBusinessType(), PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue())) {
                    quantity = NumberUtil.mul(BigDecimalUtil.mg2g(medicationPolicy.getSkuNum().longValue()), medicationPolicy.getQuantity());
                }
                //单新药费(老版本开方新药费为零售价)
                BigDecimal singleMedicineFee = newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion()) ? NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice()) : getSingleMedicineFee(policyInfoResponse, medicinePriceInfoVO);
                BigDecimal medicineFee = handleDecimals(NumberUtil.mul(singleMedicineFee, quantity), 0, RoundingMode.HALF_UP);
                saleFeeInfo.setSingleMedicineFee(handleDecimals(singleMedicineFee, 0, RoundingMode.HALF_UP));
                saleFeeInfo.setMedicineFee(medicineFee);
                //老版本开方政策费为0
                BigDecimal policyFee = newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion()) ? BigDecimal.ZERO : NumberUtil.sub(storeFinalTotalPrice, medicineFee);
                saleFeeInfo.setPolicyFee(policyFee);
                totalPolicyFee = totalPolicyFee.add(policyFee);
                totalMedicineFee = totalMedicineFee.add(medicineFee);
            }

            //产权费
            if (!newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion())) {
                calculationPropertyFee(medicinePriceInfoVO, saleFeeInfo, allPolicyInfoResponse);
            }
            medicationPolicy.setChangedAt(LocalDateTime.now());
        }

        if (repairDataFlag && Objects.isNull(servicePolicyEntity)) {
            //数据修复逻辑: 治疗方案政策记录为空 && 不匹配服务包
            servicePolicyEntity = new PrescriptionInstanceServicePolicyEntity();
            servicePolicyEntity.setInstanceSn(prescriptionSn);
            servicePolicyEntity.setServicePackageCode(CharSequenceUtil.EMPTY);
            servicePolicyEntity.setServicePackageDetail(Lists.newArrayList());
            servicePolicyEntity.setVersion(1);
            this.save(servicePolicyEntity);
        }

        //处理推荐处方政策
        RecomPreSkuPriceBO recomPreSkuPriceBO = handleRecomPrePolicy(medicationPolicies, policyInfoMap, agencyId, servicePolicyEntity);
        totalMedicineFee = NumberUtil.add(totalMedicineFee, recomPreSkuPriceBO.getTotalMedicineFee());
        totalPolicyFee = NumberUtil.add(totalPolicyFee, recomPreSkuPriceBO.getTotalPolicyFee());

        if (ObjectUtil.isNull(servicePolicyEntity)) {
            log.error("联合处方总政策费用不存在,prescriptionSn:{}", prescriptionSn);
            return;
        }
        if (StrUtil.isEmpty(servicePolicyEntity.getServicePackageCode())) {
            long totalPrice = medicinePriceInfoVOS.stream().mapToLong(MedicinePriceInfoVO::getStoreFinalTotalPrice).sum();
            servicePolicyEntity.setMedicineFee(NumberUtil.toBigDecimal(totalPrice));
            servicePolicyEntity.setTreatmentPlanFee(NumberUtil.toBigDecimal(totalPrice));
        } else {
            servicePolicyEntity.setMedicineFee(totalMedicineFee);
            servicePolicyEntity.setPolicyFee(totalPolicyFee);
        }

        //计算药品自设费用和取整费
        calculationDoctorSelfSetFee(policyInfoMap, medicationPolicies, servicePolicyEntity, ucDoctorId);
        if (StrUtil.isNotEmpty(servicePolicyEntity.getServicePackageCode())) {
            servicePolicyEntity.setTreatmentPlanFee(getTreatmentPlanTotalFee(servicePolicyEntity));
        }

        servicePolicyEntity.setChangedAt(LocalDateTime.now());

        log.info("治疗方案总结果:{},联合处方药品政策明细计算结果:{}", JSONUtil.toJsonStr(servicePolicyEntity), JSONUtil.toJsonStr(medicationPolicies));

        //批量修改联合处方sku费用明细
        medicationPolicyService.updateBatchById(medicationPolicies, medicationPolicies.size());
        //联合处方政策费用更新
        updateById(servicePolicyEntity);
    }

    private BigDecimal getTreatmentPlanTotalFee(PrescriptionInstanceServicePolicyEntity servicePolicyEntity) {
        if (ObjectUtil.isNull(servicePolicyEntity)) {
            log.error("联合处方金额为空");
            return BigDecimal.ZERO;
        }
        BigDecimal medicineFee = Optional.ofNullable(servicePolicyEntity.getMedicineFee()).orElse(BigDecimal.ZERO);
        BigDecimal policyFee = Optional.ofNullable(servicePolicyEntity.getPolicyFee()).orElse(BigDecimal.ZERO);
        BigDecimal doctorSelfSetFee = Optional.ofNullable(servicePolicyEntity.getDoctorSelfSetFee()).orElse(BigDecimal.ZERO);
        return NumberUtil.add(medicineFee, policyFee, doctorSelfSetFee);
    }

    @Override
    public List<ServicePackageDetailVO> queryCourseDiseaseServiceFee(BigDecimal policyFee, String lastParentSn, Long ucDoctorId) {
        log.info("服务包列表查询参数,policyFee:{},lastParentSn:{}", policyFee, lastParentSn);
        Long agencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        BigDecimal doctorSelfSetFee = null;
        if (StrUtil.isNotEmpty(lastParentSn)) {
            PrescriptionInstanceServicePolicyEntity servicePolicyEntity = this.queryByInstanceSn(lastParentSn);
            if (ObjectUtil.isNotNull(servicePolicyEntity)) {
                log.info("上次开方自设费用,doctorSelfSetFee:{}", servicePolicyEntity.getDoctorSelfSetFee());
                doctorSelfSetFee = servicePolicyEntity.getDoctorSelfSetFee();
            }
        }
        return mallServicePlus.batchMatchServicePackage(agencyId, policyFee, doctorSelfSetFee);
    }

    private Set<String> getPolicyCodes(List<MedicinePriceInfoVO> medicinePriceInfoVOs) {
        return medicinePriceInfoVOs.stream()
                .map(medicinePriceInfoVO -> StrUtil.isEmpty(medicinePriceInfoVO.getActivityPackageCode())
                        ? medicinePriceInfoVO.getSkuCode() : medicinePriceInfoVO.getActivityPackageCode()).collect(toSet());
    }


    private List<MedicinePriceInfoVO> getMedicinePriceInfoVOs(Long agencyId, List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos) {

        List<MedicinePriceInfoVO> medicinePriceInfos = new ArrayList<>();

        // 存储推荐sku信息
        List<RecommendSkuInfo> recommendSkuInfoList = new ArrayList<>();

        Map<String, BigDecimal> xdfMap = new HashMap<>();

        for (TreatmentPlanPriceRequest.RpMedicationInfo medicationInfo : medicationInfos) {
            if (ObjectUtil.equals(medicationInfo.getRpType(), ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
                // 协定方单独查询
                xdfMap.put(medicationInfo.getRpCode(), medicationInfo.getRpNum());
                continue;
            }
            if (ObjectUtil.equals(medicationInfo.getRpType(), ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode())) {
                // 推荐处方
                continue;
            }
            RecommendSkuInfo skuInfo = RecommendSkuInfo.builder().skuId(medicationInfo.getRpSkuId())
                    .skuType(medicationInfo.getRpType()).quantity(medicationInfo.getRpNum().intValue()).build();
            recommendSkuInfoList.add(skuInfo);
        }


        if (CollUtil.isNotEmpty(recommendSkuInfoList)) {
            // 构造查询请求对象
            QueryMedicinePriceReq priceReq = QueryMedicinePriceReq.builder()
                    .agencyId(agencyId).enableCompatibleOld(Boolean.TRUE).recommendSkuInfoList(recommendSkuInfoList).build();
            medicinePriceInfos = mallServicePlus.getMedicinePriceInfo(priceReq);
        }

        if (CollUtil.isNotEmpty(xdfMap)) {
            Map<String, Long> priceMap = prescriptionService.queryPrescriptionPriceBySns(xdfMap.keySet());
            for (Map.Entry<String, Long> price : priceMap.entrySet()) {
                BigDecimal xdfTotalPrice = NumberUtil.mul(BigDecimal.valueOf(price.getValue()), xdfMap.get(price.getKey()));
                MedicinePriceInfoVO medicinePriceInfoVO = MedicinePriceInfoVO.builder()
                        .skuCode(price.getKey()).storeFinalTotalPrice(xdfTotalPrice.longValue())
                        .storeFinalPrice(price.getValue())
                        .quantity(xdfMap.get(price.getKey()).intValue()).build();
                medicinePriceInfos.add(medicinePriceInfoVO);
            }
        }
        return medicinePriceInfos;
    }

    private List<RecomPrePriceCalculationBO> getRecomPreMedicinePriceInfoVOs(Long agencyId, List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos) {

        //过滤推荐处方
        List<TreatmentPlanPriceRequest.RpMedicationInfo> recomPreList = medicationInfos.stream().filter(m -> ObjectUtil.equals(m.getRpType(), ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode())).collect(toList());
        if (CollUtil.isEmpty(recomPreList)) {
            return CollUtil.newArrayList();
        }

        List<RecomPrePriceCalculationBO> prePriceCalculationBOS = CollUtil.newArrayList();

        for (TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo : recomPreList) {
            //推荐处方编号
            String rpCode = rpMedicationInfo.getRpCode();
            PrescriptionRecommendedDetailVO recommendedDetailVO = prescriptionRecommendService.queryRecommendPrescriptionDetailBySn(rpCode);
            if (ObjectUtil.isNull(recommendedDetailVO) || CollUtil.isEmpty(recommendedDetailVO.getRecommendedDetailVOList())) {
                log.error("药品价格实时查询推荐处方为空,code:{}", rpCode);
                continue;
            }

            List<RecommendSkuInfo> recommendSkuInfoList = new ArrayList<>();
            for (PrescriptionRecommendedDetailVO.RecommendedDetailVO detailVO : recommendedDetailVO.getRecommendedDetailVOList()) {
                RecommendSkuInfo skuInfo = RecommendSkuInfo.builder().skuId(detailVO.getSkuId())
                        .skuType(detailVO.getProductType()).quantity(detailVO.getQuantity()).build();
                recommendSkuInfoList.add(skuInfo);
            }
            // 构造查询请求对象
            QueryMedicinePriceReq priceReq = QueryMedicinePriceReq.builder().agencyId(agencyId).enableCompatibleOld(Boolean.TRUE)
                    .enableMatchPackage(Boolean.FALSE)
                    .recommendSkuInfoList(recommendSkuInfoList).build();
            List<MedicinePriceInfoVO> medicinePriceInfo = mallServicePlus.getMedicinePriceInfo(priceReq);
            if (CollUtil.isEmpty(medicinePriceInfo)) {
                log.error("药品价格查询数据为空,param:{}", JSONUtil.toJsonStr(priceReq));
                continue;
            }
            RecomPrePriceCalculationBO priceCalculationBO = RecomPrePriceCalculationBO.builder()
                    .prescriptionSn(rpCode).quantity(rpMedicationInfo.getRpNum().intValue()).medicinePriceInfoVOS(medicinePriceInfo).build();
            prePriceCalculationBOS.add(priceCalculationBO);
        }
        return prePriceCalculationBOS;
    }


    private Map<String, MedicinePriceInfoVO> getMedicinePriceInfoVOMap(List<MedicinePriceInfoVO> medicinePriceInfoVOs) {
        Map<String, MedicinePriceInfoVO> detailInfoMap = medicinePriceInfoVOs.stream()
                .collect(toMap(MedicinePriceInfoVO::getSkuCode, detail -> detail, (v1, v2) -> v1));
        medicinePriceInfoVOs.stream()
                .filter(detail -> StrUtil.isNotEmpty(detail.getActivityPackageCode()))
                .forEach(detail -> detailInfoMap.put(detail.getActivityPackageCode(), detail));
        return detailInfoMap;
    }


    private void getNewMedicationTotalFee(Map<String, List<CommonPolicyInfoResponse>> newPolicyInfo, List<MedicinePriceInfoVO> medicinePriceInfoVOs,
                                          List<RecomPrePriceCalculationBO> prePriceCalculationBOS, TreatmentPlanPriceResponse response, Long agencyId, String lastParentSn) {
        /**
         * 新药费计算规则
         * 1.百分比政策：新药费 = 零售价 * (1-政策/0.8)
         * 2.固定金额：新药费 = 零售价 - 固定金额/0.8
         * 3.无政策：新药费 = 零售价
         */
        BigDecimal newMedicationTotalFee = BigDecimal.ZERO;
        BigDecimal totalPolicyFee = BigDecimal.ZERO;
        if (CollUtil.isEmpty(medicinePriceInfoVOs) && CollUtil.isEmpty(prePriceCalculationBOS)) {
            return;
        }

        //单药品政策费、新药费
        for (MedicinePriceInfoVO medicinePriceInfoVO : medicinePriceInfoVOs) {
            String skuCode = StrUtil.isNotEmpty(medicinePriceInfoVO.getActivityPackageCode()) ? medicinePriceInfoVO.getActivityPackageCode() : medicinePriceInfoVO.getSkuCode();
            List<CommonPolicyInfoResponse> commonPolicyInfoResponses = newPolicyInfo.get(skuCode);
            Long storeFinalTotalPrice = medicinePriceInfoVO.getStoreFinalTotalPrice();
            CommonPolicyInfoResponse policyInfoResponse = checkSystemAlarm(StrUtil.EMPTY, medicinePriceInfoVO.getSkuCode(), skuCode, commonPolicyInfoResponses);
            BigDecimal storeFinalTotalPriceBigDecimal = NumberUtil.toBigDecimal(storeFinalTotalPrice);
            BigDecimal quantity = NumberUtil.toBigDecimal(medicinePriceInfoVO.getQuantity());
            if (ObjectUtil.equals(medicinePriceInfoVO.getSkuType(), ProductTypeEnum.CHINESE.getCode())) {
                quantity = BigDecimalUtil.mg2g(quantity.longValue());
            }
            //获取单药品新药费
            BigDecimal singleMedicineFee = getSingleMedicineFee(policyInfoResponse, medicinePriceInfoVO);
            BigDecimal medicineFee = handleDecimals(NumberUtil.mul(singleMedicineFee, quantity), 0, RoundingMode.HALF_UP);
            BigDecimal skuPolicyFee = NumberUtil.sub(storeFinalTotalPriceBigDecimal, medicineFee);
            totalPolicyFee = NumberUtil.add(totalPolicyFee, skuPolicyFee);
            newMedicationTotalFee = NumberUtil.add(newMedicationTotalFee, medicineFee);
        }

        if (CollUtil.isNotEmpty(prePriceCalculationBOS)) {
            //推荐处方政策费、新药费
            for (RecomPrePriceCalculationBO prePriceCalculationBO : prePriceCalculationBOS) {
                String prescriptionSn = prePriceCalculationBO.getPrescriptionSn();
                List<CommonPolicyInfoResponse> commonPolicyInfoResponses = newPolicyInfo.get(prescriptionSn);
                CommonPolicyInfoResponse policyInfoResponse = checkSystemAlarm(StrUtil.EMPTY, prescriptionSn, prescriptionSn, commonPolicyInfoResponses);
                BigDecimal recomPreMedicineFee = getRecomPreMedicineFee(policyInfoResponse, prePriceCalculationBO);
                newMedicationTotalFee = NumberUtil.add(newMedicationTotalFee, recomPreMedicineFee);
                BigDecimal storeFinalTotalPrice = NumberUtil.mul(prePriceCalculationBO.getMedicinePriceInfoVOS().stream().map(vo -> BigDecimal.valueOf(vo.getStoreFinalTotalPrice())).reduce(BigDecimal.ZERO, BigDecimal::add), prePriceCalculationBO.getQuantity());
                BigDecimal skuPolicyFee = NumberUtil.sub(storeFinalTotalPrice, recomPreMedicineFee);
                totalPolicyFee = NumberUtil.add(totalPolicyFee, skuPolicyFee);
                log.info("推荐处方药品价格实时计算，编号prescriptionSn:{}, num:{},newMedicationTotalFee:{},totalPolicyFee:{}", prescriptionSn, prePriceCalculationBO.getQuantity(), newMedicationTotalFee, totalPolicyFee);
            }
        }

        BigDecimal lastDoctorSelfFee = BigDecimal.ZERO;
        if (StrUtil.isNotEmpty(lastParentSn)) {
            PrescriptionInstanceServicePolicyEntity servicePolicyEntity = this.queryByInstanceSn(lastParentSn);
            if (ObjectUtil.isNotNull(servicePolicyEntity)) {
                lastDoctorSelfFee = servicePolicyEntity.getDoctorSelfSetFee();
            }
        }

        totalPolicyFee = handleDecimals(totalPolicyFee, 0, RoundingMode.HALF_UP);
        //匹配套餐
        ServicePackageDetailVO servicePackageDetailVO = mallServicePlus.matchServicePackage(agencyId, NumberUtil.add(totalPolicyFee, lastDoctorSelfFee));
        response.setServicePackageCode(Optional.ofNullable(servicePackageDetailVO).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY));
        BigDecimal servicePackagePrice = Optional.ofNullable(servicePackageDetailVO).map(ServicePackageDetailVO::getPrice).orElse(BigDecimal.ZERO);
        response.setCourseDiseaseServiceFee(servicePackagePrice);
        response.setPolicyFee(totalPolicyFee);
        response.setDrugFee(NumberUtil.div(newMedicationTotalFee, NumberUtil.toBigDecimal(100), 2, RoundingMode.HALF_UP));
        //取整费(服务包价格-政策费) = 政策优惠费
        Long servicePackagePriceFee = BigDecimalUtil.Y2F(servicePackagePrice);
        /**
         * 政策优惠费用:
         *  - 正常开方: 服务包费用 - 政策费用
         *  - 续方 : 服务包费用 - 政策费用 - 上次处方自设费用
         */
        BigDecimal policyPreferentialFee = NumberUtil.sub(servicePackagePriceFee, totalPolicyFee, lastDoctorSelfFee);
        response.setPolicyPreferentialFee(com.naiterui.ehp.bs.recommend.util.BigDecimalUtil.F2Y(policyPreferentialFee));
    }

    private List<MedicinePriceInfoVO> getMedicinePriceInfoByPolicy(Long ucDoctorId, List<PrescriptionInstanceMedicationPolicy> medicationPolicies) {

        Long agencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);

        List<MedicinePriceInfoVO> medicinePriceInfo = new ArrayList<>();

        // 构造查询请求对象
        QueryMedicinePriceReq priceReq = QueryMedicinePriceReq.builder()
                .agencyId(agencyId).enableCompatibleOld(Boolean.TRUE).build();

        // 存储推荐sku信息
        List<RecommendSkuInfo> recommendSkuInfoList = new ArrayList<>();

        Map<String, BigDecimal> xdfMap = new HashMap<>();

        for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {

            if (ObjectUtil.equals(medicationPolicy.getBusinessType(), MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                // 协定方单独查询
                xdfMap.put(medicationPolicy.getSkuCode(), medicationPolicy.getQuantity());
                continue;
            }
            RecommendSkuInfo skuInfo = RecommendSkuInfo.builder().build();
            if (ObjectUtil.equals(medicationPolicy.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                skuInfo.setSkuType(ProductTypeEnum.MEDICINE.getCode());
                skuInfo.setQuantity(medicationPolicy.getSkuNum());
                skuInfo.setSkuId(medicationPolicy.getSkuId());
            } else if (ObjectUtil.equals(medicationPolicy.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                skuInfo.setSkuType(ProductTypeEnum.CHINESE.getCode());
                skuInfo.setQuantity(NumberUtil.mul(medicationPolicy.getSkuNum(), medicationPolicy.getQuantity()).intValue());
                skuInfo.setSkuId(medicationPolicy.getSkuId());
            } else {
                skuInfo.setSkuType(ProductTypeEnum.HEALTH.getCode());
                skuInfo.setQuantity(medicationPolicy.getSkuNum());
                skuInfo.setSkuId(medicationPolicy.getSkuId());
            }
            recommendSkuInfoList.add(skuInfo);
        }

        if (CollUtil.isNotEmpty(recommendSkuInfoList)) {
            priceReq.setRecommendSkuInfoList(recommendSkuInfoList);
            medicinePriceInfo = mallServicePlus.getMedicinePriceInfo(priceReq);
        }

        if (CollUtil.isNotEmpty(xdfMap)) {
            Map<String, Long> priceMap = prescriptionService.queryPrescriptionPriceBySns(xdfMap.keySet());
            for (Map.Entry<String, Long> price : priceMap.entrySet()) {
                BigDecimal xdfTotalPrice = NumberUtil.mul(BigDecimal.valueOf(price.getValue()), xdfMap.getOrDefault(price.getKey(), BigDecimal.ZERO));
                MedicinePriceInfoVO medicinePriceInfoVO = MedicinePriceInfoVO.builder()
                        .skuCode(price.getKey())
                        .storeFinalPrice(price.getValue())
                        .storeLatestPrice(price.getValue())
                        .storeFinalTotalPrice(xdfTotalPrice.longValue())
                        .quantity(xdfMap.get(price.getKey()).intValue()).build();
                medicinePriceInfo.add(medicinePriceInfoVO);
            }
        }
        return medicinePriceInfo;
    }


    private Map<String, AllPolicyInfoResponse> getAllPolicyMap(DoctorVO doctorVO, Long teamId, Set<String> codes) {
        AllPolicyInfoRequest request = new AllPolicyInfoRequest();
        request.setUcDoctorId(doctorVO.getUcUserId());
        request.setSkuCodeList(new ArrayList<>(codes));
        request.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
        request.setDeptId(Long.valueOf(doctorVO.getDepartmentId()));
        request.setDoctorTeamId(teamId);
        List<AllPolicyInfoResponse> allPolicy = financeFeignPlus.getAllPolicy(request);
        if (CollUtil.isEmpty(allPolicy)) {
            return MapUtil.empty();
        }
        return allPolicy.stream().collect(toMap(AllPolicyInfoResponse::getSkuCode, response -> response, (k1, k2) -> k1));
    }

    /**
     * 计算sku产权费
     *
     * @param saleFeeInfo
     * @param policyInfoResponse
     */
    private void calculationPropertyFee(MedicinePriceInfoVO medicinePriceInfoVO, PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo, AllPolicyInfoResponse policyInfoResponse) {
        if (ObjectUtil.isNull(policyInfoResponse)) {
            return;
        }
        saleFeeInfo.setPolicyInfoOwnerIds(policyInfoResponse.getPolicyInfoOwnerIds());
        CommonPolicyInfoResponse propertyFeePolicyInfo = policyInfoResponse.getPropertyFeePolicyInfo();
        if (ObjectUtil.isNull(propertyFeePolicyInfo)) {
            return;
        }
        Integer policyMode = propertyFeePolicyInfo.getPolicyMode();
        BigDecimal value = ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.SCALE.getCode()) ? NumberUtil.div(NumberUtil.toBigDecimal(propertyFeePolicyInfo.getSimplePolicyValue()), BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP) : NumberUtil.toBigDecimal(propertyFeePolicyInfo.getSimplePolicyValue());
        BigDecimal ratio = newIncomeModeProperties.getCalculationPolicyRatio(value);
        if (ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.FIXEDNESS.getCode())) {
            // 固定金额 * 数量
            BigDecimal propertyFee = NumberUtil.mul(ratio, medicinePriceInfoVO.getQuantity(), 100);
            saleFeeInfo.setPropertyFee(handleDecimals(propertyFee, 0, RoundingMode.HALF_UP));
        } else if (ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.SCALE.getCode())) {
            // 药品总价 * 比例
            saleFeeInfo.setPropertyFee(NumberUtil.mul(ratio, medicinePriceInfoVO.getStoreFinalTotalPrice()).setScale(2, RoundingMode.HALF_UP));
        }
    }


    private void calculationDoctorSelfSetFee(Map<String, List<CommonPolicyInfoResponse>> policyInfoMap, List<PrescriptionInstanceMedicationPolicy> medicationPolicies,
                                             PrescriptionInstanceServicePolicyEntity servicePolicyEntity, Long ucDoctorId) {
        if (CollUtil.isEmpty(medicationPolicies) || ObjectUtil.isNull(servicePolicyEntity) || StrUtil.isEmpty(servicePolicyEntity.getServicePackageCode())) {
            return;
        }
        //政策费用为0时，取整费用为服务包价格-政策费，医生自设费等于服务包价格
        BigDecimal totalPolicyFee = servicePolicyEntity.getPolicyFee();
        if (checkPolicyMapExistPolicy(policyInfoMap)) {
            //有政策
            ServicePackageDetailVO packageDetailVO = mallServicePlus.matchServicePackage(mallServicePlus.getDoctorAgencyId(ucDoctorId), totalPolicyFee);
            BigDecimal packagePrice = NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(packageDetailVO.getPrice()));
            servicePolicyEntity.setServiceRoundOffFee(NumberUtil.sub(packagePrice, totalPolicyFee));
        } else {
            //无政策
            String servicePackageCode = servicePolicyEntity.getServicePackageCode();
            ServicePackageDetailVO servicePackageDetailVO = productRemotePlus.queryPackageDetail(servicePackageCode);
            servicePolicyEntity.setDoctorSelfSetFee(BigDecimal.ZERO);
            servicePolicyEntity.setServiceRoundOffFee(NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(servicePackageDetailVO.getPrice())));
        }

        BigDecimal totalDoctorSelfSetFee = servicePolicyEntity.getDoctorSelfSetFee();
        BigDecimal totalServiceRoundOffFee = servicePolicyEntity.getServiceRoundOffFee();
        BigDecimal totalMedicineFee = servicePolicyEntity.getMedicineFee();

        if (checkExistPolicyByPolicyFee(medicationPolicies)) {
            //存在政策
            BigDecimal tempDoctorSelfFee = BigDecimal.ZERO;
            BigDecimal tempServiceRoundOffFee = BigDecimal.ZERO;
            int existPolicyNum = getCountPolicyFeeGreaterZero(medicationPolicies);
            int currentPolicyCnt = 0;
            for (int i = 0; i < medicationPolicies.size(); i++) {
                PrescriptionInstanceMedicationPolicy medicationPolicy = medicationPolicies.get(i);
                PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = medicationPolicy.getSaleFeeInfo();
                BigDecimal skuPolicyFee = saleFeeInfo.getPolicyFee();
                if (ObjectUtil.isNull(saleFeeInfo)) {
                    log.error("药品政策费用明细不存在,medicationPolicyId:{}", medicationPolicy.getId());
                    continue;
                }
                if (checkExistPolicyByPolicyFee(Collections.singletonList(medicationPolicy))) {
                    ++currentPolicyCnt;
                    BigDecimal serviceRoundOffFee = BigDecimal.ZERO;
                    if (NumberUtil.equals(currentPolicyCnt, existPolicyNum)) {
                        //最后一个sku费用（总价减去前几个汇总价格）
                        saleFeeInfo.setDoctorSelfSetFee(NumberUtil.sub(totalDoctorSelfSetFee, tempDoctorSelfFee));
                        serviceRoundOffFee = NumberUtil.sub(totalServiceRoundOffFee, tempServiceRoundOffFee);
                    } else {
                        //自设费用总价(药品政策费用/总政策费用) * 总自设费用
                        BigDecimal skuPolicyFeePercent = Objects.isNull(totalPolicyFee) || totalPolicyFee.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : NumberUtil.div(skuPolicyFee, totalPolicyFee, 4, RoundingMode.HALF_UP);
                        BigDecimal doctorSelfFee = handleDecimals(NumberUtil.mul(skuPolicyFeePercent, totalDoctorSelfSetFee), 0, RoundingMode.DOWN);
                        serviceRoundOffFee = handleDecimals(NumberUtil.mul(skuPolicyFeePercent, totalServiceRoundOffFee), 0, RoundingMode.DOWN);
                        saleFeeInfo.setDoctorSelfSetFee(doctorSelfFee);
                        saleFeeInfo.setServiceRoundOffFee(serviceRoundOffFee);
                        saleFeeInfo.setPolicyPreferentialFee(serviceRoundOffFee);
                        tempDoctorSelfFee = NumberUtil.add(tempDoctorSelfFee, doctorSelfFee);
                        tempServiceRoundOffFee = NumberUtil.add(tempServiceRoundOffFee, serviceRoundOffFee);
                    }
                    serviceRoundOffFee = handleDecimals(serviceRoundOffFee, 2, RoundingMode.HALF_UP);
                    saleFeeInfo.setServiceRoundOffFee(serviceRoundOffFee);
                    saleFeeInfo.setPolicyPreferentialFee(serviceRoundOffFee);
                } else {
                    saleFeeInfo.setServiceRoundOffFee(BigDecimal.ZERO);
                    saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
                }
            }
        } else {
            //全部为常用药或者政策值为0
            BigDecimal tempServiceRoundOffFee = BigDecimal.ZERO;
            for (int i = 0; i < medicationPolicies.size(); i++) {
                PrescriptionInstanceMedicationPolicy medicationPolicy = medicationPolicies.get(i);
                PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = medicationPolicy.getSaleFeeInfo();
                if (ObjectUtil.isNull(saleFeeInfo)) {
                    log.error("药品政策费用明细不存在,id:{}", medicationPolicy.getId());
                    continue;
                }
                saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
                BigDecimal serviceRoundOffFee = BigDecimal.ZERO;
                BigDecimal medicineFee = saleFeeInfo.getMedicineFee();
                if (ObjectUtil.equals(i + 1, medicationPolicies.size())) {
                    //最后一个总费用减
                    serviceRoundOffFee = NumberUtil.sub(totalServiceRoundOffFee, tempServiceRoundOffFee);
                } else {
                    serviceRoundOffFee = totalMedicineFee.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : handleDecimals(NumberUtil.mul(totalServiceRoundOffFee, NumberUtil.div(medicineFee, totalMedicineFee)), 0, RoundingMode.DOWN);
                    tempServiceRoundOffFee = NumberUtil.add(serviceRoundOffFee, tempServiceRoundOffFee);
                }
                saleFeeInfo.setServiceRoundOffFee(serviceRoundOffFee);
                saleFeeInfo.setPolicyPreferentialFee(serviceRoundOffFee);
            }
        }
    }

    private BigDecimal handleDecimals(BigDecimal val, Integer newScale, RoundingMode mode) {
        if (ObjectUtil.isNull(val)) {
            return BigDecimal.ZERO;
        }
        return val.setScale(newScale, mode);
    }

    /**
     * 获取sku单个新药费
     *
     * @param policyInfoResponse
     * @param medicinePriceInfoVO
     * @return
     */
    private BigDecimal getSingleMedicineFee(CommonPolicyInfoResponse policyInfoResponse, MedicinePriceInfoVO medicinePriceInfoVO) {
        BigDecimal singleMedicineFee = BigDecimal.ZERO;

        Integer policyMode = policyInfoResponse.getPolicyMode();
        BigDecimal simplePolicyValue = NumberUtil.toBigDecimal(policyInfoResponse.getSimplePolicyValue());
        BigDecimal policyValue = ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.SCALE.getCode())
                ? NumberUtil.div(simplePolicyValue, BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP) : NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(simplePolicyValue));
        BigDecimal ratio = newIncomeModeProperties.getCalculationPolicyRatio(policyValue);
        BigDecimal storeFinalPrice = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice());
        String activityPackageCode = medicinePriceInfoVO.getActivityPackageCode();
        if (ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.FIXEDNESS.getCode())) {
            if (StrUtil.isNotEmpty(activityPackageCode)) {
                Long activityPackagePrice = medicinePriceInfoVO.getActivityPackagePrice();
                Integer packageContainSkuAmount = medicinePriceInfoVO.getPackageContainSkuAmount();
                singleMedicineFee = handleDecimals(NumberUtil.div(NumberUtil.sub(activityPackagePrice, ratio), packageContainSkuAmount).setScale(4, RoundingMode.HALF_UP), 0, RoundingMode.HALF_UP);
            } else {
                singleMedicineFee = handleDecimals(NumberUtil.sub(storeFinalPrice, ratio), 0, RoundingMode.HALF_UP);
            }
        } else if (ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.SCALE.getCode())) {
            if (StrUtil.isNotEmpty(activityPackageCode)) {
                Long activityPackagePrice = medicinePriceInfoVO.getActivityPackagePrice();
                Integer packageContainSkuAmount = medicinePriceInfoVO.getPackageContainSkuAmount();
                BigDecimal packageSinglePrice = NumberUtil.div(activityPackagePrice, packageContainSkuAmount).setScale(8, RoundingMode.HALF_UP);
                singleMedicineFee = handleDecimals(NumberUtil.mul(packageSinglePrice, NumberUtil.sub(BigDecimal.ONE, ratio)), 0, RoundingMode.HALF_UP);
            } else {
                singleMedicineFee = handleDecimals(NumberUtil.mul(NumberUtil.sub(BigDecimal.ONE, ratio), storeFinalPrice), 0, RoundingMode.HALF_UP);
            }
        } else {
            singleMedicineFee = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice());
        }

        //校验新药费是否小于0
        checkNewMedicationPrice(singleMedicineFee, medicinePriceInfoVO.getSkuCode(), StrUtil.isEmpty(activityPackageCode) ? medicinePriceInfoVO.getSkuCode() : activityPackageCode, policyInfoResponse);
        if (NumberUtil.equals(singleMedicineFee, BigDecimal.ZERO)) {
            //新药费最低0.01
            singleMedicineFee = newIncomeModeProperties.getMinMedicineFee();
        }
        return singleMedicineFee;
    }

    @Override
    public List<TreatmentPlanFeeInfo> getTreatmentPlanFeeInfo(List<String> instanceSnList) {
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaUpdateWrapper<PrescriptionInstanceServicePolicyEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionInstanceServicePolicyEntity>()
                .in(PrescriptionInstanceServicePolicyEntity::getInstanceSn, instanceSnList)
                .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionInstanceServicePolicyEntity> prescriptionInstanceServicePolicyEntityList = baseMapper.selectList(lambdaUpdateWrapper);
        if (CollectionUtil.isEmpty(prescriptionInstanceServicePolicyEntityList)) {
            return Lists.newArrayList();
        }
        Map<String, PrescriptionInstanceRelation> prescriptionInstanceRelationMap = prescriptionInstanceRelationService.queryByInstanceSns(prescriptionInstanceServicePolicyEntityList.stream().map(PrescriptionInstanceServicePolicyEntity::getInstanceSn).collect(toList()))
                .stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, Function.identity()));
        return prescriptionInstanceServicePolicyEntityList.stream().map(s -> {
            return TreatmentPlanFeeInfo.builder()
                    .doctorId(prescriptionInstanceRelationMap.get(s.getInstanceSn()).getDoctorId())
                    .instanceSn(s.getInstanceSn())
                    .medicineFee(BigDecimalUtil.F2Y(s.getMedicineFee().setScale(0, RoundingMode.HALF_UP).longValue()))
                    .postServiceFee(BigDecimalUtil.F2Y(s.getPolicyFee().setScale(0, RoundingMode.HALF_UP).add(s.getDoctorSelfSetFee()).longValue()))
                    .build();
        }).collect(toList());
    }

    @Override
    public BigDecimal getPrescriptionDoctorSelfSetFee(Long recomId) {
        if (Objects.isNull(recomId)) {
            return BigDecimal.ZERO;
        }
        MedicationRecom medicationRecom = drMedicationRecomMapper.selectById(recomId);
        if (Objects.isNull(medicationRecom)) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalDoctorSelfSetFee = medicationPolicyService.getPolicyListByInstanceSnList(Sets.newHashSet(medicationRecom.getSerialNumber())).stream().map(s -> {
            if (Objects.nonNull(s.getSaleFeeInfo()) && Objects.nonNull(s.getSaleFeeInfo().getDoctorSelfSetFee())) {
                return s.getSaleFeeInfo().getDoctorSelfSetFee();
            }
            return BigDecimal.ZERO;
        }).reduce(BigDecimal.ZERO, BigDecimal::add);
        return BigDecimalUtil.F2Y(totalDoctorSelfSetFee.longValue());
    }

    @Override
    public List<String> getInstanceSnByDoctorId(List<Long> doctorIds) {
        if (CollectionUtil.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.list(new LambdaQueryWrapper<PrescriptionInstanceRelation>().in(PrescriptionInstanceRelation::getDoctorId, doctorIds)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getInstanceId, -1));
        return Optional.ofNullable(prescriptionInstanceRelations).orElse(Lists.newArrayList()).stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
    }


    @Override
    public Boolean existServicePolicyByInstanceSn(String instanceSn) {
        if (StrUtil.isEmpty(instanceSn)) {
            return Boolean.FALSE;
        }
        LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity> lambdaQueryWrapper = new LambdaQueryWrapper<PrescriptionInstanceServicePolicyEntity>()
                .eq(PrescriptionInstanceServicePolicyEntity::getInstanceSn, instanceSn)
                .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
        PrescriptionInstanceServicePolicyEntity servicePolicyEntity = this.getOne(lambdaQueryWrapper);
        return ObjectUtil.isNotNull(servicePolicyEntity) && StrUtil.isNotEmpty(servicePolicyEntity.getServicePackageCode());
    }

    @Override
    public CommonPolicyInfoResponse checkSystemAlarm(String instanceSn, String skuCode, String skuPolicyCode, List<CommonPolicyInfoResponse> commonPolicyInfoResponses) {
        String warnContent = StrUtil.EMPTY;
        CommonPolicyInfoResponse policyInfoResponse = Optional.ofNullable(commonPolicyInfoResponses)
                .filter(list -> !list.isEmpty())
                .flatMap(list -> list.stream()
                        .filter(p -> ObjectUtil.equals(p.getPolicyCommissionType(), PolicyCommissionTypeEnum.SALE.getCode()))
                        .findFirst()).orElse(null);

        if (ObjectUtil.isNull(policyInfoResponse)) {
            if (StrUtil.isNotEmpty(instanceSn)) {
                warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("开方失败，处方药品价格计算未查询到sku政策信息，联合处方编号:%s，skuCode编码:%s，政策编码:%s", instanceSn, skuCode, skuPolicyCode);
            } else {
                warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("开方失败，处方药品价格计算未查询到sku政策信息，skuCode编码:%s，政策编码:%s", skuCode, skuPolicyCode);
            }
            QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, newIncomeModeProperties.getPrescriptionSkuPolicyRobotUrl());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "药品未查询到政策信息");
        }
        return policyInfoResponse;
    }

    @Override
    public void repairRecommendPolicyData(String instanceSn) {
        log.info("处方药品政策数据修复,instanceSn:{}", instanceSn);
        if (StrUtil.isEmpty(instanceSn)) {
            log.error("处方编号不能为空");
            return;
        }
        //处方实例数据
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = null;
        if (instanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(instanceSn);
        } else {
            prescriptionInstanceRelations = prescriptionInstanceRelationService.queryOtherSonInstanceBySn(instanceSn);
        }
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            log.error("处方实例不存在");
            return;
        }
        //中药不修复
        boolean existsChinese = prescriptionInstanceRelations.stream()
                .anyMatch(item -> ObjectUtil.equals(item.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                        && ObjectUtil.equals(item.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.ORDINARY.getValue()));
        if (existsChinese) {
            return;
        }
        //政策数据
        Set<String> instanceSns = prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        List<PrescriptionInstanceMedicationPolicy> medicationPolicies = medicationPolicyService.getPolicyListByInstanceSnList(instanceSns);
        if (CollUtil.isEmpty(medicationPolicies)) {
            log.error("政策数据不存在");
            return;
        }
//        boolean existsPolicy = medicationPolicies.stream()
//                .map(PrescriptionInstanceMedicationPolicy::getSaleFeeInfo)
//                .filter(Objects::nonNull)
//                .anyMatch(saleFeeInfo -> saleFeeInfo.getPolicyFee() != null
//                        && saleFeeInfo.getPolicyFee().compareTo(BigDecimal.ZERO) > 0);
//        if (existsPolicy) {
//            log.error("存在政策值");
//            return;
//        }
        PrescriptionInstanceRelation instanceRelation = prescriptionInstanceRelations.stream().findFirst().get();
        String parentSn = instanceRelation.getParentSn();
        Long ucDoctorId = instanceRelation.getUcDoctorId();

        //联合处方关联的服务包查询
        PrescriptionInstanceServicePolicyEntity servicePolicyEntity = queryByInstanceSn(parentSn);
        if (ObjectUtil.isNull(servicePolicyEntity)) {
            return;
        }

        //查询所有商品价格
        List<MedicinePriceInfoVO> medicinePriceInfoVOS = getMedicinePriceInfoByPolicy(instanceRelation.getUcDoctorId(), medicationPolicies);
        Map<String, MedicinePriceInfoVO> medicinePriceInfoVOMap = getMedicinePriceInfoVOMap(medicinePriceInfoVOS);
        //查询所有商品政策（包含推荐处方）
        Set<String> codes = getPolicyCodes(medicinePriceInfoVOS);
        medicationPolicies.stream()
                .filter(mp -> ObjectUtil.equals(mp.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode))
                .forEach((businessCode, policies) -> {
                    codes.add(businessCode);
                    policies.forEach(p -> codes.add(p.getSkuCode()));
                });
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(codes, ucDoctorId, null);
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(ucDoctorId);
        Long agencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        Map<String, AllPolicyInfoResponse> allPolicyMap = getAllPolicyMap(doctorVO, teamId, codes);

        for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
            String skuCode = medicationPolicy.getSkuCode();
            MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.get(skuCode);
            if (ObjectUtil.isNull(medicinePriceInfoVO)) {
                log.error("sku信息查询失败,skuCode:{}", skuCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "sku信息查询失败");
            }
            Integer skuNum = PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(medicationPolicy.getInstanceType()) && medicationPolicy.getBusinessType() == 0 ? medicationPolicy.getSkuNum() * medicationPolicy.getQuantity().intValue() : medicationPolicy.getSkuNum();
            AllPolicyInfoResponse allPolicyInfoResponse = allPolicyMap.get(medicationPolicy.getBusinessCode());
            medicationPolicy.setSaleFeeInfo(buildBaseSaleFeeInfo(doctorVO, teamId, medicinePriceInfoVO, allPolicyInfoResponse, skuNum, true));
        }

        //治疗方案总政策费用
        BigDecimal totalPolicyFee = BigDecimal.ZERO;
        //治疗方案总新药费
        BigDecimal totalMedicineFee = BigDecimal.ZERO;

        for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
            //推荐处方单独处理
            if (ObjectUtil.equals(medicationPolicy.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                continue;
            }
            String skuCode = medicationPolicy.getSkuCode();
            MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.get(skuCode);
            if (ObjectUtil.isNull(medicinePriceInfoVO)) {
                log.error("sku信息查询失败,skuCode:{}", skuCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "sku信息查询失败");
            }
            String skuPolicyCode = medicationPolicy.getBusinessCode();
            AllPolicyInfoResponse allPolicyInfoResponse = allPolicyMap.get(skuPolicyCode);

            //sku对应政策
            List<CommonPolicyInfoResponse> commonPolicyInfoResponses = policyInfoMap.get(skuPolicyCode);
            //获取政策(无政策发送告警，抛异常)
            CommonPolicyInfoResponse policyInfoResponse = checkSystemAlarm(parentSn, skuCode, skuPolicyCode, commonPolicyInfoResponses);

            //sku零售单价
            BigDecimal storeFinalPrice = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice());
            //sku总价（零售价*数量）
            BigDecimal storeFinalTotalPrice = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice());

            PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = medicationPolicy.getSaleFeeInfo();

            if (ObjectUtil.equals(policyInfoResponse.getPolicyMode(), EarningPolicyTypeEnum.NONE.getCode())) {
                //常用药无政策，药费等于零售价
                saleFeeInfo.setSingleMedicineFee(storeFinalPrice);
                saleFeeInfo.setMedicineFee(storeFinalTotalPrice);
                saleFeeInfo.setPolicyFee(BigDecimal.ZERO);
                saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
                saleFeeInfo.setServiceRoundOffFee(BigDecimal.ZERO);
                totalMedicineFee = totalMedicineFee.add(storeFinalTotalPrice);
            } else {
                log.info("当前sku政策信息,skuCode:{}, policyInfoResponse:{}", skuCode, JSONUtil.toJsonStr(policyInfoResponse));
                BigDecimal quantity = NumberUtil.toBigDecimal(medicinePriceInfoVO.getQuantity());
                if (ObjectUtil.equals(medicationPolicy.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) &&
                        ObjectUtil.equals(medicationPolicy.getBusinessType(), PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue())) {
                    quantity = NumberUtil.mul(BigDecimalUtil.mg2g(medicationPolicy.getSkuNum().longValue()), medicationPolicy.getQuantity());
                }
                //单新药费(老版本开方新药费为零售价)
                BigDecimal singleMedicineFee = newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion()) ? NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice()) : getSingleMedicineFee(policyInfoResponse, medicinePriceInfoVO);
                BigDecimal medicineFee = handleDecimals(NumberUtil.mul(singleMedicineFee, quantity), 0, RoundingMode.HALF_UP);
                saleFeeInfo.setSingleMedicineFee(handleDecimals(singleMedicineFee, 0, RoundingMode.HALF_UP));
                saleFeeInfo.setMedicineFee(medicineFee);
                //老版本开方政策费为0
                BigDecimal policyFee = newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion()) ? BigDecimal.ZERO : NumberUtil.sub(storeFinalTotalPrice, medicineFee);
                saleFeeInfo.setPolicyFee(policyFee);
                totalPolicyFee = totalPolicyFee.add(policyFee);
                totalMedicineFee = totalMedicineFee.add(medicineFee);
            }

            //产权费
            if (!newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion())) {
                calculationPropertyFee(medicinePriceInfoVO, saleFeeInfo, allPolicyInfoResponse);
            }
            medicationPolicy.setChangedAt(LocalDateTime.now());
        }

        //处理推荐处方政策
        RecomPreSkuPriceBO recomPreSkuPriceBO = handleRecomPrePolicy(medicationPolicies, policyInfoMap, agencyId, servicePolicyEntity);
        totalMedicineFee = NumberUtil.add(totalMedicineFee, recomPreSkuPriceBO.getTotalMedicineFee());
        totalPolicyFee = NumberUtil.add(totalPolicyFee, recomPreSkuPriceBO.getTotalPolicyFee());

        //批量修改联合处方sku费用明细
        medicationPolicyService.updateBatchById(medicationPolicies, medicationPolicies.size());
        //修复订单政策数据
        medicationPolicies.forEach(s -> {
            orderFeignClient.repairOrderPolicy(s.getInstanceSn(), s.getSkuCode(), JSON.toJSONString(s.getSaleFeeInfo()));
        });

        ServicePackageDetailVO servicePackageDetailVO = mallServicePlus.matchServicePackage(agencyId, totalPolicyFee);
        servicePolicyEntity.setServicePackageCode(servicePackageDetailVO.getServicePackageCode());
        servicePolicyEntity.setMedicineFee(totalMedicineFee);
        servicePolicyEntity.setPolicyFee(totalPolicyFee);
        servicePolicyEntity.setServicePackageDetail(BeanUtil.copyToList(servicePackageDetailVO.getPackageServiceInfoList(), PrescriptionInstanceServicePolicyEntity.ServicePackageDetail.class));
        servicePolicyEntity.setServicePackageFee(NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(servicePackageDetailVO.getPrice())));

        //计算药品自设费用和取整费
        calculationDoctorSelfSetFee(policyInfoMap, medicationPolicies, servicePolicyEntity, ucDoctorId);
        servicePolicyEntity.setTreatmentPlanFee(getTreatmentPlanTotalFee(servicePolicyEntity));
        servicePolicyEntity.setChangedAt(LocalDateTime.now());
        //联合处方政策费用更新
        updateById(servicePolicyEntity);

    }
    /**
     * 检查是否有政策
     *
     * @param policyInfoMap
     * @return
     */
    public boolean checkPolicyMapExistPolicy(Map<String, List<CommonPolicyInfoResponse>> policyInfoMap) {
        if (MapUtil.isEmpty(policyInfoMap)) {
            return Boolean.FALSE;
        }
        for (Map.Entry<String, List<CommonPolicyInfoResponse>> policyInfo : policyInfoMap.entrySet()) {
            List<CommonPolicyInfoResponse> policyInfoResponses = policyInfo.getValue();
            boolean result = checkExistPolicy(policyInfoResponses);
            if (BooleanUtil.isTrue(result)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    public boolean checkExistPolicy(List<CommonPolicyInfoResponse> policyInfoResponses) {
        return Optional.ofNullable(policyInfoResponses)
                .filter(list -> !list.isEmpty())
                .flatMap(list -> list.stream()
                        .filter(p -> ObjectUtil.equals(p.getPolicyCommissionType(), PolicyCommissionTypeEnum.SALE.getCode()))
                        .findFirst())
                .map(p -> NumberUtil.isGreater(NumberUtil.toBigDecimal(p.getSimplePolicyValue()), BigDecimal.ZERO))
                .orElse(Boolean.FALSE);
    }

    public boolean checkExistPolicyByPolicyFee(List<PrescriptionInstanceMedicationPolicy> medicationPolicies) {
        return medicationPolicies != null && medicationPolicies.stream()
                .map(PrescriptionInstanceMedicationPolicy::getSaleFeeInfo)
                .map(PrescriptionInstanceMedicationPolicy.SaleFeeInfo::getPolicyFee)
                .anyMatch(policyFee -> NumberUtil.isGreater(policyFee, BigDecimal.ZERO));
    }

    public int getCountPolicyFeeGreaterZero(List<PrescriptionInstanceMedicationPolicy> medicationPolicies) {
        if (CollUtil.isEmpty(medicationPolicies)) {
            return 0;
        }
        return (int) medicationPolicies.stream()
                .map(PrescriptionInstanceMedicationPolicy::getSaleFeeInfo)
                .filter(Objects::nonNull)
                .map(PrescriptionInstanceMedicationPolicy.SaleFeeInfo::getPolicyFee)
                .filter(Objects::nonNull)
                .filter(policyFee -> NumberUtil.isGreater(policyFee, BigDecimal.ZERO))
                .count();
    }


    /**
     * 检查推荐处方药品是否存在政策
     *
     * @param
     * @return
     */
    public boolean checkRecomPreMedicationExistPolicy(Map<String, List<CommonPolicyInfoResponse>> newPolicyInfo, List<MedicinePriceInfoVO> medicinePriceInfoVOs) {
        return medicinePriceInfoVOs.stream()
                .map(medicine -> newPolicyInfo.get(medicine.getSkuCode()))
                .anyMatch(this::checkExistPolicy);
    }

    private PrescriptionInstanceMedicationPolicy.SaleFeeInfo buildOldMedicationPolicy(PrescriptionInstanceMedicationPolicy medicationPolicy, Map<String, MedicinePriceInfoVO> medicinePriceInfoVOMap,
                                                                                      AllPolicyInfoResponse allPolicyInfoResponse) {
        PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = new PrescriptionInstanceMedicationPolicy.SaleFeeInfo();
        MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.getOrDefault(medicationPolicy.getSkuCode(), new MedicinePriceInfoVO());
        saleFeeInfo.setStoreLatestPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreLatestPrice()));
        saleFeeInfo.setStoreFinalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice()));
        BigDecimal singleMedicineFee = NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice());
        saleFeeInfo.setSingleMedicineFee(singleMedicineFee);
        if (medicationPolicy.getBusinessType().equals(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue())) {
            saleFeeInfo.setStoreFinalTotalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
            saleFeeInfo.setMedicineFee(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
        } else {
            saleFeeInfo.setStoreFinalTotalPrice(NumberUtil.mul(medicationPolicy.getSkuNum(), singleMedicineFee));
            saleFeeInfo.setMedicineFee(NumberUtil.mul(medicationPolicy.getSkuNum(), singleMedicineFee));
        }
        saleFeeInfo.setServiceRoundOffFee(BigDecimal.ZERO);
        saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
        if (ObjectUtil.equals(medicationPolicy.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
            saleFeeInfo.setMedicineFee(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
            saleFeeInfo.setStoreFinalTotalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
        }

        saleFeeInfo.setPolicyFee(BigDecimal.ZERO);

        //计算sku产权费
        calculationPropertyFee(medicinePriceInfoVO, saleFeeInfo, allPolicyInfoResponse);
        saleFeeInfo.setPropertyOwnerId((allPolicyInfoResponse != null && allPolicyInfoResponse.getPropertyOwnerId() != null)
                ? allPolicyInfoResponse.getPropertyOwnerId() : 0L);
        saleFeeInfo.setCalculationDimensions(Optional.ofNullable(allPolicyInfoResponse).map(AllPolicyInfoResponse::getCalculationDimensions).orElse(StrUtil.EMPTY));

        saleFeeInfo.setPolicyFee(BigDecimal.ZERO);
        saleFeeInfo.setPropertyFee(BigDecimal.ZERO);
        return saleFeeInfo;
    }

    /**
     * 获取推荐处方新药费
     *
     * @param policyInfoResponse
     * @param recomPrePriceCalculationBO
     * @return
     */
    private BigDecimal getRecomPreMedicineFee(CommonPolicyInfoResponse policyInfoResponse, RecomPrePriceCalculationBO recomPrePriceCalculationBO) {
        BigDecimal singleMedicineFee = BigDecimal.ZERO;

        List<MedicinePriceInfoVO> medicinePriceInfoVOs = recomPrePriceCalculationBO.getMedicinePriceInfoVOS();
        BigDecimal recomPrice = medicinePriceInfoVOs.stream().map(vo -> BigDecimal.valueOf(vo.getStoreFinalTotalPrice())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal recomTotalPrice = NumberUtil.mul(recomPrePriceCalculationBO.getQuantity(), recomPrice);

        BigDecimal recomPolicyValue = calculateRecomPrePolicyValue(policyInfoResponse, recomPrePriceCalculationBO.getQuantity(), recomTotalPrice);
        BigDecimal ratio = newIncomeModeProperties.getCalculationPolicyRatio(recomPolicyValue);
        singleMedicineFee = NumberUtil.sub(recomTotalPrice, ratio);

        //校验新药费是否小于0
        checkNewMedicationPrice(singleMedicineFee, recomPrePriceCalculationBO.getPrescriptionSn(), recomPrePriceCalculationBO.getPrescriptionSn(), policyInfoResponse);
        if (NumberUtil.equals(singleMedicineFee, BigDecimal.ZERO)) {
            //新药费最低0.01
            singleMedicineFee = newIncomeModeProperties.getMinMedicineFee();
        }
        return singleMedicineFee;
    }

    public void checkNewMedicationPrice(BigDecimal singleMedicineFee, String skuCode, String skuPolicyCode, CommonPolicyInfoResponse policyInfoResponse) {
        if (!NumberUtil.isLess(singleMedicineFee, BigDecimal.ZERO)) {
            return;
        }
        String warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("开方失败，处方药品价格计算异常，新药费:%s，skuCode编码:%s，政策编码:%s，政策信息:%s", singleMedicineFee, skuCode, skuPolicyCode, JSONUtil.toJsonStr(policyInfoResponse));
        QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, newIncomeModeProperties.getPrescriptionSkuPolicyRobotUrl());
        throw new BusinessException(ExceptionCodes.PARAM_ERROR, "药费价格计算异常");
    }

    private RecomPreSkuPriceBO handleRecomPrePolicy(List<PrescriptionInstanceMedicationPolicy> medicationPolicies,
                                                    Map<String, List<CommonPolicyInfoResponse>> policyInfoMap, Long agencyId,
                                                    PrescriptionInstanceServicePolicyEntity servicePolicyEntity) {

        BigDecimal totalMedicineFee = BigDecimal.ZERO;
        BigDecimal totalPolicyFee = BigDecimal.ZERO;
        Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = medicationPolicies.stream().filter(p -> ObjectUtil.equals(p.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));

        RecomPreSkuPriceBO recomPreSkuPriceBO = RecomPreSkuPriceBO.builder().totalMedicineFee(totalMedicineFee).totalPolicyFee(totalPolicyFee).build();
        if (MapUtil.isEmpty(medicationPolicyMap)) {
            return recomPreSkuPriceBO;
        }

        for (Map.Entry<String, List<PrescriptionInstanceMedicationPolicy>> entry : medicationPolicyMap.entrySet()) {
            String prescriptionSn = entry.getKey();
            List<PrescriptionInstanceMedicationPolicy> recomPreMedicationPolicys = entry.getValue();
            List<RecommendSkuInfo> recommendSkuInfoList = recomPreMedicationPolicys.stream()
                    .map(p -> RecommendSkuInfo.builder().skuCode(p.getSkuCode()).quantity(p.getSkuNum()).build())
                    .collect(toList());
            QueryMedicinePriceReq priceReq = QueryMedicinePriceReq.builder()
                    .agencyId(agencyId).enableCompatibleOld(Boolean.TRUE).enableMatchPackage(Boolean.FALSE)
                    .recommendSkuInfoList(recommendSkuInfoList).build();

            List<MedicinePriceInfoVO> medicinePriceInfos = mallServicePlus.getMedicinePriceInfo(priceReq);
            if (CollUtil.isEmpty(medicinePriceInfos)) {
                log.error("推荐处方药品价格查询数据为空,prescriptionSn:{}, param:{}", prescriptionSn, JSONUtil.toJsonStr(priceReq));
                return recomPreSkuPriceBO;
            }
            Map<String, MedicinePriceInfoVO> medicinePriceInfoVOMap = medicinePriceInfos.stream()
                    .collect(toMap(MedicinePriceInfoVO::getSkuCode, m -> m));

            //推荐处方总金额
            BigDecimal totalPrice = medicinePriceInfos.stream()
                    .map(info -> BigDecimal.valueOf(info.getStoreFinalTotalPrice()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            //推荐处方份数
            int recomQuantity = Optional.ofNullable(recomPreMedicationPolicys)
                    .flatMap(list -> list.stream().findFirst())
                    .map(policy -> Optional.ofNullable(policy.getQuantity()).orElse(BigDecimal.ONE))
                    .map(BigDecimal::intValue)
                    .orElse(1);

            CommonPolicyInfoResponse policyInfoResponse = checkSystemAlarm(StrUtil.EMPTY, prescriptionSn, prescriptionSn, policyInfoMap.get(prescriptionSn));
            BigDecimal recomPolicyValue = calculateRecomPrePolicyValue(policyInfoResponse, recomQuantity, totalPrice);
            if (newIncomeModeProperties.checkByServicePolicyEntityVersion(servicePolicyEntity.getVersion())) {
                recomPolicyValue = BigDecimal.ZERO;
            }
            BigDecimal tempMedicinePolicy = BigDecimal.ZERO;
            BigDecimal tempRecomPackageQuantityTotal = BigDecimal.ZERO;

            BigDecimal recomPolicyFee = BigDecimal.ZERO;
            for (int i = 0; i < recomPreMedicationPolicys.size(); i++) {
                PrescriptionInstanceMedicationPolicy recomPreMedicationPolicy = recomPreMedicationPolicys.get(i);
                MedicinePriceInfoVO medicinePriceInfoVO = medicinePriceInfoVOMap.get(recomPreMedicationPolicy.getSkuCode());
                PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = recomPreMedicationPolicy.getSaleFeeInfo();
                BigDecimal policy = BigDecimal.ZERO;
                BigDecimal recommendPackageQuantity = BigDecimal.ZERO;
                if (NumberUtil.equals(i + 1, recomPreMedicationPolicys.size())) {
                    //最后一个总政策减去
                    policy = NumberUtil.sub(recomPolicyValue, tempMedicinePolicy);
                    recommendPackageQuantity = NumberUtil.sub(BigDecimal.ONE, tempRecomPackageQuantityTotal);
                } else {
                    policy = handleDecimals(NumberUtil.mul(recomPolicyValue, NumberUtil.div(medicinePriceInfoVO.getStoreFinalTotalPrice(), totalPrice)), 2, RoundingMode.HALF_UP);
                    tempMedicinePolicy = NumberUtil.add(policy, tempMedicinePolicy);
                    recommendPackageQuantity = NumberUtil.div(medicinePriceInfoVO.getStoreFinalTotalPrice(), totalPrice);
                }
                recommendPackageQuantity = handleDecimals(recommendPackageQuantity, 4, RoundingMode.HALF_UP);
                tempRecomPackageQuantityTotal = NumberUtil.add(tempRecomPackageQuantityTotal, recommendPackageQuantity);

                BigDecimal ratio = newIncomeModeProperties.getCalculationPolicyRatio(policy);
                BigDecimal medicationFee = handleDecimals(NumberUtil.sub(medicinePriceInfoVO.getStoreFinalTotalPrice(), ratio), 2, RoundingMode.HALF_UP);
                BigDecimal singleMedicationFee = handleDecimals(NumberUtil.div(medicationFee, medicinePriceInfoVO.getQuantity()), 2, RoundingMode.HALF_UP);
                if (NumberUtil.equals(singleMedicationFee, BigDecimal.ZERO)) {
                    //新药费最低0.01
                    singleMedicationFee = newIncomeModeProperties.getMinMedicineFee();
                }
                BigDecimal singleMedicinePolicy = NumberUtil.sub(medicinePriceInfoVO.getStoreFinalTotalPrice(), medicationFee);
                totalPolicyFee = NumberUtil.add(totalPolicyFee, singleMedicinePolicy);
                totalMedicineFee = NumberUtil.add(totalMedicineFee, medicationFee);
                saleFeeInfo.setSingleMedicineFee(singleMedicationFee);
                saleFeeInfo.setMedicineFee(medicationFee);
                saleFeeInfo.setPolicyFee(singleMedicinePolicy);
                saleFeeInfo.setRecommendPackageQuantity(NumberUtil.mul(recommendPackageQuantity, recomQuantity));
                saleFeeInfo.setStoreFinalTotalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
                recomPolicyFee = NumberUtil.add(recomPolicyFee, singleMedicinePolicy);
            }
            log.info("prescriptionSn:{}, policy:{}", prescriptionSn, recomPolicyFee);
        }
        recomPreSkuPriceBO.setTotalPolicyFee(totalPolicyFee);
        recomPreSkuPriceBO.setTotalMedicineFee(totalMedicineFee);
        return recomPreSkuPriceBO;
    }

    /**
     * 推荐处方整体政策
     *
     * @param policyInfoResponse
     * @param totalPrice
     * @return
     */
    private BigDecimal calculateRecomPrePolicyValue(CommonPolicyInfoResponse policyInfoResponse, Integer recomQuantity, BigDecimal totalPrice) {
        Integer policyMode = policyInfoResponse.getPolicyMode();
        BigDecimal simplePolicyValue = NumberUtil.toBigDecimal(policyInfoResponse.getSimplePolicyValue());
        return ObjectUtil.equals(policyMode, EarningPolicyTypeEnum.SCALE.getCode())
                ? NumberUtil.mul(NumberUtil.div(simplePolicyValue, BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP), totalPrice)
                : NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(NumberUtil.mul(simplePolicyValue, recomQuantity)));
    }

    private PrescriptionInstanceMedicationPolicy.SaleFeeInfo buildBaseSaleFeeInfo(DoctorVO doctorVO, Long teamId, MedicinePriceInfoVO medicinePriceInfoVO, AllPolicyInfoResponse allPolicyInfoResponse, Integer skuNum, Boolean repairDataFlag) {
        PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = new PrescriptionInstanceMedicationPolicy.SaleFeeInfo();
        saleFeeInfo.setServiceRoundOffFee(BigDecimal.ZERO);
        saleFeeInfo.setDoctorSelfSetFee(BigDecimal.ZERO);
        saleFeeInfo.setStoreLatestPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreLatestPrice()));
        saleFeeInfo.setStoreFinalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalPrice()));
        saleFeeInfo.setStoreFinalTotalPrice(NumberUtil.toBigDecimal(medicinePriceInfoVO.getStoreFinalTotalPrice()));
        saleFeeInfo.setPropertyFee(BigDecimal.ZERO);
        saleFeeInfo.setPolicyPreferentialFee(BigDecimal.ZERO);
        saleFeeInfo.setPolicyInfoOwnerIds(Optional.of(allPolicyInfoResponse).map(AllPolicyInfoResponse::getPolicyInfoOwnerIds).orElse(new ArrayList<>()));
        saleFeeInfo.setUcDoctorId(Optional.of(doctorVO).map(DoctorVO::getUcUserId).orElse(0L));
        saleFeeInfo.setHospitalId(Optional.of(doctorVO).map(DoctorVO::getHospitalId).map(Integer::longValue).orElse(0L));
        saleFeeInfo.setDepartmentId(Optional.of(doctorVO).map(DoctorVO::getDepartmentId).map(Integer::longValue).orElse(0L));
        saleFeeInfo.setDoctorTeamId(teamId);
        saleFeeInfo.setCalculationDimensions(Optional.of(allPolicyInfoResponse).map(AllPolicyInfoResponse::getCalculationDimensions).orElse(StrUtil.EMPTY));
        saleFeeInfo.setPropertyOwnerId((allPolicyInfoResponse != null && allPolicyInfoResponse.getPropertyOwnerId() != null) ? allPolicyInfoResponse.getPropertyOwnerId() : 0L);
        if (repairDataFlag) {
            if (ProductTypeEnum.CHINESE.getCode().equals(medicinePriceInfoVO.getSkuType())) {
                skuNum = BigDecimalUtil.mg2g(skuNum.longValue()).intValue();
            }
            saleFeeInfo.setSingleMedicineFee(saleFeeInfo.getStoreFinalPrice());
            saleFeeInfo.setMedicineFee(saleFeeInfo.getStoreFinalPrice().multiply(BigDecimal.valueOf(skuNum)));
            saleFeeInfo.setStoreFinalTotalPrice(saleFeeInfo.getStoreFinalPrice().multiply(BigDecimal.valueOf(skuNum)));
        }
        return saleFeeInfo;
    }

    @Override
    public List<PrescriptionInstanceRelationResponse> getUnPurchasePrescription(PrescriptionInstanceRelationReq req) {
        log.info("getUnPurchasePrescription req:{}", req);
        if (req == null || req.getStartTime() == null || req.getEndTime() == null){
            return Lists.newArrayList();
        }

        req.setStartTime(DateUtil.parse(req.getStartTime()).toString());
        req.setEndTime(DateUtil.parse(req.getEndTime()).toString());
        //未作废 未过期 未购买
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.between(PrescriptionInstanceRelation::getCreatedAt, req.getStartTime(), req.getEndTime())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .gt(PrescriptionInstanceRelation::getInstanceId, 0)
                .in(PrescriptionInstanceRelation::getBuyState, 0, 3);
        List<PrescriptionInstanceRelation> list = prescriptionInstanceRelationService.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        Map<String, List<PrescriptionInstanceRelation>> map = list.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));

        //过滤掉已作废或已过期健康辅助处方
        List<PrescriptionInstanceRelation> healthList = list.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .collect(toList());
        Set<String> healthInstanceSns = healthList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        List<DrHealthPrescription> healthPrescriptions = healthPrescriptionService.getBySerialNumbers(healthInstanceSns);
        Set<String> invalidAndExpireHealthSerialNumbers = healthPrescriptions.stream().filter(h -> h.getInvalid() == 1 || h.getExpireAt().before(new Date())).map(DrHealthPrescription::getSerialNumber).collect(toSet());

        //过滤掉已作废或已过期处方
        List<PrescriptionInstanceRelation> noHealthList = list.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .collect(toList());
        Set<String> noHealthInstanceSns = noHealthList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(noHealthInstanceSns);
        Set<String>  invalidAndExpireNoHealthSerialNumbers= medicationRecoms.stream().filter(r -> r.getInvalid() == 1 || r.getExpireAt().before(new Date())).map(MedicationRecom::getSerialNumber).collect(toSet());


        Iterator<Map.Entry<String, List<PrescriptionInstanceRelation>>> iterator = map.entrySet().iterator();
        Set<String> invalidSet = new HashSet<>(invalidAndExpireNoHealthSerialNumbers);
        invalidSet.addAll(invalidAndExpireHealthSerialNumbers);

        while (iterator.hasNext()) {
            Map.Entry<String, List<PrescriptionInstanceRelation>> entry = iterator.next();
            List<PrescriptionInstanceRelation> relations = entry.getValue();

            boolean shouldRemove = relations.stream()
                    .filter(Objects::nonNull)
                    .map(PrescriptionInstanceRelation::getInstanceSn)
                    .filter(Objects::nonNull)
                    .anyMatch(invalidSet::contains);

            if (shouldRemove) {
                iterator.remove();
            }
        }

        List<PrescriptionInstanceRelation> relations = map.values().stream().flatMap(Collection::stream).collect(toList());
        return BeanUtil.copyToList(relations, PrescriptionInstanceRelationResponse.class);
    }

    @Override
    public List<PrescriptionInstanceServicePolicyVO> getTreatmentPlanPrice(List<String> instanceSnList) {
        log.info("getTreatmentPlanPrice instanceSnList:{}", instanceSnList);
        if (CollUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceServicePolicyVO> result = Lists.newArrayList();
        List<PrescriptionInstanceServicePolicyEntity> byInstanceSnList = getByInstanceSnList(instanceSnList);
        List<PrescriptionInstanceServicePolicyVO> prescriptionInstanceServicePolicyVOs = BeanUtil.copyToList(byInstanceSnList, PrescriptionInstanceServicePolicyVO.class);
        result.addAll(prescriptionInstanceServicePolicyVOs);

        Set<String> hasPriceInstanceSns = byInstanceSnList.stream().map(PrescriptionInstanceServicePolicyEntity::getInstanceSn).collect(toSet());

        //过滤出R开头的数据
        Set<String> noHealthSnList = instanceSnList.stream().filter(s -> s.startsWith("R")).collect(toSet());
        Set<String> healthSnList = instanceSnList.stream().filter(s -> s.startsWith("H")).collect(toSet());

        //过滤出不在上述集合中的数据
        Set<String> noPriceInstanceSns = instanceSnList.stream().filter(s -> !hasPriceInstanceSns.contains(s) && !noHealthSnList.contains(s) && !healthSnList.contains(s)).collect(toSet());
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(noPriceInstanceSns);

        if (CollUtil.isNotEmpty(noHealthSnList)) {
            List<MedicationRecom> singleMedicationRecomList = drMedicationRecomService.getBySerialNumbers(noHealthSnList);
            Map<String, MedicationRecom> medicationRecomMap = singleMedicationRecomList.stream().collect(toMap(MedicationRecom::getSerialNumber, e -> e, (e1, e2) -> e1));
            Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
            List<Long> noHealthIds = singleMedicationRecomList.stream().map(MedicationRecom::getId).collect(toList());
            medicationRecomDetailMap.putAll(drMedicationRecomDetailService.getSpuNamesByPresIdAndType(noHealthIds, PrescriptionConstant.PRES_ONLINE).stream().collect(groupingBy(MedicationRecomDetail::getRecommendId)));
            noHealthSnList.forEach(serialNumber -> {
                MedicationRecom medicationRecom = medicationRecomMap.get(serialNumber);
                BigDecimal treatmentPlanFee;
                if (Objects.nonNull(medicationRecom.getPrescriptionAmount()) && medicationRecom.getPrescriptionAmount() != 0) {
                    treatmentPlanFee = new BigDecimal(medicationRecom.getPrescriptionAmount());
                } else {
                    treatmentPlanFee = new BigDecimal((long) medicationRecomDetailMap.get(medicationRecom.getId()).stream().mapToInt(MedicationRecomDetail::getSalePrice).sum());
                }
                PrescriptionInstanceServicePolicyVO vo = new PrescriptionInstanceServicePolicyVO();
                vo.setInstanceSn(serialNumber);
                vo.setTreatmentPlanFee(treatmentPlanFee);
                result.add(vo);
            });
        }

        if (CollUtil.isNotEmpty(healthSnList)) {
            List<DrHealthPrescription> singelHealthPrescriptionList = healthPrescriptionService.getBySerialNumbers(healthSnList);
            Map<String, DrHealthPrescription> healthPrescriptionMap = singelHealthPrescriptionList.stream().collect(toMap(DrHealthPrescription::getSerialNumber, e -> e, (e1, e2) -> e1));
            healthSnList.forEach(serialNumber -> {
                DrHealthPrescription healthPrescription = healthPrescriptionMap.get(serialNumber);
                BigDecimal treatmentPlanFee = new BigDecimal(healthPrescription.getTotalPrice().longValue());
                PrescriptionInstanceServicePolicyVO vo = new PrescriptionInstanceServicePolicyVO();
                vo.setInstanceSn(serialNumber);
                vo.setTreatmentPlanFee(treatmentPlanFee);
                result.add(vo);
            });
        }

        if (CollUtil.isNotEmpty(instanceRelations)) {
            //查找出单健康辅助方
            Map<String, List<PrescriptionInstanceRelation>> allMap = instanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
            Map<String, List<PrescriptionInstanceRelation>> healthMap = Maps.newHashMap();
            Map<String, List<PrescriptionInstanceRelation>> noHealthMap = Maps.newHashMap();
            allMap.forEach((k, v) -> {
                if (containsOnlyHealthAid(v)){
                    healthMap.put(k, v);
                }else {
                    noHealthMap.put(k, v);
                }
            });

            List<Long> noHealthIds = instanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
            List<Long> healthIds = instanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList());
            List<String> noHealthSns = instanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
            List<String> healthSns = instanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(Sets.newHashSet(noHealthSns));
            Map<String, MedicationRecom> medicationRecomMap = medicationRecoms.stream().collect(toMap(MedicationRecom::getSerialNumber, e -> e, (e1, e2) -> e1));
            List<DrHealthPrescription> healthPrescriptions = healthPrescriptionService.getBySerialNumbers(Sets.newHashSet(healthSns));
            Map<String, DrHealthPrescription> drHealthPrescriptionMap = healthPrescriptions.stream().collect(toMap(DrHealthPrescription::getSerialNumber, e -> e, (e1, e2) -> e1));
            List<MedicationRecomDetail> medicationRecomDetails = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(noHealthIds, PrescriptionConstant.PRES_ONLINE);
            Map<Long, List<MedicationRecomDetail>> medicationRecomDetailsMap = medicationRecomDetails.stream().collect(groupingBy(MedicationRecomDetail::getRecommendId));

            healthMap.forEach((k, v) -> {
                BigDecimal treatmentPlanFee = BigDecimal.ZERO;
                for (PrescriptionInstanceRelation relation : v) {
                    treatmentPlanFee = treatmentPlanFee.add(new BigDecimal(drHealthPrescriptionMap.get(relation.getInstanceSn()).getTotalPrice().longValue()));
                }
                PrescriptionInstanceServicePolicyVO vo = new PrescriptionInstanceServicePolicyVO();
                vo.setInstanceSn(k);
                vo.setTreatmentPlanFee(treatmentPlanFee);
                result.add(vo);
            });

            noHealthMap.forEach((k, v) -> {
                BigDecimal treatmentPlanFee = BigDecimal.ZERO;
                for (PrescriptionInstanceRelation relation : v) {
                    if (relation.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                        treatmentPlanFee = treatmentPlanFee.add(new BigDecimal(drHealthPrescriptionMap.get(relation.getInstanceSn()).getTotalPrice().longValue()));
                    } else {
                        if (Objects.nonNull(medicationRecomMap.get(relation.getInstanceSn()).getPrescriptionAmount()) && medicationRecomMap.get(relation.getInstanceSn()).getPrescriptionAmount() != 0) {
                            treatmentPlanFee = treatmentPlanFee.add(new BigDecimal(medicationRecomMap.get(relation.getInstanceSn()).getPrescriptionAmount()));
                        } else {
                            treatmentPlanFee = treatmentPlanFee.add(new BigDecimal((long) medicationRecomDetailsMap.get(medicationRecomMap.get(relation.getInstanceSn()).getId()).stream().mapToInt(MedicationRecomDetail::getSalePrice).sum()));
                        }
                    }
                }
                PrescriptionInstanceServicePolicyVO vo = new PrescriptionInstanceServicePolicyVO();
                vo.setInstanceSn(k);
                vo.setTreatmentPlanFee(treatmentPlanFee);
                result.add(vo);
            });
        }
        return result;
    }

    public Boolean containsOnlyHealthAid(List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {

        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return false;
        }

        return prescriptionInstanceRelations.isEmpty() ||
                prescriptionInstanceRelations.stream()
                        .filter(Objects::nonNull)
                        .allMatch(relation ->
                                PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())
                        );
    }
}
