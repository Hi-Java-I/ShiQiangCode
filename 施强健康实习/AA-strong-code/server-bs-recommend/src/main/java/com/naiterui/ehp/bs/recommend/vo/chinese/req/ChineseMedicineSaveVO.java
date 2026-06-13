package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 中药材开方时的保存参数
 *
 * @author liuqiuyi
 * @date 2022/12/19 9:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("中药材开方时的保存参数")
public class ChineseMedicineSaveVO implements Serializable {
    private static final long serialVersionUID = -5372270440245893437L;

    @ApiModelProperty("药材id")
    @NotNull(message = "药材id不能为空")
    private Long medicineId;

    @ApiModelProperty("克数")
    @NotNull(message = "克数值不能为空")
    private BigDecimal gram;
}
