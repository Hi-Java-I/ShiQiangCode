package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 * 2023/2/14 17:02
 */
@Data
@ApiModel("用户工单数量")
public class PersonWorkOrderNumRespDto implements Serializable {

    @ApiModelProperty("erpSn")
    private String erpSn;

    @ApiModelProperty("工单数量")
    private Long num;

    @ApiModelProperty("接收人姓名")
    private String acceptorName;
}
