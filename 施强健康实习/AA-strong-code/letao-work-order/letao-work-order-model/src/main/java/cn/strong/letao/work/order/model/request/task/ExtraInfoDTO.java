package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.dto.RemindersDTO;
import cn.strong.letao.work.order.model.dto.RepeatEventDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 存workorder_info：extra_info
 * @author szz
 * @date 2023/6/1 9:44
 */
@ApiModel("业务扩展信息")
@Data
public class ExtraInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "附件列表")
    private List<Message> messages;
    @ApiModel("附件信息")
    @Data
    public static class Message implements Serializable {
        @ApiModelProperty(value = "附件唯一标识")
        private String id;

        @ApiModelProperty(value = "附件标题")
        private String title;

        @ApiModelProperty(value = "附件链接")
        private String url;

        @ApiModelProperty(value = "是否已删除：true-是；false-否")
        private Boolean isDeleted;

        @ApiModelProperty(value = "类型")
        private String type;

        @ApiModelProperty("创建时间开始值，格式：yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdOn = LocalDateTime.now();

        @ApiModelProperty("文件大小")
        private String fileSize;

        @ApiModelProperty("创建人名称")
        private String creatorName;

        @ApiModelProperty("资源ID")
        private String resId;
    }

    @ApiModelProperty(value = "重复事件对象")
    private RepeatEventDTO repeatEvent;

    @ApiModelProperty(value = "提醒信息对象")
    private RemindersDTO reminders;

    @ApiModelProperty(value = "个人日程分组id")
    private Long personScheduleGroupId;
}
