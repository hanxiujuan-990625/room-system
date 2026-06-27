package com.dormitory.controller;

import com.dormitory.entity.Payment;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.BillVO;
import com.dormitory.entity.vo.FeeRuleVO;
import com.dormitory.service.BillingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 寮費管理 Controller
 * 前端API: /api/v1/fee-rules, /api/v1/bills, /api/v1/payments
 */
@RestController
@RequestMapping("/api/v1")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // ========== 費用規則 ==========

    @GetMapping("/fee-rules")
    public Result<PageResult<FeeRuleVO>> feeRules(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(billingService.feeRulePage(page, pageSize));
    }

    @PostMapping("/fee-rules")
    public Result<FeeRuleVO> createFeeRule(@Valid @RequestBody FeeRuleCreateDTO dto) {
        return Result.success("作成成功", billingService.createFeeRule(dto));
    }

    @PutMapping("/fee-rules/{id}")
    public Result<FeeRuleVO> updateFeeRule(@PathVariable Long id, @Valid @RequestBody FeeRuleUpdateDTO dto) {
        return Result.success("更新成功", billingService.updateFeeRule(id, dto));
    }

    // ========== 請求書 ==========

    @GetMapping("/bills")
    public Result<PageResult<BillVO>> bills(
            @RequestParam(required = false) Long residentId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(billingService.billPage(residentId, year, month, status, page, pageSize));
    }

    @GetMapping("/bills/{id}")
    public Result<BillVO> getBill(@PathVariable Long id) {
        return Result.success(billingService.getBillById(id));
    }

    @PostMapping("/bills/calculate")
    public Result<Void> calculate(@Valid @RequestBody BillCalculateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        billingService.calculateBills(dto, userId);
        return Result.success("計算完了", null);
    }

    @PutMapping("/bills/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id, @RequestBody BillConfirmDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        billingService.confirmBill(id, dto, userId);
        return Result.success("確認完了", null);
    }

    @GetMapping("/bills/export")
    public void export(@RequestParam(required = false) Integer year,
                        @RequestParam(required = false) Integer month,
                        @RequestParam(required = false) Long residentId,
                        HttpServletResponse response) {
        billingService.exportBills(year, month, residentId, response);
    }

    // ========== 支払い記録 ==========

    @GetMapping("/payments")
    public Result<PageResult<?>> payments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(billingService.paymentPage(page, pageSize));
    }

    @PostMapping("/payments")
    public Result<Void> createPayment(@Valid @RequestBody PaymentCreateDTO dto) {
        billingService.createPayment(dto);
        return Result.success("記録成功", null);
    }
}
