package com.drstrong.health.assistant.dao;

import com.drstrong.health.assistant.entity.DaWorkOrderDealHistoryEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.dto.WorkOrderDTO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-04-02
 */
public interface DaWorkOrderDealHistoryDao extends BaseMapper<DaWorkOrderDealHistoryEntity> {

    void insertHistory(@Param("workOrderIdList") List<Long> workOrderIdList);

    void updateTransferIdByWorkOrderId(@Param("transferId") Long transferId, @Param("workOrderId") Long workOrderId, @Param("nowDate") Date nowDate);

    List<DaWorkOrderDealHistoryEntity> queryTransferHistory(@Param("workOrderDTO") WorkOrderDTO workOrderDTO);

}
