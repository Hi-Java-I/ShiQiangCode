package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.MedicineDefaultUsage;
import com.naiterui.ehp.bs.cms.modules.wms.feign.IUsageFeignClient;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.MedicineDefaultUsageMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISmartUsageService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuInfoVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteParamVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageBO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author guoyongxiang
 * @date 2020/6/23 18:42
 * @since 1.0.0
 */
@Service
public class SmartUsageServiceImpl extends ServiceImpl<MedicineDefaultUsageMapper, MedicineDefaultUsage> implements ISmartUsageService {

    @Autowired
    private IUsageFeignClient usageFeignClient;
    
    @Autowired
    private IDictService iDictService;
    
    @Override
    public PageVO<SkuUsageLiteVO> getList(PageParamsVO pageParamsVO, SkuUsageLiteParamVO skuUsageLiteParamVO) {
        QueryWrapper<SkuUsageLiteParamVO> queryWrapper = this.buildEntityWrapper(pageParamsVO, skuUsageLiteParamVO);
        IPage<SkuUsageLiteVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), queryWrapper);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //增加药品属性
        page.getRecords().forEach(r->r.setMedicineAttributeStr(medicineAttributesMap.get(String.valueOf(r.getMedicineAttributeId())).get(0).getValue()));
        return PageVO.toPageVo(page);

    }

    @Override
    public SkuUsageVO getDetail(Long skuId) {
        SkuInfoVO skuInfoVO = this.baseMapper.getSkuById(skuId);
        UsageVO usageVO = this.baseMapper.getUsageById(skuId);
        SkuUsageVO skuUsageVO  = SkuUsageVO.builder().sku(skuInfoVO).usage(usageVO == null ? new UsageVO() : usageVO).build();
        if (Objects.equals(skuUsageVO.getUsage().getMedicationCycle(),0)){
            skuUsageVO.getUsage().setMedicationCycle(null);
        }
        return skuUsageVO;
    }

    @Override
    public void save(Long skuId, UsageVO usageVO) throws BusinessException {
        UsageBO usageBO = new UsageBO();
        BeanUtils.copyProperties(usageVO, usageBO);
        Assert.isTrue(Objects.isNull(usageBO.getMedicationCycle()) || usageBO.getMedicationCycle() > 0,()->new com.drstrong.health.common.exception.BusinessException("用药周期必须大于0"));
        usageBO.setSkuId(skuId);
        usageFeignClient.save(Lists.newArrayList(usageBO));

    }

    @Override
    public void upload(MultipartFile file) throws IOException, BusinessException {
        List<SkuUsageExcelVO> excelVOList = EasyExcel.read(file.getInputStream()).head(SkuUsageExcelVO.class).headRowNumber(3).sheet().doReadSync();
        if (file == null || excelVOList.isEmpty()) {
            throw new BusinessException("未能读取到有效excel数据");
        }
        List<UsageBO> list = excelVOList.stream().map(e -> {
            UsageBO usageBO = new UsageBO();
            BeanUtils.copyProperties(e, usageBO);
            return usageBO;
        }).collect(Collectors.toList());
        this.usageFeignClient.save(list);
    }

    @Override
    public List<SkuUsageExcelVO> getList4Excel() {
        return this.baseMapper.getUnsetUsageSkuList();
    }

    private QueryWrapper<SkuUsageLiteParamVO> buildEntityWrapper(PageParamsVO pageParamsVO, SkuUsageLiteParamVO skuUsageLiteParamVO) {
        QueryWrapper<SkuUsageLiteParamVO> entityWrapper = pageParamsVO.getEntityWrapper("s");

        //sku名称
        String name = skuUsageLiteParamVO.getSkuName();
        entityWrapper.like(StringUtils.isNotBlank(name), "s.name", name);

        // sku编码
        String skuNumber = skuUsageLiteParamVO.getSkuNumber();
        entityWrapper.eq(StringUtils.isNotBlank(skuNumber), "s.number", skuNumber);

        // 商品编码
        String number = skuUsageLiteParamVO.getNumber();
        entityWrapper.eq(StringUtils.isNotBlank(number), "p.number", number);

        //是否已设置默认用法用量
        Boolean isSet = skuUsageLiteParamVO.getIsSet();
        if (isSet != null) {
            if (isSet) {
                entityWrapper.gt("u.sku_id", 0);
            } else {
                entityWrapper.isNull("u.sku_id");
            }
        }

        return entityWrapper;
    }

}
