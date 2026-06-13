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
 * 日程提醒表
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("schedule_remind")
public class ScheduleRemind extends MyBatisPlusBaseModel<ScheduleRemind> {

    private static final long serialVersionUID = 1L;

    /**
     * 任务id
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 提醒人id，多人以逗号隔开
     */
    @TableField("remind_user_ids")
    private String remindUserIds;

    /**
     * 提醒内容
     */
    @TableField("remind_content")
    private String remindContent;

    /**
     * 提醒时间
     */
    @TableField("remind_time")
    private LocalDateTime remindTime;

    /**
     * 提醒类型：0-消息通知
     */
    @TableField("remind_type")
    private Integer remindType;

    /**
     * 扩展信息
     */
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 根机构id
     */
    @TableField("org_root_id")
    private Long orgRootId;

    /**
     * 创建人
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField("created_on")
    private LocalDateTime createdOn;

    /**
     * 更新人
     */
    @TableField("modified_by")
    private Long modifiedBy;

    /**
     * 更新时间
     */
    @TableField("modified_on")
    private LocalDateTime modifiedOn;

    /**
     * 是否删除(0: 正常; 1: 删除)
     */
    @TableField("is_deleted")
    private Boolean isDeleted;


    @Override
    public Serializable pkVal() {
        return null;
    }

}
