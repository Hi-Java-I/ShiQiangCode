package com.naiterui.ehp.bs.doctor.vo.medication;

import io.swagger.annotations.ApiModelProperty;

/**
 * 药品联想搜索对象
 * @author lichaopi
 */
public class MedicationAssociationVO {

    @ApiModelProperty(value = "显示名称")
    private String name;

    @ApiModelProperty(value = "小七指数,小七指数为0时，就是不显示(如:'小七指数：0',这样不需要显示了)")
    private String drCommission;

    @ApiModelProperty(value = "市场积分,市场积分为0时，就是不显示")
    private String marketPoint;

    @ApiModelProperty(value = "是否显示小七指数或市场积分0:不显示,1:小七指数,2:市场积分，3：显示病历数据收集")
    private Integer showCommission;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDrCommission() {
        return drCommission;
    }

    public void setDrCommission(String drCommission) {
        this.drCommission = drCommission;
    }

    public String getMarketPoint() {
        return marketPoint;
    }

    public void setMarketPoint(String marketPoint) {
        this.marketPoint = marketPoint;
    }

    public Integer getShowCommission() {
        return showCommission;
    }

    public void setShowCommission(Integer showCommission) {
        this.showCommission = showCommission;
    }

}
