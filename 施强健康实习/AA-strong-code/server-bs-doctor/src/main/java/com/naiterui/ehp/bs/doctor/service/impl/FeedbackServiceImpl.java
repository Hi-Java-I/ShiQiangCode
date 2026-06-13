package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.storage.client.StorageClient;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.doctor.DaContactInformationVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Feedback;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.ImageUtil;
import com.naiterui.ehp.bs.doctor.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.doctor.dao.IFeedbackDao;
import com.naiterui.ehp.bs.doctor.dto.FeedbackDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.AssistantFeginApClient;
import com.naiterui.ehp.bs.doctor.mapper.FeedbackMapper;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IFeedbackService;
import com.naiterui.ehp.bs.doctor.utils.FileNameUtils;
import com.naiterui.ehp.bs.doctor.utils.PhoneUtils;
import com.naiterui.ehp.bs.doctor.utils.RedisLock;
import com.naiterui.ehp.bs.doctor.utils.StringUtils;
import com.naiterui.ehp.bs.doctor.utils.message.Constants;
import jodd.util.StringUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

@Service
public class FeedbackServiceImpl implements IFeedbackService {


    @Resource
    private IFeedbackDao iFeedbackDao;
    @Resource
    private FeedbackMapper feedbackMapper;

    @Autowired
    private StorageClient storageClient;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Resource
    private AssistantFeginApClient assistantFeginApClient;

    @Resource
    private IDoctorService doctorService;

    private static final Logger LOGGER = LoggerFactory.getLogger(FeedbackServiceImpl.class);

    private static final List<String> IMG_SUFFIX = Arrays.asList("jpg", "png", "bmp");

    /**
     * 新增用户反馈
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(FeedbackDTO feedbackDTO, HttpServletRequest request) throws BusinessException {
        //校验手机号格式
        //项目共性需求 去除手机号校验
//        if (!PhoneUtils.isChinaPhoneLegal(feedbackDTO.getPhone())) {
//            LOGGER.error("{phoneNum} 不符合手机验证规则", feedbackDTO.getPhone());
//            throw new BusinessException(ExceptionCodes.SMS_PHONE_ERROR);
//        }
        //新增
        Feedback feedback = new Feedback();
        BeanUtil.copyProperties(feedbackDTO, feedback);
        //获取请求头中的数据来源
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        String hVersion = request.getHeader(HeaderConstant.HEADER_ORIGIN);
        feedback.setFeedbackSource(Integer.valueOf(hVersion));
        feedback.setFeedbackSubSource(feedbackDTO.getFeedbackSubSource());
        feedback.setProjectCode(feedbackDTO.getProjectCode());
        feedback.setFeedbackLogs(feedbackDTO.getLogs());
        feedback.setCreatedAt(new Date());
        feedback.setChangedAt(new Date());
        feedback.setChangedBy(feedbackDTO.getUserName());
        feedback.setCreatedBy(feedbackDTO.getUserName());
        feedback.setIsDeleted(false);
        feedback.setPhone(StrUtil.isBlank(feedbackDTO.getPhone()) ? Objects.isNull(doctor) ? feedbackDTO.getPhone() : doctor.getPhone() : feedbackDTO.getPhone());
        if (StringUtil.isBlank(feedbackDTO.getPicUrls())) {
            feedback.setPicUrls("");
        }
        //设置日志信息
        setLogs(feedback,request);
        feedbackMapper.insert(feedback);
//        iFeedbackDao.save(feedback);
    }

    //设置日志信息
    private void setLogs(Feedback feedback, HttpServletRequest request) {
        //机型
        String model = request.getHeader(HeaderConstant.HEADER_MODEL);
        //版本号
        String version = request.getHeader(HeaderConstant.HEADER_VERSION);
        //入参 样式(android11,4G)
        String[] split = feedback.getFeedbackLogs().split(",");
        //系统
        String system = split[0];
        //网络数据
        String network  = split[1];
        //日志
        String logs = StringUtil.join("机型", model, ";操作系统版本号", system, ";APP版本号", version, ";网络信息", network);
        feedback.setFeedbackLogs(logs);

    }

    @Override
    public List<String> uploadFiles(Long doctorId, MultipartFile[] files) throws Exception {
        List<String> list = new ArrayList<>();
        try {
            String params = doctorId + "";
            for (MultipartFile file : files) {
                String fileType = getFileType(file);
                if (!IMG_SUFFIX.contains(fileType)) {
                    throw new BusinessException(ExceptionCodes.FILE_FORMAT_ERROR, "请您正常上传图片！");
                }
                String fileName = "";
                if (upload2OldServer) {
                    String url = ImageUtil.getUri(ImageUtil.upload(Constants.RECORD_TYPE, file, params), Constants.RECORD_TYPE);
                    // 如果开启同时上传旧文件服务，则使用已经生成的文件名，保持二者的路径是一致的。
                    fileName = FileNameUtils.getFileNameFormUrlStr(url);
                }else {
                    // 关闭上传旧文件服务，重新生成文件名
                    fileName = FileNameUtils.generateName(file);
                }
                String filePath = String.format(FileUrlRoleConstants.DOCTOR_FEEDBACK, doctorId, fileName);
                list.add(filePath);
                LOGGER.info("feedback: start upload to qiniu, uri:{}", filePath);
                storageClient.upload(filePath, file.getInputStream());
                LOGGER.info("feedback: upload to qiniu success, uri:{}", filePath);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("feedback图片上传错误,doctorId:{}", doctorId, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        //获取拼接后的域名
        List<String> joinList = new ArrayList<>(list.size());
        if(CollectionUtils.isNotEmpty(list)){
            for (String url : list) {
                joinList.add(qiniuDomain + StrUtil.SLASH + url);
            }
        }
        return joinList;
    }

    private String getFileType(MultipartFile multipartFile) {
        String fileType = null;
        try {
            fileType = FileTypeUtil.getType(multipartFile.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return fileType;
    }

}
