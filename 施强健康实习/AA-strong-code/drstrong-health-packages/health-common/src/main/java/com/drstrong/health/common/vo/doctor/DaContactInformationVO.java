package com.drstrong.health.common.vo.doctor;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zzw
 * @since 2024/4/28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DaContactInformationVO implements Serializable {

    private static final long serialVersionUID = -7113595399529864839L;

    @ApiModelProperty("线上医助")
    private ContactInformation onLineDa;

    @ApiModelProperty("线下医助")
    private ContactInformation offLineDa;

    @Data
    @Builder
    public static class ContactInformation {

        @ApiModelProperty("联系人姓名")
        private String daName;

        @ApiModelProperty("联系人电话")
        private String daMobile;

        @ApiModelProperty("值班时间")
        @JsonFormat(pattern = DateUtil.TIME_MIN_FORMAT, timezone = "GMT+8")
        private Date dutyStartTime;

        @ApiModelProperty("值班时间")
        @JsonFormat(pattern = DateUtil.TIME_MIN_FORMAT, timezone = "GMT+8")
        private Date dutyEndTime;

        @ApiModelProperty("工作状态")
        private Integer jobStatus;
    }

}
