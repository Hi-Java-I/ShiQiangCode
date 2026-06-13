package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("组织用户列表信息")
public class OrgUserListDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("组织列表")
    private List<DeptInfoItemDTO> deptInfoItemDTOList;

    @ApiModelProperty("用户列表")
    private List<UserInfoItemDTO> userInfoItemDTOList;
}
