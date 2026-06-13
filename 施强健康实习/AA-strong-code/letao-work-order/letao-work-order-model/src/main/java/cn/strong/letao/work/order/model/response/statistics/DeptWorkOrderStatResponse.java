package cn.strong.letao.work.order.model.response.statistics;

import cn.strong.letao.work.order.vo.statistics.BusinessTypeWorkOrderVO;
import cn.strong.letao.work.order.vo.statistics.DurationStatVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2022/9/23 0:20
 */
@ApiModel("部门工单统计 响应")
@Data
public class DeptWorkOrderStatResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("不同业务类型的工单统计列表")
    private List<BusinessTypeWorkOrderVO> businessTypeWorkOrderList;

    @ApiModelProperty("工单处理时长统计列表")
    private List<DurationStatVO> durationStatList;

}
