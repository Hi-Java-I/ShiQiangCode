/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo.family.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author fanguoping E-mail:mantianxing@naiterui.com 
 * @since 2.16
 */
@ApiModel(value = "RelationFamilyParamVO", description = "关联家庭成员VO")
public class RelationFamilyParamVO {
    @ApiModelProperty(value = "家庭成员信息")
    private FamilyParamVO memberParamVO;
    @ApiModelProperty(value = "本人信息")
    private FamilyParamVO selfParamVO;

    public FamilyParamVO getMemberParamVO() {
        return memberParamVO;
    }

    public FamilyParamVO getSelfParamVO() {
        return selfParamVO;
    }

    public void setMemberParamVO(FamilyParamVO memberParamVO) {
        this.memberParamVO = memberParamVO;
    }

    public void setSelfParamVO(FamilyParamVO selfParamVO) {
        this.selfParamVO = selfParamVO;
    }
}
