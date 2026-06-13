package com.drstrong.health.assistant.strategy.ai.workOrder.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.bo.WorkOrderInfoBO;
import com.drstrong.health.assistant.constants.OperatorConstant;
import com.drstrong.health.assistant.constants.OperatorContentConstant;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.enums.SubTaskStatusEnum;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.service.IAdSubTaskRecordService;
import com.drstrong.health.assistant.service.IDoctorListService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.assistant.strategy.subTask.BdCureReserveOrderStrategy;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.AdSubTaskRecordBusinessTypeEnum;
import com.drstrong.health.common.enums.AdSubTaskRecordConditionStatusEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author Dmg
 */

@Slf4j
@Component("followupReminder_issuance_workOrder")
public class AiFollowupReminderWorkOrderImpl implements IAiWorkOrderStrategy {

    @Value("${new.followup.reminder.day:1}")
    private Integer newFollowupReminderDay;
    @Resource
    private CureFeignPlus cureFeignPlus;
    @Resource
    private IDoctorListService doctorListService;
    @Resource
    private IWorkOrderService workOrderService;
    @Resource
    private IAdSubTaskRecordService adSubTaskRecordService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    BdCureReserveOrderStrategy bdCureReserveOrderStrategy;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
        log.info("AI工单创建-开始处理，请求参数：{}", JSON.toJSONString(req));
        if (Objects.isNull(req) || Objects.isNull(req.getUcPatientId()) || Objects.isNull(req.getUcDoctorId())) {
            log.warn("AI工单创建-请求参数不完整");
            return Collections.emptySet();
        }
        Long ucDoctorId = req.getUcDoctorId();
        Long ucPatientId = req.getUcPatientId();
        LocalDate localDate = LocalDate.now().plusDays(newFollowupReminderDay);
        // 根据日期，医患id查询待就诊复诊预约单
        List<CureReserveWorkOrderDTO> cureListResult = cureFeignPlus.getToConsultCureReservesByDoctorPatientAndDate(localDate, ucDoctorId, ucPatientId);
        log.info("生成健管工单-接口入参patientId：{}，接口入参doctorId：{}，获取预约单返参cureListResult：{}，", JSON.toJSONString(ucPatientId), JSON.toJSONString(ucDoctorId), JSON.toJSONString(CollectionUtil.isNotEmpty(cureListResult) ? cureListResult.stream().map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList()) : null));
        if (CollectionUtils.isEmpty(cureListResult)) {
            log.info("根据医患id和日期查询待就诊预约单不存在");
            return new HashSet<>();
        }
        //过滤黑名单医生
        List<CureReserveWorkOrderDTO> filterBlackCureList = filterBlackDoctor(cureListResult);
        //处理工单
        return dealDaWorkOrder(filterBlackCureList, ucDoctorId, req.getChatSummaryId(), req.getIsComplaint());
    }

    private Set<Long> dealDaWorkOrder(List<CureReserveWorkOrderDTO> filterBlackCureList, Long ucDoctorId,String chatSummaryId, Integer isComplaint) {
        //预约单根据医生分组
        Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = filterBlackCureList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
        //doctorsID只有一个
        List<Long> doctorIdList = new ArrayList<>(ucDoctorIdMap.keySet());
        //组装工单信息
        List<WorkOrderInfoBO> workOrderInfoBos = workOrderService.getWorkOrderInfoBO(filterBlackCureList, doctorIdList, ucDoctorIdMap,chatSummaryId, isComplaint);
        log.info("生成工单列表-工单数量：{}", workOrderInfoBos == null ? 0 : workOrderInfoBos.size());
        Map<Long, String> ucDoctorWorkIdMap = new ConcurrentHashMap<>();
        //保存工单
        workOrderService.callSaveWorkOrder(workOrderInfoBos, ucDoctorWorkIdMap);
        String workOrderId = ucDoctorWorkIdMap.get(filterBlackCureList.get(0).getUcDoctorId());
        //处理子待办
        dealSubRecord(filterBlackCureList, ucDoctorId, workOrderId);
        //处理返回值workOrderId;
        Set<Long> result = new HashSet<>();
        result.add(Long.parseLong(workOrderId));
        return result;

    }

    private void dealSubRecord(List<CureReserveWorkOrderDTO> filterBlackCureList, Long ucDoctorId, String workOrderId) {
        CureReserveWorkOrderDTO cureReserveWorkOrderDTO = filterBlackCureList.stream().filter(i -> i.getUcDoctorId().equals(ucDoctorId)).findFirst().orElse(null);
        if (Objects.isNull(cureReserveWorkOrderDTO)) {
            return;
        }
        //构造父待办的参数
        AdSubTaskRecord parentSubTaskRecord = buildDaParentSubRecord(cureReserveWorkOrderDTO, workOrderId);
        //保存父待办
        adSubTaskRecordService.save(parentSubTaskRecord);

        // 查询缓存 看是否存在当天同一个医生已知晓待办 并处理该逻辑
        setDoctorConfirmAware(parentSubTaskRecord.getId());

        //构建子待办的参数
        AdSubTaskRecord SonSubTaskRecord = buildDaSubRecord(cureReserveWorkOrderDTO, workOrderId, parentSubTaskRecord.getId());
        //保存子待办
        adSubTaskRecordService.save(SonSubTaskRecord);

    }

    private void setDoctorConfirmAware(Long adSubTaskRecordId) {
        try {
            AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getById(adSubTaskRecordId);
            log.info("【处理医生确认已知晓或未触达】 生成复诊提醒工单时 查询是否有缓存 处理该逻辑 adSubTaskRecord={}, adSubTaskRecordId={}", adSubTaskRecord.getId(), adSubTaskRecordId);
            String doctorConfirmSynKey = RedisKeyGenerator.genSubTaskDoctorConfirmSynKey(adSubTaskRecord.getBusinessId(), DateUtil.format(adSubTaskRecord.getCreatedAt(), "yyyyMMdd"));
            if (redisTemplate.hasKey(doctorConfirmSynKey) == Boolean.TRUE) {
                String value = redisTemplate.opsForValue().get(doctorConfirmSynKey);
                if (StrUtil.isNotEmpty(value)) {
                    log.info("【处理医生确认已知晓或未触达】 查询到有缓存, 直接处理成医生已知晓 doctorConfirmSynKey={} value={}", doctorConfirmSynKey, value);
                    SubTaskUpdateRequest subTaskUpdateRequest = JSON.parseObject(value, SubTaskUpdateRequest.class);
                    if (subTaskUpdateRequest == null) {
                        log.error("【处理医生确认已知晓或未触达】 缓存解析失败 doctorConfirmSynKey={} value={}", doctorConfirmSynKey, value);
                        return;
                    }
                    subTaskUpdateRequest.setRemarks("生成复诊提醒工单子待办时 同步医生已知晓 originalTaskId=" + subTaskUpdateRequest.getTaskId());
                    subTaskUpdateRequest.setTaskId(adSubTaskRecord.getId());
                    subTaskUpdateRequest.setWorkOrderId(adSubTaskRecord.getWorkOrderId());
                    try {
                        if (OperatorConstant.CONFIRM_AWARENESS == subTaskUpdateRequest.getOperatorEnum()) {
                            bdCureReserveOrderStrategy.updateSubTaskStatus(subTaskUpdateRequest, OperatorConstant.CONFIRM_AWARENESS, SubTaskStatusEnum.FINISHED_STR.getCode(),
                                    String.format(OperatorContentConstant.CONFIRM_AWARENESS_FROM, subTaskUpdateRequest.getOperationTime(), subTaskUpdateRequest.getOperatorName()), StrUtil.EMPTY, false, false);
                            log.info("【处理医生确认已知晓或未触达】 触发医生已知晓 adSubTaskRecordId={}, toConfirmTaskId={} 完成, syncRequest={}", adSubTaskRecord.getId(), adSubTaskRecord.getId(), subTaskUpdateRequest);
                        }
                        if (OperatorConstant.CONFIRM_UNCONTACT == subTaskUpdateRequest.getOperatorEnum()) {
                            String content = String.format(OperatorContentConstant.CONFIRM_UNCONTACT_BD_JG_FROM, subTaskUpdateRequest.getOperationTime(), subTaskUpdateRequest.getOperatorName(), AccountTypeEnum.DOCTOR.getDescription());
                            bdCureReserveOrderStrategy.updateSubTaskStatus(subTaskUpdateRequest, OperatorConstant.CONFIRM_UNCONTACT, SubTaskStatusEnum.FINISHED_STR.getCode(), content
                                    , StrUtil.EMPTY, false, false);
                            log.info("【处理医生确认已知晓或未触达】 触发医生未触达 adSubTaskRecordId={}, toConfirmTaskId={} 完成, syncRequest={}", adSubTaskRecord.getId(), adSubTaskRecord.getId(), subTaskUpdateRequest);
                        }
                    } catch (Exception e) {
                        log.error("【处理医生确认已知晓或未触达】 触发医生已知晓处理失败 adSubTaskRecordId={}, syncRequest={}", adSubTaskRecord.getId(), subTaskUpdateRequest, e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("【处理医生确认已知晓或未触达】 获取缓存处理医生已知晓异常", e);
        }
    }

    private AdSubTaskRecord buildDaSubRecord(CureReserveWorkOrderDTO workOrderInfo, String workId, Long parentTaskId) {
        AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
        adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
        adSubTaskRecord.setBusinessId(String.valueOf(workOrderInfo.getCureReserveId()));
        adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
        adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
        adSubTaskRecord.setParentTaskId(parentTaskId);
        //存放患者ucUserId
        adSubTaskRecord.setRemarks(String.valueOf(workOrderInfo.getUcPatientId()));
        return adSubTaskRecord;
    }

    private AdSubTaskRecord buildDaParentSubRecord(CureReserveWorkOrderDTO workOrderInfo, String workId) {
        AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
        adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
        adSubTaskRecord.setBusinessId(workOrderInfo.getUcDoctorId().toString());
        adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
        adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
        List<CureReserveWorkOrderDTO> cureList = new ArrayList<>(Arrays.asList(workOrderInfo));
        workOrderService.callBuildExtraPatent(cureList, adSubTaskRecord);
        return adSubTaskRecord;
    }

    /**
     * 过滤黑名单医生
     */
    private List<CureReserveWorkOrderDTO> filterBlackDoctor(List<CureReserveWorkOrderDTO> filterList) {
        if (CollectionUtils.isEmpty(filterList)) {
            return new ArrayList<>();
        }
        //获取黑名单
        List<Long> blackList = doctorListService.getBlackList();
        log.info("生成健管工单-获取黑名单：{}", JSON.toJSONString(blackList));
        if (CollectionUtils.isEmpty(blackList)) {
            return filterList;
        }
        //过滤黑名单doctorId
        return filterList.stream().filter(cure -> !blackList.contains(cure.getDoctorId())).collect(Collectors.toList());
    }
}





