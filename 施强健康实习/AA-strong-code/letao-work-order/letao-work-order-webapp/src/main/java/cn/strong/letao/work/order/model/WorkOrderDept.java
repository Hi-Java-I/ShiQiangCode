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
 * 工单-组织架构关系
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("work_order_dept")
public class WorkOrderDept extends MyBatisPlusBaseModel<WorkOrderDept> {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单ID
     */
    private Long workorderId;

    /**
     * 业务类型
     */
    private Integer businessType;

    /**
     * 工单所属用户id
     */
    private Long belongUserId;

    /**
     * 公司部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 部门领导ID
     */
    private Long leaderId;

    /**
     * 部门领导名称
     */
    private String leaderName;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * BD部门 0：是，1：否
     */
    private Boolean bdDepart;

    /**
     * 岗位类型 0：主岗，1：副岗
     */
    private Boolean jobType;

    /**
     * 架构层级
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


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
