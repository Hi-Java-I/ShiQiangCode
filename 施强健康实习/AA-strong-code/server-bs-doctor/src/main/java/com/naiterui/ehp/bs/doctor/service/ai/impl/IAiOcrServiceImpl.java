package com.naiterui.ehp.bs.doctor.service.ai.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.storage.client.StorageClient;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AgencyIdEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.response.ocr.AiOcrResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.ChineseMedicineVO;
import com.drstrong.health.common.vo.ocr.ChineseMedicineOcrVO;
import com.drstrong.health.product.enums.DosageFormEnum;
import com.drstrong.health.product.model.request.chinese.ChineseMedicineBatchSearchRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.config.HealthLogConfig;
import com.naiterui.ehp.bs.doctor.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.doctor.fegin.plus.AIAssistantPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.remote.pro.ProductRemoteService;
import com.naiterui.ehp.bs.doctor.remote.pro.ThirdPartyFeignPlus;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.ai.IAiOcrService;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.utils.FileNameUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class IAiOcrServiceImpl implements IAiOcrService {

    @Resource
    private StorageClient storageClient;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${doctor.quark.ocr.timeout:15}")
    private Integer quarkOcrTimeout;

    @Value("${doctor.ai.timeout:10}")
    private Integer aiProcessTimeout;

    @Resource
    private ProductRemoteService productRemoteService;

    @Resource
    private IDoctorRecordService doctorRecordService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private AIAssistantPlus aiAssistantPlus;

    @Autowired
    @Qualifier("ocrExecutor")
    private ExecutorService ocrExecutor;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private HealthLogConfig healthLogConfig;

    @Resource
    private MqMessageHandler mqMessageHandler;

    private static final Semaphore OCR_SEMAPHORE = new Semaphore(20);

    private static final List<String> CHINESE_MEDICINE_NAME_PREFIX = Arrays.asList("国", "省");


    @Override
    public String uploadImg(MultipartFile multipartFile, Long ucUserId) {
        log.info("开始上传ocr图片 医生ucId:{}", ucUserId);
        if (multipartFile.isEmpty()) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "请选择要上传的图片！");
        }
        InputStream inputStream = null;
        String fileName = FileNameUtils.generateName(multipartFile);
        String uploadUrl = String.format(FileUrlRoleConstants.OCR_IMG, ucUserId, fileName);
        try {
            inputStream = multipartFile.getInputStream();
            // 指定文件路径， 上传七牛云
            storageClient.upload(uploadUrl, inputStream);
        } catch (Exception e) {
            log.error("上传图片失败:", e);
            throw new BusinessException(BaseExceptionCodes.FAILED, "上传文件失败!");
        }
        String finalUrl = String.format("%s/%s", qiniuDomain, uploadUrl);
        log.info("上传图片成功，图片地址:[{}]", finalUrl);
        return finalUrl;
    }

    @Override
    public ChineseMedicineOcrVO execOcr(MultipartFile file, Long ucUserId) throws Exception {
        Integer role = UserUtil.getRole();
        log.info("exec ocr,ucUserId:{},role:{}", ucUserId, role);

        if (!OCR_SEMAPHORE.tryAcquire(40, TimeUnit.SECONDS)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "使用高峰期请稍后再试");
        }

        if (file.isEmpty()) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "请选择图片！");
        }

        try {
            //2、图片校验
            validateImageFile(file);

            //3、图片上传
            CompletableFuture<String> imgUploadFuture = CompletableFuture.supplyAsync(() -> uploadImg(file, ucUserId), ocrExecutor);

            //4、夸克ocr识别
            String ocrResult;
            try {
                ocrResult = CompletableFuture.supplyAsync(() -> {
                            try {
                                return thirdPartyFeignPlus.ocr(file);
                            } catch (Exception e) {
                                throw new CompletionException(e);
                            }
                        }, ocrExecutor)
                        .get(quarkOcrTimeout, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.error("夸克OCR识别超时 timeout={}s", quarkOcrTimeout);
                throw new BusinessException(BaseExceptionCodes.FAILED, "OCR识别超时");
            } catch (ExecutionException e) {
                log.error("OCR识别失败: ", e);
                throw new BusinessException(BaseExceptionCodes.FAILED, "OCR识别失败");
            }

            if (StrUtil.isBlank(ocrResult)) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "无法识别");
            }

            //4、ai处理ocr结果
            String aiResultJson;
            try {
                aiResultJson = CompletableFuture.supplyAsync(() -> {
                            try {
                                return aiAssistantPlus.ocr(ocrResult);
                            } catch (Exception e) {
                                throw new CompletionException(e);
                            }
                        }, ocrExecutor)
                        .get(aiProcessTimeout, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.error("AI处理OCR结果超时 timeout={}s", aiProcessTimeout);
                throw new BusinessException(BaseExceptionCodes.FAILED, "AI分析超时");
            } catch (ExecutionException e) {
                log.error("AI处理OCR结果异常 ", e);
                throw new BusinessException(BaseExceptionCodes.FAILED, "AI分析失败");
            }
            List<AiOcrResponse> aiOcrResponses = JSONObject.parseArray(aiResultJson, AiOcrResponse.class);

            //5、匹配中药材库
            List<String> keywords = aiOcrResponses.stream()
                    .map(AiOcrResponse::getMedicineName)
                    .map(this::cleanMedicineName)
                    .collect(Collectors.toList());
            Long agencyId = getDoctorAgencyId(ucUserId);
            ChineseMedicineBatchSearchRequest request = new ChineseMedicineBatchSearchRequest();
            request.setKeywords(keywords);
            request.setAgencyId(agencyId);
            request.setDosageForm(DosageFormEnum.DOSAGE_FROM_GRAIN.getCode());
            List<ChineseSkuInfoVO> chineseSkuInfos = productRemoteService.batchSearchChineseMedicine(request);
            log.info("execOcr 识别结果:[ucUserId:{}]---[role:{}]---[imgUrl:{}]---[result:{}]", ucUserId, role, imgUploadFuture.get(), JSONObject.toJSONString(aiOcrResponses));

            //发送存储日志
            try {
                sendAiOcrLog(ucUserId, role, imgUploadFuture.get(), ocrResult, aiResultJson);
            } catch (Exception e) {
                log.error("用户【{}】，日志存储失败：{}", ucUserId, e);
            }
            //6、结果处理
            return dealOcrAiResult(chineseSkuInfos, aiOcrResponses);
        } finally {
            OCR_SEMAPHORE.release();
        }
    }

    private void sendAiOcrLog(Long operatorId, Integer role, String imgUrl, String ocrResult, String aiResult) {
        Map<String, String> contentMaps = new HashMap<>(5);
        contentMaps.put("imgUrl", imgUrl);
        contentMaps.put("ucUserId", String.valueOf(operatorId));
        contentMaps.put("role", role.toString());
        contentMaps.put("ocrResult", ocrResult);
        contentMaps.put("aiResult", aiResult);
        HealthLog healthLog = HealthLog.builder()
                .tag(healthLogConfig.getLogTag())
                .source(HealthLogConstant.OCR_RECOGNITION)
                .businessId(String.valueOf(operatorId))
                .createdBy(String.valueOf(operatorId))
                .createdById(String.valueOf(operatorId))
                .uploaderType(role)
                .createdAt(new Date())
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        mqMessageHandler.sendMsg(healthLogConfig.getLogTopic(), healthLogConfig.getLogTag(), baseMessage);
    }


    private ChineseMedicineOcrVO dealOcrAiResult(List<ChineseSkuInfoVO> chineseSkuInfos, List<AiOcrResponse> aiOcrResponses) {
        List<ChineseMedicineVO> allChineseMedicineList = convertChineseSkuInfoVO(chineseSkuInfos);
        List<ChineseMedicineVO> commonChineseMedicineList = new ArrayList<>();
        aiOcrResponses.forEach(ai -> {
            // 1. 尝试全匹配（精确匹配）
            ChineseMedicineVO exactMatch = allChineseMedicineList.stream()
                    .filter(medicine -> medicine.getName().equals(cleanMedicineName(ai.getMedicineName())))
                    .findFirst()
                    .orElse(null);

            if (exactMatch != null) {
                exactMatch.setOcrGram(gramLimit(ai.getDosage()));
                exactMatch.setOcrSuccess(Boolean.TRUE);
                commonChineseMedicineList.add(exactMatch);
                return;
            }


            // 2. 全匹配失败时拼接国/省进行精确匹配
            for (String generator : CHINESE_MEDICINE_NAME_PREFIX) {
                ChineseMedicineVO fuzzyMatch = allChineseMedicineList.stream()
                        .filter(medicine -> cleanMedicineName(medicine.getName()).equals(cleanMedicineName(ai.getMedicineName())))
                        .filter(medicine -> medicine.getName().contains(generator))
                        .findFirst()
                        .orElse(null);
                if (fuzzyMatch != null) {
                    fuzzyMatch.setOcrGram(gramLimit(ai.getDosage()));
                    fuzzyMatch.setOcrSuccess(Boolean.TRUE);
                    commonChineseMedicineList.add(fuzzyMatch);
                    return;
                }
            }

            // 3. 都失败则是未匹配药材
            ChineseMedicineVO chineseMedicineVO = new ChineseMedicineVO();
            chineseMedicineVO.setName(ai.getMedicineName());
            chineseMedicineVO.setOcrGram(gramLimit(ai.getDosage()));
            chineseMedicineVO.setOcrSuccess(Boolean.FALSE);
            commonChineseMedicineList.add(chineseMedicineVO);
        });
        // 按照药材id去重 - 当遇到相同ID时，将ocrGram设置为null
        List<ChineseMedicineVO> distinctList = commonChineseMedicineList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                medicine -> medicine.getId() != null ? medicine.getId() : medicine.getName() + UUID.randomUUID(),
                                medicine -> medicine,
                                (first, second) -> {
                                    first.setOcrGram(null);
                                    second.setOcrGram(null);
                                    return second;
                                },
                                LinkedHashMap::new
                        ),
                        map -> new ArrayList<>(map.values())
                ));
        // 再按照名称去重
        List<ChineseMedicineVO> finalDistinctList = distinctList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                ChineseMedicineVO::getName,
                                Function.identity(),
                                (first, second) -> {
                                    // 对于名称相同的药材，保留ocrGram不为null的记录
                                    if (first.getOcrGram() != null && second.getOcrGram() == null) {
                                        return first;
                                    } else if (first.getOcrGram() == null && second.getOcrGram() != null) {
                                        return second;
                                    } else {
                                        // 如果两者ocrGram都为null或都不为null，保留第一个
                                        return first;
                                    }
                                },
                                LinkedHashMap::new
                        ),
                        map -> new ArrayList<>(map.values())
                ));
        for (ChineseMedicineVO medicine : finalDistinctList) {
            if (medicine.getOcrGram() != null) {
                BigDecimal bd = medicine.getOcrGram();
                BigDecimal stripped = bd.stripTrailingZeros();
                if (stripped.scale() > 0) {
                    medicine.setOcrGram(bd.setScale(2, RoundingMode.HALF_UP));
                }
            }
        }

        ChineseMedicineOcrVO chineseMedicineOcrVO = new ChineseMedicineOcrVO();
        chineseMedicineOcrVO.setCommonChineseMedicineList(finalDistinctList);
        return chineseMedicineOcrVO;
    }

    private BigDecimal gramLimit(String aiDosage) {
        if (StrUtil.isBlank(aiDosage)) {
            return null;
        }
        BigDecimal bigDecimal = new BigDecimal(aiDosage);
        //限制范围1-999
        if (bigDecimal.compareTo(BigDecimal.ZERO) <= 0 || bigDecimal.compareTo(BigDecimal.valueOf(999)) > 0) {
            return null;
        }
        return bigDecimal;
    }

    public String cleanMedicineName(String medicineName) {
        if (medicineName == null || medicineName.isEmpty()) {
            return medicineName;
        }
        return medicineName.replaceAll("（国）", "")
                .replaceAll("（省）", "")
                .replaceAll("\\(国\\)", "")
                .replaceAll("\\(省\\)", "")
                .trim();
    }

    private List<ChineseMedicineVO> convertChineseSkuInfoVO(List<ChineseSkuInfoVO> chineseSkuInfos) {
        if (CollUtil.isEmpty(chineseSkuInfos)) {
            return Lists.newArrayList();
        }
        return chineseSkuInfos.stream().map(item -> {
            ChineseMedicineVO medicineVO = new ChineseMedicineVO();
            medicineVO.setId(item.getMedicineId());
            medicineVO.setName(item.getMedicineName());
            medicineVO.setGramPrice(F2Y(item.getPrice()));
            medicineVO.setMaxDosage(item.getMaxDosage());
            medicineVO.setDosageType(item.getDosageType());
            medicineVO.setDosageValue(item.getDosageValue());
            return medicineVO;
        }).collect(Collectors.toList());
    }


    public static BigDecimal F2Y(BigDecimal fen) {
        BigDecimal yuan = fen.divide(new BigDecimal("100"));
        return yuan.setScale(2, RoundingMode.HALF_UP);
    }


    /**
     * 为了确保图片OCR识别质量，会对图片格式、尺寸、大小做限制：
     * 目前支持的格式为：PNG、JPG、JPEG、BMP、GIF、TIFF、WebP，建议使用JPG/JPEG格式；
     * 图片长宽需要大于15像素、小于8192像素，长宽比需要小于50；
     * 图片二进制文件不能超过10MB，建议使用1.5MB的图片进行识别；
     *
     * @param file
     * @throws IOException
     */
    private void validateImageFile(MultipartFile file) throws IOException {
        // 1. 文件类型验证
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "文件格式错误");
        }
        String extension = FilenameUtils.getExtension(originalFilename).toLowerCase();
        List<String> allowedFormats = Arrays.asList("png", "jpg", "jpeg", "bmp", "gif", "tiff", "webp");

        if (!allowedFormats.contains(extension)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "仅支持PNG、JPG、JPEG、BMP、GIF、TIFF、WebP格式");
        }

        // 2. 文件大小验证 (10MB上限)
        long maxSize = 10 * 1024 * 1024;
        long fileSize = file.getSize();
        log.info("文件大小:{}", fileSize);
        if (fileSize > maxSize) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "图片大小不能超过10MB");
        }
    }

    private Long getDoctorAgencyId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户id不能为空");
        Integer agencyId = doctorService.getDoctorAgencyIdByUcUserId(ucUserId);
        return Objects.isNull(agencyId) ? Long.valueOf(AgencyIdEnum.TONG_LU.getCode()) : Long.valueOf(agencyId);
    }
}
