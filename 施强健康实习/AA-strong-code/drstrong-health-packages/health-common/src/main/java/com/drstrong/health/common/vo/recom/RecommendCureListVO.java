package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/8/21 17:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊列表中处方信息的VO")
public class RecommendCureListVO implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final Integer LABEL_TYPE_NOT_BUY = 0;
    public static final Integer LABEL_TYPE_BUY = 1;

    @ApiModelProperty("标签类型 0-未购买标签，1-已购买标签")
    private Integer labelType;

    @ApiModelProperty("最近一次已购买处方的时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastBuyRecommendTime;

    @ApiModelProperty("联合处方编号")
    private List<String> recommendParentSnList;
}
