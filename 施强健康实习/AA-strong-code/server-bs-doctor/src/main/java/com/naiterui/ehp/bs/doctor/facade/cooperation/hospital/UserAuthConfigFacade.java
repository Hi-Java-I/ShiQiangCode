package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.Asserts;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.util.DateUtils;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.UserLoginInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.UserRoleVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.exel.UserAuthConfigExcel;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.userauth.UserAuthInfoBO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalUserAuthDataConfigDO;
import com.naiterui.ehp.bs.doctor.enums.CockpitTypeEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.listener.UserAuthReaderListener;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.UserAuthDataConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.UserAuthSearchRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalUserAuthDataConfigService;
import com.naiterui.ehp.bs.doctor.utils.FileUtil;
import com.naiterui.ehp.bs.doctor.utils.StringDealUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static com.alibaba.excel.util.DateUtils.DATE_FORMAT_19;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/18
 * Time: 17:27
 *
 * @author Administrator
 */
@Component
public class UserAuthConfigFacade {

    @Resource
    private CooperationHospitalUserAuthDataConfigService cooperationHospitalUserAuthDataConfigService;

    @Resource
    private CooperationHospitalConfigService cooperationHospitalConfigService;

    @Resource
    private UserRoleFeignClientFacade userRoleFeignClientFacade;

    @Resource
    private UserInfoFeignClientFacade userInfoFeignClientFacade;


    /**
     * 查询用户当前的负责的部门Id
     *
     * @param ucUserId 乐桃用户id
     * @return List<Long>
     */
    public List<CooperationHospitalUserAuthDataConfigDO> getUserAuthConfigId(Long ucUserId) {
        List<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigDOList = cooperationHospitalUserAuthDataConfigService.getUserAuthDataConfigList(ucUserId);
        if (CollectionUtils.isNotEmpty(userAuthDataConfigDOList)) {
            return userAuthDataConfigDOList;
        }
        return Collections.emptyList();
    }

    /**
     * 获取当前用户对应的配置信息
     *
     * @param orgId    机构id
     * @param ucUserId 当前登录的用户id
     * @return UserLoginInfoVO
     */
    public UserLoginInfoVO getLoginUserConfigInfo(Long orgId, Long ucUserId) {
        UserLoginInfoVO userLoginInfoVO = new UserLoginInfoVO();
        //赋值用户的角色列表
        userLoginInfoVO.setUserRoleList(userRoleFeignClientFacade.getUserRoleList(orgId, ucUserId));

        //查询配置的信息
        List<CooperationHospitalUserAuthDataConfigDO> cooperationConfigList = getUserAuthConfigId(ucUserId);
        if (CollectionUtils.isEmpty(cooperationConfigList)) {
            return userLoginInfoVO;
        }

        Optional<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigDoOptional = cooperationConfigList.stream().findFirst();
        //根据不同的合作类型返回不同的信息
        userAuthDataConfigDoOptional.ifPresent(cooperationHospitalUserAuthDataConfigDO ->{
            BeanUtil.copyProperties(cooperationHospitalUserAuthDataConfigDO, userLoginInfoVO);

            List<String> tempUserRoleList = userLoginInfoVO.getUserRoleList().stream().map(UserRoleVO::getRoleName).collect(Collectors.toList());
            userLoginInfoVO.setCockpitType(getCurrentCockpitType(cooperationHospitalUserAuthDataConfigDO.getConfigType(), tempUserRoleList));
        });
        return userLoginInfoVO;
    }

    /**
     * 获取对应的驾驶舱类型参数
     * @param configType 合作模型
     * @param tempUserRoleList 当前用户的角色信息列表
     * @return Integer 驾驶舱类型
     */
    public Integer getCurrentCockpitType(Integer configType, List<String> tempUserRoleList){
        ConfigTypeEnum configTypeEnum = ConfigTypeEnum.getByCode(configType);
        if(configTypeEnum==null){
            return null;
        }

        Integer cockpitType = null;
        switch (configTypeEnum){
            case TYPE_DOCTOR:
                if(tempUserRoleList.contains("医生")){
                    cockpitType = CockpitTypeEnum.TYPE_DOCTOR.getCode();
                }
                break;
            case TYPE_DEPARTMENT:
                if(tempUserRoleList.contains("科室主任")){
                    cockpitType = CockpitTypeEnum.TYPE_DEPARTMENT.getCode();
                }else if(tempUserRoleList.contains("医生")){
                    cockpitType = CockpitTypeEnum.TYPE_DOCTOR.getCode();
                }
                break;
            case TYPE_HOSPITAL:
                if(tempUserRoleList.contains("院长")){
                    cockpitType = CockpitTypeEnum.TYPE_HOSPITAL.getCode();
                } else if(tempUserRoleList.contains("科室主任")) {
                    cockpitType = CockpitTypeEnum.TYPE_DEPARTMENT.getCode();
                }else if(tempUserRoleList.contains("医生")){
                    cockpitType = CockpitTypeEnum.TYPE_DOCTOR.getCode();
                }
                break;
        }
        return cockpitType;
    }



    /**
     * 删除用户配置信息
     *
     * @param loginUserId  当前登录人
     * @param ucUserIdList 乐桃用户id集合列表
     */
    public void deleteUserAuthDataConfig(Long loginUserId, List<Long> ucUserIdList) {
        AssertUtils.isTrue(CollectionUtils.isNotEmpty(ucUserIdList), "ucUserId集合不能为空");
        cooperationHospitalUserAuthDataConfigService.deleteUserAuthDataConfig(loginUserId, ucUserIdList);
    }

    /**
     * 根据条件获取对应的配置列表
     *
     * @param userAuthSearchRequest 查询条件
     * @return List<UserAuthInfoBO>
     */
    public List<UserAuthInfoBO> getUserAuthDataConfigList(UserAuthSearchRequest userAuthSearchRequest) {
        AssertUtils.isTrue(CollectionUtils.isNotEmpty(userAuthSearchRequest.getConfigTypeList()), "合作类型集合不能为空");

        List<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigDoList = cooperationHospitalUserAuthDataConfigService.getUserAuthDataConfigList(userAuthSearchRequest.getConfigTypeList(), userAuthSearchRequest.getConfigIdList());
        if (CollectionUtils.isEmpty(userAuthDataConfigDoList)) {
            return Collections.emptyList();
        }

        Set<Long> ucUserIdSet = userAuthDataConfigDoList.stream().map(CooperationHospitalUserAuthDataConfigDO::getUcUserId).filter(ucUserId -> ucUserId > 0).collect(Collectors.toSet());
        Map<Long, String> userNameMap = userInfoFeignClientFacade.batchGetUserNameByUserIds(ucUserIdSet);

        //根据用户id获取对应的名称
        return userAuthDataConfigDoList.stream().map(userAuthDataConfigDO -> {
            UserAuthInfoBO userAuthInfoBO = new UserAuthInfoBO();
            BeanUtil.copyProperties(userAuthDataConfigDO, userAuthInfoBO);
            //创建时间
            userAuthInfoBO.setCreatedAt(DateUtils.format(userAuthDataConfigDO.getCreatedAt(), DATE_FORMAT_19));
            //创建人名称赋值
            if (!userNameMap.isEmpty()) {
                userAuthInfoBO.setCreatedUserName(userNameMap.get(userAuthDataConfigDO.getUcUserId()));
            }
            return userAuthInfoBO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取导入成功的记录条数
     *
     * @param file        文件对象
     * @param loginUserId 当前登录的用户Id
     * @return 记录条数
     * @throws IOException 异常处理
     */
    public Result<Integer> getImportExcelResult(MultipartFile file, Long loginUserId) throws IOException {
        //校验文件格式及大小
        FileUtil.checkImportFile(file);

        UserAuthReaderListener donorDetailReadListener = this.importExcel(file.getInputStream(), new UserAuthReaderListener());
        Map<Integer, String> errorMessageMap = donorDetailReadListener.getErrorMessageMap();
        List<UserAuthConfigExcel> dataList = donorDetailReadListener.getData();

        String errorInfo = StringUtils.EMPTY;
        if (CollUtil.isEmpty(dataList)) {
            errorMessageMap.put(-1, "Excel数据解析失败，暂无数据");
        } else {
            errorInfo = this.buildErrorInfo(errorMessageMap, dataList);
        }

        List<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigDoList = new ArrayList<>();
        List<Long> ucUserIdList = dataList.stream().filter(x -> Objects.nonNull(x.getUcUserId())).map(x -> Long.valueOf(x.getUcUserId())).collect(Collectors.toList());
        List<CooperationHospitalUserAuthDataConfigDO> existDataList = cooperationHospitalUserAuthDataConfigService.getUserAuthDataConfigList(ucUserIdList);

        if (errorMessageMap.isEmpty() && StringUtils.isEmpty(errorInfo)) {
            boolean isExistRecord = CollectionUtils.isNotEmpty(existDataList);
            dataList.forEach(userAuthConfigExcel -> {
                CooperationHospitalUserAuthDataConfigDO userAuthDataConfigDO = new CooperationHospitalUserAuthDataConfigDO();
                userAuthDataConfigDO.setChangedBy(loginUserId);

                if (isExistRecord) {
                    Optional<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigOptional = existDataList.stream().filter(x -> x.getUcUserId().equals(Long.valueOf(userAuthConfigExcel.getUcUserId()))).findFirst();
                    if (userAuthDataConfigOptional.isPresent()) {
                        userAuthDataConfigDO = userAuthDataConfigOptional.get();
                        userAuthDataConfigDO.setChangedBy(loginUserId);
                        BeanUtil.copyProperties(userAuthConfigExcel, userAuthDataConfigDO);
                    }
                } else {
                    userAuthDataConfigDO = new CooperationHospitalUserAuthDataConfigDO();
                    BeanUtil.copyProperties(userAuthConfigExcel, userAuthDataConfigDO);
                }
                userAuthDataConfigDO.setDelFlag(DelFlagEnum.NO.getValue());
                userAuthDataConfigDO.setCreatedBy(loginUserId);
                userAuthDataConfigDO.setChangedBy(loginUserId);
                userAuthDataConfigDoList.add(userAuthDataConfigDO);
            });

            if (CollectionUtils.isNotEmpty(userAuthDataConfigDoList)) {
                cooperationHospitalUserAuthDataConfigService.saveOrUpdateBatch(userAuthDataConfigDoList);
                return Result.ok(userAuthDataConfigDoList.size());
            }
            return Result.ok(0);
        } else {
            //返回错误的信息
            return Result.error(errorInfo);
        }
    }

    /**
     * @param inputStream 输入流
     * @param listener    监听器
     * @return UserAuthReaderListener
     */
    private UserAuthReaderListener importExcel(InputStream inputStream, UserAuthReaderListener listener) {
        EasyExcelFactory.read(inputStream, UserAuthConfigExcel.class, listener).sheet().doRead();
        return listener;
    }

    /**
     * 返回导入的配置文件中不存在的configId集合
     *
     * @param userAuthConfigExcelList 导入的configId集合
     * @return List<Long> 不存在的配置id集合
     */
    private List<Long> getNoExistConfigIdList(List<UserAuthConfigExcel> userAuthConfigExcelList) {
        List<Long> importConfigIdList = userAuthConfigExcelList.stream().map(x -> Long.valueOf(x.getConfigId())).collect(Collectors.toList());
        List<CooperationHospitalConfigDO> existConfigDoList = cooperationHospitalConfigService.getHospitalConfigList(importConfigIdList, null);
        if (CollectionUtils.isEmpty(existConfigDoList)) {
            return importConfigIdList;
        }

        List<Long> existConfigIdList = existConfigDoList.stream().map(CooperationHospitalConfigDO::getId).collect(Collectors.toList());
        return importConfigIdList.stream().filter(configId -> !existConfigIdList.contains(configId)).collect(Collectors.toList());
    }

    /**
     * 错误信息拼接
     *
     * @param errorMessageMap         消息对象集合
     * @param userAuthConfigExcelList excel导入的集合
     * @return String
     */
    private String buildErrorInfo(Map<Integer, String> errorMessageMap, List<UserAuthConfigExcel> userAuthConfigExcelList) {
        StringBuilder error = new StringBuilder();
        if (!errorMessageMap.isEmpty()) {
            errorMessageMap.forEach((k, v) -> error.append(String.format("第%s行错误：", k > 1 ? k - 1 : k)).append(v));
        }

        List<Long> noExistConfigIdList = getNoExistConfigIdList(userAuthConfigExcelList);
        userAuthConfigExcelList.forEach(userAuthConfigExcel -> {
            //验证不同合作模式下的字段是否为空
            String errorInfo = getSimpleErrorInfo(userAuthConfigExcel);
            if (StringUtils.isNotEmpty(errorInfo)) {
                error.append(errorInfo);
            }

            //验证confId是否在数据库中存在
            if (StringUtils.isNotEmpty(userAuthConfigExcel.getConfigId()) && noExistConfigIdList.contains(Long.valueOf(userAuthConfigExcel.getConfigId()))) {
                error.append("configId:").append(userAuthConfigExcel.getConfigId()).append("在系统中不存在;");
            }
        });
        return error.toString();
    }

    /**
     * 获取错误的信息
     * @return String
     */
    private String getSimpleErrorInfo(UserAuthConfigExcel userAuthConfigExcel) {
        StringBuilder error = new StringBuilder();
        if(StringUtils.isEmpty(userAuthConfigExcel.getConfigType())){
            error.append("合作模式下不能为空;");
        }else {
            if(!StringDealUtil.isNumber(userAuthConfigExcel.getConfigType())){
                error.append("合作模式必须为正整数;");
            } else{
                List<Integer> configTypeList = Arrays.asList(ConfigTypeEnum.TYPE_HOSPITAL.getCode(), ConfigTypeEnum.TYPE_DEPARTMENT.getCode(), ConfigTypeEnum.TYPE_DOCTOR.getCode());
                if (!configTypeList.contains(Integer.valueOf(userAuthConfigExcel.getConfigType()))) {
                    error.append(userAuthConfigExcel.getConfigType()).append("不是有效的合作类型，合作类型必须为0,1,2;");
                }
            }
        }

        //验证字段是否为空
        boolean isMatchNumber = StringDealUtil.isNumber(userAuthConfigExcel.getConfigType());
        if(isMatchNumber){
            Integer configType = Integer.valueOf(userAuthConfigExcel.getConfigType());
            if (ConfigTypeEnum.TYPE_HOSPITAL.getCode().equals(configType)) {
                if (StringUtils.isEmpty(userAuthConfigExcel.getHospitalId())) {
                    error.append("医院合作模式下,hospitalId字段不能为空;");
                }
            } else if (ConfigTypeEnum.TYPE_DEPARTMENT.getCode().equals(configType)) {
                if (StringUtils.isEmpty(userAuthConfigExcel.getDepartmentId())) {
                    error.append("科室合作模式下, departmentId字段不能为空;");
                }
            } else if (ConfigTypeEnum.TYPE_DOCTOR.getCode().equals(configType)) {
                if (StringUtils.isEmpty(userAuthConfigExcel.getDoctorId())) {
                    error.append("医生合作模式下, doctorId字段不能为空;");
                }
            }
        }

        //验证角色是否匹配
        if(StringUtils.isNotEmpty(userAuthConfigExcel.getRoleName())){
            String roleError = checkRoleNameError(userAuthConfigExcel.getRoleName().trim());
            if (StringUtils.isNotEmpty(roleError)){
                error.append(roleError);
            }
        }
        return error.toString();
    }

    /**
     * 检查角色名称是否正确
     * @param roleName 角色名称不能为空
     * @return String
     */
    private String checkRoleNameError(String roleName){
        List<String> roleNameList = Arrays.asList("医生","科室主任","院长");
        if(!roleNameList.contains(roleName) || roleName.split(",").length > 1){
            return "角色名称"+roleName+"不正确，必须是医生、科室主任、院长其中的一种;";
        }
        return "";
    }

    /**
     * @param userAuthDataConfigRequest 请求对象
     * @param loginUserId               乐桃用户id
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveUserAuthDataConfig(UserAuthDataConfigRequest userAuthDataConfigRequest, Long loginUserId) {
        Asserts.notNull(userAuthDataConfigRequest, "请求的对象不能为空");

        //判断当前的ucUserId是否重复，如果重复就走更新操作
        CooperationHospitalUserAuthDataConfigDO userAuthDataConfigDO = new CooperationHospitalUserAuthDataConfigDO();
        List<CooperationHospitalUserAuthDataConfigDO> userAuthDataConfigDOList = getUserAuthConfigId(userAuthDataConfigRequest.getUcUserId());
        if (CollectionUtils.isNotEmpty(userAuthDataConfigDOList)) {
            Optional<CooperationHospitalUserAuthDataConfigDO> userAuthOptional = userAuthDataConfigDOList.stream().findFirst();
            if (userAuthOptional.isPresent()) {
                userAuthDataConfigDO = userAuthOptional.get();
            }
        }

        BeanUtil.copyProperties(userAuthDataConfigRequest, userAuthDataConfigDO);

        userAuthDataConfigDO.setChangedBy(loginUserId);
        userAuthDataConfigDO.setCreatedBy(loginUserId);
        userAuthDataConfigDO.setConfigType(userAuthDataConfigRequest.getConfigType());
        cooperationHospitalUserAuthDataConfigService.saveOrUpdate(userAuthDataConfigDO);
    }
}
