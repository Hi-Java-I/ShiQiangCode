package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Medicine;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.MedicineMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.IMedicineService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineVO;

@Service
public class MedicineServiceImpl extends ServiceImpl<MedicineMapper, Medicine> implements IMedicineService {
    @Autowired
    private IDictService iDictService;
    
    @Override
    public MedicineVO getMedicineById(Long productId) {
        MedicineVO medicineVO = this.baseMapper.getByProductId(productId);
        List<Category> categoryList = this.baseMapper.getCategoryIdListByProductId(productId);
        List<Long> categoryIdList = categoryList.stream().map(Category::getId).collect(Collectors.toList());
        List<String> categoryNameList = categoryList.stream().map(Category::getName).collect(Collectors.toList());
        medicineVO.setCategoryIdList(categoryIdList);
        medicineVO.setCategoryNameList(categoryNameList);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //增加药品属性
        List<DictVO> dictVOs = medicineAttributesMap.get(String.valueOf(medicineVO.getMedicineAttributeId()));
        if (!CollectionUtils.isEmpty(dictVOs)) {
        	medicineVO.setMedicineAttributeStr(dictVOs.get(0).getValue());
        }
        return medicineVO;
    }

}
