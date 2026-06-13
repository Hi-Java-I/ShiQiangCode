package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 日程已读记录
 * </p>
 *
 * @author baomidou
 * @since 2023-10-24 16:49:11
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("schedule_read_record")
public class ScheduleReadRecord extends MyBatisPlusBaseModel<ScheduleReadRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 归属人id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 日程任务id
     */
    @TableField("task_id")
    private Long taskId;

    @Override
    public Serializable pkVal() {
        return null;
    }

}
