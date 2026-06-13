package com.naiterui.ehp.bs.emr.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 生活方式VO
 * </p>
 *
 * @author zkp
 * @since 2021-10-26
 */

@ApiModel(value = "LifeStyleRecordVO", description = "生活方式VO")
@Builder
@Data
public class LifeStyleRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 用户ID
     */
    @ApiModelProperty(value = "userId")
    private Long userId;

    /**
     * 是否吸烟 0:从不 1:偶尔 2:经常 3:已戒 
     */
    @ApiModelProperty(value = "是否吸烟 0:从不 1:偶尔 2:经常 3:已戒 ")
    private Integer smoke;

    /**
     * 是否饮酒 0:从不 2:偶尔 2:经常 3:已戒
     */
    @ApiModelProperty(value = "是否饮酒 0:从不 2:偶尔 2:经常 3:已戒 ")
    private Integer drink;

    /**
     * 运动习惯 0:不运动 1:1~3次 2:4~7次 3：>7次
     */
    @ApiModelProperty(value = "运动习惯 0:不运动 1:1~3次 2:4~7次 3：>7次 ")
    private Integer sport;

    /**
     * 睡眠时长 0:<3小时 1:3~6小时 2:6~8小时 3:>8小时
     */
    @ApiModelProperty(value = "睡眠时长 0:<3小时 1:3~6小时 2:6~8小时 3:>8小时")
    private Integer sleep;

    @ApiModelProperty(value = "记录日期")
    private String recordDate;

}
