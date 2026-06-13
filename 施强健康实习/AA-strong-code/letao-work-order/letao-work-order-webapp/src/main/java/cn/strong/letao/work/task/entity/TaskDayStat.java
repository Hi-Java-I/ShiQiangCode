package cn.strong.letao.work.task.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 乐桃任务统计日表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
@Data
@Accessors(chain = true)
@TableName("ads_letao_task_day_stat")
public class TaskDayStat {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 乐桃用户id
     */
    private Long userId;

    /**
     * 系统ID
     */
    private Long systemId;

    /**
     * 租户id
     */
    private Long tenantId;

    /**
     * 任务类型
     */
    private Integer type;
    
    /**
     * 已完成任务数量(创建时间)
     */
    private Integer completedTaskCntCreated;

    /**
     * 已失效任务数量(创建时间)
     */
    private Integer invalidTaskCntCreated;

    /**
     * 待处理任务数量(创建时间)
     */
    private Integer pendingTaskCntCreated;

    /**
     * 处理中任务数量(创建时间)
     */
    private Integer processingTaskCntCreated;

    /**
     * 待确认任务数量(创建时间)
     */
    private Integer confirmTaskCntCreated;

    /**
     * 已拒绝任务数量(创建时间)
     */
    private Integer denyTaskCntCreated;

    /**
     * 新增任务数量(创建时间)
     */
    private Integer createTaskCnt;

    /**
     * 完成任务数量(完成时间)
     */
    private Integer completedTaskCnt;

    /**
     * 超时任务数量(超时时间)
     */
    private Integer overtimeTaskCnt;

    /**
     * 统计时间
     */
    private Date statDate;

}
