package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.dto.request.UserDoctorSearchRequest;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.vo.*;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// 多个服务注册到同一个注册服务上的写法
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = "/user")

// 本地写法：以下两种都可以
//@FeignClient(value = ServiceConstant.SERVICE_NAME, url = "http://127.0.0.1:8889/user")
//@FeignClient(value = ServiceConstant.SERVICE_NAME, url = "http://127.0.0.1:8889", path = "/user")
@Validated
@Api(tags = "用户中心API")
public interface UcUserFacade {

    @ApiOperation("通过用户中心id或者用户id获取业务用户信息（包含患者和医生）")
    @PostMapping("/id-to-user")
    Result<UserInfoVO> id2User(@RequestBody UserInfoDTO dto);

    @ApiOperation("通过业务用户id获取用户中心的用户id")
    @PostMapping("/businessid-to-ucid")
    Result<UcUserIdVO> businessId2ucId(@Validated @RequestBody BusinessUserIdDTO dto);

    @ApiOperation("通过用户中心的用户id获取业务用户id")
    @PostMapping("/ucid-to-businessid")
    Result<BusinessUserIdVO> ucId2businessId(@Validated @RequestBody UcUserIdDTO dto);

    @ApiOperation("通过用户中心的用户id集合获取业务用户id")
    @PostMapping("/ucidList-to-businessidList")
    Result<Map<Long,Long>> ucIdList2businessIdList(@RequestBody List<Long> ucUserIdList);

    @ApiOperation("通过用户中心的患者用户id获取患者用户信息")
    @PostMapping("/ucid-to-patient")
    Result<List<SimplePatientVO>> ucId2Patient(@RequestParam Long ucPatientId);

    @ApiOperation("通过用户中心的用户id获取业务用户信息（包含患者和医生）")
    @PostMapping("/ucid-to-user")
    Result<BusinessUserVO> ucId2User(@Validated @RequestBody UcUserIdDTO dto);

    @ApiIgnore
    @ApiOperation("初始化用户数据")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "isRefresh", value = "true表示先清空用户数据后进行初始化；false表示更新未完成的数据，可重复执行", defaultValue = "false", dataType = "Boolean"),
            @ApiImplicitParam(paramType = "query", name = "size", value = "批量注册的批量大小", defaultValue = "100", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "isBatch", value = "是否批量注册", defaultValue = "true", dataType = "Boolean")
    })
    @PostMapping("/init-userdata")
    Result<Void> initUserData(@RequestParam(required = false, defaultValue = "false") boolean isRefresh,
                              @RequestParam(required = false, defaultValue = "100") Integer size,
                              @RequestParam(required = false, defaultValue = "true") boolean isBatch) throws InterruptedException;

    @ApiOperation("根据电话号码初始化未关注患者的用户中心id数据")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "size", value = "批量注册的批量大小", defaultValue = "100", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "isBatch", value = "是否批量注册", defaultValue = "true", dataType = "Boolean")
    })
    @PostMapping("/init-unsubscribepatientdata")
    Result<Void> initUnsubscribePatientData(@RequestParam(required = false, defaultValue = "100") Integer size, @RequestParam(required = false, defaultValue = "true") boolean isBatch);

    @ApiIgnore
    @ApiOperation("批量更新某业务表的用户中心id")
    @PostMapping("/batchupdate-businessuserdata")
    Result<Void> updateBusinessUserData(@RequestParam String tableName, @RequestParam(required = false) String field);

    @ApiIgnore
    @ApiOperation("重置某业务表的用户中心id")
    @PostMapping("/reset-businessuserdata")
    Result<Void> resetBusinessUserData(@RequestParam String tableName);

    @ApiIgnore
    @ApiOperation("初始化微信数据")
    @PostMapping("/init-wxdata")
    Result<Void> initWxData();

    @ApiIgnore
    @ApiOperation("初始化用户中心角色数据")
    @ApiImplicitParam(paramType = "query", name = "isRefresh", value = "true表示先清空用户角色数据后进行初始化；false表示更新未完成的数据，可重复执行", defaultValue = "true", dataType = "String")
    @PostMapping("/init-userroledata")
    Result<Void> initUserRoleData(@RequestParam(required = false, defaultValue = "true") boolean isRefresh);

    @ApiIgnore
    @ApiOperation("初始化Mongo数据")
    @PostMapping("/init-mongodata")
    Result<Void> initMongoData();

    @ApiOperation("更新medicalRecord集合数据")
    @PostMapping("/update-medicalrecord")
    Result<Void> updateMedicalRecordData();

    @ApiOperation("通过手机号码查询用户信息")
    @ApiImplicitParam(paramType = "query", name = "mobile", value = "手机号码", dataType = "String")
//    @GetMapping("/selectByMobile")
    @GetMapping("/getbymobile")
    Result<UcUserResponse> getByMobile(@RequestParam("mobile") String mobile);

    @ApiOperation("获取用户OpenId")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "userId", value = "用户中心ID", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "accountType", value = "账户类型 1 患者 2 医生", dataType = "Integer"),
            @ApiImplicitParam(paramType = "query", name = "platformType", value = "平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝", dataType = "Integer"),
    })
//    @GetMapping("/selectOpenId")
    @GetMapping("/openid")
    Result<String> getOpenId(@RequestParam("userId") Long userId, @RequestParam("accountType") Integer accountType, @RequestParam("platformType") Integer platformType);

    @ApiOperation("通过openId获取用户姓名")
    @GetMapping("/username")
    Result<String> getUserName(@RequestParam("openId") String openId);

    @ApiOperation("通过openId获取用户中心id")
    @GetMapping("/userId")
    Result<Long> getUserId(@RequestParam("openId") String openId);

    @ApiOperation("小程序应用中绑定微信")
    @ApiImplicitParam(paramType = "query", name = "code", value = "通过wx.login接口获得临时登录凭证code", dataType = "String", required = true)
    @PostMapping("/bindwx")
    Result<Void> bindWx(@RequestParam("code") String code, @RequestBody WxMaUserInfoDto dto);


    @ApiOperation("注销账号")
    @ApiImplicitParam(paramType = "query", name = "smsCode", value = "短信验证码", dataType = "String", required = true)
    @PostMapping("/cancel-account")
    Result<Void> cancelAccount(@RequestParam("smsCode") String smsCode);


    @ApiOperation("改绑手机-原手机校验")
    @ApiImplicitParam(paramType = "query", name = "smsCode", value = "短信验证码", dataType = "String", required = true)
    @PostMapping("/check-mobile")
    Result<Void> checkMobile(@RequestParam("smsCode") String smsCode);

    @ApiOperation("改绑手机-新手机校验")
    @ApiImplicitParam(paramType = "query", name = "mobile", value = "手机号", dataType = "String", required = true)
    @PostMapping("/check-new-mobile")
    Result<Void> checkNewMobile(@RequestParam("mobile") String mobile);


    @ApiOperation("改绑手机-绑定手机")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "mobile", value = "手机号", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "smsCode", value = "短信验证码", dataType = "String", required = true)
    })
    @PostMapping("/bind-mobile")
    Result<Void> bindMobile(@RequestParam("mobile") String mobile, @RequestParam("smsCode") String smsCode);

    @ApiOperation("修改密码")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "mobile", value = "手机号", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "smsCode", value = "短信验证码", dataType = "String", required = true)
    })
    @PostMapping("/modify-password")
    Result<Void> modifyPassword(@RequestParam("password") String password);


    @ApiOperation("把用户的微信信息加入缓存")
    @PostMapping("/wechat/set-user-info")
    Result<Void> setWechatUserInfo(@RequestBody WeChatUserInfoDTO wechatUserInfo);

    @ApiOperation("从缓存中取用户微信信息")
    @PostMapping("/wechat/get-user-info")
    Result<WeChatUserInfoVO> getWechatUserInfo(@RequestParam("authCode") String authCode);

    @ApiOperation("根据unionId获取用户中心ID")
    @PostMapping("/get-ucId-by-unionId")
    Result<Long> getUcUserIdByUnionId(@RequestParam("unionId") String unionId, @RequestParam("accountType") Integer accountType);

    @ApiOperation("保存微信的openId")
    @PostMapping("/wechat/save-openId")
    Result<Void> saveOrUpdateWechatOpenId(@RequestBody UcWeixinOpenidDTO ucWeixinOpenidDTO);

    @ApiOperation("保存支付宝aliPayId")
    @PostMapping("/alipay/bind-aliPayId")
    Result<Void> bindAliPayUserId(@RequestParam("aliPayId") String aliPayId, @RequestParam("ucUserId") Long ucUserId);

    @ApiOperation("保存微信的openId")
    @PostMapping("/wechat/bind-openId")
    Result<Void> bindUnionId(@RequestParam("openId") String openId, @RequestParam("unionId") String unionId, @RequestParam("ucUserId") Long ucUserId);

    @ApiIgnore("处理线上问题-患者换绑手机")
    @PostMapping("/handle/change-mobile")
    Result<Void> handleChangeMobile(@RequestParam("ucUserId") Long ucUserId, @RequestParam("newMobile") String newMobile, @RequestParam("needUpdateDoctor") Boolean needUpdateDoctor);

    @PostMapping("/handle/change-mobile-cms")
    Result<Void> handleChangeMobileForCms(@RequestParam("oldMobile") String oldMobile, @RequestParam("newMobile") String newMobile);

    @ApiOperation("换绑手机提示")
    @PostMapping("/bind-mobile/notice")
    Result<String> bindMobileNotice();

    @ApiOperation("更新绑定微信提示标记")
    @PostMapping("/wechat/update-notice-flag")
    Result<Void> updateBindWeChatNoticeFlag();


    @ApiOperation("获取绑定微信提示标记")
    @PostMapping("/wechat/get-notice-flag")
    Result<BindWeChatVO> getBindWeChatNoticeFlag();

    @ApiOperation("更新销售信息")
    @PostMapping("/assistant/update")
    Result<Void> updateAssistant(@RequestBody BsUserInfoDTO bsUserInfoDTO);

    @GetMapping("/getPatientIdByUcDoctorAndPatientId")
    @ApiOperation("根据医患关系取患者id")
    Result<Long> getPatientIdByUcDoctorAndPatientId(@RequestParam(value = "ucPatientId") Long ucPatientId,
                                                    @RequestParam(value = "ucDoctorId") Long ucDoctorId);

    @ApiOperation("根据用户中心id获取用户信息")
    @GetMapping("/getUcUserInfoById")
    Result<SimpleUcUserVO> getUcUserInfoById(@RequestParam(value = "id") Long id);

    @ApiOperation("根据用户中心id获取用户")
    @GetMapping("/getUcUserById")
    Result<UserVO> getUserPhoneById(@RequestParam(value = "id") Long id);

    @ApiOperation("批量根据用户中心id获取用户信息")
    @GetMapping("/getUcUserInfoByIds")
    Result<List<SimpleUcUserVO>> getUcUserInfoByIds(@RequestParam("ids") List<Long> ids);

    @ApiOperation("批量根据用户中心id获取用户信息POST方式")
    @PostMapping("/getUcUserInfoByIdsPost")
    Result<List<SimpleUcUserVO>> getUcUserInfoByIdsPost(@RequestBody List<Long> ids);

    @GetMapping("/getUserInfo")
    @ApiOperation("获取用户信息")
    Result<UcUserResponse> getUserInfo();

    @GetMapping("/select-by-id")
    @ApiOperation("根据医药代表ID获取信息")
    @ApiImplicitParam(paramType = "query", name = "businessId", value = "医药代表ID", dataType = "Long")
    Result<BsUserInfoVO> selectById(@RequestParam("businessId") Long businessId);

    @PostMapping("/select-by-id")
    @ApiOperation("根据医药代表ID集合获取信息")
    @ApiImplicitParam(paramType = "query", name = "businessIdList", value = "医药代表ID集合", dataType = "List")
    Result<List<BsUserInfoVO>> selectByIds(@RequestParam("businessIdList") List<Long> businessIdList);

    @GetMapping("/select-by-ucUserId")
    @ApiOperation("根据医药代表ID获取信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserId", value = "医药代表用户中心ID", dataType = "Long")
    Result<BsUserInfoVO> selectByUcUserId(@RequestParam("ucUserId") Long ucUserId);

    @GetMapping("/select-by-ucUserIds")
    @ApiOperation("根据医药代表ID ucID 获取信息")
    @ApiImplicitParam(paramType = "query", name = "ucUserIdList", value = "用户中心ID集合", dataType = "List")
    Result<List<BsUserInfoVO>> selectByUcUserIds(@RequestParam("ucUserIdList") List<Long> ucUserIdList);

    @GetMapping("/select-by-phone")
    @ApiOperation("根据医药代表手机号 获取信息")
    @ApiImplicitParam(paramType = "query", name = "phone", value = "医药代表手机号", dataType = "String")
    Result<BsUserInfoVO> selectByPhone(@RequestParam("phone") String phone);

    @GetMapping("/select-by-doctorId-and-udStatus")
    @ApiOperation("根据医生ID和绑定状态获取绑定信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生ID", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "udStatus", value = "绑定状态", dataType = "Integer")
    })
    Result<BsUserDoctorVO> selectByDoctorIdAndUdStatus(@RequestParam("doctorId") Long doctorId,
                                                       @RequestParam("udStatus") Integer udStatus);

    @GetMapping("/select-bd-by-doctorId")
    @ApiOperation("根据医生用户中心ID获取绑定BD信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucDoctorId", value = "医生ID", dataType = "Long")
    })
    Result<BsUserInfoVO> selectBDByDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId );

    @GetMapping("/select-bd-by-doctorIds")
    @ApiOperation("根据医生用户中心ID获取绑定BD信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucDoctorId", value = "医生ID", dataType = "Long")
    })
    Result<List<BsUserInfoVO>> selectBDByDoctorIds(@RequestBody List<Long> ucDoctorIds );


    @PostMapping("/select-doctorId-by-bd")
    @ApiOperation("根据绑定BD信息获取医生用户中心ID")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "ucDoctorId", value = "医生ID", dataType = "Integer")
    })
    Result<List<Integer>> selectDoctorIdByBD(@RequestBody List<String> erpIdList);

    @PostMapping("/select-doctorUcId-by-bd")
    @ApiOperation("根据绑定BD信息获取医生用户中心ID")
    Result<List<DoctotIdInfoVO>> selectDoctorUcIdByBD(@RequestBody List<String> erpIdList);


    @GetMapping("/select-bd-by-oldDoctorId")
    @ApiOperation("根据医生ID获取绑定BD信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生ID", dataType = "Long")
    })
    Result<BsUserInfoVO> selectBDByOldDoctorId(@RequestParam("doctorId") Long doctorId );

    @PostMapping("/select-by-name")
    @ApiOperation("根据id,姓名（真实姓名、昵称）获取ucUserID")
    Result<UcUserVO> selectByUcUserIdAndName(@RequestBody UcUserDTO ucUserDTO);

    /**
     * 根据微信jsCode获取用户信息
     *
     * @param jsCode
     * @return {@link Result}<{@link UserUnionIdVO}>
     */
    @GetMapping("/jsCode2User")
    Result<UserUnionIdVO> jsCode2UserInfo(@RequestParam("jsCode") String jsCode);

    /**
     * 保存用户协议结果
     *
     * @param ucUserId 用户中心id
     * @param userType 用户类型：1患者、2医生、3销售、4医助
     * @return {@link Result}<{@link Boolean}>
     */
    @PostMapping("/save/agreement-result")
    @ApiOperation("保存用户协议结果")
    Result<Boolean> saveUserAgreementResult(@RequestParam("ucUserId")Long ucUserId, @RequestParam("userType")Integer userType);

    /**
     * 查询医生基本信息
     *
     * @param doctorInfosDTO
     * @return
     */
    @ApiOperation("查询医生基本信息")
    @PostMapping("/user-info/doctors/get")
    Result<List<DoctorInfoVO>> getDoctorInfos(@RequestBody DoctorInfosDTO doctorInfosDTO);

    @ApiOperation("验证注册TCCC")
    @PostMapping("/check-register-tccc")
    Result checkRegisterTccc(@RequestParam("mobile") String mobile, @RequestParam("smsCode") String smsCode);

    @ApiOperation("通过openId获取用户姓名")
    @GetMapping("/getPlatformId")
    Result<String> getPlatformId(@RequestParam("ucUserId")Long ucUserId, @RequestParam("accountType")Integer accountType);

    @ApiOperation("通过ID和类型获取用户信息")
    @GetMapping("/getUserByIdAndType")
    Result<UserVO> getUserByIdAndType(@RequestParam("id") Long id, @RequestParam("accountType") Integer accountType);

    @PostMapping("/select-by-doctorIdList-and-udStatus")
    @ApiOperation("根据医生ID集合和绑定状态获取绑定信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorIdList", value = "医生ID集合", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "udStatus", value = "绑定状态", dataType = "Integer")
    })
    Result<List<BsUserDoctorVO>> selectByDoctorIdListAndUdStatus(@RequestParam("doctorIdList") List<Long> doctorIdList,
                                                                 @RequestParam("udStatus") Integer udStatus);

    @PostMapping("/queryBdInfoByDoctorIdListAndUdStatus")
    @ApiOperation("根据医生ID集合和绑定状态获取绑定信息")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorIdList", value = "医生ID集合", dataType = "Long"),
            @ApiImplicitParam(paramType = "query", name = "udStatus", value = "绑定状态", dataType = "Integer")
    })
    Result<List<BsUserDoctorVO>> queryBdInfoByDoctorIdListAndUdStatus(@RequestBody @Valid UserDoctorSearchRequest request);

    @ApiOperation("通过用户类型和用户中心id获取用户姓名")
    @GetMapping("/getUserNameByAccountTypeAndUcUserId")
    Result<String> getUserNameByAccountTypeAndUcUserId(@RequestParam("accountType") Integer accountType, @RequestParam("ucUserId") Long ucUserId);

    @ApiOperation("所有有效BD erpId集合")
    @GetMapping("/selectAllEffectiveBdErpId")
    Result<List<String>> selectAllEffectiveBdErpId();

    @ApiOperation("所有有效BD ucId集合")
    @GetMapping("/selectAllEffectiveBdUcId")
    Result<List<Long>> selectAllEffectiveBdUcId();

    @ApiOperation("获取医患关系")
    @GetMapping("/selectDoctorPatientBinding")
    Result<PatientPersonalDoctorDTO> selectDoctorPatientBinding(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @ApiOperation("根据姓名匹配用户")
    @PostMapping("/matchingUserByName")
    Result<List<UcUserInfoVO>> matchingByNames(@RequestBody @Valid MatchUserByNameDTO matchUserByNameDTO);

    @ApiOperation("根据erpId查询用户基本信息")
    @GetMapping("/getSimpleUcUserInfoByEprId")
    Result<SimpleUcUserVO> getSimpleUcUserInfoByEprId(@RequestParam("erpId") String erpId);

    @ApiOperation("根据erpId批量查询用户基本信息")
    @PostMapping("/getSimpleUcUserInfoByEprIds")
    Result<List<SimpleUcUserVO>> getSimpleUcUserInfoByEprIds(@RequestBody List<String> erpIds);

    @GetMapping("/selectPatientBindingUnConsult")
    @ApiOperation("需求跟踪-患者已绑定医生未发起问诊")
    Result<List<PatientPersonalDoctorDTO>> selectPatientBindingUnConsult(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime);

    @GetMapping("/selectPatientBindingByUcPatientIds")
    @ApiOperation("需求跟踪实际发送校验-患者已绑定医生")
    Result<List<PatientPersonalDoctorDTO>> selectPatientBindingByUcPatientIds(@RequestParam("ucPatientIds") List<Long> ucPatientIds);


    @ApiOperation("根据name查询BD基本信息")
    @GetMapping("/selectBDByBdName")
    Result<List<BsUserInfoVO>> selectBDByBdName(@RequestParam("bdName") String bdName);

    @ApiOperation("根据医生用户中心Id查找对应的BD用户中心ID")
    @GetMapping("/getBdUcUserIdByDoctorId")
    Result<Long> getBdUcUserIdByDoctorId(@RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/selectDoctorByUcBdIdList")
    @ApiOperation("根据绑定BD信息获取医生用户中心ID")
    Result<List<DoctotIdInfoVO>> selectDoctorByUcBdIdList(@RequestBody List<Long> ucBdId);

    @GetMapping("/cancelPatient")
    Result<Void> cancelPatient(@RequestParam("phone") String phone);

    @ApiOperation("通过id查询用户信息")
    @GetMapping("/getById")
    Result<UcUserResponse> getById(@RequestParam("id") Long id);
}
