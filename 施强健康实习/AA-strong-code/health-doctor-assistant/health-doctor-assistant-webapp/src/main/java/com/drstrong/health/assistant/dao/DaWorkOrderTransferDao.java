package com.drstrong.health.assistant.dao;

import com.drstrong.health.assistant.entity.DaWorkOrderTransferEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.response.TransferOrderInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医生助手工单转交信息表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-03-25
 */
public interface DaWorkOrderTransferDao extends BaseMapper<DaWorkOrderTransferEntity> {

    TransferOrderInfoVO queryTransferOrderInfo(@Param("workOrderStatus") Integer workOrderStatus, @Param("transferId") Long transferId);

    List<DaWorkOrderTransferEntity> queryOrderInfo(@Param("ucAssistantId") Long ucAssistantId, @Param("idList") List<Long> idList);

    void insertTransfer(@Param("entity") DaWorkOrderTransferEntity entity);

    List<DaWorkOrderTransferEntity> queryNewTransferId(@Param("ucAssistantId") Long ucAssistantId);
}
