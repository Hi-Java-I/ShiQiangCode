package cn.strong.letao.work.order.model.response.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/11/2 11:00
 */
@ApiModel("工单业务类型对应的待分配工单数 返回结果")
@Data
public class GroupToBeAllocateNumRespDto implements Serializable {

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("待分配工单数")
    private Long toBeAllocateNum;

}
