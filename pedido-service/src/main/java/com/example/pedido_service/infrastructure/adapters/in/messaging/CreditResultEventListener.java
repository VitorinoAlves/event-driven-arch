package com.example.pedido_service.infrastructure.adapters.in.messaging;

import com.example.pedido_service.domain.ports.in.CreditResultCommand;
import com.example.pedido_service.domain.ports.in.OrderService;
import com.example.pedido_service.infrastructure.adapters.in.messaging.dto.CreditResultEventDto;
import com.example.pedido_service.infrastructure.adapters.in.messaging.mapper.CreditResultMessagingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreditResultEventListener {

    private final OrderService orderService;
    private final CreditResultMessagingMapper mapper;

    @KafkaListener(
            topics = "${app.kafka.topic.credit-order-result}",
            containerFactory = "creditResultKafkaListenerContainerFactory"
    )
    public void consume(
            CreditResultEventDto eventDto,
            @Header(name = KafkaHeaders.RECEIVED_PARTITION, required = false) Integer partition,
            @Header(name = KafkaHeaders.OFFSET, required = false) Long offset
    ) {
        CreditResultCommand command = mapper.eventToCommand(eventDto);

        log.info("Received credit result event for orderId={} creditApproved={} partition={} offset={}",
                command.orderId(), command.creditApproved(), partition, offset);

        orderService.analyzeCreditResult(command);
    }

}
