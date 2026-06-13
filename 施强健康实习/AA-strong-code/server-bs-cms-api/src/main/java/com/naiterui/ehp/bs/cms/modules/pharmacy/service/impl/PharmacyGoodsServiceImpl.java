package com.naiterui.ehp.bs.cms.modules.pharmacy.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.PharmacyGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.PharmacyGoodsMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyGoodsService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsExcelVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class PharmacyGoodsServiceImpl extends ServiceImpl<PharmacyGoodsMapper, PharmacyGoods> implements IPharmacyGoodsService {

    private final String[] status_str = new String[]{"启用", "停用"};
    private final String[] sku_status_str = new String[]{"下架", "上架"};

    @Override
    public PageVO<PharmacyGoodsVO> queryPage(PageParamsVO pageParamsVO, PharmacyGoodsVO pharmacyGoodsVO) {
        QueryWrapper<PharmacyGoodsVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, pharmacyGoodsVO);
        Page<PharmacyGoodsVO> page = this.baseMapper.queryPage(pageParamsVO.getPage(), pharmacyGoodsVO.getPharmacyId(),
                pharmacyGoodsVO.getGoodsId(), pharmacyGoodsVO.getStatus(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    @Override
    public List<PharmacyGoods> queryBySkuIdsAndPharmacyId(Set<Long> skuIds, Long pharmacyId) {
        if(CollectionUtils.isEmpty(skuIds)){
            return Collections.emptyList();
        }
        LambdaQueryWrapper<PharmacyGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PharmacyGoods::getStatus,PharmacyGoods.STATUS_NORMAL)
                .eq(PharmacyGoods::getPharmacyId,pharmacyId)
                .in(PharmacyGoods::getSkuId,skuIds);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public void exportList(PageParamsVO pageParamsVO, PharmacyGoodsVO pharmacyGoodsVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("合作商品列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        QueryWrapper<PharmacyGoodsVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, pharmacyGoodsVO);
        List<PharmacyGoodsExcelVO> pharmacyGoodsVOS = this.baseMapper.exportList(pharmacyGoodsVO.getPharmacyId(),
                pharmacyGoodsVO.getGoodsId(), pharmacyGoodsVO.getStatus(), entityWrapper);
        //没有数据不导出
        if (CollectionUtils.isEmpty(pharmacyGoodsVOS)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        for (PharmacyGoodsExcelVO goodsVO : pharmacyGoodsVOS) {
            goodsVO.setSalePriceStr(BigDecimalUtil.F2Y(Long.valueOf(goodsVO.getSalePrice())).toString());
            goodsVO.setPurchasePriceStr(BigDecimalUtil.F2Y(Long.valueOf(goodsVO.getPurchasePrice())).toString());
            goodsVO.setStatusStr(status_str[goodsVO.getStatus()]);
            goodsVO.setSkuStatusStr(sku_status_str[goodsVO.getSkuStatus()]);
        }
        EasyExcel.write(response.getOutputStream(), PharmacyGoodsExcelVO.class).sheet("合作商品列表").doWrite(pharmacyGoodsVOS);
    }

    private QueryWrapper<PharmacyGoodsVO> buildEntityWrapper(PageParamsVO pageParamsVO, PharmacyGoodsVO pharmacyGoodsVO) {
        QueryWrapper<PharmacyGoodsVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String number = pharmacyGoodsVO.getNumber();
        entityWrapper.eq(StringUtils.isNotEmpty(number), "t.number", number);
        String name = pharmacyGoodsVO.getName();
        entityWrapper.like(StringUtils.isNotEmpty(name), "t.name", name);
        Integer skuStatus = pharmacyGoodsVO.getSkuStatus();
        entityWrapper.eq(skuStatus != null, "t.status", skuStatus);
        Long pharmacologyClassificationId = pharmacyGoodsVO.getPharmacologyClassificationId();
        entityWrapper.eq(pharmacologyClassificationId != null, "pp.classification_id", pharmacologyClassificationId);
        return entityWrapper;
    }

}
