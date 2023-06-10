package com.yang.controller;


import com.yang.annotation.AccessLimit;
import com.yang.annotation.OptLogger;
import com.yang.domian.dto.Result;
import com.yang.service.impl.VoucherOrderServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static com.yang.Constants.OptTypeConstant.ADD;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Api(value = "订单模块")
@RestController
@RequestMapping("/voucher-order")
public class VoucherOrderController {

    @Resource
    private VoucherOrderServiceImpl voucherOrderService;

    /**
     * 秒杀券的订单信息
     * @param voucherId 订单id
     * @return 秒杀结果
     */
    @PostMapping("seckill/{id}")
    @OptLogger(value = ADD)
    @AccessLimit(seconds = 10, maxCount = 3)
    @ApiOperation(value = "秒杀券的订单信息")
    public Result seckillVoucher(@PathVariable("id") Long voucherId) {
        return voucherOrderService.seckillVoucher(voucherId);
    }
}
