//package com.drstrong.health.eventcenter.services;
//
//import com.drstrong.health.eventcenter.model.Event;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//
//@Component
//public class EventServices {
//
//    @Resource
//    private EventHandlerFactory factory;
//
//    public Object hanlder(Event event){
//        EventHandler eventHandler = factory.getEventHandler(event.getType());
//        return eventHandler.handle(event);
//    }
//
//}
