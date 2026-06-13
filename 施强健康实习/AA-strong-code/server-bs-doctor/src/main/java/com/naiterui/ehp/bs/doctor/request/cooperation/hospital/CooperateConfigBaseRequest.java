package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/12
 * Time: 10:46
 * @author Administrator
 */
@Data
public class CooperateConfigBaseRequest implements Serializable {

    /**
     * 合作模式的请求参数集合
     * */
    @NotNull(message = "驾驶舱配置集合不能为空")
    private List<CooperateConfigRequest> doctorConfigRequestList;

    /**
     * 合作的医生列表
     */
    @NotNull(message = "驾驶舱配置集合不能为空")
    private List<SelectDoctorConfigRequest> doctorSelectList;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    @NotNull(message = "合作模式不能为空")
    private Integer configType;
}
