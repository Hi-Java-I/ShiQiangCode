package com.drstrong.health.user.dto.request.remarkInfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author liping
 * @since 2022/8/9
 */
@Accessors(chain = true)
@Data
@ApiModel(value = "QueryRemarkRequest", description = "备注信息查询请求参数")
public class QueryRemarkRequest {

    @ApiModelProperty("备注人id,健管协同备注时为0")
    private Long remarkId;

    @ApiModelProperty("备注人类别：1-BD，2-协同备注/健管")
    private Integer remarkPersonType;

    @ApiModelProperty("被备注内容类别：1-名称，2-其他，3-协同备注名称")
    private Integer beRemarkType;

    @ApiModelProperty("被备注人类别：1-患者，2-医生")
    private Integer beRemarkPersonType;

    @ApiModelProperty("备注内容")
    private String beRemarkContent;

    @ApiModelProperty("备注人id")
    private List<Long> beRemarkIdList;

    @ApiModelProperty("备注人用户中心id")
    private List<Long> beRemarkUcUserIdList;

    @ApiModelProperty("bd/医助给患者备注时，为医生用户中心id")
    private Long businessId;

}
