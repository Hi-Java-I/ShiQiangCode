package com.drstrong.health.assistant.model.request;


import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("处理工单请求实体类")
public class BatchHandleOrderRequest {
    List<HandleOrderRequest> handleOrderRequestList = new ArrayList<>();
}
