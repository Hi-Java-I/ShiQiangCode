package cn.strong.letao.work.order.model.request.distribute;

import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author Mars
 * @date 2023/11/2 13:50
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("保存分配结果请求")
@Data
public class DistributeSaveReq extends WorkOrderEventReq {
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "分配保存参数列表不能为空")
    @ApiModelProperty(value = "分配保存参数列表", required = true)
    private List<DistributeSaveDTO> distributeSaveList;
}
