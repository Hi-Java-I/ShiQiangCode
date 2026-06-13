package cn.strong.letao.work.task.entity;

import cn.strong.letao.work.order.constants.task.TaskMsgTypeEnum;
import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class TaskMsgRelation extends MyBatisPlusBaseModel<TaskMsgRelation> {

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID
     */

    private Long taskId;

    /**
     * 消息类型
     * {@link TaskMsgTypeEnum}
     */

    private Integer msgType;

    /**
     * 用户ID
     */

    private Long userId;

    /**
     * msgKey
     */
    private String msgKey;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
