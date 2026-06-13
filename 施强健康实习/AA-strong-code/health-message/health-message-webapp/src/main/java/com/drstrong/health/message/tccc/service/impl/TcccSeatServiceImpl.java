package com.drstrong.health.message.tccc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.tccc.client.ITcccClient;
import com.drstrong.health.message.tccc.config.TencentCloudProperties;
import com.drstrong.health.message.tccc.constant.Constants;
import com.drstrong.health.message.tccc.dto.CreateSeatDTO;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.mapper.TcccSeatMapper;
import com.drstrong.health.message.tccc.request.InitRegisterSeatRequest;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.request.TcccUserSeatDeleteRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import com.drstrong.health.message.tccc.service.ITccUserSeatLogService;
import com.drstrong.health.message.tccc.service.ITcccSeatService;
import com.drstrong.health.message.tccc.service.strategy.AccountFactory;
import com.drstrong.health.message.tccc.util.TcccUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import com.tencentcloudapi.ccc.v20200210.models.ModifyStaffRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 腾讯云呼叫中心客服坐席信息 服务实现类
 * </p>
 *
 * @author lx
 * @since 2023-02-07
 */
@Slf4j
@Service
public class TcccSeatServiceImpl extends ServiceImpl<TcccSeatMapper, TcccSeat> implements ITcccSeatService {

    @Autowired
    private ITcccClient tcccClient;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private AccountFactory accountFactory;

    @Resource
    private ITccUserSeatLogService iTccUserSeatLogService;

    @Resource
    private TencentCloudProperties tencentCloudProperties;

    @Override
    public Result<Void> registerAndSaveSeat(RegisterSeatRequest registerSeatRequest) {
        // 防重复提交
        String key = String.format(Constants.REGISTER_TCCC_REDIS_KEY, registerSeatRequest.getUcUserId());
        try {
            // 校验
            StringBuilder sb = new StringBuilder();
            if (!checkBeforeRegisterToTccc(registerSeatRequest, key, sb)) {
                return Result.failed(sb.toString());
            }
            // 注册到tccc
            CreateSeatDTO createSeatDTO = buildCreateSeatDTO(registerSeatRequest);
            boolean success = tcccClient.registerOneSeat(createSeatDTO, true);
            if (!success){
                log.error("注册tccc失败，param={}", registerSeatRequest);
                return Result.failed("注册失败");
            }
            // 注册到tccc成功后，保存坐席信息
            TcccSeat tcccSeat = buildTcccSeat(registerSeatRequest);
            //保存虚拟坐席数据
            this.save(tcccSeat);
            return Result.success();
        } finally {
            redisUtils.del(key);
        }
    }

    @Override
    public Result<Void> modifySeat(ModifySeatRequest modifySeatRequest) {
        ModifyStaffRequest modifyStaffRequest = buildModifyStaffRequest(modifySeatRequest);
        if (tcccClient.modifySeat(modifyStaffRequest)) {
            updateLocalSeat(modifySeatRequest);
            return Result.success();
        }
        return Result.failed("修改失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> batchDeleteUseSeat(TcccUserSeatDeleteRequest tcccUserSeatDeleteRequest) {
        //1、查询本次需要更新的记录数
        List<TcccSeat> tcccSeatList = getTcccUserSeatList(tcccUserSeatDeleteRequest);
        //2、进行更新操作
        LambdaUpdateWrapper<TcccSeat> updateWrapper = Wrappers.<TcccSeat>lambdaUpdate()
                .in(TcccSeat::getSeatErpId, tcccUserSeatDeleteRequest.getErpIdList())
                .eq(TcccSeat::getSeatType,  tcccUserSeatDeleteRequest.getSeatType())
                .set(TcccSeat::getDeleteFlag, YesNoEnum.YES.getValue());

        boolean isExecuteOk = this.update(updateWrapper);

        //3、执行日志保存记录
        iTccUserSeatLogService.saveDeleteUserSeatLog(tcccSeatList, isExecuteOk);

        return Result.success(isExecuteOk);
    }

    /**
     * 查询注册虚拟坐席数据列表
     * @param tcccUserSeatDeleteRequest 注册坐席请求对象
     * @return List<TcccSeat>
     */
    private List<TcccSeat> getTcccUserSeatList(TcccUserSeatDeleteRequest tcccUserSeatDeleteRequest){
        LambdaQueryWrapper<TcccSeat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TcccSeat::getSeatErpId, tcccUserSeatDeleteRequest.getErpIdList());
        queryWrapper.eq(TcccSeat::getSeatType,  tcccUserSeatDeleteRequest.getSeatType());
        queryWrapper.eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Result<Boolean> registerOrNot(Long ucUserId) {
        LambdaQueryWrapper<TcccSeat> queryWrapper = Wrappers.<TcccSeat>lambdaQuery();
        queryWrapper.eq(TcccSeat::getSeatUcUserId, ucUserId);
        queryWrapper.eq(TcccSeat::getSeatType, UserUtil.getRole());
        queryWrapper.eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        TcccSeat tcccSeat = this.getOne(queryWrapper);
        return Objects.isNull(tcccSeat) ? Result.success(false) : Result.success(true);
    }

    @Override
    public Result<Boolean> checkRegisterTcc(Long ucUserId, Integer userSeatType) {
        LambdaQueryWrapper<TcccSeat> queryWrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatUcUserId, ucUserId)
                .eq(TcccSeat::getSeatType, userSeatType)
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        TcccSeat tcccSeat = this.getOne(queryWrapper);
        return Objects.isNull(tcccSeat) ? Result.success(false) : Result.success(true);
    }

    @Override
    public TcccSeat getInfoBySeatUcUserIdAndSeatType(Long seatUcUserId, Integer seatType) {
        LambdaQueryWrapper<TcccSeat> wrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatType, seatType)
                .eq(TcccSeat::getSeatUcUserId, seatUcUserId)
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public TcccSeat getInfoByPhone(String phone, Integer seatType) {
        LambdaQueryWrapper<TcccSeat> wrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatPhone, phone)
                .eq(TcccSeat::getSeatType, seatType)
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    /**
     * 根据中台用户id以及坐席类型查询对应的坐席数据
     * @param ucUserId 中台用户id
     * @param seatType 坐席类型
     * @return TcccSeatVO
     */
    @Override
    public Result<TcccSeatVO> getTcccSeatVO(Long ucUserId, Integer seatType) {
        Result<TcccSeatVO> result = new Result<>();

        TcccSeat tcccSeat = getInfoBySeatUcUserIdAndSeatType(ucUserId, seatType);
        if(Objects.isNull(tcccSeat)){
            return result;
        }

        TcccSeatVO tcccSeatVO = new TcccSeatVO();
        tcccSeatVO.setSeatErpId(tcccSeat.getSeatErpId());
        tcccSeatVO.setSeatMobile(tcccSeat.getSeatPhone());
        tcccSeatVO.setSeatEmail(tcccSeat.getSeatEmail());
        tcccSeatVO.setSeatName(tcccSeat.getSeatName());
        tcccSeatVO.setSeatType(tcccSeat.getSeatType());
        tcccSeatVO.setSeatUcUserId(String.valueOf(tcccSeat.getSeatUcUserId()));
        tcccSeatVO.setAppId(tencentCloudProperties.getSdkAppId());
        return Result.success(tcccSeatVO);
    }

    @Override
    public Result<Void> initRegisterAndSaveSeat(InitRegisterSeatRequest initRegisterSeatRequest) {
        //构建注册信息
        List<RegisterSeatRequest> registerSeatRequestList = accountFactory.getUserStrategy(initRegisterSeatRequest.getUserRole()).buildRegisterSeatRequest(initRegisterSeatRequest.getUcUserIds());

        for (RegisterSeatRequest registerSeatRequest : registerSeatRequestList) {
            registerAndSaveSeat(registerSeatRequest);
        }
        return Result.success();
    }

    @Override
    public TcccSeat getInfoByEmail(String seatEmail) {
        LambdaQueryWrapper<TcccSeat> wrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatEmail, seatEmail)
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue())
                .last("LIMIT 1");

        return this.getOne(wrapper);

    }

    private boolean checkBeforeRegisterToTccc(RegisterSeatRequest registerSeatRequest, String key, StringBuilder sb){
        if (!redisUtils.setIfAbsent(key, "1", 10)){
            sb.append("当前存在正在处理的请求，请稍后再试");
            return false;
        }
        // 校验该手机号是否已经注册
        // 医助不校验手机号
        if (!AccountTypeEnum.isDoctorAssistant(registerSeatRequest.getUserRole())) {
            TcccSeat phoneTcccSeat = getInfoByPhone(registerSeatRequest.getPhone(), registerSeatRequest.getUserRole());
            if (phoneTcccSeat != null) {
                sb.append("该手机号已被其他账号验证");
                return false;
            }
        }

        // 校验当前用户是否已经注册tccc
        TcccSeat tcccSeat = getSingleTcccUserSeat(registerSeatRequest.getUserRole(), registerSeatRequest.getErpId());
        if (tcccSeat != null) {
            sb.append("请勿重复注册");
            return false;
        }
        return true;
    }

    /**
     * 根据坐席类型、档案号条件获取单个对象
     * @param seatType 坐席类别
     * @param seatErpId 坐席对应的档案号
     * @return TcccSeat
     */
    private TcccSeat getSingleTcccUserSeat(Integer seatType, String seatErpId){
        LambdaQueryWrapper<TcccSeat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcccSeat::getSeatType,seatType);
        queryWrapper.eq(TcccSeat::getSeatErpId, seatErpId);
        queryWrapper.eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        return this.getOne(queryWrapper);
    }


    private CreateSeatDTO buildCreateSeatDTO(RegisterSeatRequest registerSeatRequest){
        String erpId = registerSeatRequest.getErpId();
        // 获取注册邮箱
        String email = TcccUtil.getEmailByUserRoleAndErpId(registerSeatRequest.getUserRole(), erpId);
        CreateSeatDTO createSeatDTO = new CreateSeatDTO();
        createSeatDTO.setName(registerSeatRequest.getName());
        createSeatDTO.setPhone(registerSeatRequest.getPhone());
        createSeatDTO.setEmail(email);
        createSeatDTO.setUserRole(registerSeatRequest.getUserRole());
        // 客服工号，这里使用用户erpId
        createSeatDTO.setUcUserId(registerSeatRequest.getUcUserId());
        createSeatDTO.setStaffNumber(erpId);
        return createSeatDTO;
    }

    private TcccSeat buildTcccSeat(RegisterSeatRequest registerSeatRequest){
        Long ucUserId = registerSeatRequest.getUcUserId();
        String erpId = registerSeatRequest.getErpId();
        Integer userRole = registerSeatRequest.getUserRole();
        // 获取注册邮箱
        String email = TcccUtil.getEmailByUserRoleAndErpId(userRole, erpId);
        TcccSeat tcccSeat = new TcccSeat();
        tcccSeat.setSeatType(userRole);
        tcccSeat.setSeatUcUserId(ucUserId);
        tcccSeat.setSeatErpId(erpId);
        tcccSeat.setSeatName(registerSeatRequest.getName());
        tcccSeat.setSeatPhone(registerSeatRequest.getPhone());
        tcccSeat.setSeatEmail(email);
        tcccSeat.setCreatedBy(ucUserId);
        tcccSeat.setChangedBy(ucUserId);
        return tcccSeat;
    }

    private ModifyStaffRequest buildModifyStaffRequest(ModifySeatRequest modifySeatRequest){
        ModifyStaffRequest modifyStaffRequest = new ModifyStaffRequest();
        modifyStaffRequest.setEmail(modifySeatRequest.getEmail());
        if (StringUtils.isNotEmpty(modifySeatRequest.getName())) {
            modifyStaffRequest.setName(modifySeatRequest.getName());
        }
        if (StringUtils.isNotEmpty(modifySeatRequest.getPhone())) {
            modifyStaffRequest.setPhone(modifySeatRequest.getPhone());
        }
        if (StringUtils.isNotEmpty(modifySeatRequest.getNick())) {
            modifyStaffRequest.setNick(modifySeatRequest.getNick());
        }
        if (Objects.nonNull(modifySeatRequest.getSkillGroupIds())) {
            modifyStaffRequest.setSkillGroupIds(modifySeatRequest.getSkillGroupIds());
        }
        if (Objects.nonNull(modifySeatRequest.getUseMobileCallOut())) {
            modifyStaffRequest.setUseMobileCallOut(modifySeatRequest.getUseMobileCallOut());
        }
        if (Objects.nonNull(modifySeatRequest.getUseMobileAccept())) {
            modifyStaffRequest.setUseMobileAccept(Long.valueOf(modifySeatRequest.getUseMobileAccept()));
        }
        return modifyStaffRequest;
    }

    private void updateLocalSeat(ModifySeatRequest modifySeatRequest){
        if(modifySeatRequest.getPhone().startsWith("0086")){
            modifySeatRequest.setPhone(modifySeatRequest.getPhone().substring(4));
        }

        LambdaUpdateWrapper<TcccSeat> updateWrapper = Wrappers.<TcccSeat>lambdaUpdate()
                .eq(TcccSeat::getSeatEmail, modifySeatRequest.getEmail())
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue())
                .set(StringUtils.isNotEmpty(modifySeatRequest.getPhone()), TcccSeat::getSeatPhone, modifySeatRequest.getPhone())
                .set(StringUtils.isNotEmpty(modifySeatRequest.getName()), TcccSeat::getSeatName, modifySeatRequest.getName());
        this.update(updateWrapper);
    }


}
