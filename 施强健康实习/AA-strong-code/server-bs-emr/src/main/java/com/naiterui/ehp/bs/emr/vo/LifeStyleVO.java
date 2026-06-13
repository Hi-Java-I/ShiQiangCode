package com.naiterui.ehp.bs.emr.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author zws
 */
@ApiModel(value = "LifeStyleVO", description = "生活方式VO(健康档案)")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LifeStyleVO implements Serializable {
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

    /**
     * 上传人id
     */
    @ApiModelProperty(value = "上传人id")
    private Long changedBy;

    /**
     * 上传人姓名
     * */
    @ApiModelProperty(value = "上传人姓名")
    private String changedName;

    public String getChangedName() {
        if (!Objects.equals(this.changedBy, this.userId) && this.changedBy!=0) {
            return "医生助手-" + this.changedName;
        }
        return changedName;
    }
}
