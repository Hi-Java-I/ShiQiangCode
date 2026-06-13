package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "删除中医常用方对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseCustomPrescriptionDelVO implements Serializable {

    private static final long serialVersionUID = 5371259264878235235L;
    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;
    @ApiModelProperty(value = "医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

}
