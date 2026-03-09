package com.demo.modules.orderservice;

import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.orderservice.domain.dto.OrderRequestDTO;
import com.demo.modules.orderservice.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;

@Slf4j
@SpringBootTest
class OrderServiceApplicationTests {
    @Autowired
    private OrderService orderService;

    @Mock
    private RoomClient roomClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void testCreateOrder() {
        OrderRequestDTO orderDTO = new OrderRequestDTO();
        orderDTO.setHotelId(1L);
        orderDTO.setRoomTypeId(1L);
        orderDTO.setQuantity(1);
        orderDTO.setCheckInDate(LocalDate.now());
        orderDTO.setCheckOutDate(LocalDate.now().plusDays(1));
        orderDTO.setContactName("admin");
        orderDTO.setContactPhone("12345678901");
        orderDTO.setRemark("test");
        orderDTO.setGuestCount(1);

        String orderNo = orderService.createOrder(orderDTO);
        log.info("订单号：{}", orderNo);

    }



}
