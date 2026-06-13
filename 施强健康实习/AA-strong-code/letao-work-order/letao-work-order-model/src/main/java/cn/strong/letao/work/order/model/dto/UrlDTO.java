package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("跳转路由信息对象")
@Data
public class UrlDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("跳转类型：0-默认；1-web；2-h5；3-pad；4-app")
    private Integer type;

    @ApiModelProperty("跳转路由")
    private String url;

    @ApiModelProperty("当url为空时的提示文案")
    private String msg;

}
