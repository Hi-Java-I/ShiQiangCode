package com.drstrong.health.assistant.model.response;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 医生坐班状态详情VO
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:07 2024/8/22
 * @Description：医生坐班状态详情VO
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class DoctorAssistantShiftStatusDetailVO {

    /**
     * 坐班状态 0-坐班中（接收） 1-休息 2-坐班中（拒收）
     */
    private Integer shiftStatus;

    /**
     * 最多分配不处理条数
     */
    private Long doctorAssistantContinueUntreatedTimes;

    /**
     * 当前分配不处理条数
     */
    private Long currentContinueUntreatedTimes;

    /**
     * 自动休息开始时间从0点开始多少的秒数
     */
    private Integer autoRestStartTime;

    /**
     * 自动休息结束时间从0点开始多少的秒数
     */
    private Integer autoRestEndTime;

    /**
     * 自动休息触发时长 单位秒
     */
    private Integer autoRestTriggerTime;

    /**
     * 当前自动休息时间 单位秒
     */
    private Integer currentAutoRestTime;
}
