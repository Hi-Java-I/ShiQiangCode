package cn.strong.letao.work.order.model.response;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Mars
 * @date 2022/11/21 20:40
 */
@ApiModel("查询工单类型列表")
@Data
public class BusinessTypeResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单类型名称")
    private String businessTypeName;

    public String getBusinessTypeName() {
        return BaseCode.getNameByCode(WorkOrderBusinessType.class, getBusinessType());
    }
}
