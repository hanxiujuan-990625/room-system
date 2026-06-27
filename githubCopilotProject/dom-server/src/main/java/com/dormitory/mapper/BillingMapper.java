package com.dormitory.mapper;

import com.dormitory.entity.FeeRule;
import com.dormitory.entity.Bill;
import com.dormitory.entity.Payment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 寮費管理 Mapper
 */
public interface BillingMapper {

    // ========== 費用規則 ==========

    List<FeeRule> selectFeeRulePage(@Param("offset") Integer offset,
                                    @Param("size") Integer size);

    Long countFeeRulePage();

    FeeRule selectFeeRuleById(@Param("id") Long id);

    int insertFeeRule(FeeRule rule);

    int updateFeeRule(FeeRule rule);

    List<FeeRule> selectActiveFeeRules();

    // ========== 請求書 ==========

    List<Bill> selectBillPage(@Param("residentId") Long residentId,
                               @Param("year") Integer year,
                               @Param("month") Integer month,
                               @Param("status") String status,
                               @Param("offset") Integer offset,
                               @Param("size") Integer size);

    Long countBillPage(@Param("residentId") Long residentId,
                       @Param("year") Integer year,
                       @Param("month") Integer month,
                       @Param("status") String status);

    Bill selectBillById(@Param("id") Long id);

    int insertBill(Bill bill);

    int updateBillStatus(@Param("id") Long id,
                          @Param("status") String status,
                          @Param("confirmedBy") Long confirmedBy,
                          @Param("confirmedAt") String confirmedAt,
                          @Param("remark") String remark);

    List<Bill> selectBillsByMonth(@Param("year") Integer year,
                                   @Param("month") Integer month);

    /** 统计月间请求总额 */
    Long countTotal();

    // ========== 支払い記録 ==========

    List<Payment> selectPaymentPage(@Param("offset") Integer offset,
                                     @Param("size") Integer size);

    Long countPaymentPage();

    int insertPayment(Payment payment);
}
