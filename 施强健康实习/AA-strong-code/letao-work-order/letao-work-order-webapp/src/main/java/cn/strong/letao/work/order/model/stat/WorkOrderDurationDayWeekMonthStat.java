package cn.strong.letao.work.order.model.stat;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * 乐桃工单耗时统计日周月表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
@Data
@Accessors(chain = true)
@TableName("ads_letao_work_order_duration_day_week_month_stat")
public class WorkOrderDurationDayWeekMonthStat {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 用户类型（1-BD 2-三级部门（最小层级部门））
     */
    private Integer userType;

    /**
     * 工单耗时时间区间id
     */
    private Long sectionId;

    /**
     * 工单耗时时间区间名称
     */
    private String sectionName;

    /**
     * 工单数量
     */
    private Integer workOrderCnt;

    /**
     * 时间类型（1-日 2-周 3-月）
     */
    private Integer statType;

    /**
     * 统计时间(周即周一，月即月的第一天)
     */
    private Date statDate;


    public Serializable pkVal() {
        return this.id;
    }

}
