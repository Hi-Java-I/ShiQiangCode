package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 19:43
 * @author Administrator
 */
@Data
public class DataConfigUseStateRequest implements Serializable {

    /**
     * 数据配置集合
     */
    private List<DataConfigRequest> dataConfigRequestList;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    @NotNull(message = "合作模式不能为空")
    private Integer configType;
}
