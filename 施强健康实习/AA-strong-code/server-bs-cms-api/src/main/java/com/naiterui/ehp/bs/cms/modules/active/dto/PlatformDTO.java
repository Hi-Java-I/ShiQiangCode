package com.naiterui.ehp.bs.cms.modules.active.dto;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zws
 * xxl-job接收参数
 * 平台，连接友盟信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlatformDTO {
    @ApiModelProperty(value = "友盟appKeyParam")
    private List<String> appKeyParam;

    @ApiModelProperty(value = "统计日期")
    private String statDate;

    private String startDate;

    private String endDate;

    @ApiModelProperty(value = "统计类型 1-日活 2-月活")
    private Integer activeType;

    @ApiModelProperty(value = "客户端类型 1-患者端，2-医生端，3-销售端")
    private Integer platformType;

    public PlatformDTO copy(String statDate) {
        PlatformDTO platformDTO = new PlatformDTO();
        platformDTO.setAppKeyParam(this.appKeyParam);
        platformDTO.setStatDate(statDate);
        platformDTO.setStartDate(CharSequenceUtil.EMPTY);
        platformDTO.setEndDate(CharSequenceUtil.EMPTY);
        platformDTO.setActiveType(this.activeType);
        platformDTO.setPlatformType(this.platformType);
        return platformDTO;
    }
}
