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
import java.util.List;

/**
 * @author huangpeng
 * @description QueryDoctorBacklogReq
 * @since 2025/5/6
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台待办请求对象")
public class QueryDoctorBacklogReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    public static final Integer SORTBY_CREATETIME_DESC = 0;

    public static final Integer SORTBY_CREATETIME_ASC = 1;

    public static final Integer SORTBY_EXPIREDTIME_DESC = 2;

    public static final Integer SORTBY_EXPIREDTIME_ASC = 3;

    @ApiModelProperty("待办状态")
    private Integer backlogStatus;

    @ApiModelProperty("待办状态")
    private List<Integer> backlogStatusList;

    @ApiModelProperty("待办业务类型")
    private List<Integer> backlogBusinessTypeList;

    @ApiModelProperty("医生UCID")
    private Long doctorUcId;

    @ApiModelProperty("患者UCID")
    private List<Long> ucPatientIds;

    @ApiModelProperty("业务ID")
    private List<Long> bussinessIdList;

    @ApiModelProperty("待办搜索开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date searchStartTime;

    @ApiModelProperty("待办搜索结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date searchEndTime;

    @ApiModelProperty("0-创建时间倒序,1-创建时间正序,2-失效时间倒序,3-失效时间正序")
    private Integer sortType = SORTBY_CREATETIME_DESC;
}
