package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import java.util.List;

import com.naiterui.ehp.bs.cms.modules.user.vo.SelectPharmacistVO;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

@Data
public class VerifyIdentityVO {

    public static final int STATUS_SUCCEED = 0;
    public static final int STATUS_NEED = 1;

    @ApiModelProperty(value = "校验状态 0:成功 1:需要填写身份")
    private Integer status;

    @ApiModelProperty(value = "药师列表")
    private List<SelectPharmacistVO> list;

}
