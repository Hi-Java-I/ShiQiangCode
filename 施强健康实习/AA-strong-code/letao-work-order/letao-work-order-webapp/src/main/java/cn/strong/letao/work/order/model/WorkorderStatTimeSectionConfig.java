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
 * 工单统计时间区间配置表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("workorder_stat_time_section_config")
public class WorkorderStatTimeSectionConfig extends MyBatisPlusBaseModel<WorkorderStatTimeSectionConfig> {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务类型，1: 茴茴私聊工单
     */
    private Integer businessId;

    /**
     * 区间名称
     */
    private String sectionName;

    /**
     * 区间开始秒数
     */
    private Long sectionStartSeconds;

    /**
     * 区间结束秒数，-1表示max
     */
    private Long sectionEndSeconds;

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


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
