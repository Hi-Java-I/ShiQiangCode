package cn.strong.letao.work.task.entity;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 状态校验配置
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class StateCheckConfig extends MyBatisPlusBaseModel<StateCheckConfig> {

    private static final long serialVersionUID=1L;

    /**
     * 系统id
     */
    private Long systemId;

    /**
     * 类型（一套业务系统可以有多套校验配置类型
     */
    private Integer type;

    /**
     * 事件类型
     */
    @TableField("eventType")
    private Integer eventType;

    /**
     * 事件允许通过的状态
     */
    private Integer allowState;

    /**
     * 创建时间
     */
    private LocalDateTime createdOn;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime modifiedOn;

    /**
     * 修改人
     */
    private Long modifiedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Boolean isDeleted;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
