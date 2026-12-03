//package com.example.order_service.service;
//
//
//import com.example.order_service.event.OrderCreatedEvent;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Service;
//
//@Service
//public class OrderEventProducer {
//
//    @Autowired
//    private  KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
//
////    public OrderEventProducer(KafkaTemplate<String , OrderCreatedEvent> kafkaTemplate){
////        this.kafkaTemplate=kafkaTemplate;
////    }
//    public void publishOrderCreatedEvent(OrderCreatedEvent event){
//        kafkaTemplate.send(
//                "order-created", //topic name
//                event.orderId(), //key msg
//                event //event
//        );
//        System.out.println("order event sent to kafka"+event.orderId());
//    }
//}
package com.example.order_service.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreatedEvent(Object event) {
        kafkaTemplate.send("order-created", event);
    }
}