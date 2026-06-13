package com.naiterui.ehp.bs.cms.modules.drugblacklist.dto;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.Objects;

/**
 * @author zws
 */
@Data
@ApiModel("患者药品黑名单搜索")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDrugBlacklistSearchDTO {

    @ApiModelProperty("当前页数")
    @NotNull(message = "当前页数不能为空")
    private Integer pageNo;

    @ApiModelProperty("分页大小")
    @NotNull(message = "分页大小不能为空")
    private Integer pageSize;

    @ApiModelProperty("药品黑名单id")
    private Long id;

    @ApiModelProperty("患者老id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    @Max(value = 9223372036854775807L, message = "用户中心ID长度限制为19")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名、昵称")
    @Size(max = 30, message = "患者姓名/昵称限制长度为30")
    private String patientName;

    @ApiModelProperty("状态：0关闭 1开启")
    private Integer status;

    @ApiModelProperty("黑名单药品名称")
    @Size(max = 30, message = "关联商品名称限制长度为30")
    private String productName;

    @ApiModelProperty("添加开始时间")
    private Date addBeginTime;

    @ApiModelProperty("添加结束时间")
    private Date addEndTime;

    /**
     * 校验参数
     */
    public void checkParam() {
        this.setAddBeginTime(Objects.nonNull(addBeginTime) ? DateUtil.beginOfDay(addBeginTime) : null);
        this.setAddEndTime(Objects.nonNull(addEndTime) ? DateUtil.endOfDay(addEndTime) : null);
    }
}
