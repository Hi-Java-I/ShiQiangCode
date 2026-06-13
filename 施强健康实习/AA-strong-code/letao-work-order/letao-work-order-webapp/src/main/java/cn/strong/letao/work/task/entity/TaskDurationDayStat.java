package cn.strong.letao.work.task.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * <p>
 * 乐桃任务耗时统计日表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
@Data
@Accessors(chain = true)
@TableName("ads_letao_task_duration_day_stat")
public class TaskDurationDayStat {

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
     * 系统ID
     */
    private Long systemId;

    /**
     * 租户id
     */
    private Long tenantId;

    /**
     * 任务耗时时间区间id
     */
    private Long sectionId;

    /**
     * 任务耗时时间区间名称
     */
    private String sectionName;

    /**
     * 任务数量
     */
    private Integer taskCnt;

    /**
     * 统计时间
     */
    private LocalDate statDate;

}
