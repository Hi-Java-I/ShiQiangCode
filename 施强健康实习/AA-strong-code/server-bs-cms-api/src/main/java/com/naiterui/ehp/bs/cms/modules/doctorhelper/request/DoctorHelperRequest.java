package com.naiterui.ehp.bs.cms.modules.doctorhelper.request;

import com.drstrong.health.order.model.request.PageRequestVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zzw
 * @since 2023/7/27
 */
@Data
@ApiModel(value = "DoctorHelperRequest", description = "医生辅助号请求实体")
public class DoctorHelperRequest {

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("账号状态0：正常、1：禁用")
    private Integer accountStatus;

    @ApiModelProperty("分页页码，从1开始")
    private Integer pageNum = 1;

    @ApiModelProperty("分页大小，默认每页10条记录")
    private Integer pageSize = 10;

}
