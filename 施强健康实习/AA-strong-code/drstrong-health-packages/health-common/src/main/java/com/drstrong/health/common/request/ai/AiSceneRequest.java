package com.drstrong.health.common.request.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医患AI服务场景保存")
public class AiSceneRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("场景码")
    private List<String> sceneCodes;

    @ApiModelProperty("场景码")
    private String sceneCode;

    @ApiModelProperty("患者ucId")
    private Long patientUserId;

    @ApiModelProperty("医生ucId")
    private Long doctorUserId;

    @ApiModelProperty("场景相关业务id")
    private String businessId;

    @ApiModelProperty("场景扩展信息")
    private String sceneInfo;

    @ApiModelProperty("ai内容")
    private String aiContent;

    @ApiModelProperty("工单类型")
    private Integer workOrderBusinessType;

    @ApiModelProperty("转人工触发类型")
    private Integer toArtificialTriggerType;

    @ApiModelProperty("开启关闭状态 0-关闭 1-开启")
    private Integer openState;

    @ApiModelProperty("场景注册状态 0注册，1启用 2进行中 3结束")
    private Integer sceneState;

    @ApiModelProperty("场景注册状态 0注册，1启用 2进行中 3结束")
    private List<Integer> sceneStates;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("转人工标识 0患者转人工 1AI处理不了转人工")
    private Integer transferArtificialFlag;
}
