package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.DaWorkOrderDataRecordEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @ClassName: DaWorkOrderDateRecordDao
 * @Author:fant
 * @Description: 推送工单引擎记录表Dao
 * @Date:Create in 16:01 2023/8/26
 */
public interface DaWorkOrderDataRecordDao extends BaseMapper<DaWorkOrderDataRecordEntity> {

    List<DaWorkOrderDataRecordEntity> findByTypeAndCreatedAt(@Param("workOrderBusinessType")Integer workOrderBusinessType, @Param("createdAt")Date createdAt);
    Integer updateDelDateWorkOrderDataRecord(@Param("workBusinessType") Integer workBusinessType, @Param("workOrderStatus") Integer workOrderStatus, @Param("createdAt")Date createdAt);
}
