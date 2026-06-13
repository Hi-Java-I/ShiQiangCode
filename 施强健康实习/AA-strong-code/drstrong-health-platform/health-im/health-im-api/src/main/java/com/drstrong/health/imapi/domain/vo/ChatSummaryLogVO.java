package com.drstrong.health.imapi.domain.vo;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Accessors(chain = true)
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatSummaryLogVO {

    @ApiModelProperty(value = "修改人姓名" )
    private String name;

    /**=================================================================
     * @see com.drstrong.health.imapi.domain.dto.ChatSummaryLogDTO
     */

    @ApiModelProperty(value = " 聊天小结ID" )
    private String chatSummaryId;

    @ApiModelProperty(value = "内容" )
    private String contents;

    @ApiModelProperty(value = "1 医生，0患者，6销售， 7 医助" )
    private Integer createByIdentityType;

    @ApiModelProperty(value = "环信username  即平台的用户id" )
    private Long createBy;

    @ApiModelProperty(value = "修改时间" )
    private Date createAt;

    @ApiModelProperty(value = "是否首次更新记录" )
    private Boolean firstUpdate;
}
