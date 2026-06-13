package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ValidCaseRecordGenerate;
import com.drstrong.health.common.vo.activityGroup.ValidCaseSkuConfig;
import com.drstrong.health.user.api.ActivityProjectPatientGroupFacade;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.recommend.bean.DoctorPatientValidCaseRecord;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;
import com.naiterui.ehp.bs.recommend.dto.MedicationCyclePlanDTO;
import com.naiterui.ehp.bs.recommend.mapper.DoctorPatientValidCaseRecordMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IDoctorPatientValidCaseRecordService;
import com.naiterui.ehp.bs.recommend.service.IMedicationCyclePlanService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DoctorPatientValidCaseRecordServiceImpl extends ServiceImpl<DoctorPatientValidCaseRecordMapper, DoctorPatientValidCaseRecord> implements IDoctorPatientValidCaseRecordService {

    @Resource
    private ActivityProjectPatientGroupFacade activityProjectPatientGroupFacade;

    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    /**
     * 有效病例有效用药时间范围
     */
    @Value("${project.valid.case.beforeDays:21}")
    private String validCaseBeforeDays;

    /**
     * 有效病例最小用药天数 支持小数
     */
    @Value("${project.valid.case.minCycleDays:28}")
    private String validCaseMinCycleDays;

    /**
     * 有效病例 药品配置
     */
    @Value("${project.valid.case.medicationRecord:[{\"projectId\":2,\"projectCode\":\"ACT_XSLG\",\"skuCode\":\"XZ250326250645\",\"defaultCycleDays\":14,\"activityProjectOrgGroupId\":1,\"groupName\":\"减压宁神方（抑郁）组\"}]}")
    private String validCaseConfigJson;

    @Autowired
    private DoctorFacadePlus doctorFacadePlus;

    @Override
    public void handleValidCaseRecord(ValidCaseRecordGenerate request) {
        log.info("handleValidCaseRecord 处理有效病例判定 request={}", request);

        // 获取配置文件 配置药品
        List<ValidCaseSkuConfig> configList = parseMindBodyValidCaseConfig();
        Long projectId = configList.get(0).getProjectId();
        if (CollectionUtil.isEmpty(configList)) {
            log.error("handleValidCaseRecord 处理有效病例判定不生成 暂未配置有效临观药品组, 不处理 request={} ", request);
            return;
        }

        // 匹配药品组
        List<Long> activityGroupIds = configList.stream().filter(config -> request.getSkuCodeList().contains(config.getSkuCode()))
                .map(ValidCaseSkuConfig::getActivityProjectOrgGroupId).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(activityGroupIds)) {
            log.info("处理有效病例判定不生成 没有匹配到对应药品组 request={}", request);
            return;
        }

        // 判断是否存在同一医患的有效病例
        if (existValidCase(request.getUcDoctorId(), request.getUcPatientId(), projectId)) {
            log.info("处理有效病例判定不生成 已存在同一医患的有效病例 不处理 request={}", request);
            return;
        }

        // 判断医患是否入组
        List<ActivityProjectPatientGroupSimpleVO> joinGroupInfos = joinProjectGroupInfo(request.getUcDoctorId(), request.getUcPatientId(), projectId);
        if (CollectionUtil.isEmpty(joinGroupInfos)) {
            log.info("处理有效病例判定不生成 医患未入组 不处理 request={}", request);
            return;
        }
        Map<Long, List<ActivityProjectPatientGroupSimpleVO>> joinGroupMap = joinGroupInfos.stream().collect(Collectors.groupingBy(ActivityProjectPatientGroupSimpleVO::getActivityGroupId));
        // 获取有效用药数据（含售后） 只查询线上数据
        List<String> allMatchSkuCodeList = configList.stream().filter(config -> activityGroupIds.contains(config.getActivityProjectOrgGroupId()))
                .map(ValidCaseSkuConfig::getSkuCode).distinct().collect(Collectors.toList());
        List<MedicationCyclePlan> validMedicationCyclePlans = fetchOnlineValidMedicationRecords(allMatchSkuCodeList, request.getUcDoctorId(), request.getUcPatientId());
        if (CollectionUtil.isEmpty(validMedicationCyclePlans)) {
            log.info("处理有效病例判定不生成 未查询到有效用药数据 不处理 request={}", request);
            return;
        }

        // 分批次处理
        // configList 按 activityProjectOrgGroupId 分组 得到 map, 其中key是 activityProjectOrgGroupId value 是 skuCodeList
        Map<Long, List<ValidCaseSkuConfig>> activityGroupSkuCodeMap = configList.stream().collect(Collectors.groupingBy(ValidCaseSkuConfig::getActivityProjectOrgGroupId));
        DoctorPatientValidCaseRecord toSaveRecord = null;
        for (Long activityProjectOrgGroupId : activityGroupIds) {
            // 判断加入的组是不是这个项目组
            List<ActivityProjectPatientGroupSimpleVO> joinGroups = joinGroupMap.get(activityProjectOrgGroupId);
            if (CollectionUtil.isEmpty(joinGroups)) {
                log.info("处理有效病例判定 医患未加入该药品组, 进行下一个组判断, activityProjectOrgGroupId={}, joinGroupIds={}, ucDoctorId={}, ucPatientId={}", activityProjectOrgGroupId, joinGroupMap.keySet(), request.getUcDoctorId(), request.getUcPatientId());
                continue;
            }

            log.info("处理有效病例判定 医患已加入该组, 开始判断用药数量是否满足, activityProjectOrgGroupId={}, joinGroupIds={}, ucDoctorId={}, ucPatientId={}", activityProjectOrgGroupId, joinGroupMap.keySet(), request.getUcDoctorId(), request.getUcPatientId());
            ActivityProjectPatientGroupSimpleVO minGroup = joinGroups.stream().min(Comparator.comparing(ActivityProjectPatientGroupSimpleVO::getBusinessJoinTime)).orElse(new ActivityProjectPatientGroupSimpleVO());
            List<ValidCaseSkuConfig> groupCaseSkuConfigs = activityGroupSkuCodeMap.get(activityProjectOrgGroupId);
            String groupName = groupCaseSkuConfigs.get(0).getGroupName();
            List<String> groupSkuCodeList = groupCaseSkuConfigs.stream().map(ValidCaseSkuConfig::getSkuCode).distinct().collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(groupSkuCodeList)) {
                List<MedicationCyclePlan> groupMedicationCycles = validMedicationCyclePlans.stream()
                        // 过滤出时间上在入组之后的药品
                        .filter(p -> p.getMedicationStartTime().after(minGroup.getBusinessJoinTime()))
                        // 过滤出包含skuCode的药品
                        .filter(medicationCyclePlan -> groupSkuCodeList.contains(medicationCyclePlan.getSkuCode())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(groupMedicationCycles)) {
                    // 计算总用药天数
                    BigDecimal totalCycles = calculateTotalCycles(groupMedicationCycles);
                    // 判断是否满足周期要求
                    if (totalCycles.compareTo(new BigDecimal(validCaseMinCycleDays)) < 0) {
                        log.info("处理有效病例判定  医患总用药天数不满足条件 进入下一组判断  用药天数 {} < 配置用药天数 {}, activityProjectOrgGroupId={} request={}", totalCycles, validCaseMinCycleDays, activityProjectOrgGroupId, request);
                        continue;
                    }
                    // 满足用药周期条件 生成数据
                    List<Long> projectPatientGroupIds = joinGroups.stream().map(ActivityProjectPatientGroupSimpleVO::getId).collect(Collectors.toList());
                    toSaveRecord = initToSaveRecord(request, activityProjectOrgGroupId, groupMedicationCycles, projectPatientGroupIds, projectId, totalCycles, groupName);
                }
            }
        }

        if (toSaveRecord == null) {
            log.info("处理有效病例判定结果-无, 没有生成有效病例数据");
            return;
        }
        this.save(toSaveRecord);
        log.info("处理有效病例判定结果-有, 开始保存有效病例 toSaveRecord={}", toSaveRecord);
    }

    private DoctorPatientValidCaseRecord initToSaveRecord(ValidCaseRecordGenerate request, Long activityProjectOrgGroupId,
                                                          List<MedicationCyclePlan> groupMedicationCycles, List<Long> projectPatientGroupIds,
                                                          Long projectId, BigDecimal totalCycles, String groupName) {
        DoctorPatientValidCaseRecord record = new DoctorPatientValidCaseRecord();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(request.getUcDoctorId());
        record.setDoctorId(doctorVO == null ? null : doctorVO.getId()).setUcDoctorId(request.getUcDoctorId()).setValidFlag(YesNoEnum.YES.getValue())
                .setUcPatientId(request.getUcPatientId()).setProjectId(projectId).setActivityGroupId(activityProjectOrgGroupId).setActivityGroupName(groupName)
                .setProjectPatientIds(projectPatientGroupIds.stream().map(String::valueOf).collect(Collectors.joining(StrUtil.COMMA)))
                .setMedicationCycleIds(groupMedicationCycles.stream().map(i -> i.getId().toString()).collect(Collectors.joining(StrUtil.COMMA)))
                .setBoundaryCycle(new BigDecimal(validCaseMinCycleDays)).setValidCaseBeforeDays(new BigDecimal(validCaseBeforeDays))
                .setContinuousMedicationCycle(totalCycles)
                .setDeterminationTime(new Date()).setRemarks("购买完成");
        return record;
    }

    private List<MedicationCyclePlan> fetchOnlineValidMedicationRecords(List<String> allMatchSkuCodeList, Long ucDoctorId, Long ucPatientId) {
        if (CollectionUtil.isEmpty(allMatchSkuCodeList)) {
            return new ArrayList<>();
        }
        Date validStartTime = getValidStartTime(new BigDecimal(validCaseBeforeDays));
        return medicationCyclePlanService.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
                .eq(MedicationCyclePlan::getUcDoctorId, ucDoctorId).eq(MedicationCyclePlan::getUcPatientId, ucPatientId)
                .in(MedicationCyclePlan::getSkuCode, allMatchSkuCodeList).eq(MedicationCyclePlan::getPrescriptionOnline, MedicationCyclePlan.ONLINE)
                // 注意需要查询有效的用药计划  即购买或签收的
                .eq(MedicationCyclePlan::getValidCaseCycleStatus, MedicationCyclePlan.STATUS_EFFECTIVE)
                .ge(MedicationCyclePlan::getMedicationStartTime, validStartTime));
    }

    private Date getValidStartTime(BigDecimal validCaseBeforeDays) {
        if (validCaseBeforeDays == null || validCaseBeforeDays.compareTo(BigDecimal.ZERO) < 0) {
            return new Date();
        }

        // 1. 将天数转换为毫秒
        BigDecimal millisecondsPerDay = BigDecimal.valueOf(24 * 60 * 60 * 1000);
        BigDecimal millisToSubtract = validCaseBeforeDays.multiply(millisecondsPerDay);

        // 2. 计算开始时间
        long currentMillis = System.currentTimeMillis();
        BigDecimal startMillis = BigDecimal.valueOf(currentMillis).subtract(millisToSubtract);

        // 3. 四舍五入后创建 Date 对象
        return new Date(startMillis.setScale(0, RoundingMode.HALF_UP).longValue());
    }

    private List<Long> joinProjectGroup(Long ucDoctorId, Long ucPatientId, Long projectId) {
        // 查询医患是否入项目组
        List<ActivityProjectPatientGroupSimpleVO> vos = joinProjectGroupInfo(ucDoctorId, ucPatientId, projectId);

        if (CollectionUtil.isNotEmpty(vos)) {
            List<Long> activityProjectPatientGroupIds = vos.stream().map(ActivityProjectPatientGroupSimpleVO::getId).collect(Collectors.toList());
            log.info("处理有效病例判定 查询患者入组信息：ucDoctorId={}, ucPatientId={}, projectId={}, activityProjectPatientGroupIds={}", ucDoctorId, ucPatientId, projectId, activityProjectPatientGroupIds);
            return activityProjectPatientGroupIds;
        }
        return Collections.emptyList();
    }

    private List<ActivityProjectPatientGroupSimpleVO> joinProjectGroupInfo(Long ucDoctorId, Long ucPatientId, Long projectId) {
        // 查询医患是否入项目组
        ActivityProjectPatientGroupQueryRequest request = new ActivityProjectPatientGroupQueryRequest();
        request.setProjectId(projectId).setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId);
        Result<List<ActivityProjectPatientGroupSimpleVO>> result = activityProjectPatientGroupFacade.getPatientGroupPost(request);
        if (result != null && CollectionUtils.isNotEmpty(result.getData())) {
            return result.getData();
        }
        return Collections.emptyList();
    }

    private boolean existValidCase(Long ucDoctorId, Long ucPatientId, Long projectId) {
        int count = this.count(Wrappers.<DoctorPatientValidCaseRecord>lambdaQuery()
                .eq(DoctorPatientValidCaseRecord::getUcDoctorId, ucDoctorId)
                .eq(DoctorPatientValidCaseRecord::getUcPatientId, ucPatientId)
                .eq(DoctorPatientValidCaseRecord::getProjectId, projectId)
                .eq(DoctorPatientValidCaseRecord::getValidFlag, YesNoEnum.YES.getValue()));
        return count > 0;
    }

    private BigDecimal calculateTotalCycles(List<MedicationCyclePlan> records) {
        // 计算总周期数 公式： singleCycleDays * skuNum * (1 - refundRate)  累加
        if (CollectionUtil.isEmpty( records)) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (MedicationCyclePlan record : records) {
            if (record == null) continue;
            BigDecimal itemValue = record.getSingleCycleDays()
                    .multiply(record.getSkuNum())
                    .multiply(BigDecimal.ONE.subtract(record.getRefundRate()));

            total = total.add(itemValue);
        }

        return total;
    }

    /**
     * 只查询心身临观项目的配置
     * @return
     */
    public List<ValidCaseSkuConfig> parseMindBodyValidCaseConfig() {
        if (StrUtil.isBlank(validCaseConfigJson)) {
            return Collections.emptyList();
        }
        try {
            List<ValidCaseSkuConfig> mindBodyValidCaseConfig = JSON.parseArray(validCaseConfigJson, ValidCaseSkuConfig.class).stream()
                    .filter(item -> item.getProjectId() != null && ActivityEnum.MIND_BODY.getId().equals(item.getProjectId()))
                    .collect(Collectors.toList());
            log.info("validCaseConfigJson ={}, 心身临观配置: {}", validCaseConfigJson, mindBodyValidCaseConfig);
            return mindBodyValidCaseConfig;
        } catch (Exception e) {
            log.error("解析 validCaseConfigJson 配置失败: {}", validCaseConfigJson, e);
            return Collections.emptyList();
        }
    }

    @Override
    public String initValidCaseRecord(List<ValidCaseSkuConfig> configList, List<MedicationCyclePlan> req, Integer updateFlag) {
        // 查询有效用药周期数据
//        Date effectDate = DateUtil.parse("2025-01-01");
//        List<MedicationCyclePlan> medicationCyclePlans = medicationCyclePlanService.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
//                .eq(MedicationCyclePlan::getValidCaseCycleStatus, MedicationCyclePlan.STATUS_EFFECTIVE).ge(MedicationCyclePlan::getMedicationStartTime, effectDate));

        List<MedicationCyclePlan> medicationCyclePlans = req.stream().filter(i -> i.getValidCaseCycleStatus() == MedicationCyclePlan.STATUS_EFFECTIVE).collect(Collectors.toList());

        // 查询所有当前存在的有效病例
        String result = "";
        Long projectId = configList.get(0).getProjectId();
        List<DoctorPatientValidCaseRecord> validCaseRecords = this.list(Wrappers.<DoctorPatientValidCaseRecord>lambdaQuery()
                .eq(DoctorPatientValidCaseRecord::getValidFlag, YesNoEnum.YES.getValue()));
        // 将 有效病例中的 ucDoctorId 和 ucPatientId 取出  组合唯一key 放到set中
        Set<String> existValidCaseRecordKeys = validCaseRecords.stream().map(validCaseRecord -> validCaseRecord.getUcDoctorId() + StrUtil.UNDERLINE + validCaseRecord.getUcPatientId()).collect(Collectors.toSet());
        // 过滤有效数据  已存在有效病例
        List<MedicationCyclePlan> effectPlans = medicationCyclePlans.stream().filter(i -> !existValidCaseRecordKeys.contains(i.getUcDoctorId() + StrUtil.UNDERLINE + i.getUcPatientId())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(effectPlans)) {
            result = "有效病例已全部生成, 不需要继续处理 结束";
            log.info(result);
            return result;
        }

        // 按医患分组  分批次处理判断
        Map<String, List<MedicationCyclePlan>> doctorPatientMap = effectPlans.stream().collect(Collectors.groupingBy(i -> i.getUcDoctorId() + StrUtil.UNDERLINE + i.getUcPatientId()));
        Map<String, List<ValidCaseSkuConfig>> skuCodeToGroupInfoMap = configList.stream().collect(Collectors.groupingBy(ValidCaseSkuConfig::getSkuCode));
//        Map<String, Long> skuCodeToGroupMap = configList.stream().collect(Collectors.toMap(ValidCaseSkuConfig::getSkuCode, ValidCaseSkuConfig::getActivityProjectOrgGroupId, (v1, v2) -> v1));
        Map<Long, String> groupIdToNameMap = configList.stream().collect(Collectors.toMap(ValidCaseSkuConfig::getActivityProjectOrgGroupId, ValidCaseSkuConfig::getGroupName, (v1, v2) -> v1));
        List<DoctorPatientValidCaseRecord> records = new ArrayList<>();
        for (String key : doctorPatientMap.keySet()) {
            List<MedicationCyclePlan> cyclePlans = doctorPatientMap.get(key);
            Long ucDoctorId = Long.valueOf(key.split(StrUtil.UNDERLINE)[0]);
            Long ucPatientId = Long.valueOf(key.split(StrUtil.UNDERLINE)[1]);

            // 查询是否入组
            List<ActivityProjectPatientGroupSimpleVO> joinGroupInfos = joinProjectGroupInfo(ucDoctorId, ucPatientId, projectId);
            if (CollectionUtil.isEmpty(joinGroupInfos)) {
                log.info("处理有效病例判定 患者未入组：ucDoctorId={}, ucPatientId={}, projectId={}", ucDoctorId, ucPatientId, projectId);
                continue;
            }

            // 将 cyclePlans 按 skuCode分组
            Map<Long, List<ActivityProjectPatientGroupSimpleVO>> joinGroupMap = joinGroupInfos.stream().collect(Collectors.groupingBy(ActivityProjectPatientGroupSimpleVO::getActivityGroupId));
            Map<Long, List<MedicationCyclePlan>> groupMap = new HashMap<>();
            for (MedicationCyclePlan cyclePlan : cyclePlans) {
//                Long groupId = skuCodeToGroupMap.get(cyclePlan.getSkuCode());
                List<ValidCaseSkuConfig> caseSkuConfigs = skuCodeToGroupInfoMap.get(cyclePlan.getSkuCode());
                if (CollectionUtil.isNotEmpty(caseSkuConfigs)) {
                    for (ValidCaseSkuConfig caseSkuConfig : caseSkuConfigs) {
                        Long groupId = caseSkuConfig.getActivityProjectOrgGroupId();
                        List<MedicationCyclePlan> cycles = groupMap.getOrDefault(groupId, new ArrayList<>());
                        cycles.add(cyclePlan);
                        groupMap.put(groupId, cycles);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(groupMap)) {
                for (Long groupId : groupMap.keySet()) {
                    // 加入了该药品组才继续下一步判断用药数量
                    List<ActivityProjectPatientGroupSimpleVO> groupSimpleVOS = joinGroupMap.get(groupId);
                    boolean success = doHandleSingleGroup(groupId, groupMap, records, ucDoctorId, ucPatientId, projectId, groupIdToNameMap, groupSimpleVOS);
                    if (success) {
                        // 成功了一个就不再处理了 直接结束
                        break;
                    }
                }
            }
        }

        if (CollectionUtil.isEmpty(records)) {
            result = "没有需要初始化生成的有效病例";
            log.info(result);
            return result;
        }
        List<Long> ucDoctorIds = records.stream().map(DoctorPatientValidCaseRecord::getUcDoctorId).distinct().collect(Collectors.toList());
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorUcIdList(ucDoctorIds);
        Map<Long, Long> ucDoctorIdToDoctorIdMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, DoctorVO::getId, (key1, key2) -> key1));
        records.forEach(record -> record.setDoctorId(ucDoctorIdToDoctorIdMap.getOrDefault(record.getUcDoctorId(), 0L)));
        if (updateFlag > 0) {
            this.saveBatch(records);
        }
        result = "成功生成有效病例数据 size=" + records.size();
        log.info(result);
        return result;
    }

    private boolean doHandleSingleGroup(Long groupId, Map<Long, List<MedicationCyclePlan>> groupMap, List<DoctorPatientValidCaseRecord> records,
                                     Long ucDoctorId, Long ucPatientId, Long projectId, Map<Long, String> groupIdToNameMap, List<ActivityProjectPatientGroupSimpleVO> joinGroupInfos) {
        if (CollectionUtil.isEmpty(joinGroupInfos) || CollectionUtil.isEmpty(groupMap) || CollectionUtil.isEmpty(groupMap.get(groupId))) {
            return false;
        }
        // 获取到了 一个医患  同一个药品组内的所有药品  校验是否有符合条件的用药周期
        ActivityProjectPatientGroupSimpleVO minGroup = joinGroupInfos.stream().min(Comparator.comparing(ActivityProjectPatientGroupSimpleVO::getBusinessJoinTime)).orElse(new ActivityProjectPatientGroupSimpleVO());
        List<MedicationCyclePlan> groupPlans = groupMap.get(groupId);
        // 校验用药周期是在入组之后的数据
        groupPlans = groupPlans.stream().filter(p -> p.getMedicationStartTime().after(minGroup.getBusinessJoinTime())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(groupPlans)) {
            return false;
        }

        List<MedicationCyclePlan> success = findValidMedicationGroups(groupPlans, new BigDecimal(validCaseBeforeDays), new BigDecimal(validCaseMinCycleDays));
        if (CollectionUtil.isNotEmpty(success)) {
            // 计算总用药天数
            BigDecimal totalCycles = calculateTotalCycles(success);
            // 判断是否满足周期要求
            if (totalCycles.compareTo(new BigDecimal(validCaseMinCycleDays)) >= 0) {
                // 取success中 startTime最大的一条记录 获取开始时间
                Date determinationTime = success.stream().max(Comparator.comparing(MedicationCyclePlan::getMedicationStartTime)).get().getMedicationStartTime();
                DoctorPatientValidCaseRecord record = new DoctorPatientValidCaseRecord();
                List<Long> projectPatientGroupIds = joinGroupInfos.stream().map(ActivityProjectPatientGroupSimpleVO::getId).collect(Collectors.toList());
                record.setUcDoctorId(ucDoctorId).setValidFlag(YesNoEnum.YES.getValue())
                        .setUcPatientId(ucPatientId).setProjectId(projectId).setActivityGroupId(groupId).setActivityGroupName(groupIdToNameMap.get(groupId))
                        .setProjectPatientIds(projectPatientGroupIds.stream().map(String::valueOf).collect(Collectors.joining(StrUtil.COMMA)))
                        .setMedicationCycleIds(success.stream().map(i -> i.getId().toString()).collect(Collectors.joining(StrUtil.COMMA)))
                        .setBoundaryCycle(new BigDecimal(validCaseMinCycleDays)).setValidCaseBeforeDays(new BigDecimal(validCaseBeforeDays))
                        .setContinuousMedicationCycle(totalCycles)
                        .setDeterminationTime(determinationTime).setRemarks("初始化数据");
                records.add(record);
                return true;
            } else {
                log.error("计算结果异常, successCycles={}", success);
            }
        }
        return false;
    }


    public List<MedicationCyclePlan> findValidMedicationGroups(List<MedicationCyclePlan> groupPlans, BigDecimal validCaseBeforeDays, BigDecimal validCaseMinCycleDays) {

        // 处理空输入
        if (CollectionUtil.isEmpty(groupPlans)) {
            return Collections.emptyList();
        }

        // 按用药开始时间排序
        groupPlans.sort(Comparator.comparing(MedicationCyclePlan::getMedicationStartTime).reversed());

        List<MedicationCyclePlan> result = new ArrayList<>();
        Queue<MedicationCyclePlan> currentWindow = new LinkedList<>();
        BigDecimal currentSum = BigDecimal.ZERO;
        Date windowStartDate = null;

        for (MedicationCyclePlan plan : groupPlans) {
            // 计算当前记录的用药周期
            BigDecimal cycleValue = calculateCycleValue(plan);
            if (cycleValue.compareTo(BigDecimal.ZERO) <= 0) {
                // 跳过无效记录
                continue;
            }

            if (windowStartDate == null) {
                // 初始化窗口
                windowStartDate = plan.getMedicationStartTime();
                currentWindow.add(plan);
                currentSum = currentSum.add(cycleValue);
            } else {
                // 检查当前记录是否在当前21天窗口内
                while (isOutsideWindow(windowStartDate, plan.getMedicationStartTime(), validCaseBeforeDays)) {
                    // 如果超出窗口，移除最早的记录
                    MedicationCyclePlan removed = currentWindow.poll();
                    BigDecimal removedValue = calculateCycleValue(removed);
                    currentSum = currentSum.subtract(removedValue);

                    // 更新窗口起始时间为队列中新的最早记录
                    if (!currentWindow.isEmpty()) {
                        windowStartDate = currentWindow.peek().getMedicationStartTime();
                    } else {
                        windowStartDate = plan.getMedicationStartTime();
                    }
                }

                // 添加新记录
                currentWindow.add(plan);
                currentSum = currentSum.add(cycleValue);
            }

            // 检查当前窗口是否满足条件
            if (currentSum.compareTo(validCaseMinCycleDays) >= 0) {
                return  new ArrayList<>(currentWindow);
            }
        }

        return result;
    }

    // 计算单个记录的用药周期值
    private BigDecimal calculateCycleValue(MedicationCyclePlan plan) {
        if (plan == null || plan.getSingleCycleDays() == null ||
                plan.getSkuNum() == null || plan.getRefundRate() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal oneMinusRefund = BigDecimal.ONE.subtract(plan.getRefundRate());
        return plan.getSingleCycleDays()
                .multiply(plan.getSkuNum())
                .multiply(oneMinusRefund)
                .setScale(2, RoundingMode.HALF_UP); // 保留两位小数
    }

    // 检查两个日期是否在指定天数内（包含21天边界）
    private boolean isOutsideWindow(Date startDate, Date endDate, BigDecimal validCaseBeforeDays) {
        if (startDate == null || endDate == null) return true;

        long millisPerDay = 24L * 60 * 60 * 1000;
        long maxMillis = validCaseBeforeDays.multiply(BigDecimal.valueOf(millisPerDay)).longValue();

        long difference = Math.abs(endDate.getTime() - startDate.getTime());
        return difference > maxMillis;
    }

    // 辅助方法：格式化日期输出（用于调试）
    private String formatDate(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

}