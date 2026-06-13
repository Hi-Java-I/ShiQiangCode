package com.naiterui.ehp.bs.emr.vo.health;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lx
 * @date 2022/4/20 17:12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class DiseaseHistoryVO {
    @ApiModelProperty("标题的名字")
    private String name;

    @ApiModelProperty("key")
    private String key;

    @ApiModelProperty("库中存的值")
    private List<String> chooseValues;

    @ApiModelProperty("所有疾病列表")
    private List<NameValueVO> children;

    @ApiModelProperty("自定义疾病内容")
    private NameValueVO textInfo;
}
