package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("组织信息对象")
public class DeptInfoItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("组织ID")
    private Long deptId;

    @ApiModelProperty("组织名称")
    private String deptName;
}
