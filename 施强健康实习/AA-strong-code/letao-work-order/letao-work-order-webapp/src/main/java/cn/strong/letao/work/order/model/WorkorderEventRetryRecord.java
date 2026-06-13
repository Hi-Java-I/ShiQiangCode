package cn.strong.letao.work.order.model;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 工单重试记录表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WorkorderEventRetryRecord extends MyBatisPlusBaseModel<WorkorderEventRetryRecord> {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单id
     */
    private Long workorderId;

    /**
     * 事件类型
     */
    private Integer eventType;

    /**
     * 事件请求
     */
    private String eventRequest;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 重试状态，0:初始化;1:进行中;100:重试成功;200:重试次数超出上限;201:手动取消重试
     */
    private Integer retryState;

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
    /**
     * 租户id
     */
    private Integer tenantId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
