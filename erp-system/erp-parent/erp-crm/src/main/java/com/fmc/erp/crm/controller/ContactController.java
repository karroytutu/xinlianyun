package com.fmc.erp.crm.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.ContactCreateDTO;
import com.fmc.erp.crm.dto.ContactUpdateDTO;
import com.fmc.erp.crm.service.IContactService;
import com.fmc.erp.crm.vo.ContactVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 联系人控制器
 * <p>
 * 提供客户联系人管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ContactController {

    private final IContactService contactService;

    /**
     * 根据客户ID查询联系人列表
     *
     * @param customerId 客户ID
     * @return 联系人列表
     */
    @GetMapping("/crm/v1/customers/{customerId}/contacts")
    public Result<List<ContactVO>> listContactsByCustomerId(@PathVariable Long customerId) {
        log.info("查询客户联系人列表请求，customerId: {}", customerId);
        List<ContactVO> contacts = contactService.listContactsByCustomerId(customerId);
        return Result.success("查询成功", contacts);
    }

    /**
     * 创建联系人
     *
     * @param customerId 客户ID
     * @param dto        联系人创建DTO
     * @return 创建后的联系人信息
     */
    @PostMapping("/crm/v1/customers/{customerId}/contacts")
    @OperationLog(module = "客户管理", operation = "创建联系人", logParams = true)
    public Result<ContactVO> createContact(@PathVariable Long customerId, @Valid @RequestBody ContactCreateDTO dto) {
        log.info("创建联系人请求，customerId: {}, contactName: {}", customerId, dto.getContactName());
        // 设置客户ID到DTO
        dto.setCustomerId(customerId);
        ContactVO contact = contactService.createContact(dto);
        return Result.success("创建成功", contact);
    }

    /**
     * 更新联系人
     *
     * @param id  联系人ID
     * @param dto 联系人更新DTO
     * @return 更新后的联系人信息
     */
    @PutMapping("/crm/v1/contacts/{id}")
    @OperationLog(module = "客户管理", operation = "更新联系人", logParams = true)
    public Result<ContactVO> updateContact(@PathVariable Long id, @Valid @RequestBody ContactUpdateDTO dto) {
        log.info("更新联系人请求，id: {}, contactName: {}", id, dto.getContactName());
        dto.setId(id);
        ContactVO contact = contactService.updateContact(dto);
        return Result.success("更新成功", contact);
    }

    /**
     * 删除联系人
     *
     * @param id 联系人ID
     * @return 操作结果
     */
    @DeleteMapping("/crm/v1/contacts/{id}")
    @OperationLog(module = "客户管理", operation = "删除联系人")
    public Result<Void> deleteContact(@PathVariable Long id) {
        log.info("删除联系人请求，id: {}", id);
        contactService.deleteContact(id);
        return Result.success("删除成功", null);
    }

    /**
     * 设置默认联系人
     *
     * @param id 联系人ID
     * @return 操作结果
     */
    @PutMapping("/crm/v1/contacts/{id}/default")
    @OperationLog(module = "客户管理", operation = "设置默认联系人")
    public Result<Void> setDefaultContact(@PathVariable Long id) {
        log.info("设置默认联系人请求，id: {}", id);
        contactService.setDefaultContact(id);
        return Result.success("设置成功", null);
    }
}
