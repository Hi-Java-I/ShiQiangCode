package cn.strong.letao.work.order.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * BD管理查询部门工单统计响应模型.
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 10:40.
 */
@Data
public class BdManagerDeptWorkStatResponse implements Serializable {

    @ApiModelProperty("工单状态统计")
    private State state;
    @ApiModelProperty("工单处理用时统计")
    private List<ProcessTimeStatResponse> processTime;

    @Data
    public static class State extends BdWorkOrderStatResponse {
    }

    @Data
    public static class ProcessTimeStatResponse implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("区间名称，如：0.5小时以内，0.5小时-2小时，2小时以上")
        private String sectionName;

        @ApiModelProperty("处理完成工单数量")
        private Integer num;
    }

    public BdManagerDeptWorkStatResponse() {
        this.state = new State();

        this.processTime = new ArrayList<>();
    }
}
