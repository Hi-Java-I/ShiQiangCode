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
 * 入驻服务系统配置表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("task_service_config")
public class TaskServiceConfig extends MyBatisPlusBaseModel<TaskServiceConfig> {

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 服务信息;[{"url":"xxxx","other":"xxx"},]
     */
    private String serviceInfo;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 分类
     */
    private Integer type;

    /**
     * 备注
     */
    private String description;

    /**
     * 机构ID
     */
    private Long orgRootId;

    /**
     * 系统ID
     */
    private Long systemId;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
