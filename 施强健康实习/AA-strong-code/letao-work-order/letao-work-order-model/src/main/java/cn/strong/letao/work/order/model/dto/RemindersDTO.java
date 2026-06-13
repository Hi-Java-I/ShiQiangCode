package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("提醒相关参数")
@Data
public class RemindersDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("提醒人")
    private OrgUserListDTO userList;

    @ApiModelProperty("提前多久提醒，单位为分钟")
    private List<Integer> beforeMinutes;

}
