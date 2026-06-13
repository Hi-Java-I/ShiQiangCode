package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.drstrong.health.common.request.prescription.CompensationPrescriptionPolicyRequest;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.finance.model.enums.policy.PolicyCommissionTypeEnum;
import com.drstrong.health.finance.model.enums.policy.PolicyOwnerTypeEnum;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceMedicationPolicyMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方实例药品政策表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-08-28
 */
@Service
@Slf4j
public class PrescriptionInstanceMedicationPolicyServiceImpl extends ServiceImpl<PrescriptionInstanceMedicationPolicyMapper, PrescriptionInstanceMedicationPolicy> implements IPrescriptionInstanceMedicationPolicyService {

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private DoctorFacadePlus doctorFacadePlus;

    @Value("${bs.recommend.policy.maxHandleSize:20000}")
    private Integer maxHandleSize;

    @Override
    public List<PrescriptionInstanceMedicationPolicy> getPolicyListByInstanceSnList(Set<String> instanceSnList) {
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy> queryWrapper = new LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy>()
                .in(PrescriptionInstanceMedicationPolicy::getInstanceSn, instanceSnList)
                .eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);

    }

    @Override
    public List<PrescriptionInstanceMedicationPolicy> getPolicyListByInstanceIdList(List<Long> instanceIdList, Integer instanceType) {
        if (CollectionUtil.isEmpty(instanceIdList) || Objects.isNull(instanceType)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy> queryWrapper = new LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy>()
                .eq(PrescriptionInstanceMedicationPolicy::getInstanceType, instanceType)
                .in(PrescriptionInstanceMedicationPolicy::getInstanceId, instanceIdList)
                .eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void batchSaveMedicationPolicy(List<PrescriptionInstanceMedicationPolicy> policyList) {
        if (CollUtil.isEmpty(policyList)) {
            return;
        }
        this.saveBatch(policyList);
    }

    @Override
    public List<PrescriptionInstanceMedicationPolicy> getPolicyByInstanceIdAndType(Long instanceId, Integer instanceType) {
        LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy> queryWrapper = new LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy>()
                .eq(PrescriptionInstanceMedicationPolicy::getInstanceId, instanceId)
                .eq(PrescriptionInstanceMedicationPolicy::getInstanceType, instanceType)
                .eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void compensationPrescriptionPolicy(CompensationPrescriptionPolicyRequest request) {
        // 得到需要处理的数据
        log.info("开始补偿处方政策关联表 request：{}", request);

        // 参数校验  避免全表查询
        if (CollectionUtil.isEmpty(request.getInstanceSns())) {
            AssertUtils.notTrue(request.getStartTime() == null || request.getEndTime() == null, "处理时间不能为空");
        }

        // 查询出待处理的数据
        List<PrescriptionInstanceMedicationPolicy> toHandlePolicyList = getToHandlePolicyList(request);
        if (CollectionUtil.isEmpty(toHandlePolicyList)) {
            log.info("未查询到需要处理的数据, 直接结束");
            return;
        }

        // 查询对应的医生信息  得到对应的Map  key=ucDoctorId  value=待处理对象list 按医生分组查询处理
        Map<Long, List<PrescriptionInstanceMedicationPolicy>> doctorPolicyMap = getDoctorPolicyMap(toHandlePolicyList);
        // 查询医生信息  并转为map  key 为ucUserId
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorUcIdList(new ArrayList<>(doctorPolicyMap.keySet()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(doctorVOS), "查询医生信息失败");
        Map<Long, DoctorVO> doctorVOMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, v -> v, (v1, v2) -> v1));

        // 查询原政策到新政策的关联关系 得到对应的Map  key：老政策ID policyId   value：新政策List
        Map<Long, List<CommonPolicyInfoResponse>> oldPolicyToNewPolicyMap = recomUtil.getOldPolicyToNewPolicyMap(toHandlePolicyList);

        // 循环处理
        for (Long ucDoctorId : doctorPolicyMap.keySet()) {
            List<PrescriptionInstanceMedicationPolicy> policyList = doctorPolicyMap.get(ucDoctorId);
            // 查询新政策  设置新版政策valueInfo
            // skuCode的取值逻辑为：先取businessCode字段 如果为空（中药类型时会为空）再取 skuCode字段 (推荐处方、套餐、协定方等情况)
            Set<String> codes = policyList.stream().map(this::getPolicyCodeByMedicationPolicy).collect(Collectors.toSet());
            // 查询的时候  取平台类型政策
            Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(codes, ucDoctorId, 1);

            for (PrescriptionInstanceMedicationPolicy prescriptionInstanceMedicationPolicy : policyList) {
                // 先按最新的政策赋值  设置默认版本
                String code = getPolicyCodeByMedicationPolicy(prescriptionInstanceMedicationPolicy);
                prescriptionInstanceMedicationPolicy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(policyInfoMap.get(code)));
                prescriptionInstanceMedicationPolicy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(doctorVOMap.get(ucDoctorId)));

                // 当老政策有对应的新政策时
                if (prescriptionInstanceMedicationPolicy.getPolicyId() != 0L) {
                    List<CommonPolicyInfoResponse> newPolicyInfos = oldPolicyToNewPolicyMap.get(prescriptionInstanceMedicationPolicy.getPolicyId());
                    // 如果有多个新政策 过滤出创建时间最早的那一条 policyCode
                    newPolicyInfos = filterOldestPolicy(newPolicyInfos);

                    if (CollUtil.isNotEmpty(newPolicyInfos)) {
                        String oldToNewPolicyCode = newPolicyInfos.stream().map(CommonPolicyInfoResponse::getPolicyCode).collect(Collectors.toList()).get(0);
                        String newPolicyCode = policyInfoMap.get(code).stream().map(CommonPolicyInfoResponse::getPolicyCode).collect(Collectors.toList()).get(0);

                        if (!oldToNewPolicyCode.equals(newPolicyCode)) {
                            log.info("老政策与新政策不一致 oldPolicyCode:{} newPolicyCode:{}, prescriptionInstanceMedicationPolicy.id={}", oldToNewPolicyCode, newPolicyCode, prescriptionInstanceMedicationPolicy.getId());
                            // 用老政策的valueInfo覆盖掉
                            // 当是合作协定方的时 总共有三个值  一个产权收益政策  两个销售收益政策   通过ucDoctorId确定取两个销售政策中的一个
                            newPolicyInfos = filterCooperationXdfPolicy(newPolicyInfos, ucDoctorId);
                            prescriptionInstanceMedicationPolicy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(newPolicyInfos));
                        }
                    }
                }
            }
        }

        String simpleLog = recomUtil.getSimpleLog(toHandlePolicyList);
        log.info("compensationPrescriptionPolicy 最终结果：toHandlePolicyList.size={}, toHandlePolicyList={}", toHandlePolicyList.size(), simpleLog);
        if (request.getUpdateFlag() == 0) {
            log.info("配置不更新, 直接结束 toHandlePolicyList.size={}, doctorPolicyMap.size={}", toHandlePolicyList.size(), doctorPolicyMap.size());
        } else {
            log.info("配置更新数据，开始批量更新 toHandlePolicyList.size={}, doctorPolicyMap.size={}", toHandlePolicyList.size(), doctorPolicyMap.size());
            this.updateBatchById(toHandlePolicyList);
            log.info("配置更新数据，批量更新完成 toHandlePolicyList.size={}, doctorPolicyMap.size={}", toHandlePolicyList.size(), doctorPolicyMap.size());
        }

    }

    private List<CommonPolicyInfoResponse> filterCooperationXdfPolicy(List<CommonPolicyInfoResponse> newPolicyInfos, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(newPolicyInfos) || newPolicyInfos.size() == 1) {
            return newPolicyInfos;
        }

        // 筛选产权收益政策 (policyCommissionType != 1)
        List<CommonPolicyInfoResponse> result = newPolicyInfos.stream()
                .filter(policyInfo -> !Objects.equals(policyInfo.getPolicyCommissionType(), PolicyCommissionTypeEnum.SALE.getCode()))
                .collect(Collectors.toList());

        // 筛选销售收益政策 (policyCommissionType == 1)
        List<CommonPolicyInfoResponse> salesPolicies = newPolicyInfos.stream()
                .filter(policyInfo -> Objects.equals(policyInfo.getPolicyCommissionType(), PolicyCommissionTypeEnum.SALE.getCode()))
                .collect(Collectors.toList());

        // 根据是否为产权人筛选销售收益政策
        Optional<CommonPolicyInfoResponse> selectedSalesPolicy = salesPolicies.stream()
                .filter(policyInfo -> {
                    boolean isOwner = ucDoctorId.toString().equals(policyInfo.getOwnerId());
                    if (isOwner) {
                        return Objects.equals(policyInfo.getOwnerType(), PolicyOwnerTypeEnum.COOPERATION_OWNER.getCode());
                    } else {
                        return Objects.equals(policyInfo.getOwnerType(), PolicyOwnerTypeEnum.COOPERATION_OWNER.getCode());
                    }
                })
                // 只取一条符合条件的记录
                .findFirst();

        // 如果找到符合条件的销售政策，加入结果集
        selectedSalesPolicy.ifPresent(result::add);

        return result;
    }


    private List<CommonPolicyInfoResponse> filterOldestPolicy(List<CommonPolicyInfoResponse> newPolicyInfos) {
        if (CollUtil.isEmpty(newPolicyInfos)) {
            return Lists.newArrayList();
        }

        // 如果只有一个 policyCode，则直接返回
        if (newPolicyInfos.stream().map(CommonPolicyInfoResponse::getPolicyCode).distinct().count() == 1) {
            return newPolicyInfos;
        }

        // 找到生效时间最早的记录
        Optional<CommonPolicyInfoResponse> oldestPolicyOptional = newPolicyInfos.stream()
                .min(Comparator.comparing(CommonPolicyInfoResponse::getEffectiveTime));

        if (!oldestPolicyOptional.isPresent()) { // 防御性检查，正常情况下不会进入此分支
            return Lists.newArrayList();
        }

        // 提取最早记录的 policyCode
        String oldestPolicyCode = oldestPolicyOptional.get().getPolicyCode();

        // 筛选出与该 policyCode 相同的所有记录
        return newPolicyInfos.stream()
                .filter(policy -> policy.getPolicyCode().equals(oldestPolicyCode))
                .collect(Collectors.toList());
    }

    private String getPolicyCodeByMedicationPolicy(PrescriptionInstanceMedicationPolicy i) {
        if (StrUtil.isNotEmpty(i.getBusinessCode())) {
            return i.getBusinessCode();
        } else {
            return i.getSkuCode();
        }
    }

    private Map<Long, List<PrescriptionInstanceMedicationPolicy>> getDoctorPolicyMap(List<PrescriptionInstanceMedicationPolicy> toHandlePolicyList) {

        Map<Long, List<PrescriptionInstanceMedicationPolicy>> policyInfoMap = Maps.newHashMap();
        if (CollectionUtil.isEmpty(toHandlePolicyList)) {
            return Maps.newHashMap();
        }

        // 分组 健康辅助方和 处方 (instanceType=3 协定方)
        Set<String> healthInstanceSns = toHandlePolicyList.stream().filter(i -> i.getInstanceType() == 3).map(PrescriptionInstanceMedicationPolicy::getInstanceSn).collect(Collectors.toSet());
        Set<String> prescriptionInstanceSns = toHandlePolicyList.stream().filter(i -> i.getInstanceType() != 3).map(PrescriptionInstanceMedicationPolicy::getInstanceSn).collect(Collectors.toSet());

        if (CollectionUtil.isNotEmpty(healthInstanceSns)) {
            List<DrHealthPrescription> healthPrescriptions = healthPrescriptionMapper.selectList(Wrappers.<DrHealthPrescription>lambdaQuery()
                    .in(DrHealthPrescription::getSerialNumber, healthInstanceSns).select(DrHealthPrescription::getSerialNumber, DrHealthPrescription::getUcDoctorId));

            Map<String, Long> healthSnToDoctorIdMap = healthPrescriptions.stream().collect(Collectors.toMap(DrHealthPrescription::getSerialNumber, DrHealthPrescription::getUcDoctorId));

            // 按医生分组匹配 `toHandlePolicyList`
            toHandlePolicyList.stream()
                    .filter(policy -> healthSnToDoctorIdMap.containsKey(policy.getInstanceSn()))
                    .forEach(policy -> {
                        Long ucDoctorId = healthSnToDoctorIdMap.get(policy.getInstanceSn());
                        policyInfoMap.computeIfAbsent(ucDoctorId, k -> new ArrayList<>()).add(policy);
                    });
        }
        if (CollectionUtil.isNotEmpty(prescriptionInstanceSns)) {
            List<MedicationRecom> medicationRecoms = medicationRecomMapper.selectList(Wrappers.<MedicationRecom>lambdaQuery()
                    .in(MedicationRecom::getSerialNumber, prescriptionInstanceSns).select(MedicationRecom::getSerialNumber, MedicationRecom::getUcDoctorId));

            Map<String, Long> prescriptionSnToDoctorIdMap = medicationRecoms.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, MedicationRecom::getUcDoctorId));

            // 按医生分组匹配 `toHandlePolicyList`
            toHandlePolicyList.stream()
                    .filter(policy -> prescriptionSnToDoctorIdMap.containsKey(policy.getInstanceSn()))
                    .forEach(policy -> {
                        Long ucDoctorId = prescriptionSnToDoctorIdMap.get(policy.getInstanceSn());
                        policyInfoMap.computeIfAbsent(ucDoctorId, k -> new ArrayList<>()).add(policy);
                    });
        }
        return policyInfoMap;
    }

    private List<PrescriptionInstanceMedicationPolicy> getToHandlePolicyList(CompensationPrescriptionPolicyRequest request) {

        // 根据时间查询出需要处理的数据
        List<PrescriptionInstanceMedicationPolicy> policyList = this.list(Wrappers.<PrescriptionInstanceMedicationPolicy>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(request.getInstanceSns()), PrescriptionInstanceMedicationPolicy::getInstanceSn, request.getInstanceSns())
                .eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue())
                // 不覆盖时  需要查询出不为空的数据赋值
                .isNull(request.getOverwrite() == 0, PrescriptionInstanceMedicationPolicy::getPolicyValueInfo)
                .ge(request.getStartTime() != null, PrescriptionInstanceMedicationPolicy::getCreatedAt, request.getStartTime())
                .le(request.getEndTime() != null, PrescriptionInstanceMedicationPolicy::getCreatedAt, request.getEndTime())
                .last("limit " + maxHandleSize)
        );
        return policyList;

    }

    @Override
    public List<WesternMedicationDrugCycleVO> getWesternMedicationDrugCycle(List<WesternMedicationDrugCycleDTO> cycleDTOList) {
        if (cycleDTOList == null || cycleDTOList.isEmpty()) {
            return Lists.newArrayList();
        }

        // 提取 skuCode, serialNumber 和 sourceCode 进行 IN 查询
        List<String> serialNumbers = cycleDTOList.stream().map(WesternMedicationDrugCycleDTO::getSerialNumber).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> sourceCodes = cycleDTOList.stream().map(WesternMedicationDrugCycleDTO::getSourceCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> skuCodes = cycleDTOList.stream().map(WesternMedicationDrugCycleDTO::getSkuCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());

        // 创建 IN 查询条件
        LambdaQueryWrapper<PrescriptionInstanceMedicationPolicy> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue());

        // 使用 IN 查询
        queryWrapper.in(PrescriptionInstanceMedicationPolicy::getInstanceSn, serialNumbers)
                .in(PrescriptionInstanceMedicationPolicy::getBusinessCode, sourceCodes)
                .in(PrescriptionInstanceMedicationPolicy::getSkuCode, skuCodes);

        List<PrescriptionInstanceMedicationPolicy> prescriptionInstanceMedicationPolicies = baseMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(prescriptionInstanceMedicationPolicies)) {
            return new ArrayList<>();
        }
        List<WesternMedicationDrugCycleVO> returnCycleList = new ArrayList<>();
        for (PrescriptionInstanceMedicationPolicy policy : prescriptionInstanceMedicationPolicies) {
            if (Objects.isNull(policy.getUsageDosageInfo())){
                continue;
            }
            WesternMedicationDrugCycleVO westernMedicationDrugCycleVO = new WesternMedicationDrugCycleVO();
            westernMedicationDrugCycleVO.setSerialNumber(policy.getInstanceSn());
            westernMedicationDrugCycleVO.setSkuCode(policy.getSkuCode());
            westernMedicationDrugCycleVO.setSourceCode(policy.getBusinessCode());
            PrescriptionInstanceMedicationPolicy.UsageDosageInfo usageDosageInfo = BeanUtil.copyProperties(policy.getUsageDosageInfo(), PrescriptionInstanceMedicationPolicy.UsageDosageInfo.class);
            if (Objects.nonNull(usageDosageInfo)&&Objects.nonNull(usageDosageInfo.getDrugCycle())&&Objects.nonNull(usageDosageInfo.getDrugCycleUnit())){
                Double drugCycle = RecomBizUtil.getDrugCycle(usageDosageInfo.getDrugCycle(), usageDosageInfo.getDrugCycleUnit());
                if (Objects.nonNull(drugCycle)){
                    westernMedicationDrugCycleVO.setDrugCycleResult(drugCycle);
                }
            }
            returnCycleList.add(westernMedicationDrugCycleVO);
        }

        return returnCycleList;
    }
}
