package com.naiterui.ehp.bs.doctor.vo;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: PatientSimpleVO
 * @Author:fant
 * @Description: 患者简单信息vo类
 * @Date:Create in 16:52 2022/6/15
 * @version: 患者档案一期
 */
@Data
@Valid
@Accessors(chain = true)
public class PatientContactsVO implements Serializable {
    private static final long serialVersionUID = -1271519028438364072L;

    @NotNull(message = "医生ID不能为null")
    private Long doctorId;

    Date startDate;

    Date endDate;

    @NotNull(message = "请输入搜索类型")
    @Max(value = 3, message = "搜索类型：1注册时间，2用药到期时间，3未建档")
    @Min(value = 1, message = "搜索类型：1注册时间，2用药到期时间，3未建档")
    private Integer type;

    /**
     * 校验参数
     */
    public void checkParam() {
        if (type != 3) {
            Ensure.that(startDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            Ensure.that(endDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            //结束时间取当前的最后一刻
            this.endDate = DateUtil.endOfDay(this.endDate);
        }
    }
}
