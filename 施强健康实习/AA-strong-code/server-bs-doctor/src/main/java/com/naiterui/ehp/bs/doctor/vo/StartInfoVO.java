package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "StartInfoVO", description = "医生APP端启动页数据接")
public class StartInfoVO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5402550386931767588L;
    /**
     * 启动图
     */
    @ApiModelProperty(value = "启动图")
    private List<BannerVO> startup;

    public StartInfoVO(List<BannerVO> startup) {
        this.startup = startup;
    }

    public List<BannerVO> getStartup() {
        return startup;
    }

    public void setStartup(List<BannerVO> startup) {
        this.startup = startup;
    }
}
