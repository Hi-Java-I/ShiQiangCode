package cn.strong.letao.work.order.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;

/**
 * @Classname ScheduleListResp
 * @Description 日程返回列表信息
 * @Date 2025/7/28 10:14
 * @Created by Liangjie
 */
@Data
public class ScheduleListResp {

    @ApiModelProperty("日程数据")
    private List<ScheduleInfosResp> scheduleInfos;
}
