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
 * 工单组关联表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-08-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WorkorderGroup extends MyBatisPlusBaseModel<WorkorderGroup> {

    private static final long serialVersionUID=1L;

    /**
     * 工单流程id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单id
     */
    private Long workorderId;

    /**
     * 工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单
     */
    private Integer workorderType;

    /**
     * 工单组id
     */
    private String groupId;

    /**
     * 组类型，1:私聊工单类型的sessionId;
     */
    private Integer groupType;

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
