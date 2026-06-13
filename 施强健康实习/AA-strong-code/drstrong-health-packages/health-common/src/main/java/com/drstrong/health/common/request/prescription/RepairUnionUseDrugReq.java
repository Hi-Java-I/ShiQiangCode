package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/19 9:50
 * @ClassName: RepairUnionUseDrugReq
 * @Description : 处理联合用药数据
 */
@Data
public class RepairUnionUseDrugReq {

    @ApiModelProperty("处方编号List")
    private List<String> prescriptionSnList;

    @ApiModelProperty("业务类型")
    private Integer businessType;
}
