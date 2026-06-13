package cn.strong.letao.work.order.model;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 工单信息变更记录表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("workorder_info_change_record")
public class WorkorderInfoChangeRecord extends MyBatisPlusBaseModel<WorkorderInfoChangeRecord> {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程关联的工单id
     */
    private Long workorderId;

    /**
     * 变更类型
     */
    private Integer changeType;

    /**
     * 旧值
     */
    private String oldValue;

    /**
     * 新值
     */
    private String newValue;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 扩展属性
     */
    private String extraInfo;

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
