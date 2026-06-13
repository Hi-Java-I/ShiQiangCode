package com.drstrong.health.file.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.file.enums.FileBusinessTypeEnum;
import com.drstrong.health.file.model.ByteUploadRequest;
import com.drstrong.health.file.service.FileService;
import com.drstrong.health.file.vo.FileVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Api(tags = "文件相关")
@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    FileService fileService;

    /**
     * 根据url下载图片，再上传文件到七牛云
     *
     * @param downloadUrl 下载文件url
     * @param uploadUrl   上传到七牛云文件路径，没有域名和端口号
     * @return
     */
    @PostMapping("/upload-with-url")
    @ApiOperation(value = "根据url下载图片，再上传文件到七牛云", httpMethod = "POST")
    public CommonResponse uploadWithUrl(@RequestParam("downloadUrl") String downloadUrl, @RequestParam("uploadUrl") String uploadUrl) {
        return fileService.uploadWithUrl(downloadUrl, uploadUrl);
    }

    /**
     * 批量上传文件
     *
     * @param type           文件业务类型  {@link FileBusinessTypeEnum}
     *                       10: 聊天图片  0:用户头像   1:患者线下门诊病例   2:用户意见反馈  3:医生上传的线下病例  4: 上传的检查单 5: 视频  6:合作医院后台上传医院图片
     * @param multipartFiles 文件
     * @return
     */
    @PostMapping("/upload/batch")
    @ApiOperation(value = "批量上传文件", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "文件业务类型：10: 聊天图片  0:用户头像   1:患者线下门诊病例   " +
                    "2:用户意见反馈  3:医生上传的线下病例  4: 上传的检查单 5视频,7音频,8图片", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群组id, 当type为5、7、8时不能为空", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "files", value = "文件数组： 当type=5,为视频时不支持批量上传，返回的list中第一个为视频路径，第二个为第一帧路径"
                    , required = true, dataType = "file", paramType = "query")})
    public CommonResponse<List<String>> uploadWithFiles(@RequestParam(value = "groupId", required = false) String groupId
            , @RequestParam("type") Integer type, @RequestParam("files") MultipartFile[] multipartFiles) {
        return fileService.uploadWithFiles(groupId, type, multipartFiles);
    }

    @PostMapping("/upload/batch/common")
    @ApiOperation(value = "批量上传文件", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "文件业务类型：10: 聊天图片  0:用户头像   1:患者线下门诊病例   " +
                    "2:用户意见反馈  3:医生上传的线下病例  4: 上传的检查单 5视频,7音频,8图片", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群组id, 当type为5、7、8时不能为空", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "files", value = "文件数组： 当type=5,为视频时不支持批量上传，返回的list中第一个为视频路径，第二个为第一帧路径"
                    , required = true, dataType = "file", paramType = "query")})
    public CommonResponse<List<String>> uploadWithFilesCommon(@RequestParam(value = "businessId", required = false) String businessId
            , @RequestParam("type") Integer type, @RequestParam("file") MultipartFile[] multipartFiles) {
        return fileService.uploadWithFilesCommon(businessId, type, multipartFiles);
    }

    /**
     * 上传文件
     *
     * @return
     */
    @PostMapping("/upload/byte")
    @ApiOperation(value = "根据字节上传文件", httpMethod = "POST")
    public CommonResponse<List<String>> uploadWithByteFiles(@RequestBody ByteUploadRequest byteUploadRequest) {
        return fileService.uploadWithByteFiles(byteUploadRequest.getType(), byteUploadRequest.getFilePostfix(), byteUploadRequest.getObj(), byteUploadRequest.getData());
    }

    /**
     * 批量上传文件
     * @param type           文件业务类型  {@link FileBusinessTypeEnum}
     * @param multipartFiles 文件
     * @return
     */
    @PostMapping("/upload/batch/default/name")
    @ApiOperation(value = "批量上传文件", httpMethod = "POST")
    public Result<List<FileVO>> uploadFilesWithDefaultName(@RequestParam(value = "groupId", required = false) String groupId,
                                                           @RequestParam("type") Integer type,
                                                           @RequestParam("files") MultipartFile[] multipartFiles) {
        return fileService.uploadFilesWithDefaultName(groupId, type, multipartFiles);
    }

    /**
     * 删除文件   fixme 文件暂存定时取消
     *
     * @param url
     * @return
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除文件", httpMethod = "POST")
    public CommonResponse deleteFile(@RequestParam("url") String url) {
        return null;
    }
}
