package com.drstrong.health.im.domain.vo;


import cn.hutool.core.util.StrUtil;
import com.drstrong.health.im.constants.CommonConstant;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


@ApiModel
@Accessors(chain = true)
@Data
public class PushConfigVO {

    @ApiModelProperty("1-患者 2-医生 3-BD 4-健管 参考AccountTypeEnum")
    private Integer accountType;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("接收新消息通知：0-关闭  1-打开  默认打开")
    private Integer pushSwitch;

    @ApiModelProperty("免打扰模式开关：0-关闭  1-打开  默认关闭")
    private Integer noDisturbingSwitch;

    @ApiModelProperty("免打扰具体值  格式：22:00-7:00")
    private String noDisturbingDetail;

    @ApiModelProperty("免打扰具体值 开始时间 格式：22:00")
    private String noDisturbingDetailBegin;

    @ApiModelProperty("免打扰具体值 结束时间 格式：07:00")
    private String noDisturbingDetailEnd;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private Date changedAt;

    public PushConfigVO setNoDisturbingDetail(String noDisturbingDetail) {
        this.noDisturbingDetail = noDisturbingDetail;
        setNoDisturbingDetailBegin(null);
        setNoDisturbingDetailEnd(null);
        return this;
    }

    public PushConfigVO setNoDisturbingDetailBegin(String noDisturbingDetailBegin) {
        if (StrUtil.isNotEmpty(noDisturbingDetailBegin)) {
            this.noDisturbingDetailBegin = noDisturbingDetailBegin;
            return this;
        }
        String[] split = getNoDisturbingDetailSplit(noDisturbingDetail);
        if (split.length == 2) {
            this.noDisturbingDetailBegin = split[0];
        }
        return this;
    }

    public PushConfigVO setNoDisturbingDetailEnd(String noDisturbingDetailEnd) {

        if (StrUtil.isNotEmpty(noDisturbingDetailEnd)) {
            this.noDisturbingDetailEnd = noDisturbingDetailEnd;
            return this;
        }

        String[] split = getNoDisturbingDetailSplit(noDisturbingDetail);

        if (split.length == 2) {
            this.noDisturbingDetailEnd = split[1];
        }
        return this;
    }

    private String[] getNoDisturbingDetailSplit(String noDisturbingDetail) {
        if (StrUtil.isNotEmpty(noDisturbingDetail)) {
            return noDisturbingDetail.split("-");
        } else {
            return CommonConstant.NO_DISTURBING_DETAIL_DEFAULT.split("-");
        }
    }
}
