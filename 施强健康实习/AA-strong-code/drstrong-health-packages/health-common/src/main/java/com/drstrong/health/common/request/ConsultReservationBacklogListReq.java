package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/11/13 10:38
 * @ClassName: ConsultReservationBacklogListReq
 * @Description : 医生工作台【电话咨询/视频咨询】待办请求对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【电话咨询/视频咨询】待办请求对象")
public class ConsultReservationBacklogListReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("搜索关键字")
    private String searchKey;

    @ApiModelProperty("电话咨询/视频咨询状态")
    private Integer consultReservationStatus;

    /**
     * @see com.drstrong.health.common.enums.BacklogBusinessTypeEnum
     */
    @ApiModelProperty("医生待办类型")
    private Integer backlogBusinessType;

    @ApiModelProperty("搜索开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("搜索结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
