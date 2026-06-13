package cn.strong.letao.work.order.model.dto;

import cn.strong.letao.work.order.constants.task.TaskMsgTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@ApiModel("消息模板")
@Data
public class MessageInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("消息基础信息")
    private MessageBaseInfoDTO messageBaseInfoDTO;

    /**
     * key需要和{@link TaskMsgTypeEnum}保持一致
     * */
    @ApiModelProperty("消息模板集合")
    private Map<Integer,MessageDTO> messageDTOList;
}
