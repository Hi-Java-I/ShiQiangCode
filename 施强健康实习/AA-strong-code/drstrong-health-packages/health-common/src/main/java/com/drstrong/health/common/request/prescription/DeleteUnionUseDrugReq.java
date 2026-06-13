package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/19 21:50
 * @ClassName: DeleteUnionUseDrugReq
 * @Description : 删除联合用药列表记录Req
 */
@Data
public class DeleteUnionUseDrugReq {

    @ApiModelProperty("联合用药列表记录Ids")
    private List<Long> unionUseDrugIds;
}
