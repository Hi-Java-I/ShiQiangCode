package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/4
 * @Description:
 */
@Data
@ApiModel(value = "代表换绑入参")
public class ModifyClientVO implements Serializable{
    private static final long serialVersionUID = 1092473967532707925L;

    /**
     * 是否选择绑定员工
     */
    public static final String SELECT_REPRESENT = "Y";

    public static final String NOT_SELECT_REPRESENT = "N";

    @ApiModelProperty(value = "换绑后员工茴茴编号")
    private Long newRepresentId;
    @ApiModelProperty(value = "换绑前员工茴茴编号")
    private Long oldRepresentId;
    @ApiModelProperty(value = "换绑后员工ERP编号")
    private String newRepresentErpId;
    @ApiModelProperty(value = "客户茴茴编号")
    private Set<Long> clientIdList;

    @NotNull(message = "有无绑定不能为空")
    @ApiModelProperty(value = "有无绑定 有-Y，无-N")
    private String bindCheck;

    private Long ucUserId;

}
