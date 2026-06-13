package com.drstrong.health.order.remote.outer.plus;

import cn.strong.common.exception.ParamValiateException;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.model.old.UserVO;
import com.drstrong.health.uaa.api.SessionFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.dto.request.QueryPatientReq;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.BusinessUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: UserRemotePlusService
 * @Author:fant
 * @Description: 用户中心相关的远程接口二次封装
 * @Date:Create in 10:37 2021/12/20
 * @version: v1.0
 */
@Service
@Slf4j
public class UserRemotePlusService {

    @Resource
    private UcUserFacade ucUserFacade;

    @Autowired
    SessionFacade sessionFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacade doctorFacade;
    @Resource
    private CmsRemotePlusService cmsRemotePlusService;

	/**
	 * 根据用户id 和类型获取名称
	 *
	 * @author liuqiuyi
	 * @date 2022/10/12 15:57
	 */
	public String getUserNameByIdAndUserType(Long userId, Integer userType) {
		// 如果是 cms 用户
		if (Objects.equals(OrderOperateTypeEnum.ADMIN.getCode(), userType) && Objects.nonNull(userId) && !Objects.equals(0L, userId)) {
			return Optional.ofNullable(cmsRemotePlusService.getCmsUserById(userId)).map(UserVO::getUsername).orElse("");
		} else if (!Objects.equals(0L, userId) || Objects.equals(OrderOperateTypeEnum.USER.getCode(), userType)) {
			return getUserNameByUserId(userId);
		} else {
			return "系统";
		}
	}


    /**
     * 根据userId获取用户姓名
     *
     * @param userId
     * @return
     */
    public String getUserNameByUserId(Long userId) {
        if (null == userId) {
            log.info("invoke UserRemotePlusService.getUserNameByUserId param is null");
            return null;
        }
        try {
            // 1.先获取患者信息
            UcUserIdDTO ucUserIdDTO = new UcUserIdDTO();
            ucUserIdDTO.setUcPatientId(userId);
            Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(ucUserIdDTO);
            if (Objects.isNull(businessUserVOResult) || !businessUserVOResult.isSuccess()) {
                log.error("根据 userId 获取用户信息,param:{},返回值为:{}", userId, businessUserVOResult);
                return null;
            }
            SimplePatientVO patientVO = Optional.ofNullable(businessUserVOResult.getData()).map(businessUserVO -> {
                if (!CollectionUtils.isEmpty(businessUserVO.getPatientVOS())) {
                    return businessUserVO.getPatientVOS().get(0);
                }
                return null;
            }).orElse(null);
            // 获取患者信息
            if (Objects.nonNull(patientVO)) {
                return StringUtils.isBlank(patientVO.getPatientName()) ? StringUtils.isBlank(patientVO.getPatientNickName()) ? "患者" : patientVO.getPatientNickName() : patientVO.getPatientName();
            }
            // 2.如果结果为空,可能是医生id,获取医生信息
            ucUserIdDTO.setUcPatientId(null);
            ucUserIdDTO.setUcDoctorId(userId);
            businessUserVOResult = ucUserFacade.ucId2User(ucUserIdDTO);
            if (Objects.isNull(businessUserVOResult) || !businessUserVOResult.isSuccess()) {
                log.error("根据 userId 获取医生信息,param:{},返回值为:{}", userId, businessUserVOResult);
                return null;
            }
            return Optional.ofNullable(businessUserVOResult.getData()).map(businessUserVO -> {
                if (Objects.nonNull(businessUserVO.getDoctorVO())) {
                    return businessUserVO.getDoctorVO().getName();
                } else {
                    return null;
                }
            }).orElse(null);
        } catch (Exception e) {
            log.error("根据 userId 获取用户或医生信息出错,param:{}", userId, e);
            return null;
        }
    }




    /**
     * 获取患者小程序openId
     *
     * @param token
     * @return
     */
    public String getPatientAppletOpenId(String token) {
        if (StringUtils.isBlank(token)) {
            log.info("invoke UserRemotePlusService.getPatientAppletOpenId param is null");
            return null;
        }
        Result<String> openIdResult = null;
        try {
            openIdResult = sessionFacade.getSessionValue(AccountTypeEnum.PATIENT.getValue(),
                    SessionConstants.CURRENT_OPEN_ID,
                    token);
            if (null == openIdResult) {
                log.info("远程接口获取token:{}的OpenId的结果为null", token);
                return null;
            }
            if (!Objects.equals(OrderConstant.SUCCEED, openIdResult.getCode())) {
                log.info("远程接口获取userId:{}的openId失败，msg:{}", token, openIdResult.getMsg());
                return null;
            }
        } catch (ParamValiateException e) {
            log.error("远程接口UserRemotePlusService.getPatientAppletOpenId is error,param:{}", token, e);
            throw e;
        }
        return openIdResult.getData();
    }

    public PatientVO selectByUcUserId(Long ucUserId){
        Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIds(Arrays.asList(ucUserId));
        return listResult.getData().get(0);
    }


    public  List<PatientVO> selectByUcUserIds(List<Long> ucUserIds){
        List<PatientVO> patientVOList = new ArrayList<>();
        try {
            Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIds(ucUserIds);
            patientVOList = listResult.getData();
        }catch (Exception e){
            log.error("invoke selectByUcUserIds error :{}",e.getMessage());
        }
        return patientVOList;
    }

    public  List<PatientVO> selectByUcUserIdsWithBody(List<Long> ucUserIds){
        List<PatientVO> patientVOList = new ArrayList<>();
        try {
            Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIdsWithBody(ucUserIds);
            patientVOList = listResult.getData();
        }catch (Exception e){
            log.error("invoke selectByUcUserIds error :{}",e.getMessage());
        }
        return patientVOList;
    }

    public  Map<Long, PatientVO> selectByUcUserIdsToMap(List<Long> ucUserIds){
        List<PatientVO> patientVOList = selectByUcUserIds(ucUserIds);
        return patientVOList.stream().collect(Collectors.toMap(PatientVO::getUcUserId,i->i));
    }


    public  List<DoctorVO> selectDoctorIds(List<Long> doctorIds){
        List<DoctorVO> doctorVOS = new ArrayList<>();
        try {
            Result<List<DoctorVO>> listResult = doctorFacade.selectByIds(doctorIds);
            doctorVOS = listResult.getData();
        }catch (Exception e){
            log.error("invoke selectByUcUserIds error :{}",e.getMessage());
        }
        return doctorVOS;
    }


    public  Map<Long, DoctorVO> selectDoctorByIdsToMap(List<Long> doctorIds){
        List<DoctorVO> patientVOList = selectDoctorIds(doctorIds);
        return patientVOList.stream().collect(Collectors.toMap(DoctorVO::getId,i->i));
    }

    public DoctorVO selectDoctorById(Long doctorId) {
        Map<Long, DoctorVO> doctorVOS = selectDoctorByIdsToMap(Collections.singletonList(doctorId));
        return doctorVOS.get(doctorId);
    }


    public BsUserInfoVO selectBDByOldDoctorId(Long doctorId) {
        log.info("根据doctorId查询绑定bd,doctorId:{}", doctorId);
        BsUserInfoVO bsUserInfoVO = null;
        try {
            Result<BsUserInfoVO> userInfoVOResult = ucUserFacade.selectBDByOldDoctorId(doctorId);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("根据doctorId查询绑定bd,doctorId:{}", doctorId, e);
        }
        return bsUserInfoVO;
    }

    public List<PatientVO> queryPatientByParame(QueryPatientReq queryPatientReq) {
        log.info("搜索患者信息,queryPatientReq:{}", JSON.toJSONString(queryPatientReq));
        List<PatientVO> bsUserInfoVO = null;
        try {
            Result<List<PatientVO>> userInfoVOResult = patientFacade.queryPatientByParame(queryPatientReq);
            if (userInfoVOResult.isSuccess()) {
                bsUserInfoVO = userInfoVOResult.getData();
            }
        } catch (Exception e) {
            log.error("搜索患者信息,queryPatientReq:{}", JSON.toJSONString(queryPatientReq), e);
        }
        return bsUserInfoVO;
    }
}
