package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.request.DiagnosticDrugQueryReq;
import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.ProductDetailInfoVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimilarOrOtherMedicineResponse;
import com.naiterui.ehp.bs.doctor.vo.medication.MedicatioInventorySaleVO;
import com.naiterui.ehp.bs.doctor.vo.param.MedicineInventoryParam;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.product.CategoryVO;
import com.naiterui.ehp.bs.doctor.vo.product.CueWordVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductDetailVO;
import com.naiterui.ehp.bs.doctor.vo.product.ProductInfoVO;

import java.util.List;

/**
 * @author fwd
 */
public interface IProductService {

    /**
     * 获取商品分类
     *
     * @param isNewVersion 是否新版本：true-是, false-否
     * @param productType  商品类型：1或不传-中西药品，2-健康商品（保健品等）
     */
    List<CategoryVO> getCategoryInfo(Integer productType, boolean isNewVersion);

    /**
     * 获取药品提示词（有内部药品提示内部药品，没有则提示关联药品）
     *
     * @param doctorId    医生ID
     * @param patientId   患者ID
     * @param key         搜索关键字
     * @param productType 商品类型：1或不传-中西药品，2-健康商品（保健品等）
     */
    List<CueWordVO> getCueWord(Long doctorId, Long patientId, String key, Integer productType) throws BusinessException;

    /**
     * 搜索商品
     *
     * @param productSearch param
     * @return VO
     */
    PageVO<ProductInfoVO> searchProduct(ProductSearchParam productSearch) throws BusinessException;

    /**
     * 获取商品库存信息
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @param skuIds    skuId列表
     * @param nums      需要的sku数量列表
     */
    List<MedicatioInventorySaleVO> getInventoryInfo(Long doctorId, Long patientId, List<Long> skuIds, List<Integer> nums) throws BusinessException;

    List<RecommendSkuInfoVO> getMedicineInventory(MedicineInventoryParam medicineInventoryParam);

    /**
     * 获取商品详情
     *
     * @param doctorId 医生Id
     * @param skuId    skuId
     * @return VO
     */
    ProductDetailVO getProductDetailInfo(Long doctorId, Long skuId);

    ProductDetailInfoVO getProductdetailInfo(String skuCode, Long skuId, Long doctorId);

    /**
     * 获取常用药列表
     *
     * @param doctorId
     * @param pageVO
     * @return
     * @throws BusinessException
     */
    PageVO<ProductInfoVO> getBox(Long doctorId, PageParamVO pageVO) throws BusinessException;

    /**
     * 添加常用药
     */
    void addBox(Long doctorId, Long skuId) throws BusinessException;

    void removeBoxV2(Long ucUserId, String medicineCode) throws BusinessException;

    void addBoxNewV2(Long ucUserId, String medicineCode, Integer medicineType);

    /**
     * 删除常用药
     */
    void removeBox(Long doctorId, Long skuId) throws BusinessException;

    void addBoxV2(Long doctorId, Long skuId);

    PageVO<ProductListInfoVO> searchProductList(ProductSearchParam productSearch);

    SimilarOrOtherMedicineResponse searchProductListV2(ProductSearchParam productSearch);

    List<FrontCategoryVO> getCategoryList(Long frontCategoryId, Integer productType, Long doctorId, Long patientId);

    List<FrontCategoryVO> getCategoryListV2(Long frontCategoryId, Integer productType, Long doctorId, Long patientId, Integer source);

    PageVO<ProductListInfoVO> getBoxList(Long doctorId, int page, int num, Boolean includePackageInfo);

    List<CallWordVO> getCallWordList(ProductSearchParam productSearch);

    PageVO<ProductListInfoVO> diagnosticDrugList(DiagnosticDrugQueryReq diagnosticDrugQueryReq);

    Integer repairBoxList(List<Long> doctorIdList);

    List<FrontCategoryVO> dealCategoryVersion(List<FrontCategoryVO> categoryList, String version);

    Boolean isInHabitualMedication(Long ucUserId, String medicineCode, Integer medicineType);

    List<CallWordVO> getCallWordListV2(ProductSearchParam productSearch);

    List<ProductListInfoVO> searchProductListV3(ProductSearchParam productSearch);


}
