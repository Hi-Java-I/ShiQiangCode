package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.dto.DaWorkOrderDataRecordDTO;
import com.drstrong.health.assistant.entity.DaWorkOrderDataRecordEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @ClassName: IDaWorkOrderDataRecordService
 * @Author:fant
 * @Description: 推送工单引擎记录表service
 * @Date:Create in 16:15 2023/8/26
 */
public interface IDaWorkOrderDataRecordService extends IService<DaWorkOrderDataRecordEntity> {

    List<DaWorkOrderDataRecordEntity> getByTypeAndCreatedAt(Integer workOrderBusinessType, Date createdAt);


    List<DaWorkOrderDataRecordEntity> getFollowUpRemindData();

    Integer updateDelDateWorkOrderDataRecord(@Param("workBusinessType") Integer workBusinessType);

    /**
     * 通过业务逻辑 更新状态
     */
    void  updateWorkOrderDataRecord(DaWorkOrderDataRecordDTO daWorkOrderDataRecordDTO, Integer workOrderStatus);


    /**
     * 通过IDs 更新状态
     */
    void  updateWorkOrderDataRecordByIds( List<Long> ids, Integer workOrderStatus);
}
