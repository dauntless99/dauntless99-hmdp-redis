package com.yang.test;

import com.yang.domain.entity.Shop;
import com.yang.service.IShopService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest
public class ShopServiceTest {

    @Resource
    private IShopService shopService;


    @Test
    public void testShopService() {
        Shop shop = shopService.queryShopById(1L);
        System.out.println(shop);
    }
}
