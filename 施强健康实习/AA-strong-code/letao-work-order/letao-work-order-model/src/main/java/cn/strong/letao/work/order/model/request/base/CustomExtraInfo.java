package cn.strong.letao.work.order.model.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 自定义工单扩展字段 json
 */
@Data
public class CustomExtraInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "附件，最多支持9份")
    private List<CustomExtraInfo.Message> messages;

    @ApiModelProperty("是否需要上传凭证，true:是; false:否")
    private Boolean needVoucher;

    @Data
    public static class Message implements Serializable {
        @ApiModelProperty(value = "消息内容，类型为文本时有值")
        private String content;
        @ApiModelProperty(value = "消息类型，可选值 txt:文本;img:图片;audio:语音;video:视频;")
        private String type;
        @ApiModelProperty(value = "媒体类消息url，类型为图片、语音、视频时有值")
        private String url;
        @ApiModelProperty(value = "标题，一般为文件名称")
        private String title;
    }

    private String remark;

}
