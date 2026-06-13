package cn.strong.letao.work.order.model.bo;

import io.swagger.annotations.Api;
import lombok.Data;

import java.io.Serializable;

@Api("工单-子状态")
@Data
public class SubStateBo implements Serializable {
    /**
     * 二级状态：子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6过期 7无法处理
     */
    private Integer secondState;
}
