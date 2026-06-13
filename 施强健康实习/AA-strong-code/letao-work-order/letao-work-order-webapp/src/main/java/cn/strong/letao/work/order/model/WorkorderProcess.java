package cn.strong.letao.work.order.model;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 工单流程表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("workorder_process")
public class WorkorderProcess extends MyBatisPlusBaseModel<WorkorderProcess> {

    private static final long serialVersionUID=1L;

    /**
     * 工单流程id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程关联的工单id
     */
    private Long workorderId;

    /**
     * 工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单
     */
    private Integer workorderType;

    /**
     * 流程标题
     */
    private String processTitle;

    /**
     * 流程事件类型
     */
    private Integer processEventType;

    /**
     * 流程状态，同工单状态
     */
    private Integer processState;

    /**
     * 流程处理人信息,json格式
     */
    private String userInfo;

    /**
     * 内容,json格式
     */
    private String content;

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

    /**
     *  '子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期 '
     */
    private String subState;

    @TableField(exist = false)
    private Integer subStateSecondState;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
