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
 * 任务关联表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("task_relation")
public class TaskRelation extends MyBatisPlusBaseModel<TaskRelation> {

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
     * 关联资源ID
     */
    private Long relationId;

    /**
     * 关联类型
     */
    private Integer relationType;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
