package com.naiterui.ehp.bs.recommend.dto;


import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zws
 */
@Accessors(chain = true)
@Data
public class PrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long ucDoctorId;
    private Long ucPatientId;
    private String ucPatientIdString;

    public void setUcPatientIdString(String ucPatientIdString) {
        this.ucPatientIdString = ucPatientIdString;
        this.setUcPatientId(UserUtil.getUcUserIdByEmUserId(ucPatientIdString));
    }

    @ApiModelProperty("审核状态(0:待审核,1:通过,2:不通过,3:取消审核)")
    private Integer auditStatus;
    @ApiModelProperty("推荐用药是否购药 -1:购买，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消")
    private Integer recomStatus;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    private Integer role;

    private Long userId;

    public Integer getRole(){
        return UserUtil.getRole();
    }
    public Long getUserId(){
        return UserUtil.getUserId();
    }

    /**
     * 校验用户传参
     * */
    public void checkUserAndUserType() {
        this.checkIsAssistant()
                .checkIsDoctor()
                .checkIsPatient()
                .checkIsDoctorAssistant()
                .checkIsDoctorHelper()
                .throwBusinessException();
    }

    private PrescriptionDTO checkIsPatient(){
        if(AccountTypeEnum.isPatient(getRole())){
            setUcPatientId(getUserId());
        }
        return this;
    }

    private PrescriptionDTO checkIsAssistant(){
        if (AccountTypeEnum.isAssistant(getRole())) {
            // 默认查询审核状态为通过的线上处方
            auditStatus = 1;
        }
        return this;
    }

    private PrescriptionDTO checkIsDoctor(){
        return this;
    }

    private PrescriptionDTO checkIsDoctorAssistant(){
        return this;
    }

    private PrescriptionDTO checkIsDoctorHelper(){
        return this;
    }

    private void throwBusinessException(){
        List<Integer> collect = Arrays.stream(AccountTypeEnum.values()).map(AccountTypeEnum::getValue).collect(Collectors.toList());
        if(!collect.contains(getRole())){
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR, ResultStatus.PARAM_ERROR.getMessage());
        }
    }
}
