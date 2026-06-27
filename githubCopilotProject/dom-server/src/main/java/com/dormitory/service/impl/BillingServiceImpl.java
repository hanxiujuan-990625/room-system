package com.dormitory.service.impl;

import com.dormitory.entity.*;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.BillVO;
import com.dormitory.entity.vo.FeeRuleVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.*;
import com.dormitory.service.BillingService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 寮費管理 Service 実装
 */
@Service
public class BillingServiceImpl implements BillingService {

    private final BillingMapper billingMapper;
    private final ResidentMapper residentMapper;
    private final OccupancyMapper occupancyMapper;
    private final RoomMapper roomMapper;
    private final DormitoryMapper dormitoryMapper;

    public BillingServiceImpl(BillingMapper billingMapper, ResidentMapper residentMapper,
                               OccupancyMapper occupancyMapper, RoomMapper roomMapper,
                               DormitoryMapper dormitoryMapper) {
        this.billingMapper = billingMapper;
        this.residentMapper = residentMapper;
        this.occupancyMapper = occupancyMapper;
        this.roomMapper = roomMapper;
        this.dormitoryMapper = dormitoryMapper;
    }

    @Override
    public PageResult<FeeRuleVO> feeRulePage(Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<FeeRule> list = billingMapper.selectFeeRulePage(offset, pageSize);
        Long total = billingMapper.countFeeRulePage();
        List<FeeRuleVO> voList = list.stream().map(e -> { FeeRuleVO vo = new FeeRuleVO(); BeanUtils.copyProperties(e, vo); return vo; }).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public FeeRuleVO createFeeRule(FeeRuleCreateDTO dto) {
        FeeRule entity = new FeeRule();
        BeanUtils.copyProperties(dto, entity);
        billingMapper.insertFeeRule(entity);
        FeeRuleVO vo = new FeeRuleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public FeeRuleVO updateFeeRule(Long id, FeeRuleUpdateDTO dto) {
        FeeRule entity = billingMapper.selectFeeRuleById(id);
        if (entity == null) throw new BusinessException("費用規則が存在しません");
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        billingMapper.updateFeeRule(entity);
        FeeRuleVO vo = new FeeRuleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public PageResult<BillVO> billPage(Long residentId, Integer year, Integer month, String status, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Bill> list = billingMapper.selectBillPage(residentId, year, month, status, offset, pageSize);
        Long total = billingMapper.countBillPage(residentId, year, month, status);
        List<BillVO> voList = list.stream().map(this::toBillVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public BillVO getBillById(Long id) {
        Bill entity = billingMapper.selectBillById(id);
        if (entity == null) throw new BusinessException("請求書が存在しません");
        return toBillVO(entity);
    }

    @Override
    @Transactional
    public void calculateBills(BillCalculateDTO dto, Long userId) {
        List<OccupancyHistory> activeOccs = occupancyMapper.selectOccupancyPage(null, null, "active", null, 0, 99999);
        List<FeeRule> activeRules = billingMapper.selectActiveFeeRules();
        FeeRule defaultRule = activeRules.isEmpty() ? null : activeRules.get(0);

        for (OccupancyHistory occ : activeOccs) {
            if (dto.getResidentIds() != null && !dto.getResidentIds().isEmpty()
                    && !dto.getResidentIds().contains(occ.getResidentId())) continue;

            Room room = roomMapper.selectById(occ.getRoomId());
            if (room == null) continue;

            BigDecimal unitPrice = defaultRule != null ? defaultRule.getBasePricePerSqm() : BigDecimal.valueOf(5000);
            BigDecimal area = room.getArea() != null ? room.getArea() : BigDecimal.ZERO;
            BigDecimal amount = unitPrice.multiply(area).setScale(2, java.math.RoundingMode.HALF_UP);

            Bill bill = new Bill();
            bill.setResidentId(occ.getResidentId());
            bill.setOccupancyId(occ.getId());
            bill.setBillingYear(dto.getYear());
            bill.setBillingMonth(dto.getMonth());
            bill.setAmount(amount);
            bill.setDaysCount(LocalDate.now().lengthOfMonth());
            bill.setRoomArea(area);
            bill.setUnitPrice(unitPrice);
            bill.setCalculationDetail(String.format("面積%.2fm2 × 単価%.0f円/m2 = %.0f円", area, unitPrice, amount));
            billingMapper.insertBill(bill);
        }
    }

    @Override
    @Transactional
    public void confirmBill(Long id, BillConfirmDTO dto, Long userId) {
        Bill bill = billingMapper.selectBillById(id);
        if (bill == null) throw new BusinessException("請求書が存在しません");
        billingMapper.updateBillStatus(id, "confirmed", userId,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), dto.getRemark());
    }

    @Override
    public void exportBills(Integer year, Integer month, Long residentId, HttpServletResponse response) {
        List<Bill> bills = billingMapper.selectBillsByMonth(year, month);
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("請求書一覧");
            Row header = sheet.createRow(0);
            String[] headers = {"ID", "入居者", "年", "月", "金額", "日数", "状態"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(getHeaderStyle(wb));
            }
            int rowNum = 1;
            for (Bill bill : bills) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(bill.getId());
                row.createCell(1).setCellValue(bill.getResidentId().toString());
                row.createCell(2).setCellValue(bill.getBillingYear());
                row.createCell(3).setCellValue(bill.getBillingMonth());
                row.createCell(4).setCellValue(bill.getAmount().doubleValue());
                row.createCell(5).setCellValue(bill.getDaysCount());
                row.createCell(6).setCellValue(bill.getStatus());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" +
                    URLEncoder.encode("bills.xlsx", StandardCharsets.UTF_8));
            OutputStream os = response.getOutputStream();
            wb.write(os);
            os.flush();
        } catch (Exception e) {
            throw new BusinessException("エクスポートに失敗しました");
        }
    }

    private CellStyle getHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    @Override
    public PageResult<Payment> paymentPage(Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Payment> list = billingMapper.selectPaymentPage(offset, pageSize);
        Long total = billingMapper.countPaymentPage();
        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    @Transactional
    public void createPayment(PaymentCreateDTO dto) {
        Bill bill = billingMapper.selectBillById(dto.getBillId());
        if (bill == null) throw new BusinessException("請求書が存在しません");

        Payment payment = new Payment();
        BeanUtils.copyProperties(dto, payment);
        billingMapper.insertPayment(payment);
    }

    private BillVO toBillVO(Bill entity) {
        if (entity == null) return null;
        BillVO vo = new BillVO();
        BeanUtils.copyProperties(entity, vo);
        Resident resident = residentMapper.selectById(entity.getResidentId());
        if (resident != null) {
            vo.setResidentName(resident.getName());
            vo.setResidentEmployeeId(resident.getEmployeeId());
        }
        OccupancyHistory occ = occupancyMapper.selectOccupancyById(entity.getOccupancyId());
        if (occ != null) {
            Room room = roomMapper.selectById(occ.getRoomId());
            if (room != null) {
                vo.setRoomName(room.getName());
                Dormitory dorm = dormitoryMapper.selectById(room.getDormitoryId());
                if (dorm != null) vo.setDormitoryName(dorm.getName());
            }
        }
        return vo;
    }
}
