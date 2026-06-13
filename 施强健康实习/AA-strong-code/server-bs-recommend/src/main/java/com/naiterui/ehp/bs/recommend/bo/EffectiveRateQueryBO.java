package com.naiterui.ehp.bs.recommend.bo;

import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.config.BigDataClickHouseConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
public class EffectiveRateQueryBO {

    private List<Integer> diagnosisTypes;
    private List<Long> diagnosisIds;
    private List<Integer> businessTypes;
    private List<String> businessCodes;


    @ApiModelProperty(value = "dw库名", hidden = true)
    private String dwLibrary;

    public void dealDbEnv(BigDataClickHouseConfig clickHouseConfig) {
        dwLibrary = clickHouseConfig.getDwFiveItemDataLibrary();
    }
    public EffectiveRateQueryBO(){
        diagnosisTypes = Lists.newArrayList();
        diagnosisIds = Lists.newArrayList();
        businessTypes = Lists.newArrayList();
        businessCodes = Lists.newArrayList();
    }
}
