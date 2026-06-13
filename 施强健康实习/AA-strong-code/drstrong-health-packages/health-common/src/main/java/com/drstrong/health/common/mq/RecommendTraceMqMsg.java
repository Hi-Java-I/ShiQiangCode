package com.drstrong.health.common.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@Accessors(chain = true)
public class RecommendTraceMqMsg extends BaseMessage {

    @ApiModelProperty(value = "处方埋点事件 EventTraceConstant")
    private String recommendEventType;

    @ApiModelProperty(value = "处方类型 EventTraceConstant 处方-recommend 健康辅助方-healthPrescription")
    private String recommendType;

    @ApiModelProperty(value = "处方ID")
    private Long recommendId;

    @ApiModelProperty(value = "处方IDS 下单购买时可批量处理")
    private List<Long> recommendIds;

    @ApiModelProperty(value = "处方笺编号 退款时可批量处理")
    private List<String> serialNumbers;

    @ApiModelProperty(value = "埋点信息 key-处方笺编号 value:该处方信息")
    private Map<String, Map<String, String>> contentMap;

    public static void main(String[] args) {
        String jsonString = JSON.toJSONString(null);
        String jsonString2 = JSON.toJSONString(null);
        System.out.println(jsonString);
        System.out.println(jsonString2);
        String jsonString1 = JSONArray.toJSONString(new ArrayList<>());
        System.out.println(jsonString1);
    }

}
