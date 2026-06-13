package cn.strong.letao.work.order.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.dao.mybatis.WorkorderProcessMapper;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.query.QueryProcessReq;
import cn.strong.letao.work.order.model.request.query.UpdateRemarkRecordReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderLogRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.StringUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 工单流程表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@Service
@Slf4j
public class WorkorderProcessServiceImpl extends CustomServiceImpl<WorkorderProcessMapper, WorkorderProcess> implements WorkorderProcessService {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Override
    public List<WorkorderProcess> selectByWorkOrderIds(Set<Long> workOrderIds) {
        LambdaQueryWrapper<WorkorderProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WorkorderProcess::getWorkorderId, workOrderIds);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkOrderProcessingLogRespDto> queryWorkOrderProcess(Long id, Boolean hasAllLog) {
        //根据id查询工单
        WorkorderInfo workorderInfo=workorderInfoService.getById(id);
        Assert.notNull(workorderInfo,"根据id查询工单不存在:id="+id);

        //工单记录
        List<WorkorderProcess> workOrderProcessList=new ArrayList<>();
        //父级 bd工单记录
        if(workorderInfo.getParentId()!=0){
            LambdaQueryWrapper<WorkorderProcess> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WorkorderProcess::getWorkorderId, workorderInfo.getParentId());
            queryWrapper.eq(WorkorderProcess::getProcessState, WorkOrderState.PENDING.getCode());
            queryWrapper.eq(WorkorderProcess::getWorkorderType, WorkOrderType.BD_REPLY.getCode());
            List<WorkorderProcess> bdProcessList=baseMapper.selectList(queryWrapper);
            if(CollectionUtils.isNotEmpty(bdProcessList)){
                workOrderProcessList.addAll(bdProcessList);
            }
        }
        //工单记录
        LambdaQueryWrapper<WorkorderProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderProcess::getWorkorderId, id);
        List<WorkorderProcess> processList=baseMapper.selectList(queryWrapper);
        if(CollectionUtils.isNotEmpty(processList)){
            workOrderProcessList.addAll(processList);
        }

        return getWorkOrderProcessLog(workOrderProcessList, hasAllLog);
    }

    @Override
    public List<WorkorderProcess> selectByWorkOrderIdAndProcessState(Long workOrderId, Integer processState) {
        return this.lambdaQuery()
                .eq(WorkorderProcess::getWorkorderId, workOrderId)
                .eq(WorkorderProcess::getProcessState, processState)
                .list();
    }

    @Override
    public List<WorkOrderLogRespDto> queryProcessByTime(QueryProcessReq queryProcessReq) {
        Assert.notNull(queryProcessReq.getStartTime(),"开始时间不能为空");
        Assert.notNull(queryProcessReq.getEndTime(),"结束时间不能为空");
        Assert.isTrue(DateUtil.diffSecond(queryProcessReq.getEndTime(),queryProcessReq.getStartTime()) >0,"结束时间必须大于开始时间");
        LambdaQueryWrapper<WorkorderProcess> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderProcess::getTenantId, TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq(WorkorderProcess::getIsDeleted,false);
        queryWrapper.ge(WorkorderProcess::getCreatedOn,queryProcessReq.getStartTime());
        queryWrapper.lt(WorkorderProcess::getCreatedOn,queryProcessReq.getEndTime());
        List<WorkorderProcess> processList=list(queryWrapper);
        if(CollectionUtils.isEmpty(processList)){
            return new ArrayList<>();
        }
        //查询工单列表
        List<WorkorderInfo> workOrderInfoList=queryWorkOrderInfoList(processList);
        //组装数据
        return convertData(processList,workOrderInfoList);
    }

    @Override
    public WorkorderProcess queryLastWorkOrderProcess(Long workOrderId) {
        if (Objects.isNull(workOrderId)) {
            return null;
        }
        QueryWrapper<WorkorderProcess> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("workorder_id", workOrderId);
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.orderByDesc("created_on");
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public UpdateRemarkRecordReq queryUpdateById(Long workOrderId) {
        UpdateRemarkRecordReq updateRemarkRecordReq=new UpdateRemarkRecordReq();

        WorkorderInfo workorderInfo=workorderInfoService.getById(workOrderId);
        if(workorderInfo==null){
            return updateRemarkRecordReq;
        }
        updateRemarkRecordReq.setRemark(workorderInfo.getRemark());

        //查询最新的备注修改
        WorkorderProcess workorderProcess=lastWorkOrderProcess(workOrderId,WorkOrderEventType.BIZ_UPDATE_EVENT.getCode());
        if(workorderProcess==null || workorderProcess.getContent()==null){
            return updateRemarkRecordReq;
        }

        WorkOrderContent content=JsonUtils.parseObject(workorderProcess.getContent(),WorkOrderContent.class);
        if(content==null){
            return updateRemarkRecordReq;
        }
        updateRemarkRecordReq.setUpdateDate(content.getOperateTime());
        updateRemarkRecordReq.setName(content.getOperateAccount());
        updateRemarkRecordReq.setErpSn(content.getOperateErpSn());
        log.info("工单修改记录:"+JsonUtils.toJSONString(updateRemarkRecordReq));
        return updateRemarkRecordReq;
    }

    private WorkorderProcess lastWorkOrderProcess(Long workOrderId, Integer workOrderEventType) {
        LambdaQueryWrapper<WorkorderProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderProcess::getWorkorderId, workOrderId);
        queryWrapper.eq(WorkorderProcess::getProcessEventType, workOrderEventType);
        queryWrapper.orderByDesc(WorkorderProcess::getId);
        queryWrapper.last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }

    private List<WorkOrderLogRespDto> convertData(List<WorkorderProcess> processList, List<WorkorderInfo> workOrderInfoList) {
        List<WorkOrderLogRespDto> workOrderLogRespDtoList=new ArrayList<>();
        Map<Long,WorkorderInfo> workOrderInfoMap=getMapByList(workOrderInfoList);
        for(WorkorderProcess workorderProcess:processList){
            WorkOrderLogRespDto workOrderLogRespDto=new WorkOrderLogRespDto();
            //工单信息
            WorkorderInfo workorderInfo=workOrderInfoMap.get(workorderProcess.getWorkorderId());
            //组装数据
            packageData(workOrderLogRespDto,workorderProcess,workorderInfo);
            workOrderLogRespDtoList.add(workOrderLogRespDto);
        }
        return workOrderLogRespDtoList;

    }

    private void packageData(WorkOrderLogRespDto workOrderLogRespDto, WorkorderProcess workorderProcess, WorkorderInfo workorderInfo) {
        BeanUtils.copyProperties(workorderProcess,workOrderLogRespDto);
        if(workorderInfo==null){
            return;
        }
        HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        workOrderLogRespDto.setBusinessType(workorderInfo.getBusinessType());
        workOrderLogRespDto.setWorkOrderCreatedOn(workorderInfo.getCreatedOn());
        workOrderLogRespDto.setTimeoutTime(workorderInfo.getTimeoutTime());
        workOrderLogRespDto.setUcPatientId(extraInfo.getUcPatientId());
        workOrderLogRespDto.setPatientId(extraInfo.getPatientId());
        workOrderLogRespDto.setUcPatientName(extraInfo.getUcPatientName());
        workOrderLogRespDto.setUcDoctorId(extraInfo.getUcDoctorId());
        workOrderLogRespDto.setDoctorId(extraInfo.getDoctorId());
        workOrderLogRespDto.setUcDoctorName(extraInfo.getUcDoctorName());
    }

    private Map<Long, WorkorderInfo> getMapByList(List<WorkorderInfo> workOrderInfoList) {
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return new HashMap<>();
        }
        return workOrderInfoList.stream().collect(Collectors.toMap(WorkorderInfo::getId,e->e));
    }

    private List<WorkorderInfo> queryWorkOrderInfoList(List<WorkorderProcess> processList) {
        Set<Long> workOrderIds=processList.stream().map(WorkorderProcess::getWorkorderId).collect(Collectors.toSet());

        LambdaQueryWrapper<WorkorderInfo> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.in(WorkorderInfo::getId,workOrderIds);
        return workorderInfoService.list(queryWrapper);
    }

    private List<WorkOrderProcessingLogRespDto> getWorkOrderProcessLog(List<WorkorderProcess> processList, Boolean hasAllLog) {
        if (CollectionUtils.isEmpty(processList)) {
            return null;
        }
        List<WorkOrderProcessingLogRespDto> list = new ArrayList<>();
        for (WorkorderProcess workorderProcess : processList) {
            WorkOrderContent workOrderContent = JsonUtils.parseObject(workorderProcess.getContent(), WorkOrderContent.class);
            WorkOrderProcessingLogRespDto processingLogDto = new WorkOrderProcessingLogRespDto();
            //兼容历史数据，没有操作时间就不展示数据
            if (!BooleanUtil.isTrue(hasAllLog) && workOrderContent.getOperateTime() == null) {
                continue;
            }
            Date operateTime = workOrderContent.getOperateTime();
            if (Objects.isNull(operateTime)) {
                operateTime = Date.from(workorderProcess.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant());
            }
            processingLogDto.setOperationTime(operateTime);
            processingLogDto.setOperateAccount(workOrderContent.getOperateAccount());
            processingLogDto.setOperateErpSn(workOrderContent.getOperateErpSn());
            processingLogDto.setOperateAction(workOrderContent.getOperateAction());
            processingLogDto.setProcessorName(workOrderContent.getProcessorName());
            processingLogDto.setDetail(workOrderContent.getDetail());
            processingLogDto.setProcessId(workorderProcess.getId());
            processingLogDto.setProcessTitle(workorderProcess.getProcessTitle());
            processingLogDto.setCreatedOn(workorderProcess.getCreatedOn());
            processingLogDto.setWorkOrderId(workorderProcess.getWorkorderId());
            processingLogDto.setWorkorderType(workorderProcess.getWorkorderType());
            processingLogDto.setProcessEventType(workorderProcess.getProcessEventType());
            list.add(processingLogDto);
        }
        return list;
    }
}
