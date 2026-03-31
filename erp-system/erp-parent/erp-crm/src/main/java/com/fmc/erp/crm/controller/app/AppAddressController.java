package com.fmc.erp.crm.controller.app;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.app.AppAddressDTO;
import com.fmc.erp.crm.service.IAppAddressService;
import com.fmc.erp.crm.vo.app.AppAddressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * C端收货地址接口
 * <p>
 * 提供C端收货地址管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "C端-收货地址接口", description = "小程序收货地址相关接口")
@RestController
@RequestMapping("/app/customer")
@RequiredArgsConstructor
public class AppAddressController {

    private final IAppAddressService appAddressService;

    /**
     * 收货地址列表
     *
     * @param customerId 客户ID（从Header获取）
     * @return 收货地址列表
     */
    @Operation(summary = "收货地址列表", description = "获取当前客户的收货地址列表")
    @GetMapping("/addresses")
    public Result<List<AppAddressVO>> listAddresses(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("获取收货地址列表请求, customerId: {}", customerId);
        List<AppAddressVO> addresses = appAddressService.listAddresses(customerId);
        return Result.success("查询成功", addresses);
    }

    /**
     * 新增收货地址
     *
     * @param customerId 客户ID（从Header获取）
     * @param dto        地址DTO
     * @return 新增的地址ID
     */
    @Operation(summary = "新增收货地址", description = "新增收货地址，每个客户最多20个")
    @PostMapping("/addresses")
    public Result<AddressIdVO> createAddress(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Valid @RequestBody AppAddressDTO dto) {
        log.info("新增收货地址请求, customerId: {}", customerId);
        Long addressId = appAddressService.createAddress(customerId, dto);
        return Result.success("添加成功", new AddressIdVO(addressId));
    }

    /**
     * 修改收货地址
     *
     * @param customerId 客户ID（从Header获取）
     * @param id         地址ID
     * @param dto        地址DTO
     * @return 操作结果
     */
    @Operation(summary = "修改收货地址", description = "修改收货地址，只能修改自己的地址")
    @PutMapping("/addresses/{id}")
    public Result<Void> updateAddress(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "地址ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AppAddressDTO dto) {
        log.info("修改收货地址请求, customerId: {}, addressId: {}", customerId, id);
        appAddressService.updateAddress(customerId, id, dto);
        return Result.success("更新成功", null);
    }

    /**
     * 删除收货地址
     *
     * @param customerId 客户ID（从Header获取）
     * @param id         地址ID
     * @return 操作结果
     */
    @Operation(summary = "删除收货地址", description = "删除收货地址（软删除），默认地址不能删除")
    @DeleteMapping("/addresses/{id}")
    public Result<Void> deleteAddress(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "地址ID", required = true)
            @PathVariable Long id) {
        log.info("删除收货地址请求, customerId: {}, addressId: {}", customerId, id);
        appAddressService.deleteAddress(customerId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 设为默认地址
     *
     * @param customerId 客户ID（从Header获取）
     * @param id         地址ID
     * @return 操作结果
     */
    @Operation(summary = "设为默认地址", description = "将指定地址设为默认地址")
    @PutMapping("/addresses/{id}/default")
    public Result<Void> setDefaultAddress(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "地址ID", required = true)
            @PathVariable Long id) {
        log.info("设为默认地址请求, customerId: {}, addressId: {}", customerId, id);
        appAddressService.setDefaultAddress(customerId, id);
        return Result.success("设置成功", null);
    }

    /**
     * 地址ID响应对象
     */
    @Data
    @AllArgsConstructor
    public static class AddressIdVO {
        private Long addressId;
    }
}
