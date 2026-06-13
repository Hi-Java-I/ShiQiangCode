package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "诊断对象")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Diagnosis implements Serializable {
    private static final long serialVersionUID = -3322968468436156600L;

    /**
     * 最新的西医诊断编码，后续如果要修改，建议从 recommend 获取数据，不要 cms 直接查询数据库
     */
    public static final Integer WESTERN_LAST_DATA_VERSION = 1;

    @ApiModelProperty(value = "诊断ID")
    @NotNull(message = "诊断ID不能为空")
    private Long id;

    @ApiModelProperty(value = "诊断名称")
    @NotBlank(message = "诊断名称不能为空")
    private String name;

    @ApiModelProperty(value = "是否中医: 1 西医 2 中医")
    private Integer chinese;

}
