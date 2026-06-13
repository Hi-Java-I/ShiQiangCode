package com.drstrong.health.cure.vo.reserve;

import com.drstrong.health.cure.dto.ReverseDataDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/6/30
 */
@Data
public class ReserveListVO {

    @ApiModelProperty(value = "年-月")
    private String reserveDate;

    @ApiModelProperty(value = "预约数")
    private Integer reserveNum;

    @ApiModelProperty(value = "医助协助")
    private Integer doctorAssistantHelpNum;

    @ApiModelProperty(value = "医助服务人次")
    private Integer doctorAssistantServiceCnt;

    @ApiModelProperty(value = "具体月份预约数据列表")
    private List<ReverseDataDTO> reserveList;

}
