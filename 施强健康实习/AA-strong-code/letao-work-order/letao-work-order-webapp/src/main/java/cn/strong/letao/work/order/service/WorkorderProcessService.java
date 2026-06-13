package cn.strong.letao.work.order.service;

import cn.strong.letao.work.order.model.WorkorderProcess;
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
public interface WorkorderProcessService extends IService<WorkorderProcess> {

    /**
     * 根据工单id查询流程
     *
     * @param workOrderIds 工单id
     * @return 流程列表
     */
    List<WorkorderProcess> selectByWorkOrderIds(Set<Long> workOrderIds);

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
    List<WorkorderProcess> selectByWorkOrderIdAndProcessState(Long workOrderId, Integer processState);

    /**
     * 更加时间查询工单日志
     * @param queryProcessReq 查询参数
     * @return 工单日志列表
     */
    List<WorkOrderLogRespDto> queryProcessByTime(QueryProcessReq queryProcessReq);

    /**
     * 查询最近一条工单日志
     *
     * @param workOrderId        工单id
     * @return 日志列表
     */
    WorkorderProcess queryLastWorkOrderProcess(Long workOrderId);

    /**
     * 根据id查询工单修改信息
     * @param workOrderId 工单id
     * @return 工单修改信息
     */
    UpdateRemarkRecordReq queryUpdateById(Long workOrderId);
}
