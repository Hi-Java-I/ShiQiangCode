package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.bo.LeTaoScheduleCountBO;
import com.drstrong.health.assistant.entity.AdScheduleThemeEntity;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.dto.ScheduleDelDTO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeDetailVO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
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
public interface IAdScheduleThemeService extends IService<AdScheduleThemeEntity> {

    /**
     * 添加日程
     * @param dto
     * @return
     */
    boolean addSchedultTheme(ScheduleAddDTO dto);

    /**
     * 删除日程
     * @param dto
     * @return
     */
    boolean delScheduleThemeById(ScheduleDelDTO dto);

    /**
     * 日期查询日程
     * @param bdUcId
     * @param scheduleDate
     */
    List<ScheduleThemeVO> querySchedultByBdId(Long bdUcId, LocalDate scheduleDate);

    /**
     * 通过id查询日程
     * @param id
     * @return
     */
    ScheduleThemeVO querySchedultById(Long id);


    /**
     * 通过id查询日程
     * @param id
     * @return
     */
    ScheduleThemeDetailVO queryDetailScheduleById(Long id);
    /**
     * 查询日程未读
     * @param bdUcId
     * @return
     */
    Map<Object, Object> queryScheduleUnReadCount(Long bdUcId, LocalDate scheduleDate);


    /**
     * 清除过去日程未读数量缓存
     */
    void clearPastScheduleUnReadCount();

    /**
     * 通过处方id、类型失效日程
     *
     * @return
     */
    boolean loseEfficacyScheduleById(Long adScheduleThemeId);

    /**
     * 通过处方id、类型失效日程
     *
     * @return
     */
    boolean loseEfficacySchedule(Integer presType, Long presId);

    /**
     * 生成复诊提醒工单
     */
    void createReminderWorkOrder();

    /**
     * bd日程处理
     * @param msg
     */
    void bdScheduleHandle(ScheduleHandleMqMsg msg);

    /**
     * BD某天日程数量
     * @param date
     */
    List<LeTaoScheduleCountBO> bdScheduleCountWithDate(LocalDate date);
}
