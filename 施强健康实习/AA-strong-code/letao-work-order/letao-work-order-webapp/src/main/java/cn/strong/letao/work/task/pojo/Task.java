package cn.strong.letao.work.task.pojo;

import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import lombok.Data;

import java.util.List;

@Data
public class Task {
    private TaskInfo workorderInfo;
    private List<WorkOrderProcessingLogRespDto> workorderProcess;
}
