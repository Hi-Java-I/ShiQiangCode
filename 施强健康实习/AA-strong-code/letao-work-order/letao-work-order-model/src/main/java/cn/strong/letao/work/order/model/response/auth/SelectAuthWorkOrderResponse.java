package cn.strong.letao.work.order.model.response.auth;

import cn.strong.letao.work.order.model.response.SelectWorkOrderResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2022/10/24 18:09
 */
@ApiModel("查询用户工单详情响应")
@EqualsAndHashCode(callSuper = true)
@Data
public class SelectAuthWorkOrderResponse extends SelectWorkOrderResponse {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("医生id")
    private Long doctorId;
}
