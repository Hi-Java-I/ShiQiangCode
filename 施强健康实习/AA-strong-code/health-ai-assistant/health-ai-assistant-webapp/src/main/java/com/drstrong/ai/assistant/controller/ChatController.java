package com.drstrong.ai.assistant.controller;

import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.request.ChatRequest;
import com.drstrong.ai.assistant.service.ChatJusticeService;
import com.drstrong.ai.assistant.service.ChatService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 聊天controller
 * 
 * @author ：liuweichen
 * @date ：2025/07/08
 * @description ：聊天controller
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Resource
    private ChatJusticeService chatJusticeService;

    @GetMapping("/call")
    public String call(@RequestParam(value = "chatId") String chatId,
                       @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                       @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                       @RequestParam(value = "userContent") String userContent,
                       @RequestParam(value = "bizType") String bizType) {

        return chatService.call(new Chat()
                .setChatId(chatId)
                .setUserContent(userContent)
                .setBizType(bizType)
                .setDoctorUcUserId(doctorUcUserId)
                .setPatientUcUserId(patientUcUserId));
    }

    /**
     * 聊天-流式
     * @param chatId
     * @param userContent
     * @param bizType
     * @return
     */
    @GetMapping("/stream")
    public Flux<String> stream(@RequestParam(value = "chatId") String chatId,
                               @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                               @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                               @RequestParam(value = "userContent") String userContent,
                               @RequestParam(value = "bizType") String bizType) {
        return chatService.stream(new Chat()
                .setChatId(chatId)
                .setUserContent(userContent)
                .setBizType(bizType)
                .setPatientUcUserId(patientUcUserId)
                .setDoctorUcUserId(doctorUcUserId));
    }

    /**
     * 聊天-阻塞式
     * @param request
     * @return
     */
    @PostMapping("/call")
    public String call(@RequestBody ChatRequest request) {
        return chatService.call(new Chat()
                .setChatId(request.getChatId())
                .setUserContent(request.getUserContent())
                .setPatientUcUserId(request.getPatientUcUserId())
                .setDoctorUcUserId(request.getDoctorUcUserId())
                .setBizType(request.getBizType()));
    }

    /**
     * 聊天-流式
     * @param request
     * @return
     */
    @PostMapping("/stream")
    public Flux<String> stream(@RequestBody ChatRequest request) {
        return chatService.stream(new Chat()
                .setChatId(request.getChatId())
                .setUserContent(request.getUserContent())
                .setPatientUcUserId(request.getPatientUcUserId())
                .setDoctorUcUserId(request.getDoctorUcUserId())
                .setBizType(request.getBizType()));
    }

    /**
     * 聊天-同步(带大法官评判)
     */
    @GetMapping("/callWithJustice")
    public String callWithJustice(@RequestParam(value = "chatId") String chatId,
                                  @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                                  @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                                  @RequestParam(value = "userContent") String userContent,
                                  @RequestParam(value = "bizType") String bizType) {
        return chatJusticeService.callWithJustice(
                new Chat().setChatId(chatId).setUserContent(userContent).setBizType(bizType));
    }

    /**
     * 聊天-流式(带大法官评判)
     */
    @GetMapping("/streamWithJustice")
    public Flux<String> streamWithJustice(@RequestParam(value = "chatId") String chatId,
                                          @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                                          @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                                          @RequestParam(value = "userContent") String userContent,
                                          @RequestParam(value = "bizType") String bizType) {
        return chatJusticeService.streamWithJustice(
                new Chat().setChatId(chatId).setUserContent(userContent).setBizType(bizType));
    }
}
