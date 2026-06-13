package com.drstrong.health.im.controller;


import com.drstrong.health.im.service.IImGroupNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 群组通知 前端控制器
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
@RestController
@RequestMapping("/im/group-notice")
public class ImGroupNoticeController {
    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

}
