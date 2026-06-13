package com.drstrong.health.cure.dto;

import com.drstrong.health.cure.enums.ReserveOperationEnum;
import lombok.Data;

/**
 * @ClassName ReservedUpdateConfirmDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/15 15:04
 */
@Data
public class ReservedUpdateConfirmDTO {

    private Boolean switchCaseBoolean;

    private ReserveOperationEnum operationEnum;
}
