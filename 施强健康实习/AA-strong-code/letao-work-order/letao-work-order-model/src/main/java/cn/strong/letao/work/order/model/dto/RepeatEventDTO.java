package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("重复事件对象")
@Data
public class RepeatEventDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("重复频率，有效值：DAILY-按天；WEEKLY-按周；MONTHLY-按月；YEARLY-按年；")
    private String freq;

    @ApiModelProperty("重复结束时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime until;

    @ApiModelProperty("重复多少次后结束，该字段与until两者只出现一次")
    private Integer count;

}
