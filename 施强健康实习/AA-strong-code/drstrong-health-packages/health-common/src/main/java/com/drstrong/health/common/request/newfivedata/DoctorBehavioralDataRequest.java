package com.drstrong.health.common.request.newfivedata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("医生行为数据查询request")
public class DoctorBehavioralDataRequest {

    @ApiModelProperty("BD erpId")
    private String erpId;

    @ApiModelProperty("BD erpId")
    private Long bdId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("销售代表id,组织架构id拼接")
    private String content;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

    @ApiModelProperty("绑定数据类型0:无绑定，1:绑定")
    private Integer bindDataType;
    @ApiModelProperty(value = "BD服务患者工单类型",hidden = true)
    private List<Integer> bdServicePatientWorkOrderType;

    @ApiModelProperty(value = "健管服务患者工单类型",hidden = true)
    private List<Integer> daServicePatientWorkOrderType;

    @ApiModelProperty(value = "ck_dwd库名", hidden = true)
    private String dwFiveItemDataLibrary;

    @ApiModelProperty(value = "ck_ehp库名", hidden = true)
    private String ehpLibrary;

    @ApiModelProperty(value = "doctorAssistant",hidden = true)
    private String doctorAssistantLibrary;

}
