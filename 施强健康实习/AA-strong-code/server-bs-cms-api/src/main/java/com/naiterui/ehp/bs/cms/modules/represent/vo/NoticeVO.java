package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 公告推送
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "NoticeVO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NoticeVO {

    @ApiModelProperty(value = "1审批通过  2不通过 ")
    private Integer successFlag;


    @ApiModelProperty(value = "业务id")
    private String businessId;
}
