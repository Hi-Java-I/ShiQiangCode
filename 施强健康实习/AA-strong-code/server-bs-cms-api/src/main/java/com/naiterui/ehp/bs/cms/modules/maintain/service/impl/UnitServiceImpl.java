package com.naiterui.ehp.bs.cms.modules.maintain.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cooperation.hospital.analyse.dto.HospitalIdNameDTO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.maintain.emums.HospitalTypeEnum;
import com.naiterui.ehp.bs.cms.modules.maintain.mapper.UnitMapper;
import com.naiterui.ehp.bs.cms.modules.maintain.request.HospitalQuery;
import com.naiterui.ehp.bs.cms.modules.maintain.service.IUnitService;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ModifyUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.SimpleUnitVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 回回健康统计相关
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午7:11
 * @since 1.0.0
 */
@Slf4j
@Service
public class UnitServiceImpl implements IUnitService {

    @Autowired
    private UnitMapper unitMapper;
    @Autowired
    private CityMapper cityMapper;

    @Value("${hospital.query.limit:100}")
    private Integer hospitalQueryLimit;

    @Override
    public PageVO<AllExistUnitVO> getAllExistUnit(PageParamsVO pageParamsVO) {
        //构建获取所有医院请求参数
        QueryWrapper<AllExistUnitVO> entityWrapper = this.buildAllExistUnitWrapper(pageParamsVO);
        Page<AllExistUnitVO> allExistUnitPage = unitMapper.getAllExistUnitPage(pageParamsVO.getPage("dh"), entityWrapper);
        //处理地区为空情况
        handleAreaNull(allExistUnitPage.getRecords());
        return PageVO.toPageVo(allExistUnitPage);
    }

    @Override
    public List<CmsCityVO> getCity() {
        return BaseTree.toCmsCityTree(cityMapper.findCmsAll());
    }

    @Override
    public List<AllExistUnitVO> getExistUnitByCondition(String name) {
        List<AllExistUnitVO> existUnitByCondition = unitMapper.getExistUnitByCondition(name);
        //处理地区为空情况
        handleAreaNull(existUnitByCondition);
        return existUnitByCondition;
    }

    @Override
    public List<SimpleUnitVO> getSimpleExistUnitByCondition(String name) {
        return unitMapper.getSimpleExistUnitByCondition(name, hospitalQueryLimit);
    }

    @Override
    public PageVO<AllExistUnitVO> getExistUnitByConditionPagination(String hospitalName,Integer pageNo,Integer pageSize) {
        PageParamsVO paramsVO = new PageParamsVO();
        paramsVO.setPageSize(pageSize);
        paramsVO.setPageNo(pageNo);

        QueryWrapper<AllExistUnitVO> entityWrapper = this.buildAllExistUnitWrapper(paramsVO);
        Page<AllExistUnitVO> allExistUnitPage = unitMapper.getExistUnitByConditionPagination(hospitalName,paramsVO.getPage("dh"), entityWrapper);
        if(allExistUnitPage == null){
            return null;
        }
        allExistUnitPage.getRecords().forEach(allExistUnitVO -> allExistUnitVO.setHospitalName(HospitalTypeEnum.getHospitalTypeName(allExistUnitVO.getHospitalType())));

        return PageVO.toPageVo(allExistUnitPage);
    }

    @Override
    public AllExistUnitVO getExistUnitById(Integer unitId) {

        AllExistUnitVO existUnitById = unitMapper.getExistUnitById(unitId);

        //若查询为空这返回null
        if(existUnitById == null){
            return null;
        }
        //传入医院性质名称
        existUnitById.setHospitalName(HospitalTypeEnum.getHospitalTypeName(existUnitById.getHospitalType()));
        // 处理合作医院默认收货地址
        setShippingAddress(existUnitById);
        return existUnitById;
    }

    private void setShippingAddress(AllExistUnitVO existUnitById) {
        if (StringUtils.isBlank(existUnitById.getShippingAddress())){
            return;
        }
        HospitalShippingAddressDTO addressDTO = JSONObject.parseObject(existUnitById.getShippingAddress(), HospitalShippingAddressDTO.class);
        if (Objects.isNull(addressDTO)){
            return;
        }
        existUnitById.setAddressProvinceId(addressDTO.getAddressProvinceId());
        existUnitById.setAddressCityId(addressDTO.getAddressCityId());
        existUnitById.setAddressAreaId(addressDTO.getAddressAreaId());
        existUnitById.setReceiver(addressDTO.getReceiver());
        existUnitById.setAddr(addressDTO.getAddr());
        existUnitById.setAddressPhone(addressDTO.getAddressPhone());
    }

    @Override
    public List<AllExistUnitVO> getExistUnitsById(List<Integer> unitIds) {
        if(CollectionUtil.isEmpty(unitIds)){
            return null;
        }
        return unitMapper.getExistUnitsById(unitIds);
    }

    @Override
    public void modifyUnit(ModifyUnitVO modifyUnitVO) throws BusinessException {
        //操作人id
        Long userId = UserUtils.getUser().getId();
        String userIdStr = String.valueOf(userId);
        String unitName = modifyUnitVO.getUnitName();
        Integer servicePackOn = modifyUnitVO.getServicePackOn();
        checkParam(modifyUnitVO);
        //更新医院信息
        if (modifyUnitVO.getUnitId() != null) {
            if (modifyUnitVO.getAreaId() != null || unitName != null || servicePackOn != null) {
                // 校验地区+医院名称是否重复
                Long id = unitMapper.selectUnit(unitName, modifyUnitVO.getAreaId());
                if (id != null && !id.equals(modifyUnitVO.getUnitId())) {
                    throw new BusinessException(unitName + "已经存在");
                }
                unitMapper.updateUnit(modifyUnitVO, userIdStr);
            } else {
                unitMapper.hideUnit(modifyUnitVO.getUnitId(), userIdStr);
            }
        } else {
            //如果不存在 再插入
            if (unitMapper.selectUnit(unitName, modifyUnitVO.getAreaId()) != null) {
                throw new BusinessException(unitName + "已经存在");
            }
            if(StringUtils.isEmpty(unitName)){
                throw new BusinessException("医院名称必传");
            }
            if(modifyUnitVO.getCityId() == null || modifyUnitVO.getAreaId() == null || modifyUnitVO.getProvinceId() == null){
                throw new BusinessException("医院地址必传");
            }
            unitMapper.insertUnit(modifyUnitVO, userIdStr);
        }

    }

    @Override
    public List<HospitalIdNameDTO> getHospitalNameByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return new ArrayList<>();
        }else {
            return unitMapper.getHospitalNameByIds(ids);
        }
    }

    @Override
    public PageResult<AllExistUnitVO> pageExistUnitByName(HospitalQuery hospitalQuery) {
        Page<AllExistUnitVO> page = new Page<>(hospitalQuery.getPageNo(), hospitalQuery.getPageSize());
        unitMapper.pageExistUnit(page, hospitalQuery);
        PageResult<AllExistUnitVO> allExistUnitVOPageResult = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        return allExistUnitVOPageResult;
    }

    @Override
    public ResponseVO<Result> saveOrUpdateUnit(ModifyUnitVO modifyUnitVO) {
        if (Objects.isNull(modifyUnitVO.getOperator())) {
            return PublicService.returnResponseVO(Result.error("操作人不能为空"));
        }
        String operatorIdStr = String.valueOf(modifyUnitVO.getOperator());
        String unitName = modifyUnitVO.getUnitName();
        Integer servicePackOn = modifyUnitVO.getServicePackOn();
        try {
            checkParam(modifyUnitVO);
        } catch (BusinessException e) {
            return PublicService.returnResponseVO(Result.error(e.getMessage()));
        }
        //更新医院信息
        if (modifyUnitVO.getUnitId() != null) {
            // 校验地区+医院名称是否重复
            Long id = unitMapper.selectUnit(unitName, modifyUnitVO.getAreaId());
            if (id != null && !id.equals(modifyUnitVO.getUnitId())) {
                return PublicService.returnResponseVO(Result.error(unitName + "已经存在"));
            }
            if (modifyUnitVO.getAreaId() != null || unitName != null || servicePackOn != null) {
                unitMapper.updateUnit(modifyUnitVO, operatorIdStr);
            } else {
                unitMapper.hideUnit(modifyUnitVO.getUnitId(), operatorIdStr);
            }
        } else {
            //如果不存在 再插入
            if (unitMapper.selectUnit(unitName, modifyUnitVO.getAreaId()) != null) {
                return PublicService.returnResponseVO(Result.error("已经存在"));
            }
            if (StringUtils.isEmpty(unitName)) {
                return PublicService.returnResponseVO(Result.error("医院名称必传"));
            }
            if (modifyUnitVO.getCityId() == null || modifyUnitVO.getAreaId() == null || modifyUnitVO.getProvinceId() == null) {
                return PublicService.returnResponseVO(Result.error("医院地址必传"));
            }
            unitMapper.insertUnit(modifyUnitVO, operatorIdStr);
        }
        return PublicService.returnResponseVO(Result.ok());
    }

    @Override
    public List<SimpleUnitVO> getSimpleUnitBySourceType(Integer sourceType) {
        return unitMapper.getSimpleUnitBySourceType(sourceType, hospitalQueryLimit);
    }

    /**
     * 构建获取所有医院请求参数
     *
     * @param pageParamsVO
     * @return
     */
    private QueryWrapper<AllExistUnitVO> buildAllExistUnitWrapper(PageParamsVO pageParamsVO) {
        QueryWrapper<AllExistUnitVO> entityWrapper = pageParamsVO.getEntityWrapper("dh");
        return entityWrapper;
    }

    /**
     * 处理地区为空情况
     *
     * @param allExistUnitList
     */
    private void handleAreaNull(List<AllExistUnitVO> allExistUnitList) {
        allExistUnitList.forEach(all -> {
            if (all.getProvinceId() == null) {
                all.setProvinceId(all.getCityId());
                all.setProvinceName(all.getCityName());
                all.setCityId(all.getAreaId());
                all.setCityName(all.getAreaName());
                all.setAreaId(null);
                all.setAreaName(null);
            }
        });
    }

    private void checkParam(ModifyUnitVO modifyUnitVO) throws BusinessException {
        String unitName = modifyUnitVO.getUnitName();
        if (StringUtils.isNotEmpty(unitName) && unitName.length() > 30) {
            throw new BusinessException("医院名称不能大于30个字");
        }
        if (modifyUnitVO.getHospitalType() != null && HospitalTypeEnum.checkHospitalType(modifyUnitVO.getHospitalType())) {
            throw new BusinessException("医院类型不正确");
        }
        if (StringUtils.isNotEmpty(modifyUnitVO.getMedicalNotice()) && modifyUnitVO.getMedicalNotice().length() > 400) {
            throw new BusinessException("就诊须知不能大于400个字");
        }
        if (StringUtils.isNotEmpty(modifyUnitVO.getBlacklistContent()) && modifyUnitVO.getBlacklistContent().length() > 400) {
            throw new BusinessException("黑名单内容不能大于400个字");
        }
        if (StringUtils.isNotEmpty(modifyUnitVO.getWarmPrompt()) && modifyUnitVO.getWarmPrompt().length() > 400) {
            throw new BusinessException("温馨提示不能大于400个字");
        }
        if (StringUtils.isNotEmpty(modifyUnitVO.getRegistrationGuidance()) && modifyUnitVO.getRegistrationGuidance().length() > 400) {
            throw new BusinessException("挂号指引信息不能大于400个字");
        }
        // 开启合作医院默认收货地址,需要要校验地址必填
        if (YesNoEnum.YES.getValue().equals(modifyUnitVO.getAddressSwitch())) {
            Optional.ofNullable(modifyUnitVO.getAddressProvinceId()).orElseThrow(() -> new BusinessException("收货地址不能为空"));
            Optional.ofNullable(modifyUnitVO.getAddressAreaId()).orElseThrow(() -> new BusinessException("收货地址不能为空"));
            Optional.ofNullable(modifyUnitVO.getAddressCityId()).orElseThrow(() -> new BusinessException("收货地址不能为空"));
            Optional.ofNullable(modifyUnitVO.getAddr()).filter(StringUtils::isNotBlank).orElseThrow(() -> new BusinessException("详细地址不能为空"));
            Optional.ofNullable(modifyUnitVO.getReceiver()).filter(StringUtils::isNotBlank).orElseThrow(() -> new BusinessException("收货人不能为空"));
            Optional.ofNullable(modifyUnitVO.getAddressPhone()).filter(StringUtils::isNotBlank).orElseThrow(() -> new BusinessException("联系电话不能为空"));

            HospitalShippingAddressDTO addressDTO = new HospitalShippingAddressDTO();
            addressDTO.setAddressProvinceId(modifyUnitVO.getAddressProvinceId());
            addressDTO.setAddressCityId(modifyUnitVO.getAddressCityId());
            addressDTO.setAddressAreaId(modifyUnitVO.getAddressAreaId());
            addressDTO.setReceiver(modifyUnitVO.getReceiver());
            addressDTO.setAddr(modifyUnitVO.getAddr());
            addressDTO.setAddressPhone(modifyUnitVO.getAddressPhone());
            modifyUnitVO.setShippingAddress(JSONObject.toJSONString(addressDTO));
        }
    }


}

