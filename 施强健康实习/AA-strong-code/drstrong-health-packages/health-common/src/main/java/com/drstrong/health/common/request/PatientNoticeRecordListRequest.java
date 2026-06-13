package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台患者通知记录列表请求对象")
public class PatientNoticeRecordListRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int DFT_CUR_PAGE = 1;
    private static final int DFT_PAGE_SIZE = 10;
    public static final int DEFAULT_LIMIT_MAX_SIZE = 1000;

    @ApiModelProperty("分页页码，从1开始")
    private Integer pageNo = DFT_CUR_PAGE;

    @ApiModelProperty("分页大小，默认每页10条记录")
    private Integer pageSize = DFT_PAGE_SIZE;

    @ApiModelProperty("通知记录ids")
    private List<Long> patientNoticeRecordIds;

    @ApiModelProperty("患者ucId")
    private Long ownerUcUserId;

    @ApiModelProperty("公告类型(2-医生更新门诊时间,3-医生发布公告)")
    private Integer noticeType;

    @ApiModelProperty("是否已读: 0-未读,1-已读")
    private Integer readFlag;

    @ApiModelProperty("最大查询数据")
    private Integer limit = DEFAULT_LIMIT_MAX_SIZE;

}
