package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/18 10:31
 */
@Data
public class DiagnosticDrugsCategoryRequest implements Serializable {
    @ApiModelProperty(value = "诊断", required = true)
    private List<Integer> diagnoses;
}
