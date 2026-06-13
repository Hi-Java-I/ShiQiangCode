package cn.strong.letao.work.order.model.response.privatechat;

import cn.strong.letao.work.order.model.response.SelectWorkOrderResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/26 11:31.
 */
@Data
public class SelectPrivateChatWorkOrderResponse extends SelectWorkOrderResponse {
    @ApiModelProperty("工单所属会话ID")
    private String sessionId;
}
