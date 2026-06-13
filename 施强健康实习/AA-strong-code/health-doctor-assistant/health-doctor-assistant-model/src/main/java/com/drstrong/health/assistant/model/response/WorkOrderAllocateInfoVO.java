package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@ApiModel("工单分配信息")
public class WorkOrderAllocateInfoVO {

    @ApiModelProperty("查询医生白名单类型<doctorId,类型>")
    Map<Long, Integer> whiteDoctorMap ;

    @ApiModelProperty("测试医生白名单类型<doctorId,类型>")
    List<Long> testDoctorIdList ;

    @ApiModelProperty("查询医生黑名单类型<doctorId,类型>")
    Map<Long, Integer> blackDoctorMap ;

    @ApiModelProperty("测试医生黑名单名单类型<doctorId,类型>")
    List<Long> blackDoctorIdList ;

    @ApiModelProperty("可用医助列表--对应类型<erpId,类型>")
    Map<String, Integer> usableTypeMap;

    @ApiModelProperty("坐班中医助--对应类型<erpId,类型>")
    Map<String, Integer> onDutyTypeMap;

    @ApiModelProperty("可用医助姓名--对应类型<erpId,姓名>")
    Map<String, String> assistantNameMap;
}
