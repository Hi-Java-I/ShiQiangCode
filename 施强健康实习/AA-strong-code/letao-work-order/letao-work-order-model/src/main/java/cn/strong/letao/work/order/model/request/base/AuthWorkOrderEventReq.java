package cn.strong.letao.work.order.model.request.base;

import cn.strong.model.auth.BaseUserInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public abstract class AuthWorkOrderEventReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "事件名称", required = true)
    String eventName;

    @ApiModelProperty(value = "用户信息", required = true)
    BaseUserInfo baseUserInfo;
}
