package cn.strong.letao.work.task.dao.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.task.dao.mapper.TaskProcessMapper;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.query.QueryProcessReq;
import cn.strong.letao.work.order.model.request.query.UpdateRemarkRecordReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderLogRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.TaskProcessDao;
import cn.strong.letao.work.task.utils.DateUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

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
public class TaskProcessDaoImpl extends CustomServiceImpl<TaskProcessMapper, TaskProcess> implements TaskProcessDao {

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public List<TaskProcess> selectByWorkOrderIds(Set<Long> workOrderIds) {
        LambdaQueryWrapper<TaskProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TaskProcess::getWorkorderId, workOrderIds);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<WorkOrderProcessingLogRespDto> queryWorkOrderProcess(Long id, Boolean hasAllLog) {
        //根据id查询工单
        TaskInfo workorderInfo= taskInfoDao.getById(id);
        Assert.notNull(workorderInfo,"根据id查询工单不存在:id="+id);

        //工单记录
        List<TaskProcess> workOrderProcessList=new ArrayList<>();
        //父级 bd工单记录
        if(workorderInfo.getParentId()!=0){
            LambdaQueryWrapper<TaskProcess> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(TaskProcess::getWorkorderId, workorderInfo.getParentId());
            queryWrapper.eq(TaskProcess::getProcessState, WorkOrderState.PENDING.getCode());
            queryWrapper.eq(TaskProcess::getWorkorderType, WorkOrderType.BD_REPLY.getCode());
            List<TaskProcess> bdProcessList=baseMapper.selectList(queryWrapper);
            if(CollectionUtils.isNotEmpty(bdProcessList)){
                workOrderProcessList.addAll(bdProcessList);
            }
        }
        //工单记录
        LambdaQueryWrapper<TaskProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskProcess::getWorkorderId, id);
        List<TaskProcess> processList=baseMapper.selectList(queryWrapper);
        if(CollectionUtils.isNotEmpty(processList)){
            workOrderProcessList.addAll(processList);
        }

        return getWorkOrderProcessLog(workOrderProcessList, hasAllLog);
    }

    @Override
    public List<TaskProcess> selectByWorkOrderIdAndProcessState(Long workOrderId, Integer processState) {
        return this.lambdaQuery()
                .eq(TaskProcess::getWorkorderId, workOrderId)
                .eq(TaskProcess::getProcessState, processState)
                .list();
    }

    @Override
    public TaskProcess queryLastWorkOrderProcess(Long workOrderId) {
        if (Objects.isNull(workOrderId)) {
            return null;
        }
        QueryWrapper<TaskProcess> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("workorder_id", workOrderId);
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.orderByDesc("created_on");
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public UpdateRemarkRecordReq queryUpdateById(Long workOrderId) {
        UpdateRemarkRecordReq updateRemarkRecordReq=new UpdateRemarkRecordReq();

        TaskInfo workorderInfo= taskInfoDao.getById(workOrderId);
        if(workorderInfo==null){
            return updateRemarkRecordReq;
        }
        updateRemarkRecordReq.setRemark(workorderInfo.getRemark());

        //查询最新的备注修改
        TaskProcess workorderProcess=lastWorkOrderProcess(workOrderId,WorkOrderEventType.BIZ_UPDATE_EVENT.getCode());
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

    private TaskProcess lastWorkOrderProcess(Long workOrderId, Integer workOrderEventType) {
        LambdaQueryWrapper<TaskProcess> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskProcess::getWorkorderId, workOrderId);
        queryWrapper.eq(TaskProcess::getProcessEventType, workOrderEventType);
        queryWrapper.orderByDesc(TaskProcess::getId);
        queryWrapper.last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }

    private List<WorkOrderLogRespDto> convertData(List<TaskProcess> processList, List<TaskInfo> workOrderInfoList) {
        List<WorkOrderLogRespDto> workOrderLogRespDtoList=new ArrayList<>();
        Map<Long, TaskInfo> workOrderInfoMap=getMapByList(workOrderInfoList);
        for(TaskProcess workorderProcess:processList){
            WorkOrderLogRespDto workOrderLogRespDto=new WorkOrderLogRespDto();
            //工单信息
            TaskInfo workorderInfo=workOrderInfoMap.get(workorderProcess.getWorkorderId());
            //组装数据
            packageData(workOrderLogRespDto,workorderProcess,workorderInfo);
            workOrderLogRespDtoList.add(workOrderLogRespDto);
        }
        return workOrderLogRespDtoList;

    }

    private void packageData(WorkOrderLogRespDto workOrderLogRespDto, TaskProcess workorderProcess, TaskInfo workorderInfo) {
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

    private Map<Long, TaskInfo> getMapByList(List<TaskInfo> workOrderInfoList) {
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return new HashMap<>();
        }
        return workOrderInfoList.stream().collect(Collectors.toMap(TaskInfo::getId, e->e));
    }

    private List<TaskInfo> queryWorkOrderInfoList(List<TaskProcess> processList) {
        Set<Long> workOrderIds=processList.stream().map(TaskProcess::getWorkorderId).collect(Collectors.toSet());

        LambdaQueryWrapper<TaskInfo> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.in(TaskInfo::getId,workOrderIds);
        return taskInfoDao.list(queryWrapper);
    }

    private List<WorkOrderProcessingLogRespDto> getWorkOrderProcessLog(List<TaskProcess> processList, Boolean hasAllLog) {
        if (CollectionUtils.isEmpty(processList)) {
            return null;
        }
        List<WorkOrderProcessingLogRespDto> list = new ArrayList<>();
        for (TaskProcess workorderProcess : processList) {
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
