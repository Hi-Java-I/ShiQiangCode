package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/22 15:37
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("中药材处方保存前校验入参")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicineSaveCheckRequest implements Serializable {
    private static final long serialVersionUID = 438128364884795151L;

    @ApiModelProperty("开具的药材信息")
    @Valid
    @NotNull(message = "开具的药材信息不能为空")
    private List<ChineseMedicineSaveVO> medicineGramInfoList;
}
