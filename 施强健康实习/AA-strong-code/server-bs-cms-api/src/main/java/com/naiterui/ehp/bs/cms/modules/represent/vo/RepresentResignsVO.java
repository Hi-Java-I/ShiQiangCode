package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/11/5
 * @Description:
 */
@Data
@ApiModel(value = "员工离职保存")
public class RepresentResignsVO implements Serializable {
    private static final long serialVersionUID = 320896670725596492L;
    
    @NotNull(message = "原代表茴茴编号不能为空")
    @ApiModelProperty(value = "原代表茴茴编号")
    private Long oldRepresentId;
    @ApiModelProperty(value = "现代表茴茴编号")
    private Long newRepresentId;
}