package com.demo.modules.roomservice;

import com.demo.modules.roomservice.domain.dto.RoomTypeDTO;
import com.demo.modules.roomservice.service.RoomTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.Map;

@SpringBootTest
class RoomServiceApplicationTests {
    @Autowired
    private RoomTypeService roomTypeService;

    @Test
    void contextLoads() {
        Map<Long, Double> minPricesByHotelIds = roomTypeService.getMinPricesByHotelIds(Arrays.asList(1L, 2L));
        minPricesByHotelIds.forEach((k,v)->{
            System.out.println("k:"+k+"v:"+v);
        });

    }
//
//    @Test
//    void testUpdateMQ(){
//        RoomTypeDTO dto = new RoomTypeDTO();
//        dto.setId(1L);
//        dto.setHotelId(1L);
//        dto.setPrice(300.0);
//        roomTypeService.updateAndSync(dto);
//    }


}
