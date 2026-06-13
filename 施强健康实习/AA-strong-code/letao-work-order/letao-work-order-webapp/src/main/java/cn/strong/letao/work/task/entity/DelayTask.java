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
 * 延时任务表
 * </p>
 *
 * @author baomidou
 * @since 2023-09-25 21:00:16
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("delay_task")
public class DelayTask extends MyBatisPlusBaseModel<DelayTask> {

    private static final long serialVersionUID = 1L;

    /**
     * 任务id
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 执行时间
     */
    @TableField("action_time")
    private LocalDateTime actionTime;

    /**
     * 扩展信息
     */
    @TableField("extra_info")
    private String extraInfo;

    @TableField("hook_url")
    private String hookUrl;

    /**
     * 机构id
     */
    @TableField("org_root_id")
    private Long orgRootId;

    @Override
    public Serializable pkVal() {
        return null;
    }

}
