package com.drstrong.health.file.service.impl;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.file.enums.FileBusinessTypeEnum;
import com.drstrong.health.file.service.FileService;
import com.drstrong.health.file.util.BASE64DecodedMultipartFile;
import com.drstrong.health.file.util.UUIDUtils;
import com.drstrong.health.file.vo.FileVO;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.drstrong.health.file.enums.FileBusinessTypeEnum.*;

@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${strong.storage.config.domain}")
    private String domain;

    private static final List<String> IMG_SUFFIX = Arrays.asList("jpg", "png", "bmp");

    /**
     *  七牛云视频单帧缩略图，参考文档： https://developer.qiniu.com/dora/1313/video-frame-thumbnails-vframe#2
     */
    private static final String THUMB_SUFFIX = "?vframe/jpg/offset/1";

    @Autowired
    private StorageClient storageClient;

    public static final String UPLOAD_URL_PREFIX = "chat/";

    @Override
    public CommonResponse uploadWithUrl(String downloadUrl, String uploadUrl) {
        log.info("uploadWithUrl根据url上传文件,downloadUrl:[{}],uploadUrl:[{}]", downloadUrl, uploadUrl);
        if (StringUtils.isEmpty(downloadUrl) || StringUtils.isEmpty(downloadUrl)) {
            return CommonResponse.fail("参数不能为null");
        }
        if(!uploadUrl.startsWith(UPLOAD_URL_PREFIX)){
            return CommonResponse.fail("uploadUrl不合法");
        }
        CommonResponse<Void> result = CommonResponse.success();
        OkHttpClient okHttpClient = new OkHttpClient();
        Request request = new Request.Builder()
                .url(downloadUrl)
                .build();
        Call call = okHttpClient.newCall(request);
        Response execute = null;
        try {
            execute = call.execute();
            if (execute.isSuccessful()) {
                log.info("download file from huanxin success, downloadUrl:[{}]", downloadUrl);
                storageClient.upload(uploadUrl, execute.body().bytes());
                log.info("upload file to qiniu success,uploadUrl:[{}]", uploadUrl);
            }
            log.info("download file from huanxin,OkHttpClient返回结果：[{}]", execute);
        } catch (Exception e) {
            log.error("download file from huanxin failed, downloadUrl:[{}], caused by:", downloadUrl, e);
            result =  CommonResponse.fail(e.getMessage());
        }
        log.info("uploadWithUrl根据url上传文件,downloadUrl:[{}],uploadUrl:[{}]，结果：[{}]", downloadUrl, uploadUrl, result);
        return result;
    }

    @Override
    public CommonResponse<List<String>> uploadWithFiles(String groupId, Integer type, MultipartFile[] multipartFiles) {
        //从请求头中获取userId
        Long userId = UserUtil.getUserId();
        FileBusinessTypeEnum typeEnum = getFileBusinessTypeEnum(type);
        if (null == typeEnum) {
            throw new UnsupportedOperationException();
        }

        // 校验
        StringBuilder sb = new StringBuilder();
        if (!checkBeforeUpload(groupId, multipartFiles, typeEnum, sb)) {
            return CommonResponse.fail(sb.toString());
        }

        return uploadAndGetUrl(groupId, multipartFiles, userId, typeEnum);
    }

    @Override
    public CommonResponse<List<String>> uploadWithFilesCommon(String businessId, Integer type, MultipartFile[] multipartFiles) {
        //从请求头中获取userId
        Long userId = UserUtil.getUserId();
        FileBusinessTypeEnum typeEnum = getFileBusinessTypeEnum(type);

        return uploadAndGetUrl(businessId, multipartFiles, userId, typeEnum);
    }

    private CommonResponse<List<String>> uploadAndGetUrl(String businessId, MultipartFile[] multipartFiles, Long userId, FileBusinessTypeEnum typeEnum) {
        List<String> returnUrlList = new ArrayList<>();
        for (MultipartFile multipartFile : multipartFiles) {
            if (multipartFile.isEmpty()) {
                continue;
            }

            // 获取七牛云上传路径
            String qiniuUploadUrlStr = getQiniuUploadUrlStr(typeEnum, userId, businessId);

            // 上传到七牛云
            try {
                uploadToQiniuyun(multipartFile, qiniuUploadUrlStr, typeEnum);
            } catch (Exception e) {
                log.error("上传七牛云时异常", e);
                return CommonResponse.fail("上传失败");
            }

            // 处理返回上传后的文件全路径
            handleReturnResult(returnUrlList, qiniuUploadUrlStr, typeEnum);
        }
        return CommonResponse.success(returnUrlList);
    }

    @Override
    public Result<List<FileVO>> uploadFilesWithDefaultName(String groupId, Integer type, MultipartFile[] multipartFiles) {
        CommonResponse<List<String>> listCommonResponse = this.uploadWithFiles(groupId, type, multipartFiles);

        if (listCommonResponse.isSuccess()) {
            List<String> filePathList = listCommonResponse.getData();
            log.info("文件路径：{}", filePathList);
            List<FileVO> fileVoList = new ArrayList<>();
            for (String filePath : filePathList) {
                String[] pathSplit = filePath.split("/");
                String defaultName = pathSplit.length == 0 ? "" : pathSplit[pathSplit.length - 1];
                defaultName = CharSequenceUtil.isEmpty(defaultName) ? defaultName : defaultName.split("\\.")[0];
                FileVO fileVO = FileVO.builder().path(filePath).name(defaultName).build();
                fileVoList.add(fileVO);
            }
            return Result.success(fileVoList);
        } else {
            return Result.failed(listCommonResponse.getMsg());
        }
    }

    private void handleReturnResult(List<String> returnUrlList, String qiniuUploadUrlStr, FileBusinessTypeEnum typeEnum) {
        String finalUrl = String.format("%s/%s", domain, qiniuUploadUrlStr);
        returnUrlList.add(finalUrl);

        // 视频文件，添加视频第一帧的图片。 参考文档： https://developer.qiniu.com/dora/1313/video-frame-thumbnails-vframe#2
        if (typeEnum == VIDEO) {
            returnUrlList.add(finalUrl + THUMB_SUFFIX);
        }
    }

    private boolean checkBeforeUpload(String groupId, MultipartFile[] multipartFiles, FileBusinessTypeEnum typeEnum, StringBuilder sb) {
        if (typeEnum == null) {
            sb.append("not support type");
            return false;
        }
        if (multipartFiles == null) {
            sb.append("文件不能为空");
            return false;
        }
        if (typeEnum == USER_FEEDBACK) {
            for (MultipartFile multipartFile : multipartFiles) {
                String fileType = getFileType(multipartFile);
                if (!IMG_SUFFIX.contains(fileType)) {
                    sb.append("请您正常上传图片");
                    return false;
                }
            }
        }
        if (VIDEO == typeEnum || AUDIO == typeEnum || IMG == typeEnum) {
            if (StringUtils.isEmpty(groupId)) {
                sb.append("groupId不能为空");
                return false;
            }
            if (VIDEO == typeEnum && multipartFiles.length > 1) {
                sb.append("不支持批量上传视频");
                return false;
            }
        }
        return true;
    }

    private String getQiniuUploadUrlStr(FileBusinessTypeEnum typeEnum, Long userId, String groupId){
        String identity = getIdentityString();
        switch (typeEnum) {
            case USER_HEAD_IMG:
                return String.format(typeEnum.getPath(), userId);
            case USER_FEEDBACK:
            case OFFLINE_CASE:
            case COOPERATION_HOSPITAL:
                return String.format(typeEnum.getPath(), userId, UUIDUtils.getUUID());
            case PATIENT_OFFLINE_EMR:
            case CHECKLIST:
            case STRONG_TEMP_IMG:
            case SURVEY:
                return String.format(typeEnum.getPath(), userId, identity, UUIDUtils.getUUID());
            case VIDEO:
            case AUDIO:
            case IMG:
                return String.format(typeEnum.getPath(), groupId, userId, identity, UUIDUtils.getUUID());
            case REFERENCE_PDF:
                if (CharSequenceUtil.isEmpty(groupId)) {
                    groupId = String.valueOf(userId);
                }
                return String.format(typeEnum.getPath(), groupId, UUIDUtils.getUUID());
            case PROJECT_ACTIVITY_SCALE:
                return String.format(typeEnum.getPath(), UUIDUtils.getUUID());
            default:
                return "";
        }
    }

    private void uploadToQiniuyun(MultipartFile multipartFile, String qiniuUploadUrlStr, FileBusinessTypeEnum typeEnum) throws Exception{
        InputStream inputStream = multipartFile.getInputStream();
        // 指定文件路径， 上传七牛云
        String result = storageClient.upload(qiniuUploadUrlStr, inputStream);
        log.info("上传七牛云成功, typeEnum={}, uploadUrlStr={}, result={}", typeEnum, qiniuUploadUrlStr, result);
    }

    private String getIdentityString(){
        try {
            /**
             * 1患者，2医生，3销售，4医生助手，5合作医院
             * @see com.drstrong.health.common.enums.AccountTypeEnum
             */
            Integer role = UserUtil.getRole();
            return role + "";
        } catch (Exception e) {
            log.error("上传七牛云getIdentityString异常",e);
        }
        return "0";
    }


    private String getFileType(MultipartFile multipartFile) {
        String fileType = null;
        try {
            fileType = FileTypeUtil.getType(multipartFile.getInputStream());
        } catch (IOException e) {
            log.error("上传七牛云getFileType异常",e);
        }
        return fileType;
    }

    /**
     * 按照字节上传文件，且不校验token
     * <p> 有一些是定时任务触发，服务内调用的，没有token </>
     *
     * @param type
     * @param data
     * @author liuqiuyi
     * @date 2023/4/19 10:22
     */
    @Override
    public CommonResponse<List<String>> uploadWithByteFiles(Integer type, String filePostfix, Object[] obj, byte[] data) {
        if (ObjectUtil.isNull(data)) {
            throw new BusinessException("上传数据为空");
        }
        FileBusinessTypeEnum typeEnum = getFileBusinessTypeEnum(type);
        if (ObjectUtil.isNull(typeEnum)) {
            throw new BusinessException("传入的类型不存在");
        }
        List<String> returnUrlList = new ArrayList<>();
        // 获取七牛云上传路径
        // TODO 如果后续这里有扩展，修改这个方法
        if (obj == null) {
            obj = new Object[]{DateUtils.dateToStr(LocalDateTime.now()), UUIDUtils.getUUID()};
        }
        String qiniuUploadUrlStr = String.format(typeEnum.getPath(), obj) + Optional.ofNullable(filePostfix).orElse(StrUtil.EMPTY);
        // 上传到七牛云
        try {
            String result = storageClient.upload(qiniuUploadUrlStr, data);
            log.info("上传七牛云成功, typeEnum={}, uploadUrlStr={}, result={}", typeEnum, qiniuUploadUrlStr, result);
        } catch (Exception e) {
            log.error("上传七牛云时异常", e);
            return CommonResponse.fail("上传失败");
        }
        // 处理返回上传后的文件全路径
        handleReturnResult(returnUrlList, qiniuUploadUrlStr, typeEnum);
        return CommonResponse.success(returnUrlList);
    }
}
