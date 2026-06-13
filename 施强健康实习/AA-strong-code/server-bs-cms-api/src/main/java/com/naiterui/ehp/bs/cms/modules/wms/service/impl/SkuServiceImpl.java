package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.utils.UserUtil;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.template.IRedisSetTemplate;
import com.naiterui.ehp.bp.bo.b2c.cms.sku.UpdateSkuExtendRequest;
import com.naiterui.ehp.bs.cms.common.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.cms.common.utils.FileNameUtils;
import com.naiterui.ehp.bs.cms.common.utils.FilePrefixUtil;
import com.naiterui.ehp.bs.cms.modules.file.utils.FileUrlUtil;
import com.naiterui.ehp.bs.cms.modules.file.utils.QiniuCompressUtil;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.OrganizationMapper;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.b2c.cms.CmsSkuBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.WarehouseGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.WarehouseGoodsMapper;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.entity.SkuImage;
import com.naiterui.ehp.bs.cms.modules.wms.feign.ISkuFeignClient;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.MedicineMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.SkuImageMapper;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.SkuMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISkuService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuManageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuVO;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@Slf4j
@Service
@DS(DsName.EHP)
public class SkuServiceImpl extends ServiceImpl<SkuMapper, Sku> implements ISkuService {

	private static final String SERIAL_NUMBER_REDIS_KEY = CommonConstant.REDIS_PRE_CMS + "product_sku_serial_number_";
	
    @Value("${ehp.temppath}")
    private String tempUploadPath;
    @Value("${ehp.gmpath}")
    private String gmPath;
    @Autowired
    private MedicineMapper medicineMapper;
    @Autowired
    private ISkuFeignClient skuFeignClient;
    @Autowired
    private SkuImageMapper skuImageMapper;
    @Autowired
    private WarehouseGoodsMapper warehouseGoodsMapper;
    @Autowired
    private OrganizationMapper organizationMapper;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private IRedisSetTemplate redisSetTemplate;
    @Resource
    private StorageClient storageClient;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${file.url.prefix.sku}")
    private String imgHost;

    @Resource
    private QiniuCompressUtil qiniuCompressUtil;

    @Override
    public SkuManageVO getSkuManage(Long productId) {
        SkuManageVO skuManageVO = new SkuManageVO();

        MedicineVO medicine = this.medicineMapper.getByProductId(productId);
        skuManageVO.setMedicine(medicine);
        List<SkuVO> list = this.baseMapper.getSkuByProductId(productId);
        list.forEach(skuVO -> {
            List<String> images = this.skuImageMapper.getBySkuId(skuVO.getId(), 1);
            skuVO.setImages(images);
        });
        skuManageVO.setList(list);
        return skuManageVO;
    }
    @Override
    public String upload(MultipartFile file) throws BusinessException {
        String url = "";
        String saveLog = "";
        try {
            String fileName = FileNameUtils.generateName(file);
            if (upload2OldServer){
               // String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "2");
                String imgHost = this.imgHost;
                String filePath = tempUploadPath + "temp/" + fileName;
                FileUtils.copyInputStreamToFile(file.getInputStream(), new File(filePath));
                url = imgHost + "temp/" + fileName;
                saveLog = String.format("sku img upload temp old url: %s ; old temp filePath:%s ",url,filePath);
            }
            log.info(saveLog);
            url = String.format(FileUrlRoleConstants.TEMP_SKU_IMG,fileName);
            log.info("sku file temp upload : start upload to qiniu, uri:{}", url);
            storageClient.upload(url, file.getInputStream());
            log.info("sku file temp upload : upload to qiniu success, uri:{}", url);
            saveLog = saveLog + String.format("; sku file temp qiniu url: %s" , qiniuDomain+"/"+url);
            log.info(saveLog);
            System.out.println(saveLog);
        }catch (Exception e){
            log.error("sku file temp upload fail");
            throw new BusinessException("文件上传错误");
        }
        // 原返回 old url
        return qiniuDomain+"/"+url;
    }

    @Override
    public void updateSku(SkuVO skuVO) throws BusinessException {
        UpdateSkuExtendRequest skuExtendRequest = skuVO.getSkuExtend();
        if (CollectionUtils.isEmpty(skuVO.getImages())) {
            throw new BusinessException("至少上传1张sku图片");
        }
        if(ObjectUtil.isNull(skuExtendRequest)){
            throw new BusinessException("sku扩展信息不能为空");
        }
        skuExtendRequest.setOperationId(UserUtils.getUser().getId());
        skuExtendRequest.setOperationName(UserUtils.getUser().getUsername());
        skuVO.setImages(FilePrefixUtil.processImagesQiniu(skuVO.getImages(),imgHost,tempUploadPath,qiniuDomain));
    	CmsSkuBO cmsSku = new CmsSkuBO();
        BeanUtils.copyProperties(skuVO, cmsSku);
        if (cmsSku.getSpecUnit() == null){
            cmsSku.setSpecUnit(cmsSku.getPackingUnit());
        }
        cmsSku.setSkuExtend(skuExtendRequest);
        skuFeignClient.saveOrUpdate(cmsSku);
    }
    @Override
    public  void addErpInfo(CmsSkuBO skuVO){
        if(skuVO.getHistoryId() == null){
            return;
        }
        log.info("保存修改SKU金额添加推送bd记录:"+"sku_"+skuVO.getId()+"_"+skuVO.getHistoryId());
        //判断是否有金额修改，如果有，查询出所有在职bd，保存redis集合
        List<BsUserInfoVO> bsUserInfoVOS = organizationMapper.selectRepresentInfoList(null);
        List<String> erpList = bsUserInfoVOS.stream().map(BsUserInfoVO::getErpId).collect(Collectors.toList());
        String key = "sku_"+skuVO.getId()+"_"+skuVO.getHistoryId();
            erpList.forEach(e->{
                redisSetTemplate.sadd(key,"\""+e.trim()+"\"");
            });
            redisTemplate.expire(key,7, TimeUnit.DAYS);
    }



    private void processImages(SkuVO skuVO) throws BusinessException {
    	List<String> images = skuVO.getImages();
        if (CollectionUtils.isEmpty(images)) {
        	throw new BusinessException("至少上传1张sku图片");
        }
        String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "2");
        List<String> replaceImages = images.stream().map(s -> s.replace(imgHost, tempUploadPath)).collect(Collectors.toList());
        skuVO.setImages(replaceImages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Sku save(Long productId, String productName, String productNumber, SkuVO skuVO) throws BusinessException {
    	processImages(skuVO);
    	
        Long skuId = skuVO.getId();
        boolean isNew = skuId == null;
        Sku sku = null;
        if (isNew) {
        	sku = new Sku();
        	BeanUtils.copyProperties(skuVO, sku);
        	sku.setProductId(productId);
        	//生成sku编号
            long serialNumber = RedisUtil.keyOps().incr(SERIAL_NUMBER_REDIS_KEY + productId);
            sku.setNumber(productNumber + "-" + serialNumber);
            //sku名称：商品名称+规格
            sku.setName(productName + " " + sku.getPackingSpec());
            sku.setStatus(Sku.STATUS_OFFLINE);
            sku.setCreatedAt(new Date());
            baseMapper.insert(sku);
            Long warehouseId = skuVO.getWarehouseId();
            if (warehouseId != null) {
            	//保存药房合作商品
            	WarehouseGoods goods = new WarehouseGoods();
            	goods.setWarehouseId(warehouseId);
            	goods.setProductId(productId);
            	goods.setSkuId(sku.getId());
            	goods.setName(sku.getName());
            	goods.setNumber(sku.getNumber());
            	goods.setPharmacologyClassificationId(0L);
            	goods.setStatus(WarehouseGoods.STATUS_DISABLE);
            	goods.setCreatedAt(new Date());
            	goods.setCreatedBy(sku.getCreatedBy());
            	goods.setChangedAt(goods.getCreatedAt());
            	goods.setChangedBy(sku.getCreatedBy());
            	goods.setVersion(0);
            	warehouseGoodsMapper.insert(goods);
            }
        } else {
        	sku = baseMapper.selectById(skuId);
        	//允许修改名称
            sku.setCommAttribute(skuVO.getCommAttribute());
        	sku.setName(productName + " " + skuVO.getPackingSpec());
        	sku.setChangedAt(new Date());
        	baseMapper.updateById(sku);
        }

        saveSkuImages(sku.getId(), skuVO.getImages(), sku.getCreatedBy());
        return sku;
    }
    
    private List<SkuImage> saveSkuImages(Long skuId, List<String> skuImages, String operator) throws BusinessException {
    	//  获取所有上传图片的绝对路径
        List<String> images = new ArrayList<>();
        for (String imagePath : skuImages) {
            images.add(FileUrlUtil.replaceTemp(imagePath,qiniuDomain,"s",skuId.toString()+"",storageClient));
        }

        // 数据库所有存在的图片
        List<SkuImage> imageList = Lists.newArrayList();

        String mainFigurePath = images.get(0);
        imageList.add(this.buildSkuImage(skuId, SkuImage.TYPE_BIG, mainFigurePath, operator));

        String iconPath = qiniuCompressUtil.generateCompressURL(mainFigurePath,qiniuCompressUtil.getTypeIconSize(),"80");
        imageList.add(this.buildSkuImage(skuId, SkuImage.TYPE_ICON, iconPath, operator));

        String compressMainFigurePath = qiniuCompressUtil.generateCompressURL(mainFigurePath,qiniuCompressUtil.getTypeThumbSize(),"80");
        imageList.add(this.buildSkuImage(skuId, SkuImage.TYPE_THUMB, compressMainFigurePath, operator));

        images.remove(0);
        for (String image : images) {
            imageList.add(this.buildSkuImage(skuId, SkuImage.TYPE_BIG, image, operator));
            String compressPath = qiniuCompressUtil.generateCompressURL(image,qiniuCompressUtil.getTypeThumbSize(),"80");
            imageList.add(this.buildSkuImage(skuId, SkuImage.TYPE_THUMB, compressPath, operator));
        }

        //删除原来的所有图
        skuImageMapper.delete(Wrappers.<SkuImage>query().eq("sku_id", skuId));
        //保存现在的图片
        for (SkuImage skuImage : imageList) {
        	skuImageMapper.insert(skuImage);
        }
        return imageList;
    }
    
    private SkuImage buildSkuImage(Long skuId, Integer type, String path, String createdBy) {
        SkuImage skuImage = new SkuImage();
        skuImage.setSkuId(skuId);
        skuImage.setType(type);
        skuImage.setPath(path.replace(tempUploadPath, "/"));
        skuImage.setCreatedAt(new Date());
        skuImage.setCreatedBy(createdBy);
        skuImage.setChangedAt(new Date());
        skuImage.setChangedBy(createdBy);
        return skuImage;
    }

    private String generateCompressPath(String path) {
        //生成新的文件名
        File file = new File(path);
        String name = file.getName();
        return file.getParent() + "/" + UUID.randomUUID() + "." + name.split("\\.")[1];
    }

    @Override
    public   Map<Long,String>  getskuNumber(Set<Long> skuIds, Integer recomType) {
        Map<Long,String> skuMap = new HashMap<>();
        if (Order.RECOM_TYPE_CHINESE == recomType){
            List<SkuVO> skuVOS = this.baseMapper.getskuNumber(skuIds);
            skuVOS.stream().forEach(e->{
                skuMap.put(e.getId(),e.getNumber());
            });
        }else {
          List<Sku>  skuS = this.list(Wrappers.<Sku>lambdaQuery().in(Sku::getId, skuIds));
            skuS.stream().forEach(e->{
                skuMap.put(e.getId(),e.getNumber());
          });
        }
        return skuMap;
    }

}
