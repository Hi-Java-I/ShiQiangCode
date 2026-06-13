package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.dto.request.UserSearchPageRequest;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.dto.request.UserSourceRequest;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.entity.UcUserSourceEntity;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.ABCVO;
import com.drstrong.health.user.vo.UcUserSourceVO;
import com.drstrong.health.user.vo.UserScanResponse;
import com.drstrong.health.user.vo.doctor.BindPatientInfoVO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public interface IUcUserSourceService extends IService<UcUserSourceEntity> {
    void process(UcUserSourceInfo ucUserSourceInfo);

    void recordSourceInfo(UcUserSourceInfo ucUserSourceInfo);

    void asyncSaveSourceInfo(UcUserEntity ucUser, Integer inviteeAccountType, UcUserSourceEnum ucUserSource);

    Integer getUserSourceByInviteeIdAndInviteeAccountType(Long inviteeId, Integer accountType);

    Map<Long, Integer> getScanCount(UserSearchRequest userSearchRequest);

    PageResult<UserScanResponse> getScanList(UserSearchPageRequest userSearchPageRequest);

    List<UserScanResponse> getScanListByRequest(UserSearchRequest userSearchRequest);

    List<ABCVO<BindPatientInfoVO>> getBindPatientInfoList(Long ucDoctorId, String patientName);

    void saveUserSourceInfo(UcUserSourceInfoDTO userSourceInfo);

    List<UcUserSourceVO> getUserSourceByRequest(UserSourceRequest userSourceRequest);
}
