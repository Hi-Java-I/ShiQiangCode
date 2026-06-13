package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.model.dto.WorkOrderDTO;
import com.drstrong.health.assistant.model.dto.WorkOrderDetailDTO;
import com.drstrong.health.assistant.model.dto.WorkOrderNumDTO;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 医生助手工单信息表
 *
 * @author qiaojie
 * @email qiaojie@cnstrong.cn
 * @date 2021-12-22 10:34:22
 */
public interface DaWorkOrderDao extends BaseMapper<DaWorkOrderEntity> {

    IPage<WorkOrderDetailDTO> queryWorkOrderList(Page<?> page, @Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    IPage<WorkOrderDetailDTO> queryAllWorkOrderList(Page<?> page, @Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    IPage<WorkOrderDetailDTO> queryTransferWorkOrderList(Page<?> page, @Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    List<WorkOrderDetailDTO> queryWorkOrderListNew(@Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    List<WorkOrderDetailDTO> queryTransferWorkOrderListNew(@Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    Integer countWorkOrderList(@Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    List<DaWorkOrderEntity> queryToBeAllocatedList(@Param("limit") Integer limit);

    List<DaWorkOrderEntity> queryDoctorPatientGroupIdByUcAssistantId(@Param("ucAssistantIdList") List<Long> ucAssistantIdList);

    List<DaWorkOrderEntity> queryAssistantPatientGroupIdByUcAssistantId(@Param("ucAssistantIdList") List<Long> ucAssistantIdList);

    List<WorkOrderNumDTO> countByUcAssistantId();

    void updatePendingList(@Param("pendingList") List<DaWorkOrderEntity> pendingList);

    Integer findStatusByPatient(@Param("patientId") Long patientId);

    Integer findStatusByPatientAndDoctor(@Param("patientId") Long patientId,@Param("ucDoctorId") Long ucDoctorId);

    List<DaWorkOrderEntity> queryRelationOrder(@Param("workOrderDTO") WorkOrderDTO workOrderDTO);

    List<Long> queryWaitHandleWorkOrderCount(@Param("ucAssistantId") Long ucAssistantId);

    void updateWorkOrderStatusToSystemTransfer(@Param("ucAssistantId") Long ucAssistantId);

    List<DaWorkOrderEntity> queryWorkOrderInfoList(@Param("ucAssistantId") Long ucAssistantId, @Param("workOrderIdList") List<Long> workOrderIdList);

    List<DaWorkOrderEntity> queryAllGroupIdByUcAssistantId(@Param("ucAssistantId") Long ucAssistantId, @Param("orderStatus") Integer orderStatus);

    DaWorkOrderEntity findById(@Param("workOrderId") Long workOrderId);

    List<DaWorkOrderEntity> getWorkOrder(@Param("request") ChatEventRequest request);
}
