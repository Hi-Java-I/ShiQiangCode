package com.drstrong.health.assistant.job;

import cn.hutool.core.date.DateUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderLogRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.assistant.enums.StatusEnum;
import com.drstrong.health.assistant.enums.WorkOrderBusinessTypeMapEnum;
import com.drstrong.health.assistant.enums.WorkOrderStatusMapEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.model.response.WorkOrderCardMapVO;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.mq.BaseMessage;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zws
 * 工单相关定时任务
 */
@Slf4j
public class WorkerOrderJob {

    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @XxlJob("startWorkerOrderStatusChangeJob")
    public ReturnT<String> startWorkerOrderStatusChangeJob(Integer param) {
        XxlJobHelper.log("xxl-job, startWorkerOrderStatusChangeJob start.");
        log.info("param:{}", param);
        XxlJobHelper.log("param:{}", param);
        this.deal(param);
        XxlJobHelper.log("xxl-job, startWorkerOrderStatusChangeJob end.");
        return ReturnT.SUCCESS;
    }

    private void deal(Integer param) {
        //查询中台数据
        Date endTime = DateUtil.beginOfMinute(new Date());
        Date startTime = DateUtil.offsetMinute(endTime, -param);
        Result<List<WorkOrderLogRespDto>> result = workOrderCenterFeignClient.queryProcessList(DateUtil.formatDateTime(startTime), DateUtil.formatDateTime(endTime));
        XxlJobHelper.log("中台返回结果：{}", result);
        log.info("中台返回结果:{}", result);
        if (Boolean.FALSE.equals(result.getSuccess()) || result.getData() == null) {
            return;
        }

        //中台数据处理
        List<WorkOrderLogRespDto> resultList = result.getData();
        List<WorkOrderCardMapVO> workOrderCardMapVOList = this.dealData(resultList);

        //工单日志mq
        workOrderCardMapVOList.forEach(this::pushWorkOrderLog);
    }

    /**
     * 转化为卡片需要的类
     */
    private List<WorkOrderCardMapVO> dealData(List<WorkOrderLogRespDto> resultList) {
        List<Integer> statusList = Arrays.stream(WorkOrderStatusMapEnum.values())
                .map(WorkOrderStatusMapEnum::getCode)
                .filter(code -> WorkOrderStatusMapEnum.PENDING_STR.getCode().equals(code)).collect(Collectors.toList());
        //目前产品需求为日志每个工单只展示一个，故创建工单时新增日志
        return resultList.stream().filter(x -> Objects.nonNull(x.getBusinessType()) && statusList.contains(x.getProcessState()))
                .map(this::buildWorkOrderVoByWorkOrderLogRespDto)
                .collect(Collectors.toList());
    }

    /**
     * 工单日志存储
     */
    public void pushWorkOrderLog(WorkOrderCardMapVO workOrderCardMapVO) {
        log.info("工单日志日志:{}", workOrderCardMapVO);

        WorkOrderBusinessTypeMapEnum workOrderBusinessTypeMapEnum = WorkOrderBusinessTypeMapEnum.getByCode(workOrderCardMapVO.getWorkOrderType());
        WorkOrderStatusMapEnum workOrderStatusMapEnum = WorkOrderStatusMapEnum.getByCode(workOrderCardMapVO);
        if (Objects.isNull(workOrderBusinessTypeMapEnum) || Objects.isNull(workOrderStatusMapEnum)) {
            log.info("未知工单业务类型，工单日志记录失败:{}", workOrderCardMapVO);
            return;
        }

        //存储操作日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(workOrderCardMapVO.getUcDoctorId())
                .logType(workOrderBusinessTypeMapEnum.getRelation().getLogType())
                .operationType(workOrderStatusMapEnum.getRelation().getActionType())
                .snapshot(JSON.toJSONString(workOrderCardMapVO)).build();

        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(workOrderCardMapVO.getWorkOrderId().toString())
                .objectId(workOrderCardMapVO.getUcPatientId().toString())
                .createdById("-1")
                .createdBy("admin")
                .createdAt(Date.from(workOrderCardMapVO.getCreateDate().atZone(ZoneId.systemDefault()).toInstant()))
                .uploaderType(-1)
                .contentMaps(parseObject)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("工单，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    /**
     * 转化为卡片需要的类
     */
    private WorkOrderCardMapVO buildWorkOrderVoByWorkOrderLogRespDto(WorkOrderLogRespDto workOrderLogRespDto) {
        WorkOrderCardMapVO vo = new WorkOrderCardMapVO();
        vo.setWorkOrderId(workOrderLogRespDto.getId());
        vo.setWorkOrderType(workOrderLogRespDto.getBusinessType());
        vo.setWorkOrderTypeStr(this.getWorkOrderBusinessTypeByValue(workOrderLogRespDto.getBusinessType()));
        vo.setCreateDate(workOrderLogRespDto.getCreatedOn());
        vo.setStatusUpdateDate(workOrderLogRespDto.getCreatedOn());
        vo.setWorkOrderStatus(workOrderLogRespDto.getProcessState());
        vo.setTimeOutDate(workOrderLogRespDto.getTimeoutTime());
        vo.setPatientName(workOrderLogRespDto.getUcPatientName());
        vo.setUcPatientId(workOrderLogRespDto.getUcPatientId());
        vo.setPatientId(workOrderLogRespDto.getPatientId());
        vo.setDoctorName(workOrderLogRespDto.getUcDoctorName());
        vo.setUcDoctorId(workOrderLogRespDto.getUcDoctorId());
        vo.setDoctorId(workOrderLogRespDto.getDoctorId());
        vo.setWorkOrderShowStr(workOrderLogRespDto.getProcessTitle());

        //处理工单状态
        this.dealWorkOrderStatus(vo, workOrderLogRespDto);
        return vo;
    }

    /**
     * 查找工单业务类型枚举
     */
    private String getWorkOrderBusinessTypeByValue(Integer value) {
        return Arrays.stream(WorkOrderBusinessType.values()).filter(x -> x.getCode().equals(value))
                .findFirst().map(WorkOrderBusinessType::getName).orElse(null);
    }

    /**
     * 查找工单业务类型枚举
     */
    private void dealWorkOrderStatus(WorkOrderCardMapVO workOrderCardMapVO, WorkOrderLogRespDto workOrderLogRespDto) {
        switch (workOrderCardMapVO.getWorkOrderStatus()) {
            case WorkOrderConstant.PENDING:
                this.dealPendingAndDoingDate(workOrderCardMapVO);
                workOrderCardMapVO.setWorkOrderStatusStr(WorkOrderConstant.PENDING_STR);
                break;
            case WorkOrderConstant.DOING:
                this.dealPendingAndDoingDate(workOrderCardMapVO);
                workOrderCardMapVO.setWorkOrderStatusStr(WorkOrderConstant.DOING_STR);
                break;
            case WorkOrderConstant.FINISHED:
                this.dealFinishDate(workOrderCardMapVO);
                workOrderCardMapVO.setWorkOrderStatusStr(WorkOrderConstant.FINISHED_STR);
                break;
            case WorkOrderConstant.INVALID:
                this.dealInvalidDate(workOrderCardMapVO);
                workOrderCardMapVO.setWorkOrderStatusStr(WorkOrderConstant.INVALID_STR);
                break;
            default:
                break;
        }
        Integer subState = Optional.ofNullable(workOrderLogRespDto.getSubState())
                .map(x -> JSON.parseObject(x, new TypeReference<Map<String, Integer>>() {
                })).map(x -> x.get("secondState")).orElse(0);
        if (Objects.equals(StatusEnum.TRANSFER.getCode(), subState)) {
            workOrderCardMapVO.setWorkOrderStatus(workOrderCardMapVO.getWorkOrderStatus() + subState);
            workOrderCardMapVO.setWorkOrderStatusStr(StatusEnum.INVALID.getMessage());
        }
    }


    private void dealPendingAndDoingDate(WorkOrderCardMapVO vo) {
        //处理生成距今时间，过期时间
        vo.setCreateDateStr(com.drstrong.health.assistant.util.DateUtil.workOrderCreateTimeConvert(vo.getCreateDate()));
        vo.setTimeOutDateStr(com.drstrong.health.assistant.util.DateUtil.workOrderTimeOutTimeConvert(vo.getTimeOutDate()));
    }

    private void dealFinishDate(WorkOrderCardMapVO vo) {
        //处理完成时间
        vo.setEndDateStr("完成于" + com.drstrong.health.assistant.util.DateUtil.workOrderEndTimeConvert(vo.getStatusUpdateDate()));
    }

    private void dealInvalidDate(WorkOrderCardMapVO vo) {
        //处理失效时间
        vo.setEndDateStr("失效于" + com.drstrong.health.assistant.util.DateUtil.workOrderEndTimeConvert(vo.getStatusUpdateDate()));
    }
}
