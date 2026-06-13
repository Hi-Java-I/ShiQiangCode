/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo.family;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**

 * @since 2.16
 */
@ApiModel(value = "FamilyInitVO", description = "家庭成员初始化VO")
public class FamilyInitVO implements Serializable {
    
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 2372760948791498447L;

    @ApiModelProperty(value = "是否有本人信息")
    private boolean hasSelf;

    @ApiModelProperty(value = "本人信息")
    private FamilyVO selfInfo;


    public boolean isHasSelf() {
        return hasSelf;
    }


    public void setHasSelf(boolean hasSelf) {
        this.hasSelf = hasSelf;
    }

    public FamilyVO getSelfInfo() {
        return selfInfo;
    }

    public void setSelfInfo(FamilyVO selfInfo) {
        this.selfInfo = selfInfo;
    }

}
