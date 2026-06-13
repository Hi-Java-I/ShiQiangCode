package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.recommend.SkuInfo;
import com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.RecomItemParamVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/8/1 10:04
 * @ClassName: VirtualCombinationMqMsg
 * @Description : 虚拟推荐方消息体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("虚拟推荐方消息体")
public class VirtualCombinationMqMsg extends BaseMessage {

    @ApiModelProperty("虚拟推荐方SN")
    private String virtualCombinationSn;

    @ApiModelProperty("治疗方案父SN")
    private String parentInstanceSn;

}
