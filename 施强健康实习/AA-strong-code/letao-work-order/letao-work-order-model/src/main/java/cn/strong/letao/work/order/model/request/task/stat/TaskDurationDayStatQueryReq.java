package cn.strong.letao.work.order.model.request.task.stat;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("任务耗时日统计数据查询 请求体")
public class TaskDurationDayStatQueryReq extends TaskDayStatQueryReq {
    private static final long serialVersionUID = 1L;

}
