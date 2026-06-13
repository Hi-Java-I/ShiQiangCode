package com.naiterui.ehp.bs.doctor.controller.activity;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.NoticeTypeEnum;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.controller.LoginController;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityMindBodyDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.remote.pro.UcUserFacadePlus;
import com.naiterui.ehp.bs.doctor.service.AppNoticeBoardService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.ILoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName ActivityProjectController
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/16 15:39
 */
@RestController
@RequestMapping("/activityProject")
public class ActivityProjectController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @Resource
    private AppNoticeBoardService appNoticeBoardService;

    @Autowired
    private UcUserFacadePlus ucUserFacadePlus;

    @Autowired
    private ILoginService loginService;

    @Autowired
    private IDoctorService doctorService;

    @PostMapping(value = "/mindBodyBindDoctorAndSendMsg")
    public String mindBodyBindDoctorAndSendMsg(@RequestBody ActivityMindBodyDTO dto) {
        try {
            if (Objects.isNull(dto)||Objects.isNull(dto.getPhoneNum())||Objects.isNull(dto.getProjectCode())||Objects.isNull(dto.getRepId())){
                return PublicService.returnValue(ExceptionCodes.FAILED);
            }
            bindDoctorAndSendMsg(dto.getProjectCode(), dto.getPhoneNum(), dto.getRepId());
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (Exception e) {
            LOGGER.error("医生加入项目,发送欢迎语失败,dto=" + dto);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    private void bindDoctorAndSendMsg(String projectCode, String phoneNum, Long repId) {
        try {
            //医生加入项目
            ActivityJoinRequest activityJoinRequest = new ActivityJoinRequest();
            activityJoinRequest.setProjectCode(projectCode);
            activityJoinRequest.setDoctorMobile(phoneNum);
            ucUserFacadePlus.mindBodyBindDoctor(activityJoinRequest);

            //医生加入项目发送欢迎语
            ActivityManageInfoResponse activityManageInfoResponse = ucUserFacadePlus.getByCode(projectCode);
            if (Objects.isNull(activityManageInfoResponse)) {
                return;
            }
            BsUserInfo bsUserInfoById = loginService.getBsUserInfoById(repId);
            if (Objects.isNull(bsUserInfoById)) {
                return;
            }
            //根据手机号查询医生信息
            Doctor doctorByPhone = doctorService.getNormalDoctorByPhone(phoneNum);
            if (Objects.isNull(doctorByPhone) || Objects.isNull(doctorByPhone.getUcUserId())) {
                return;
            }
            List<Long> ucUserIds = new ArrayList<>();
            ucUserIds.add(doctorByPhone.getUcUserId());
            SendAppNoticeReq sendAppNoticeReq = new SendAppNoticeReq();
            sendAppNoticeReq.setJoinProjectFlag(Boolean.TRUE);
            sendAppNoticeReq.setUserType(AccountTypeEnum.DOCTOR.getValue());
            sendAppNoticeReq.setNoticeType(NoticeTypeEnum.PROJECT_JOIN.getType());
            sendAppNoticeReq.setBussinessId(activityManageInfoResponse.getId());
            sendAppNoticeReq.setOperator(bsUserInfoById.getUcUserId());
            sendAppNoticeReq.setUcUserIds(ucUserIds);
            appNoticeBoardService.saveProjectNotice(sendAppNoticeReq);
        } catch (Exception e) {
            LOGGER.error("医生加入项目失败projectCode:{} phoneNum:{}", projectCode, phoneNum, e);
        }
    }
}
