package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 任务相关参与者表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("task_participant")
public class TaskParticipant extends MyBatisPlusBaseModel<TaskParticipant> {

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID，关联task_info中的ID
     */
    private Long taskId;

    /**
     * 参与人ID
     */
    private Long participantId;

    /**
     * 参与人类型（1：负责人 2：抄送人）
     */
    private Integer participantType;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
