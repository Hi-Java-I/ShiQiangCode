package com.drstrong.health.cure.dto.request;

import com.drstrong.health.assistant.model.request.OperationRecordRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName ReservedConfirmSaveOperationRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/30 9:08
 */
@Data
public class ReservedConfirmSaveOperationRequest {

    @ApiModelProperty(value = "复诊日期参数")
    private ReservedConfirmRequest reservedConfirmRequest;
    @ApiModelProperty(value = "工单日志参数")
    private OperationRecordRequest operationRecordRequest;
}
