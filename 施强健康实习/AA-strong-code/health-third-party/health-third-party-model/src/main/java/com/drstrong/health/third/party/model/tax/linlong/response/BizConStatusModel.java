package com.drstrong.health.third.party.model.tax.linlong.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 19:38
 */
@Data
@ApiModel(description = "业务协议状态")
public class BizConStatusModel implements Serializable {

    private static final long serialVersionUID = -8219392443675782931L;

    @ApiModelProperty("申请数")
    private Integer totalCount;

    @ApiModelProperty("成功数")
    private Integer successCount;

    @ApiModelProperty("失败数")
    private Integer failCount;
}
