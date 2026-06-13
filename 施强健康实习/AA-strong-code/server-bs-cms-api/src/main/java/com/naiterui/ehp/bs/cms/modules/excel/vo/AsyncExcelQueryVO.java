package com.naiterui.ehp.bs.cms.modules.excel.vo;

import com.drstrong.health.order.model.request.PageRequestVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AsyncExcelQueryVO extends PageRequestVO implements Serializable {
    @ApiModelProperty("用户ID")
    private Long createdId;

    @ApiModelProperty("用户名")
    private String createdBy;
}
