package com.naiterui.ehp.bs.cms.modules.drugblacklist.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistSearchDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklist;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.entity.PatientDrugBlacklistItem;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.mapper.PatientDrugBlacklistMapper;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.service.IPatientDrugBlacklistService;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.vo.PatientDrugBlacklistItemVO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.vo.PatientDrugBlacklistVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Product;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.ProductMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.SkuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zws
 */
@Slf4j
@Service
@DS(DsName.EHP)
public class PatientDrugBlacklistServiceImpl extends ServiceImpl<PatientDrugBlacklistMapper, PatientDrugBlacklist> implements IPatientDrugBlacklistService {

    @Autowired
    private PatientDrugBlacklistItemServiceImpl patientDrugBlacklistItemService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SkuMapper skuMapper;

    @Autowired
    private PatientFacade patientFacade;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePatientDrugBlacklist(PatientDrugBlacklistDTO patientDrugBlacklistDTO) {

        //参数校验
        patientDrugBlacklistDTO.checkSaveParam();
        this.checkPatientDrugBlacklistDTO(patientDrugBlacklistDTO);

        //1.保存患者药品黑名单主表
        //查询患者id,如果存在则更新主表而不是保存
        final Long patientId = patientDrugBlacklistDTO.getPatientId();
        PatientDrugBlacklist patientDrugBlacklistByPatientId = this.baseMapper.selectOne(Wrappers.<PatientDrugBlacklist>lambdaQuery()
                .eq(PatientDrugBlacklist::getPatientId, patientId));
        if (Objects.nonNull(patientDrugBlacklistByPatientId)) {
            patientDrugBlacklistDTO.setId(patientDrugBlacklistByPatientId.getId());
        }
        PatientDrugBlacklist patientDrugBlacklist = patientDrugBlacklistDTO.buildPatientDrugBlacklist();
        this.saveOrUpdate(patientDrugBlacklist);
        patientDrugBlacklistDTO.setId(patientDrugBlacklist.getId());
        log.info("保存或更新患者药品黑名单主表:{}", patientDrugBlacklist);

        //2.保存患者药品黑名单药品表
        //查询已存的黑名单药品
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemExistList = patientDrugBlacklistItemService.getPatientDrugBlacklistItemByBlackId(patientDrugBlacklist.getId());
        //查询药品信息
        List<Product> productList = this.getProductListByIdList(patientDrugBlacklistDTO.getProductIdList());
        //将已存在的药品id赋值给批量操作参数
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemList = patientDrugBlacklistDTO.buildPatientDrugBlacklistItem(productList, patientDrugBlacklistItemExistList);
        patientDrugBlacklistItemService.saveOrUpdateBatch(patientDrugBlacklistItemList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePatientDrugBlacklist(PatientDrugBlacklistDTO patientDrugBlacklistDTO) {
        //参数校验
        patientDrugBlacklistDTO.checkUpdateParam();

        //1.修改患者药品黑名单主表
        PatientDrugBlacklist patientDrugBlacklist = patientDrugBlacklistDTO.buildPatientDrugBlacklist();
        this.updateById(patientDrugBlacklist);
        log.info("更新患者药品黑名单主表:{}", patientDrugBlacklist);

        //2.保存患者药品黑名单药品表
        //查询已存的黑名单药品
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemExistList = patientDrugBlacklistItemService.getPatientDrugBlacklistItemByBlackId(patientDrugBlacklist.getId());
        //查询药品信息
        List<Long> productIdList = patientDrugBlacklistDTO.getProductIdList();
        List<Product> productList = this.getProductListByIdList(productIdList);
        //将已存在的药品id赋值给批量操作参数
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemList = patientDrugBlacklistDTO.buildPatientDrugBlacklistItem(productList, patientDrugBlacklistItemExistList);
        patientDrugBlacklistItemService.saveOrUpdateBatch(patientDrugBlacklistItemList);
        //删除参数中未包含但已存在的黑名单药品
        List<Long> existProductIdList = patientDrugBlacklistItemExistList.stream().map(PatientDrugBlacklistItem::getProductId).collect(Collectors.toList());
        existProductIdList.removeAll(productIdList);
        log.info("删除参数中未包含但已存在的黑名单药品blackId:{}, productId:{}", patientDrugBlacklist.getId(), existProductIdList);
        if (CollUtil.isNotEmpty(existProductIdList)) {
            patientDrugBlacklistItemService.remove(Wrappers.<PatientDrugBlacklistItem>lambdaQuery()
                    .eq(PatientDrugBlacklistItem::getPatientDrugBlacklistId, patientDrugBlacklist.getId())
                    .in(PatientDrugBlacklistItem::getProductId, existProductIdList));
        }
    }

    /**
     * 获取药品信息
     */
    private List<Product> getProductListByIdList(List<Long> productIdList) {
        List<Product> productList = new ArrayList<>();
        if (CollUtil.isNotEmpty(productIdList)) {
            productList = productMapper.selectBatchIds(productIdList);
        }
        log.info("查询药品信息:{}", productList);
        return productList;
    }

    /**
     * 检查PatientDrugBlacklistDTO参数，用于保存
     */
    private void checkPatientDrugBlacklistDTO(PatientDrugBlacklistDTO patientDrugBlacklistDTO) {
        //判断该患者是否存在
        Long patientId = patientDrugBlacklistDTO.getPatientId();
        Long ucPatientId = patientDrugBlacklistDTO.getUcPatientId();
        if (Objects.nonNull(ucPatientId)) {
            PatientVO patientVO = patientFacade.selectByUcUserId(ucPatientId).getData();
            Ensure.that(patientVO).isNotNull().orThrowBusinessException("该患者不存在");
            patientDrugBlacklistDTO.setPatientId(patientVO.getId());
        }
        if (Objects.nonNull(patientId)) {
            PatientVO patientVO = patientFacade.selectById(patientId).getData();
            Ensure.that(patientVO).isNotNull().orThrowBusinessException("该患者不存在");
            patientDrugBlacklistDTO.setUcPatientId(patientVO.getUcUserId());
        }
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public void patientDrugBlacklistDelete(Long id) {
        //删除黑名单药品
        patientDrugBlacklistItemService.remove(Wrappers.<PatientDrugBlacklistItem>lambdaQuery()
                .eq(PatientDrugBlacklistItem::getPatientDrugBlacklistId, id));
        //删除药品黑名单主表
        this.removeById(id);
    }

    @Override
    public PageResult<PatientDrugBlacklistVO> patientDrugBlacklistPageList(PatientDrugBlacklistSearchDTO patientDrugBlacklistSearchDTO) {
        patientDrugBlacklistSearchDTO.checkParam();
        //分页查询
        Page<Long> pageParam = new Page<>(patientDrugBlacklistSearchDTO.getPageNo(), patientDrugBlacklistSearchDTO.getPageSize());
        IPage<PatientDrugBlacklistVO> patientDrugBlacklistVoPage = this.baseMapper.patientDrugBlacklistPageList(pageParam, patientDrugBlacklistSearchDTO);
        List<PatientDrugBlacklistVO> patientDrugBlacklistVOList = patientDrugBlacklistVoPage.getRecords();
        //查询黑名单药品
        List<Long> patientDrugBlacklistIdList = patientDrugBlacklistVOList.stream().map(PatientDrugBlacklistVO::getId).collect(Collectors.toList());
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemList = new ArrayList<>();
        if (CollUtil.isNotEmpty(patientDrugBlacklistIdList)) {
            patientDrugBlacklistItemList = patientDrugBlacklistItemService.list(Wrappers.<PatientDrugBlacklistItem>lambdaQuery()
                    .in(PatientDrugBlacklistItem::getPatientDrugBlacklistId, patientDrugBlacklistIdList));
        }
        List<PatientDrugBlacklistItemVO> patientDrugBlacklistItemVOList = patientDrugBlacklistItemList.stream().map(x -> {
                    PatientDrugBlacklistItemVO itemVO = new PatientDrugBlacklistItemVO();
                    BeanUtils.copyProperties(x, itemVO);
                    return itemVO;
                }
        ).collect(Collectors.toList());
        //组合药品黑名单
        Map<Long, List<PatientDrugBlacklistItemVO>> patientDrugBlacklistIdMap = patientDrugBlacklistItemVOList.stream().collect(Collectors.groupingBy(PatientDrugBlacklistItemVO::getPatientDrugBlacklistId));
        for (PatientDrugBlacklistVO patientDrugBlacklistVO : patientDrugBlacklistVOList) {
            List<PatientDrugBlacklistItemVO> list = Optional.ofNullable(patientDrugBlacklistIdMap.get(patientDrugBlacklistVO.getId()))
                    .orElse(new ArrayList<>());
            patientDrugBlacklistVO.setPatientDrugBlacklistItemVOList(list);
        }
        return new PageResult<>(patientDrugBlacklistVOList,
                (int) patientDrugBlacklistVoPage.getTotal(),
                patientDrugBlacklistSearchDTO.getPageSize(),
                patientDrugBlacklistSearchDTO.getPageNo());
    }

    @Override
    public PatientDrugBlacklistVO patientDrugBlacklistDetail(Long id) {
        //查询药品黑名单主表
        PatientDrugBlacklist patientDrugBlacklist = this.baseMapper.selectOne(Wrappers.<PatientDrugBlacklist>lambdaQuery()
                .eq(PatientDrugBlacklist::getId, id));
        Ensure.that(patientDrugBlacklist).isNotNull().orThrowBusinessException("该黑名单不存在");
        //查询黑名单药品
        List<PatientDrugBlacklistItem> patientDrugBlacklistItemList = patientDrugBlacklistItemService.list(Wrappers.<PatientDrugBlacklistItem>lambdaQuery()
                .eq(PatientDrugBlacklistItem::getPatientDrugBlacklistId, id));
        //查询患者信息
        Result<PatientVO> patientVoResult = patientFacade.selectById(patientDrugBlacklist.getPatientId());
        Ensure.that(patientVoResult.isSuccess()).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        PatientVO patientVo = patientVoResult.getData();

        PatientDrugBlacklistVO patientDrugBlacklistVo = new PatientDrugBlacklistVO();
        return patientDrugBlacklistVo.fillByPatientDrugBlacklist(patientDrugBlacklist)
                .fillByPatientDrugBlacklistItem(patientDrugBlacklistItemList)
                .fillByPatient(patientVo);
    }

    @Override
    public List<Long> getInDrugBlacklistByPatientIdAndSkuIds(Long patientId, List<Long> skuIds) {
        //查询患者ucId
        PatientVO patientVO = patientFacade.selectById(patientId).getData();

        List<Long> drugBlacklistList = new ArrayList<>();
        if (CollUtil.isNotEmpty(skuIds) && Objects.nonNull(patientVO)) {
            Long ucUserId = patientVO.getUcUserId();
            //通过skuId集合查找商品productId
            List<Sku> skuList = skuMapper.selectList(Wrappers.<Sku>lambdaQuery()
                    .in(Sku::getId, skuIds));
            List<Long> productIdList = skuList.stream().map(Sku::getProductId).collect(Collectors.toList());
            //查询在商品productId中该患者的黑名单药品productId
            List<Long> patientProductIdList = this.baseMapper.getInDrugBlacklistByUcPatientIdAndSkuIds(ucUserId, productIdList);
            //找出处于患者黑名单中的药品
            drugBlacklistList = skuList.stream().filter(x -> patientProductIdList.contains(x.getProductId())).map(Sku::getId).collect(Collectors.toList());
        }
        return drugBlacklistList;
    }
}
