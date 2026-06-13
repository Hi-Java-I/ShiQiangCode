package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.bo.DoctorPageBO;
import com.drstrong.health.assistant.bo.UserDetailBO;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.dao.DaDoctorListLogDao;
import com.drstrong.health.assistant.dao.DaGenerateOrderBlackListDao;
import com.drstrong.health.assistant.dao.DaGenerateOrderWhiteListDao;
import com.drstrong.health.assistant.entity.DaDoctorListLog;
import com.drstrong.health.assistant.entity.DaGenerateOrderBlackListEntity;
import com.drstrong.health.assistant.entity.DaGenerateOrderWhiteListEntity;
import com.drstrong.health.assistant.feign.ICmsFeignClient;
import com.drstrong.health.assistant.feign.IDoctorFeignClient;
import com.drstrong.health.assistant.model.dto.DoctorListDTO;
import com.drstrong.health.assistant.model.response.DoctorListCountVO;
import com.drstrong.health.assistant.model.response.DoctorListLogVO;
import com.drstrong.health.assistant.service.IDoctorListService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class IDoctorListServiceImpl implements IDoctorListService {


    @Autowired
    private DaDoctorListLogDao daDoctorListLogDao;

    @Autowired
    private DaGenerateOrderBlackLisService daGenerateOrderBlackLisService;

    @Autowired
    private DaGenerateOrderWhiteLisService daGenerateOrderWhiteLisService;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private DaGenerateOrderWhiteListDao daGenerateOrderWhiteListDao;

    @Autowired
    private DaGenerateOrderBlackListDao daGenerateOrderBlackListDao;

    @Autowired
    private DoctorFacade doctorFacade;

    @Component
    public class DaGenerateOrderBlackLisService extends ServiceImpl<DaGenerateOrderBlackListDao, DaGenerateOrderBlackListEntity> {

    }

    @Component
    public class DaGenerateOrderWhiteLisService extends ServiceImpl<DaGenerateOrderWhiteListDao, DaGenerateOrderWhiteListEntity> {

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> addwhiteList(Long doctorId, String doctorName, Integer type) {
        LambdaQueryWrapper<DaGenerateOrderWhiteListEntity> eq = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaQuery().
                eq(DaGenerateOrderWhiteListEntity::getDoctorId, doctorId).
                eq(DaGenerateOrderWhiteListEntity::getDeleteFlag, 0)
                .eq(DaGenerateOrderWhiteListEntity::getWorkOrderType, type);
        DaGenerateOrderWhiteListEntity one = daGenerateOrderWhiteListDao.selectOne(eq);
        if (Objects.nonNull(one)) {
            return CommonResponse.success();
        }
        one = new DaGenerateOrderWhiteListEntity();
        one.setDoctorId(doctorId);
        one.setWorkOrderType(type);
        one.setDoctorName(doctorName);
        daGenerateOrderWhiteListDao.insert(one);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> addList(DoctorListDTO request) {
        if(request.getListType()==null){
            return CommonResponse.fail("名单类型不得为空");
        }
        if(request.getDoctorId()==null){
            return CommonResponse.fail("医生id不得为空");
        }
        if(request.getOperationId()==null){
            return CommonResponse.fail("操作人id不得为空");
        }
        if(request.getListType()==null){
            return CommonResponse.fail("名单类型不得为空");
        }
        DaDoctorListLog daDoctorListLog = new DaDoctorListLog();
        ResponseVO<Map<String, Object>> detail = doctorFeignClient.detail(request.getDoctorId());
        if (detail.getCode() != 0) {
            return CommonResponse.fail("医生id不存在");
        }
        String doctorName = detail.getData().get(0).get("name").toString();
        //校验是否已经存在该医生
        LambdaQueryWrapper<DaGenerateOrderBlackListEntity> eq = Wrappers.<DaGenerateOrderBlackListEntity>lambdaQuery().
                eq(DaGenerateOrderBlackListEntity::getDoctorId, request.getDoctorId()).
                eq(DaGenerateOrderBlackListEntity::getDeleteFlag, 0)
                .eq(DaGenerateOrderBlackListEntity::getListType, request.getListType());
        DaGenerateOrderBlackListEntity one = daGenerateOrderBlackLisService.getOne(eq);
        if(one!=null){
            return CommonResponse.fail("黑名单已存在该医生，请不要重复添加");
        }
        DaGenerateOrderBlackListEntity daGenerateOrderBlackListEntity = new DaGenerateOrderBlackListEntity();
        BeanUtils.copyProperties(request, daGenerateOrderBlackListEntity);
        daGenerateOrderBlackListEntity.setCreatedBy(request.getOperationId());
        daGenerateOrderBlackListEntity.setChangedBy(request.getOperationId());
        daGenerateOrderBlackListEntity.setDoctorName(doctorName);
        daGenerateOrderBlackLisService.save(daGenerateOrderBlackListEntity);
        //插入日志
        if (request.getListType() == WorkOrderConstant.BD_BLACK_LIST) {
            daDoctorListLog.setOperationLog("新增销售工单-医生黑名单");
        } else if (request.getListType() == WorkOrderConstant.DA_BLACK_LIST) {
            //新增
            daDoctorListLog.setOperationLog("新增健管工单-医生黑名单");
        }
        //插入操作日志
        daDoctorListLog.setListType(request.getListType()+2);
        daDoctorListLog.setDoctorId(request.getDoctorId());
        daDoctorListLog.setChangedBy(request.getOperationId());
        daDoctorListLog.setCreatedBy(request.getOperationId());
        daDoctorListLogDao.insert(daDoctorListLog);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void>  delete(DoctorListDTO request) {

        if(request.getId()==null){
            return CommonResponse.fail("id不得为空");
        }
        if(request.getOperationId()==null){
            return CommonResponse.fail("操作人id不得为空");
        }
        if(request.getListType()==null){
            return CommonResponse.fail("名单类型不得为空");
        }
        DaGenerateOrderBlackListEntity daGenerateOrderBlackListEntity = new DaGenerateOrderBlackListEntity();
        daGenerateOrderBlackListEntity.setId(request.getId());
        //不纯在的id 直接返回
        DaGenerateOrderBlackListEntity one = daGenerateOrderBlackLisService.getById(request.getId());
        if (Objects.isNull(one)) {
            return CommonResponse.success();
        }
        daGenerateOrderBlackListEntity.setDeleteFlag(1);
        DaDoctorListLog daDoctorListLog = new DaDoctorListLog();
        //逻辑删除黑名单
        daGenerateOrderBlackLisService.update(Wrappers.<DaGenerateOrderBlackListEntity>lambdaUpdate().
                eq(DaGenerateOrderBlackListEntity::getId, request.getId()).
                set(DaGenerateOrderBlackListEntity::getDeleteFlag, 1));
        if (request.getListType() == WorkOrderConstant.BD_BLACK_LIST) {
            daDoctorListLog.setOperationLog("删除销售工单-医生黑名单");
        } else if (request.getListType() == WorkOrderConstant.DA_BLACK_LIST) {
            daDoctorListLog.setOperationLog("删除健管工单-医生黑名单");
        }
        //插入操作日志
        daDoctorListLog.setListType(request.getListType()+2);
        daDoctorListLog.setDoctorId(request.getDoctorId());
        daDoctorListLog.setChangedBy(request.getOperationId());
        daDoctorListLog.setCreatedBy(request.getOperationId());
        daDoctorListLogDao.insert(daDoctorListLog);
        return CommonResponse.success();
    }

    @Override
    public Page<DoctorPageBO> doctorPageList(DoctorListDTO request) {
        Integer pageSize = request.getPageSize();
        Integer currPage = request.getCurrPage();
        //黑名单操作
        //获取医生id 及操作人
        LambdaQueryWrapper<DaGenerateOrderBlackListEntity> daGenerateOrderBlackListEntityLambdaQueryWrapper = Wrappers.lambdaQuery(DaGenerateOrderBlackListEntity.class).eq(DaGenerateOrderBlackListEntity::getListType, request.getListType())
                .orderByDesc(DaGenerateOrderBlackListEntity::getCreatedAt);
        if(request.getDoctorId()!=null){
            daGenerateOrderBlackListEntityLambdaQueryWrapper.eq(DaGenerateOrderBlackListEntity::getDoctorId,request.getDoctorId());
        }
        Page<DaGenerateOrderBlackListEntity> page = daGenerateOrderBlackLisService.page(new Page<>(currPage, pageSize)
                ,daGenerateOrderBlackListEntityLambdaQueryWrapper);
        List<DaGenerateOrderBlackListEntity> records = page.getRecords();
        Page<DoctorPageBO> page1 = new Page();
        if (CollectionUtils.isNotEmpty(records)) {
            //获取医生id 操作人map
            Map<Long, DaGenerateOrderBlackListEntity> collect = records.stream().collect(Collectors.toMap(DaGenerateOrderBlackListEntity::getDoctorId, Function.identity()));
            //获取医生id 集合
            List<Long> doctorIds = records.stream().map(DaGenerateOrderBlackListEntity::getDoctorId).collect(Collectors.toList());
            //远程调用获取医生 医院及 bd 相关信息
            List<DoctorPageBO> userDetail = cmsFeignClient.doctorList(doctorIds);
            //获取操作人 id 集合
            List<Long> userIds = records.stream().map(DaGenerateOrderBlackListEntity::getCreatedBy).collect(Collectors.toList());
            //获取操作人 名字
            List<UserDetailBO> userDetailBOS = cmsFeignClient.userList(userIds);
            //获取操作人map
            Map<Long, String> userDetailBOMap = userDetailBOS.stream().collect(Collectors.toMap(UserDetailBO::getId, UserDetailBO::getName));
            userDetail.forEach(e -> {
                e.setOperator(collect.get(e.getId()).getCreatedBy());
                e.setOperatorName(userDetailBOMap.get(e.getOperator()));
                e.setDoctorId(e.getId());
                e.setId(collect.get(e.getDoctorId()).getId());
                e.setCreatedAt(collect.get(e.getDoctorId()).getCreatedAt());
            });
            //包装参数返回

            BeanUtils.copyProperties(page, page1);
            userDetail = userDetail.stream().sorted(Comparator.comparing(DoctorPageBO::getCreatedAt).reversed()).collect(Collectors.toList());
            page1.setRecords(userDetail);


        }
        return page1;
    }

    @Override
    public CommonResponse<Page<DoctorListLogVO>> logPageList(DoctorListDTO request) {
        Integer pageSize = request.getPageSize();
        Integer currPage = request.getCurrPage();
        LambdaQueryWrapper<DaDoctorListLog> wrapper = Wrappers.<DaDoctorListLog>lambdaQuery()
                .eq(DaDoctorListLog::getListType, request.getListType()+2).orderByDesc(DaDoctorListLog::getId);
        //获取日志数据
        Page<DaDoctorListLog> daDoctorListLogPage = daDoctorListLogDao.selectPage(new Page<>(currPage, pageSize), wrapper);
        List<DaDoctorListLog> records = daDoctorListLogPage.getRecords();
        List<DoctorListLogVO> doctorListLogVOS = new ArrayList<>();
        Page<DoctorListLogVO> voPage = new Page<>();
        if(CollectionUtils.isNotEmpty(records)){
            List<Long> userIds = records.stream().map(DaDoctorListLog::getCreatedBy).collect(Collectors.toList());
            //获取操作人姓名
            List<UserDetailBO> userDetailBOS = cmsFeignClient.userList(userIds);
            Map<Long, String> userInfoMap = userDetailBOS.stream().collect(Collectors.toMap(UserDetailBO::getId, UserDetailBO::getName));
            for (DaDoctorListLog record : records) {
                DoctorListLogVO doctorListLogVO = new DoctorListLogVO();
                doctorListLogVO.setDoctorId(record.getDoctorId());
                doctorListLogVO.setOperationLog(record.getOperationLog());
                doctorListLogVO.setOperationTime(record.getChangedAt());
                doctorListLogVO.setOperationName(userInfoMap.get(record.getCreatedBy()));
                doctorListLogVOS.add(doctorListLogVO);
            }
            BeanUtils.copyProperties(daDoctorListLogPage,voPage);
            voPage.setRecords(doctorListLogVOS);
        }
        return CommonResponse.success(voPage);
    }

    @Override
    public List<DoctorListCountVO> doctorCountList() {
        //获取 数量
        List<DoctorListCountVO> doctorListCountVOS = daDoctorListLogDao.doctorCountList();
        //获取时间
        List<DoctorListCountVO> doctorGetTime=daDoctorListLogDao.doctorGetTime();
        for (DoctorListCountVO doctorListCountVO : doctorListCountVOS) {
            for (DoctorListCountVO listCountVO : doctorGetTime) {
                if(doctorListCountVO.getListName().equals(listCountVO.getListName())){
                    doctorListCountVO.setUpdateTime(listCountVO.getUpdateTime());
                }
            }
        }
        return doctorListCountVOS;
    }

    @Override
    public CommonResponse<Boolean> checkDoctorWhiteList(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result == null || result.getData() == null) {
            log.info("根据ucDoctorId-{}未查询到医生信息", ucDoctorId);
            return CommonResponse.success(false);
        } else {
            Wrapper<DaGenerateOrderWhiteListEntity> whiteListQuaryWrapper = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaUpdate()
                    .eq(DaGenerateOrderWhiteListEntity::getDoctorId, result.getData().getId())
                    .eq(DaGenerateOrderWhiteListEntity::getDeleteFlag, 0);
            return CommonResponse.success(daGenerateOrderWhiteListDao.selectCount(whiteListQuaryWrapper) > 0);
        }
    }

    @Override
    public CommonResponse<Boolean> checkDoctorBlackList(Long ucDoctorId, Integer type) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result == null || result.getData() == null) {
            log.info("根据ucDoctorId-{}未查询到医生信息", ucDoctorId);
            return CommonResponse.fail("未查询到医生信息");
        } else {
            Wrapper<DaGenerateOrderBlackListEntity> blackListQuaryWrapper = Wrappers.<DaGenerateOrderBlackListEntity>lambdaUpdate()
                    .eq(DaGenerateOrderBlackListEntity::getDoctorId, result.getData().getId())
                    .eq(DaGenerateOrderBlackListEntity::getListType,type)
                    .eq(DaGenerateOrderBlackListEntity::getDeleteFlag, 0);
            return CommonResponse.success(daGenerateOrderBlackListDao.selectCount(blackListQuaryWrapper) > 0);
        }
    }

    @Override
    public List<Long> getWhistList() {
        List<Long> doctorIds = new ArrayList<>();
        List<DaGenerateOrderWhiteListEntity> list = daGenerateOrderWhiteLisService.list(Wrappers.emptyWrapper());
        if(CollectionUtils.isNotEmpty(list)){
            doctorIds=list.stream().map(DaGenerateOrderWhiteListEntity::getDoctorId).collect(Collectors.toList());
        }
        return doctorIds;
    }

    @Override
    public List<Long> getBlackList() {
        List<Long> doctorIds = new ArrayList<>();
        List<DaGenerateOrderBlackListEntity> list = daGenerateOrderBlackLisService.list(Wrappers.lambdaQuery(DaGenerateOrderBlackListEntity.class)
        .eq(DaGenerateOrderBlackListEntity::getListType,WorkOrderConstant.DA_BLACK_LIST));
        if(CollectionUtils.isNotEmpty(list)){
            doctorIds=list.stream().map(DaGenerateOrderBlackListEntity::getDoctorId).collect(Collectors.toList());
        }
        return doctorIds;
    }

    @Override
    public Set<Long> getWhiteUcDoctorIdListByType(Integer workOrderType) {
        Set<Long> ucDoctorIdSet = new HashSet<>();
        Wrapper<DaGenerateOrderWhiteListEntity> whiteListQuaryWrapper = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaUpdate()
                .eq(DaGenerateOrderWhiteListEntity::getWorkOrderType, workOrderType)
                .eq(DaGenerateOrderWhiteListEntity::getDeleteFlag, 0);
        List<DaGenerateOrderWhiteListEntity> entityList = daGenerateOrderWhiteListDao.selectList(whiteListQuaryWrapper);
        if (CollUtil.isNotEmpty(entityList)) {
            List<Long> doctorIdList = entityList.stream().map(DaGenerateOrderWhiteListEntity::getDoctorId).collect(Collectors.toList());
            List<DoctorVO> doctorVoList = doctorFacade.selectByDoctorIdList(doctorIdList).getData();
            ucDoctorIdSet = doctorVoList.stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet());
        }
        if (CollUtil.isEmpty(ucDoctorIdSet)) {
            ucDoctorIdSet.add(-1L);
        }
        return ucDoctorIdSet;
    }

}