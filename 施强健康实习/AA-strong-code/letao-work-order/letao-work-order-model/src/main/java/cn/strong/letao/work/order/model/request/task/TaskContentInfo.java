package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 任务内容信息
 */
@Data
public class TaskContentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "附件，最多支持9份")
    private List<TaskContentInfo.Message> messages;

    @Data
    public static class Message implements Serializable {
        @ApiModelProperty("附件唯一标识")
        private String id;

        @ApiModelProperty(value = "附件名称")
        private String title;

        @ApiModelProperty(value = "附件链接")
        private String url;
    }

    private String remark;

}
