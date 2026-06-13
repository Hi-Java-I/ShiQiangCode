package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.WorkScheduleEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.request.schedule.SchedulePageRequest;
import com.drstrong.health.assistant.model.response.schedule.WorkScheduleVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ScheduleGenerateMqMsg;
import com.drstrong.health.common.mq.ScheduleModifyMqMsg;

import java.util.List;

/**
 * <p>
 * 工作日程 服务类
 * </p>
 *
 * @author lx
 * @since 2022-08-13
 */
public interface IWorkScheduleService extends IService<WorkScheduleEntity> {

    /**
     * 获取医生日程绿点统计
     *
     * @param ucOwnerId 用户中心id
     * @param ownerType 用户类型
     * @param startTime  开始时间，格式yyyy-MM-dd
     * @param endTime    结束时间，格式yyyy-MM-dd
     * @return {@link Result}<{@link List}<{@link String}>>
     */
    Result<List<String>> getDayStatistics(Long ucOwnerId, Integer ownerType, String startTime, String endTime);

    /**
     * 获取医生某一天的日程列表
     *
     * @param schedulePageRequest
     * @return {@link Result}<{@link PageResult}<{@link WorkScheduleVO}>>
     */
    Result<PageResult<WorkScheduleVO>> listOneDayWorkSchedule(SchedulePageRequest schedulePageRequest);

    /**
     * 生成日程
     *
     * @param message 消息
     * @return boolean
     */
    boolean generate(ScheduleGenerateMqMsg message);

    /**
     * 更新日程
     *
     * @param message 消息
     * @return boolean
     */
    boolean update(ScheduleModifyMqMsg message);

    /**
     * 删除日程
     *
     * @param businessType 业务类型
     * @param businessId   业务标识
     * @return boolean
     */
    boolean deleteByBusinessTypeAndId(Integer businessType, String businessId);

    /**
     * 根据唯一码查询日程
     *
     * @param businessType 业务类型
     * @param businessId   业务标识
     * @return boolean
     */
    Result<WorkScheduleVO> selectByBusinessTypeAndId(Integer businessType, String businessId);
}
