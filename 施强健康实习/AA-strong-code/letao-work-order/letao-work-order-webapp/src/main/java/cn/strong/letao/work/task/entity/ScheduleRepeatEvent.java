package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 日程重复事件
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("schedule_repeat_event")
public class ScheduleRepeatEvent extends MyBatisPlusBaseModel<ScheduleRepeatEvent> {

    private static final long serialVersionUID = 1L;

    /**
     * 事件名
     */
    @TableField("event_name")
    private String eventName;

    /**
     * 事件开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 事件结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 事件循环次数
     */
    @TableField("event_count")
    private Integer eventCount;

    /**
     * 日历类型：1-公历；2-农历
     */
    @TableField("calendar_type")
    private Integer calendarType;

    /**
     * 重复事件规则表达式
     */
    @TableField("event_rule")
    private String eventRule;

    /**
     * 创建时间
     */
    @TableField("created_on")
    private LocalDateTime createdOn;

    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField("modified_on")
    private LocalDateTime modifiedOn;

    /**
     * 修改人
     */
    @TableField("modified_by")
    private Long modifiedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableField("is_deleted")
    private Boolean isDeleted;


    @Override
    public Serializable pkVal() {
        return null;
    }

}
