package cn.strong.letao.work.order.model.request.update;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: UpdateWorkInfoReq
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-27 11:38
 **/
@Data
@ApiModel("更新工单参数列表")
public class UpdateWorkInfoReq implements Serializable {

    @ApiModelProperty(value = "id")
    @NotNull(message = "更新id不能为空")
    private Long taskId;


    @ApiModelProperty(value = "标题")
    private String title;


    @ApiModelProperty(value = "优先级")
    private Integer priority;


    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;


    @ApiModelProperty(value = "结束时间")
    private LocalDateTime completeTime;


    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "父任务")
    private Long parentId;

    @ApiModelProperty(value = "附件内容")
    private List<MessageContent> extraInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MessageContent implements Serializable {
        private static final long serialVersionUID = 1L;

        private String content;

        private String type;

        private String url;
    }
}
