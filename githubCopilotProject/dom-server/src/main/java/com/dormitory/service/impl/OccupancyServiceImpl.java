package com.dormitory.service.impl;

import com.dormitory.entity.*;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.ApplicationVO;
import com.dormitory.entity.vo.OccupancyVO;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.*;
import com.dormitory.service.OccupancyService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 入退寮管理 Service 実装
 */
@Service
public class OccupancyServiceImpl implements OccupancyService {

    private final OccupancyMapper occupancyMapper;
    private final ResidentMapper residentMapper;
    private final RoomMapper roomMapper;
    private final DormitoryMapper dormitoryMapper;

    public OccupancyServiceImpl(OccupancyMapper occupancyMapper, ResidentMapper residentMapper,
                                 RoomMapper roomMapper, DormitoryMapper dormitoryMapper) {
        this.occupancyMapper = occupancyMapper;
        this.residentMapper = residentMapper;
        this.roomMapper = roomMapper;
        this.dormitoryMapper = dormitoryMapper;
    }

    @Override
    public PageResult<ApplicationVO> applicationPage(String status, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<MoveInApplication> list = occupancyMapper.selectApplicationPage(status, offset, pageSize);
        Long total = occupancyMapper.countApplicationPage(status);
        List<ApplicationVO> voList = list.stream().map(this::toAppVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public ApplicationVO getApplicationById(Long id) {
        MoveInApplication entity = occupancyMapper.selectApplicationById(id);
        if (entity == null) throw new BusinessException("申請が存在しません");
        return toAppVO(entity);
    }

    @Override
    @Transactional
    public ApplicationVO createApplication(ApplicationCreateDTO dto, Long userId) {
        Resident resident = residentMapper.selectById(dto.getResidentId());
        if (resident == null) throw new BusinessException("入居者が存在しません");

        MoveInApplication entity = new MoveInApplication();
        BeanUtils.copyProperties(dto, entity);
        occupancyMapper.insertApplication(entity);
        return toAppVO(entity);
    }

    @Override
    @Transactional
    public void approveApplication(Long id, ReviewApplicationDTO dto, Long userId) {
        MoveInApplication app = occupancyMapper.selectApplicationById(id);
        if (app == null) throw new BusinessException("申請が存在しません");
        if (!"pending".equals(app.getStatus())) throw new BusinessException("申請は既に処理済みです");

        occupancyMapper.updateApplicationStatus(id, "approved",
                dto.getReviewerComment(), userId, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        if (app.getResidentId() == null) return;

        String appType = app.getApplicationType();
        Resident resident = residentMapper.selectById(app.getResidentId());
        if (resident == null) return;

        if ("入居".equals(appType)) {
            // ---- 入居処理 ----
            if (app.getPreferredRoomId() != null) {
                resident.setRoomId(app.getPreferredRoomId());
                residentMapper.update(resident);

                // 部屋を occupied に
                Room room = roomMapper.selectById(app.getPreferredRoomId());
                if (room != null && "available".equals(room.getStatus())) {
                    roomMapper.updateStatus(room.getId(), "occupied");
                }

                // 入退履歴を作成
                OccupancyHistory occ = new OccupancyHistory();
                occ.setResidentId(app.getResidentId());
                occ.setRoomId(app.getPreferredRoomId());
                LocalDate checkInDate = app.getExpectedDate() != null ? app.getExpectedDate() : LocalDate.now();
                occ.setCheckInDate(checkInDate);
                occ.setFirstDormitoryDate(checkInDate);
                occ.setStatus("active");
                occ.setApprovedBy(userId);
                occ.setApprovedAt(LocalDateTime.now());
                occupancyMapper.insertOccupancy(occ);
            }
        } else if ("退居".equals(appType)) {
            // ---- 退居処理 ----
            // 在住中の入退履歴を取得して退居処理
            List<OccupancyHistory> activeList = occupancyMapper.selectOccupancyPage(
                    app.getResidentId(), null, "active", null, 0, 1);
            if (!activeList.isEmpty()) {
                OccupancyHistory occ = activeList.get(0);
                String checkOutDate = app.getExpectedCheckOutDate() != null
                        ? app.getExpectedCheckOutDate().toString()
                        : LocalDate.now().toString();
                occupancyMapper.checkoutOccupancy(occ.getId(), checkOutDate, "退居承認", "ended");

                // 部屋を空室に戻す
                if (occ.getRoomId() != null) {
                    roomMapper.updateStatus(occ.getRoomId(), "available");
                }
            }

            // 入居者の部屋情報をクリア
            resident.setRoomId(null);
            residentMapper.update(resident);
        }
    }

    @Override
    @Transactional
    public void rejectApplication(Long id, ReviewApplicationDTO dto, Long userId) {
        MoveInApplication app = occupancyMapper.selectApplicationById(id);
        if (app == null) throw new BusinessException("申請が存在しません");
        if (!"pending".equals(app.getStatus())) throw new BusinessException("申請は既に処理済みです");

        occupancyMapper.updateApplicationStatus(id, "rejected",
                dto.getReviewerComment(), userId, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    @Override
    @Transactional
    public ApplicationVO updateApplication(Long id, ApplicationCreateDTO dto) {
        MoveInApplication app = occupancyMapper.selectApplicationById(id);
        if (app == null) throw new BusinessException("申請が存在しません");
        if (!"pending".equals(app.getStatus())) throw new BusinessException("処理済みの申請は編集できません");

        BeanUtils.copyProperties(dto, app);
        app.setId(id);
        occupancyMapper.updateApplication(app);
        return toAppVO(app);
    }

    @Override
    @Transactional
    public void deleteApplication(Long id) {
        MoveInApplication app = occupancyMapper.selectApplicationById(id);
        if (app == null) throw new BusinessException("申請が存在しません");
        occupancyMapper.deleteApplicationById(id);
    }

    @Override
    @Transactional
    public void assignRoom(AssignRoomDTO dto, Long userId) {
        Resident resident = residentMapper.selectById(dto.getResidentId());
        if (resident == null) throw new BusinessException("入居者が存在しません");

        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) throw new BusinessException("部屋が存在しません");
        if (!"available".equals(room.getStatus())) throw new BusinessException("部屋は現在利用できません");

        // 入居履歴作成
        OccupancyHistory occ = new OccupancyHistory();
        occ.setResidentId(dto.getResidentId());
        occ.setRoomId(dto.getRoomId());
        occ.setCheckInDate(dto.getCheckInDate());
        occ.setFirstDormitoryDate(dto.getFirstDormitoryDate() != null ? dto.getFirstDormitoryDate() : dto.getCheckInDate());
        occ.setStatus("active");
        occ.setApprovedBy(userId);
        occ.setApprovedAt(LocalDateTime.now());
        occupancyMapper.insertOccupancy(occ);

        // 部屋状態更新
        roomMapper.updateStatus(dto.getRoomId(), "occupied");
    }

    @Override
    public PageResult<OccupancyVO> occupancyPage(Long residentId, Long roomId, String status, String q, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<OccupancyHistory> list = occupancyMapper.selectOccupancyPage(residentId, roomId, status, q, offset, pageSize);
        Long total = occupancyMapper.countOccupancyPage(residentId, roomId, status, q);
        List<OccupancyVO> voList = list.stream().map(this::toOccVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public OccupancyVO getOccupancyById(Long id) {
        OccupancyHistory entity = occupancyMapper.selectOccupancyById(id);
        if (entity == null) throw new BusinessException("入退履歴が存在しません");
        return toOccVO(entity);
    }

    @Override
    public OccupancyVO getActiveOccupancyByResident(Long residentId) {
        List<OccupancyHistory> list = occupancyMapper.selectOccupancyPage(residentId, null, "active", null, 0, 1);
        if (list == null || list.isEmpty()) {
            throw new BusinessException("現在在住中の情報が見つかりません");
        }
        return toOccVO(list.get(0));
    }

    @Override
    @Transactional
    public void deleteAllHistory() {
        // 全履歴の論理削除
        occupancyMapper.deleteAllOccupancyHistory();
        // 関連する部屋を空室に戻す
        roomMapper.updateAllToAvailable();
    }

    @Override
    @Transactional
    public void checkout(Long id, CheckoutDTO dto, Long userId) {
        OccupancyHistory occ = occupancyMapper.selectOccupancyById(id);
        if (occ == null) throw new BusinessException("入退履歴が存在しません");
        if (!"active".equals(occ.getStatus())) throw new BusinessException("既に退居処理済みです");

        occupancyMapper.checkoutOccupancy(id,
                dto.getCheckOutDate().toString(),
                dto.getCheckOutReason(),
                "ended");

        // 部屋状態を空室に戻す
        roomMapper.updateStatus(occ.getRoomId(), "available");
    }

    private ApplicationVO toAppVO(MoveInApplication entity) {
        if (entity == null) return null;
        ApplicationVO vo = new ApplicationVO();
        BeanUtils.copyProperties(entity, vo);
        Resident resident = residentMapper.selectById(entity.getResidentId());
        if (resident != null) {
            vo.setResidentName(resident.getName());
            vo.setResidentEmployeeId(resident.getEmployeeId());
            vo.setResidentGender(resident.getGender());
            vo.setResidentDepartment(resident.getDepartment());
        }
        if (entity.getPreferredRoomId() != null) {
            Room room = roomMapper.selectById(entity.getPreferredRoomId());
            if (room != null) {
                vo.setPreferredRoomName(room.getName());
                vo.setPreferredRoomType(room.getRoomType());
            }
        }
        if (entity.getReviewedBy() != null) {
            vo.setReviewedByName("管理者");
        }
        return vo;
    }

    private OccupancyVO toOccVO(OccupancyHistory entity) {
        if (entity == null) return null;
        OccupancyVO vo = new OccupancyVO();
        BeanUtils.copyProperties(entity, vo);
        Resident resident = residentMapper.selectById(entity.getResidentId());
        if (resident != null) {
            vo.setResidentName(resident.getName());
            vo.setResidentEmployeeId(resident.getEmployeeId());
            vo.setResidentGender(resident.getGender());
            vo.setResidentDepartment(resident.getDepartment());
        }
        Room room = roomMapper.selectById(entity.getRoomId());
        if (room != null) {
            vo.setRoomName(room.getName());
            vo.setRoomType(room.getRoomType());
            Dormitory dorm = dormitoryMapper.selectById(room.getDormitoryId());
            if (dorm != null) {
                vo.setDormitoryName(dorm.getName());
                vo.setDormitoryType(dorm.getDormitoryType());
            }
        }
        if (entity.getApprovedBy() != null) {
            vo.setApprovedByName("管理者");
        }
        return vo;
    }
}
