package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 计划任务表
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("schedule_task")
public class ScheduleTask extends MyBatisPlusBaseModel<ScheduleTask> {

    private static final long serialVersionUID = 1L;

    /**
     * 触发源类型：1-日程提醒
     */
    @TableField("source_type")
    private Integer sourceType;

    /**
     * 触发源id
     */
    @TableField("source_id")
    private Long sourceId;

    /**
     * 执行时间
     */
    @TableField("action_time")
    private LocalDateTime actionTime;

    /**
     * 任务状态：1-待处理；2-处理中；3-处理成功；4-处理失败
     */
    @TableField("task_status")
    private Integer taskStatus;

    /**
     * 回调URL
     */
    @TableField("callback_url")
    private String callbackUrl;

    /**
     * 请求头参数
     */
    @TableField("header_params")
    private String headerParams;

    /**
     * 请求体参数
     */
    @TableField("body_params")
    private String bodyParams;

    @TableField("hook_url")
    private String hookUrl;

    /**
     * 回调次数
     */
    @TableField("callback_num")
    private Integer callbackNum;

    /**
     * 错误信息
     */
    @TableField("error_info")
    private String errorInfo;

    /**
     * 根机构id
     */
    @TableField("org_root_id")
    private Long orgRootId;

    @Override
    public Serializable pkVal() {
        return null;
    }

}
