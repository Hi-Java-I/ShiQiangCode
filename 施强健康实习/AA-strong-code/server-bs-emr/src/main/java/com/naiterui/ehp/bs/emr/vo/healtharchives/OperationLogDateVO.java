package com.naiterui.ehp.bs.emr.vo.healtharchives;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.log.vo.OperationLogTimeVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zws
 * 操作日志-时间维度
 */
@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OperationLogDateVO {

    @ApiModelProperty("日期")
    private Date createdAt;

    @ApiModelProperty("该日期的服务记录日志")
    private List<OperationLogVO> operationLogVOList;

    /**
     * 构建对象
     */
    public static OperationLogDateVO buildByOperationLogTimeVO(OperationLogTimeVO operationLogTimeVO, String checkFilePre, String emrFilePre) {
        List<HealthLogVO> list = Optional.ofNullable(operationLogTimeVO.getOperationLogVOList()).orElse(new ArrayList<>());
        List<OperationLogVO> collect = list.stream().map(x -> OperationLogVO.buildByHealthLogVO(x, checkFilePre, emrFilePre)).collect(Collectors.toList());
        return OperationLogDateVO.builder()
                .createdAt(DateUtil.parseDateTime(operationLogTimeVO.getCreatedAt()))
                .operationLogVOList(collect)
                .build();
    }

    /**
     * 构建PageResult对象
     */
    public static PageResult<OperationLogDateVO> buildPageResultByOperationLogTimeVoPageResult(PageResult<OperationLogTimeVO> operationLogTimeVoPageResult, String checkFilePre, String emrFilePre) {
        List<OperationLogTimeVO> list = operationLogTimeVoPageResult.getList();
        List<OperationLogDateVO> operationLogDateVoList = list.stream().map(x -> OperationLogDateVO.buildByOperationLogTimeVO(x, checkFilePre, emrFilePre)).collect(Collectors.toList());
        return new PageResult<>(operationLogDateVoList, operationLogTimeVoPageResult.getTotalCount(), operationLogTimeVoPageResult.getPageSize(), operationLogTimeVoPageResult.getCurrPage());
    }
}
