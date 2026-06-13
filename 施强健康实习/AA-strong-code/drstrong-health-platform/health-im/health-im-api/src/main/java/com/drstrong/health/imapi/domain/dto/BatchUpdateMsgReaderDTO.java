package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description batchUpdateMsgReaderDTO
 * @since 2024/7/1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel
public class BatchUpdateMsgReaderDTO implements Serializable {

    private List<Long> msgIdList;
}
