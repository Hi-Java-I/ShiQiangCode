package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.OperatorContentConstant;
import com.drstrong.health.assistant.dao.WorkOrderQualityProofMapper;
import com.drstrong.health.assistant.dto.WorkOrderQualityProofContentDTO;
import com.drstrong.health.assistant.entity.WorkOrderQualityProof;
import com.drstrong.health.assistant.entity.WorkOrderQualityProofLog;
import com.drstrong.health.assistant.enums.SubWorkOrderEventTypeEnum;
import com.drstrong.health.assistant.feign.pro.EventTraceFeignPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.model.response.WorkOrderQualityInspectionResponse;
import com.drstrong.health.assistant.model.response.WorkOrderQualityProofResponse;
import com.drstrong.health.assistant.model.response.WorkOrderQualityProofVO;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQualityInspectionResponse;
import com.drstrong.health.assistant.remote.UserRemotePlus;
import com.drstrong.health.assistant.service.WorkOrderQualityProofLogService;
import com.drstrong.health.assistant.service.WorkOrderQualityProofService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.enums.WorkOrderInspectionEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.UploadQualityProofRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.SubWorkOrderTraceEventContent;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Author Zan
 * @Create 2024/11/18 10:35
 * @ClassName: WorkOrderQualityProofServiceImpl
 * @Description : 工单质检凭证 impl
 */
@Service
@Slf4j
public class WorkOrderQualityProofServiceImpl extends ServiceImpl<WorkOrderQualityProofMapper, WorkOrderQualityProof> implements WorkOrderQualityProofService {

    @Resource
    private WorkOrderQualityProofMapper workOrderQualityProofMapper;

    @Resource
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private WorkOrderQualityProofLogService workOrderQualityProofLogService;

    @Resource
    private UserRemotePlus userRemotePlus;

    /**
     * 要做一下3s的防重处理，由于按钮常亮，当子待办还未处理完成，页面未跳转消失，按钮可以重复点击，导致重复上传凭证
     * @param request
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean uploadQualityProof(UploadQualityProofRequest request) {
        log.info("上传工单质检凭证, request:{}", request);
        Boolean flag = Boolean.FALSE;
        if (Objects.isNull(request)
                || (Objects.isNull(request.getWorkOrderId())
                || Objects.isNull(request.getAdSubTaskId())
                || Objects.isNull(request.getBehavior()))) {
            log.error("上传工单质检凭证错误，传参为null, request:{}", request);
            return flag;
        }
        // 防重处理 - 使用 Redis 设置 3 秒过期时间
        String redisKey = String.format("DOCTORASSISTANT:PROOF:uploadQualityProof:%s_%s_%s_%s",
                request.getWorkOrderId(),
                request.getAdSubTaskId(),
                request.getBehavior(),
                UserUtil.getUserId());
        // value任意值，只是为了防重
        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(redisKey, "LOCKED", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(isSet)) {
            log.warn("上传工单质检凭证重复提交, request:{}", request);
            throw new BusinessException("上传工单质检凭证不得重复提交"); // 如果 Redis key 已存在，报错
        }
        try {
            // 先通过workOrderId和adSubTaskId进行查询，看是否有值
            LambdaQueryWrapper<WorkOrderQualityProof> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(WorkOrderQualityProof::getRelationWorkOrderId, request.getWorkOrderId());
            wrapper.eq(WorkOrderQualityProof::getRelationBusinessId, request.getAdSubTaskId());
            wrapper.eq(WorkOrderQualityProof::getBehavior, request.getBehavior());
            wrapper.eq(WorkOrderQualityProof::getOperatorId, UserUtil.getUserId());
            wrapper.eq(WorkOrderQualityProof::getOperatorRole, UserUtil.getRole());
            WorkOrderQualityProof workOrderQualityProof = this.getOne(wrapper);
            log.info("查询老的工单质检凭证 result:{}", workOrderQualityProof);
            if (ObjectUtil.isNotNull(workOrderQualityProof)) {
                // 找到了原先的记录，修改其状态，然后新增
                this.removeById(workOrderQualityProof.getId());
            }
            // 然后新增
            workOrderQualityProof = new WorkOrderQualityProof();
            workOrderQualityProof.setProofUrls(request.getProofUrls());
            workOrderQualityProof.setRelationWorkOrderId(request.getWorkOrderId());
            workOrderQualityProof.setRelationBusinessId(request.getAdSubTaskId());
            workOrderQualityProof.setRemark(request.getRemark());
            workOrderQualityProof.setBehavior(request.getBehavior());
            workOrderQualityProof.setOperatorId(UserUtil.getUserId());
            workOrderQualityProof.setOperatorRole(UserUtil.getRole());
            log.info("保存/更新新的工单质检凭证 result:{}", workOrderQualityProof);
            flag = this.save(workOrderQualityProof);
        } catch (Exception e) {
            log.error("e:{}", JSON.toJSONString(e));
            throw new BusinessException(e);
        }
        return flag;
    }

    @Override
    public WorkOrderQualityProof getQualityProof(Long workOrderId, Long adSubTaskId, Integer behavior) {
        if (Objects.isNull(workOrderId) || Objects.isNull(adSubTaskId)) {
            log.error("查询质检凭证 getQualityProof error, workOrderId: {}, adSubTaskId: {}, behavior:{}", workOrderId, adSubTaskId, behavior);
            return null;
        }
        WorkOrderQualityProof workOrderQualityProof = workOrderQualityProofMapper.getQualityProofByIds(workOrderId, adSubTaskId, behavior, UserUtil.getUserId(), UserUtil.getRole());
        if (Objects.isNull(workOrderQualityProof) || Objects.isNull(workOrderQualityProof.getProofUrls())) {
            log.info("查询质检凭证 getQualityProof error, workOrderId: {}, adSubTaskId: {}, behavior:{}", workOrderId, adSubTaskId, behavior);
            return workOrderQualityProof;
        }
        log.info("查询质检凭证 getQualityProof result:{}", workOrderQualityProof);
        return workOrderQualityProof;
    }

    @Override
    public List<WorkOrderQualityInspectionResponse> queryQualityInspectionProof(Long workOrderId, Long adSubTaskId) {
        log.info("查询工单质检queryQualityInspectionProof, workOrderId: {}, adSubTaskId: {}", workOrderId, adSubTaskId);
        Ensure.that(adSubTaskId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        // 父工单可以为null
        List<WorkOrderQualityInspectionResponse> list = new ArrayList<>();
        BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
        request.setBusinessId(String.valueOf(adSubTaskId));
        request.setEventCategory(EventCategoryEnum.SUB_WORK_ORDER.getCategory());
        // 行为的话只有手动完成有
        request.setEventType(SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_COMPLETE_EVENT.getCode());
        if (Objects.nonNull(workOrderId)) {
            request.setCorrelationId(String.valueOf(workOrderId));
        }
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(request);
        if (Objects.isNull(businessEventRecordList)) {
            log.info("查询子工单埋点数据为空，无质检结果数据error，request:{}", request);
            return list;
        }
        businessEventRecordList.forEach(businessEventRecord -> {
            WorkOrderQualityInspectionResponse response = new WorkOrderQualityInspectionResponse();
            // 解析JSON
            SubWorkOrderTraceEventContent subWorkOrderTraceEventContent = JSON.parseObject(businessEventRecord.getEventContent(), SubWorkOrderTraceEventContent.class);
            // 去查找质检结果数据
            WorkOrderSubTaskQualityInspectionResponse subTaskQualityInspection = subWorkOrderTraceEventContent.getSubTaskQualityInspection();
            WorkOrderQualityProofResponse workOrderQualityProofResponse = new WorkOrderQualityProofResponse();
            WorkOrderQualityProofVO workOrderQualityProofVO = subTaskQualityInspection.getWorkOrderQualityProofVO();
            BeanUtil.copyProperties(workOrderQualityProofVO, workOrderQualityProofResponse);
            // 还需要去查找审核状态(这个是实时的，对于)
            if (ObjectUtil.isNotNull(workOrderQualityProofResponse)) {
                WorkOrderQualityProof realWorkOrderQualityProof = this.getById(workOrderQualityProofVO.getId());
                if (ObjectUtil.isNotNull(realWorkOrderQualityProof)) {
                    workOrderQualityProofResponse.setExamineId(realWorkOrderQualityProof.getExamineId());
                    workOrderQualityProofResponse.setExamineTime(realWorkOrderQualityProof.getExamineTime());
                    workOrderQualityProofResponse.setExamineStatus(realWorkOrderQualityProof.getExamineStatus());
                }
            }
            response.setWorkOrderQualityProof(workOrderQualityProofResponse);
            response.setHasJobRequirement(subTaskQualityInspection.getHasNeedMedicalRecords());
            response.setDealDetail(WorkOrderInspectionEnum.getByValue(Integer.valueOf(businessEventRecord.getRemarks())).getDetail());
            List<QualityInspectionRequireVO> requireList = subTaskQualityInspection.getRequireList();
            List<QualityInspectionRequireVO> supplementRequirementList = subTaskQualityInspection.getSupplementRequirementList();
            if (CollectionUtil.isNotEmpty(requireList)) {
                List<String> traceOrReachRule = new ArrayList<>();
                requireList.forEach(inspectionRequireVO -> {
                    String calculateRuleDetail = inspectionRequireVO.getCalculateRuleDetail();
                    // 获取这个字符串（格式：虚拟电话触达 %s 次 -> 虚拟电话触达 %s/%s 次）
                    if (calculateRuleDetail.contains("%s")) {
                        calculateRuleDetail = calculateRuleDetail.replace("%s 次", "%s/%s");
                    }
                    calculateRuleDetail = String.format(calculateRuleDetail, inspectionRequireVO.getCalculateFinishCount() > inspectionRequireVO.getCalculateRuleCount() ? inspectionRequireVO.getCalculateRuleCount() : inspectionRequireVO.getCalculateFinishCount(), inspectionRequireVO.getCalculateRuleCount());
                    traceOrReachRule.add(calculateRuleDetail);
                });
                response.setTraceOrReachRule(traceOrReachRule);
            }
            // 专门对于额外要求来说
            if (CollectionUtil.isNotEmpty(supplementRequirementList)) {
                List<String> traceOrReachsupplement = new ArrayList<>();
                supplementRequirementList.forEach(inspectionRequireVO -> {
                    String calculateRuleDetail = inspectionRequireVO.getCalculateRuleDetail();
                    if (calculateRuleDetail.contains("%s")) {
                        calculateRuleDetail = calculateRuleDetail.replace("%s 次", "%s/%s");
                    }
                    calculateRuleDetail = String.format(calculateRuleDetail, inspectionRequireVO.getCalculateFinishCount() > inspectionRequireVO.getCalculateRuleCount() ? inspectionRequireVO.getCalculateRuleCount() : inspectionRequireVO.getCalculateFinishCount(), inspectionRequireVO.getCalculateRuleCount());
                    traceOrReachsupplement.add(calculateRuleDetail);
                });
                response.setSupplementExplanation(traceOrReachsupplement);
            }
            list.add(response);
        });
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveQualityInspectionProof(Long proofId, Integer examineStatus) {
        if ((Objects.isNull(proofId) || Objects.isNull(examineStatus))
                || (ObjectUtil.notEqual(examineStatus, 1) && ObjectUtil.notEqual(examineStatus, 2))) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        // 通过ID去找到对应的凭证记录，直接去查就可以了，因为埋点埋的就是这个人最新的凭证，因此只要这个人没有再次对这个子待办进行处理那就不会逻辑删除那条记录
        WorkOrderQualityProof workOrderQualityProof = this.getById(proofId);
        // 去保存审核人，审核时间，审核状态
        if (Objects.isNull(workOrderQualityProof)) {
            log.error("查询凭证记录error，proofId:{}", proofId);
            return;
        }
        workOrderQualityProof.setExamineId(UserUtil.getUserId());
        workOrderQualityProof.setExamineTime(new Date());
        workOrderQualityProof.setExamineStatus(examineStatus);
        log.info("更新凭证记录 workOrderQualityProof:{}", workOrderQualityProof);
        this.updateById(workOrderQualityProof);

        // 审核完之后记录一下日志
        SimpleUcUserVO simpleUcUserVO = userRemotePlus.getUcUserInfoById(UserUtil.getUserId());
        WorkOrderQualityProofLog workOrderQualityProofLog = new WorkOrderQualityProofLog();
        workOrderQualityProofLog.setQualityProofId(workOrderQualityProof.getId());
        workOrderQualityProofLog.setExamineStatus(examineStatus);
        workOrderQualityProofLog.setExamineContent(
                String.format(OperatorContentConstant.QUALITY_PROOF_LOG, simpleUcUserVO.getRealName(), workOrderQualityProof.getId(), examineStatus == 1 ? "通过" : examineStatus == 2 ? "不通过" : "未知"));
        workOrderQualityProofLog.setOperatorId(UserUtil.getUserId());
        workOrderQualityProofLog.setOperatorRole(UserUtil.getRole());
        workOrderQualityProofLogService.save(workOrderQualityProofLog);
        log.info("保存审核凭证日志 workOrderQualityProofLog:{}", workOrderQualityProofLog);
    }
}
