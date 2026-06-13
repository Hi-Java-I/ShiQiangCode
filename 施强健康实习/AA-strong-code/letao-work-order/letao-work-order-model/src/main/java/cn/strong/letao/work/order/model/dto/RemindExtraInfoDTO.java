package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("提醒扩展信息对象")
@Data
public class RemindExtraInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "生产者唯一标识不能为空")
    @ApiModelProperty(value = "生产者唯一标识", required = true)
    private String producerCode;

    @NotBlank(message = "消息业务码不得为空")
    @Size(max = 100, message = "消息业务码过长")
    @ApiModelProperty(value = "消息业务码", required = true)
    private String msgBizCode;

    @NotEmpty(message = "推送渠道类型不得为空")
    @ApiModelProperty(value = "推送渠道类型", required = true)
    private Set<String> channelTypes;

    @Size(max = 50, message = "消息标题过长")
    @NotBlank(message = "消息标题不得为空")
    @ApiModelProperty(value = "消息标题", required = true)
    private String title;

    @NotBlank(message = "消息内容格式不得为空")
    @ApiModelProperty(value = "消息内容格式", required = true)
    private String contentFormat;

}
