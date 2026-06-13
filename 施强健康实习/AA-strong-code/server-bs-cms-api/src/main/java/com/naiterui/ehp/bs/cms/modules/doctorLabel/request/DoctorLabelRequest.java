package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/1/13
 */
@Data
@ApiModel(value = "DoctorLabelRequest", description = "批量新增/删除医生标签请求参数")
public class DoctorLabelRequest extends LabelBaseRequest {

    @ApiModelProperty(value = "医生id数组", required = true)
    private List<Long> doctorIdList;

}
