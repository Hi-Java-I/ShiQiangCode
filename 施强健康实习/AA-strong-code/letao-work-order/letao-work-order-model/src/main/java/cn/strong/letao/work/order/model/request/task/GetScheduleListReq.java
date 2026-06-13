package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @Classname GetScheduleListReq
 * @Description
 * @Date 2025/7/25 15:55
 * @Created by Liangjie
 */
@Data
public class GetScheduleListReq {

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotNull(message = "学校信息不能为空")
    private Long schoolId;

    @NotNull(message = "用户id不能为空")
    private Long userId;

    @NotNull(message = "角色信息不能为空")
    private Long roleId;
}
