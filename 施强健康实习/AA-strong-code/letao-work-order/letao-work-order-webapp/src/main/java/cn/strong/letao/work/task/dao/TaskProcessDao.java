package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.request.query.QueryProcessReq;
import cn.strong.letao.work.order.model.request.query.UpdateRemarkRecordReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderLogRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 工单流程表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface TaskProcessDao extends IService<TaskProcess> {

    /**
     * 根据工单id查询流程
     *
     * @param workOrderIds 工单id
     * @return 流程列表
     */
    List<TaskProcess> selectByWorkOrderIds(Set<Long> workOrderIds);

    /**
     * 工单日志列表
     *
     * @param id        工单id
     * @param hasAllLog
     * @return 日志列表
     */
    List<WorkOrderProcessingLogRespDto> queryWorkOrderProcess(Long id, Boolean hasAllLog);


    /**
     * 根据工单id和工单状态查询流程
     *
     * @param workOrderId 工单id
     * @param processState 工单状态
     * @return 流程列表
     */
    List<TaskProcess> selectByWorkOrderIdAndProcessState(Long workOrderId, Integer processState);

    /**
     * 查询最近一条工单日志
     *
     * @param workOrderId        工单id
     * @return 日志列表
     */
    TaskProcess queryLastWorkOrderProcess(Long workOrderId);

    /**
     * 根据id查询工单修改信息
     * @param workOrderId 工单id
     * @return 工单修改信息
     */
    UpdateRemarkRecordReq queryUpdateById(Long workOrderId);
}
