package cn.strong.letao.work.order.model.request.stat;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 工单日周月统计数据查询 请求体
 * @author: dongzhengbei
 * @since: 2022.07.22 15:12
 */
@Data
@ApiModel("工单日周月统计数据查询 请求体")
public class WorkOrderDayWeekMonthStatQueryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户/部门id列表")
    private List<Long> userIds;

    @ApiModelProperty("用户/部门id")
    private Long userId;

    @ApiModelProperty("ERP编号列表，用于转换为userIds")
    private List<String> erpSns;

    @ApiModelProperty("ERP编号，用于转换为userId")
    private String erpSn;

    @ApiModelProperty("用户类型（1-BD 2-三级部门（最小层级部门） 3-下级部门数据汇总）23-本部门及子部门的汇总")
    @NotNull(message = "用户类型不能为空")
    private Integer userType;

    @ApiModelProperty("用户类型列表")
    private List<Integer> userTypes;

    @ApiModelProperty("时间类型（1-日 2-周 3-月）")
    @NotNull(message = "时间类型不能为空")
    private Integer statType;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天)，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDate;

    @ApiModelProperty("统计时间，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDateFrom;

    @ApiModelProperty("统计时间，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDateTo;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单类型列表")
    private List<Integer> businessTypes;
}
