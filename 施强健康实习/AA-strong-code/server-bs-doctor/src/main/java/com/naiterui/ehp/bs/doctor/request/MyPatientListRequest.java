package com.naiterui.ehp.bs.doctor.request;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;

/**
 * @Author andy
 * @CDate 2024/12/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MyPatientListRequest {

    @ApiModelProperty("患者名搜索key")
    private String patientSearchKey;

    @ApiModelProperty("当前页码")
    private Integer pageNo = 1;

    @ApiModelProperty("每页条数")
    private Integer pageSize = 20;

    @ApiModelProperty("医生Id")
    @NotNull(message = "医生Id不能为空")
    private Long doctorId;

    @ApiModelProperty("查询开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @ApiModelProperty("查询结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @NotNull(message = "请输入搜索类型")
    @Max(value = 3, message = "搜索类型：1注册时间，2用药到期时间，3未建档")
    @Min(value = 1, message = "搜索类型：1注册时间，2用药到期时间，3未建档")
    private Integer type;

    @ApiModelProperty("通过项目ID进行患者列表筛选,-1表示其他")
    private Long projectId;

    @ApiModelProperty("是否仅搜索完善信息的患者")
    private Boolean onlySearchCompleteInfo;

    /**
     * 校验参数
     */
    public void checkParam() {
        if (type != 3) {
            Ensure.that(startDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            Ensure.that(endDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            //结束时间取当前的最后一刻
            this.endDate = DateUtil.endOfDay(this.endDate);
        }
    }

    public Date getStartDate() {
        if (Objects.isNull(startDate)) {
            return null;
        }
        return Date.from(startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

    public Date getEndDate() {
        if (Objects.isNull(endDate)) {
            return null;
        }
        return Date.from(endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().atTime(23, 59, 59, 999999999).atZone(ZoneId.systemDefault()).toInstant());
    }
}