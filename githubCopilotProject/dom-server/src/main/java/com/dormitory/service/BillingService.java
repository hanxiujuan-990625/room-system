package com.dormitory.service;

import com.dormitory.entity.Payment;
import com.dormitory.entity.vo.FeeRuleVO;
import com.dormitory.entity.vo.BillVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 寮費管理 Service
 */
public interface BillingService {

    /** 費用規則一覧 */
    PageResult<FeeRuleVO> feeRulePage(Integer page, Integer pageSize);

    /** 費用規則新規 */
    FeeRuleVO createFeeRule(FeeRuleCreateDTO dto);

    /** 費用規則更新 */
    FeeRuleVO updateFeeRule(Long id, FeeRuleUpdateDTO dto);

    /** 請求書一覧 */
    PageResult<BillVO> billPage(Long residentId, Integer year, Integer month, String status, Integer page, Integer pageSize);

    /** 請求書詳細 */
    BillVO getBillById(Long id);

    /** 費用計算実行 */
    void calculateBills(BillCalculateDTO dto, Long userId);

    /** 請求書確認 */
    void confirmBill(Long id, BillConfirmDTO dto, Long userId);

    /** Excel export */
    void exportBills(Integer year, Integer month, Long residentId, HttpServletResponse response);

    /** 支払い記録一覧 */
    PageResult<Payment> paymentPage(Integer page, Integer pageSize);

    /** 支払い記録追加 */
    void createPayment(PaymentCreateDTO dto);
}
