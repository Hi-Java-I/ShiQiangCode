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
 * 乐桃工单统计日周月表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
@Data
@Accessors(chain = true)
@TableName("ads_letao_work_order_day_week_month_stat")
public class WorkOrderDayWeekMonthStat {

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
     * 新增工单数量
     */
    private Integer createWorkOrderCnt;

    /**
     * 已完成工单数量
     */
    private Integer completedWorkOrderCnt;

    /**
     * 已失效工单数量
     */
    private Integer invalidWorkOrderCnt;

    /**
     * 已过期工单数量
     */
    private Integer expiredWorkOrderCnt;

    /**
     * 待处理工单数量
     */
    private Integer pendingWorkOrderCnt;

    /**
     * 处理中工单数量
     */
    private Integer processingWorkOrderCnt;
    /**
     * 处理中数量(修改时间)
     */
    private Integer processingWorkOrderCntModify;

    /**
     * 时间类型（1-日 2-周 3-月）
     */
    private Integer statType;

    /**
     * 统计时间(周即周一，月即月的第一天)
     */
    private Date statDate;

    /**
     * 业务类型 1:私聊工单 2:建档 4:待支付 13:续方
     */
    private Integer businessType;

    /**
     * 已完成工单数量(开始时间)
     */
    private Integer completedWorkOrderCntCreated;

    /**
     * 已失效工单数量(开始时间)
     */
    private Integer invalidWorkOrderCntCreated;

    /**
     * 待处理工单数量(开始时间)
     */
    private Integer pendingWorkOrderCntCreated;
    /**
     * 待处理-数量(修改时间)
     */
    private Integer pendingWorkOrderCntModify;

    /**
     * 超时工单数量
     */
    private Integer overtimeWorkOrderCnt;

    /**
     * 未超时工单数量
     */
    private Integer noTimeoutWorkOrderCnt;
    /**
     * 失效未沟通数量（修改时间）
     */
    private Integer invalidNoCommunicateCnt;
    /**
     * 失效未沟通数量（开始时间）
     */
    private Integer invalidNoCommunicateCntCreated;
    /**
     * 失效沟通数量（修改时间）
     */
    private Integer invalidCommunicateCnt;
    /**
     * 失效沟通数量（开始时间）
     */
    private Integer invalidCommunicateCntCreated;

    public Serializable pkVal() {
        return this.id;
    }

}
