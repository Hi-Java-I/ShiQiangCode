package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@ApiModel("医生团队明细数据入参")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamCommonRequest {

//    @ApiModelProperty(value = "参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：101-患者数 102-问诊数 103-处方数 104-问卷收集数 105-复诊预约数 106-服务患者数 107-案例分享数")
//    private Integer dataType = 0;
//
//    @ApiModelProperty(value = "时间类型 0:自定义 1：今日(默认)，2：昨日，3：本周，4：上周，5：本月，6：上月 10：累计  参考枚举类 com.drstrong.health.common.enums.DateTypeEnum")
//    private Integer dateType = 1;

    @ApiModelProperty(value = "参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：102-问诊数 103-处方数 104-问卷收集数 107-案例分享数")
    private Integer dataType;

    @ApiModelProperty(value = "分页参数")
    private Integer page = 1;

    @ApiModelProperty(value = "分页参数")
    private Integer pageSize = 10;

    @ApiModelProperty(value = "医生团队ID")
    @NotNull(message = "医生团队ID不能为空")
    private Long teamId;

    @ApiModelProperty(value = "医生ids")
    private List<Long> doctorIds;

    @ApiModelProperty(value = "自定义筛选开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "自定义筛选结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核")
    private Integer businessStatus;

    @ApiModelProperty(value = "ck库名", hidden = true)
    private String dwFiveItemDataLibrary;

    @ApiModelProperty(value = "ehp库名", hidden = true)
    private String ehpLibrary;

    public void dealDbEnv(String dwFiveItemDataLibrary, String ehpLibrary) {
        this.dwFiveItemDataLibrary = dwFiveItemDataLibrary;
        this.ehpLibrary = ehpLibrary;
    }

}
