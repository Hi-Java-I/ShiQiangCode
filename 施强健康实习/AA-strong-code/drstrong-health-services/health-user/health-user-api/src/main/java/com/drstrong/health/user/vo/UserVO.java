package com.drstrong.health.user.vo;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {

    @ApiModelProperty("用户类型")
    private Integer accountType;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("联系电话")
    private String phone;

    public String getName() {
        String description = Objects.isNull(accountType) ? "" : AccountTypeEnum.getByValue(accountType).getDescription();
        return StrUtil.isEmpty(name) ? description + ucUserId.toString() + "（暂未实名认证）" : name;
    }
}
