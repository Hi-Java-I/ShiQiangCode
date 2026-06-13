package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/23
 * Time: 9:52
 * @author Administrator
 */
@Data
public class UserAuthSearchRequest implements Serializable {

    @NotNull(message = "合作模式类型不能为空")
    @Size(min=1, message="合作模式类型至少要选择一个")
    private List<Integer> configTypeList;

    /**
     * 合作医院配置表关联id不能为空
     */
    private List<Long> configIdList;
}
