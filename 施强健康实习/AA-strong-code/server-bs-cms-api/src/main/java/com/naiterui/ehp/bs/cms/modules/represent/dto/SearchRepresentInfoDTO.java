package com.naiterui.ehp.bs.cms.modules.represent.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "搜索员工信息")
public class SearchRepresentInfoDTO {
    @ApiModelProperty(value = "员工Id")
    private Long representId;
    @ApiModelProperty(value = "员工姓名(格式：姓名(erpId))")
    private String representName;
}