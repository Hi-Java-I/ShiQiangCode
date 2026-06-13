package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.bo.LeTaoScheduleCountBO;
import com.drstrong.health.assistant.entity.AdScheduleThemeEntity;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.dto.ScheduleDelDTO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeDetailVO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.common.mq.ScheduleHandleMqMsg;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 日程信息表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
public interface IAdSubTaskRecordService extends IService<AdSubTaskRecord> {

    /**
     * 通过ID查找对应的子待办
     * @param id
     * @return
     */
    public List<AdSubTaskRecord> queryChildrenSubTaskRecordByIds(List<Long> id);

    /**
     * 通过工单ID查找对应的子待办
     * @param workOrderId
     * @return
     */
    List<AdSubTaskRecord> queryAdSubTaskRecordList(Long workOrderId);

    /**
     * 通过子待办id批量查询工单id
     * @param subTaskIds
     * @return
     */
    Map<Long, Long> batchQueryWorkOrderIdBySubTaskIds(List<Long> subTaskIds);

    AdSubTaskRecord queryAdSubTaskRecordById(Long workOrderId);
    List<AdSubTaskRecord> selectAdSubTaskRecordsByReserveIds(List<Long> reserveIds);

    List<Long> selectWorkOrderIdsByReserveIds(List<Long> reserveIds);
}
