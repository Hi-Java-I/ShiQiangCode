package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("工单分配保存对象")
@Data
public class DistributeSaveDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "工单所属用户的ERP员工号", required = true)
    private String belongUserErpSn;

    @ApiModelProperty(value = "工单所属用户ID", required = true)
    private Long belongUserId;

    @ApiModelProperty(value = "工单所属用户姓名", required = true)
    private String belongUserName;

    @ApiModelProperty("是否为转交分配：true-是；false-否，默认为非转交分配")
    private Boolean hasTransmit;

}
