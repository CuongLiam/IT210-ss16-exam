package com.example.exam.service;

import com.example.exam.entity.SystemLog;
import com.example.exam.entity.Wallet;
import com.example.exam.repository.SystemLogRepository;
import com.example.exam.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final SystemLogRepository systemLogRepository;

    public WalletService(WalletRepository walletRepository, SystemLogRepository systemLogRepository) {
        this.walletRepository = walletRepository;
        this.systemLogRepository = systemLogRepository;
    }

    /**
     * Câu 4.1 — Chuyển tiền nguyên tử: nếu lỗi sau khi trừ Ví A, toàn bộ thay đổi được rollback.
     */
    @Transactional(rollbackFor = Exception.class)
    public void transferMoney(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        Wallet walletA = walletRepository.findById(fromWalletId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ví nguồn: " + fromWalletId));
        Wallet walletB = walletRepository.findById(toWalletId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ví đích: " + toWalletId));

        // a) Trừ Ví A -> (theo đề) lấy Ví B và cộng tiền -> lưu DB —
        //    phần cộng Ví B thực tế đặt sau bước lưu A; mục (b) bắt ném lỗi ngay sau khi A đã trừ.
        walletA.setBalance(walletA.getBalance().subtract(amount));
        walletRepository.save(walletA);

        // b) Giả lập lỗi ngay sau khi Ví A đã bị trừ (rollback hoàn trả số dư A)
        throw new RuntimeException(
                "Giả lập lỗi hệ thống ngay sau khi trừ tiền Ví A (đích đã tải id=" + walletB.getId() + ")");

        // Khi bỏ throw phía trên để chạy đủ nghiệp vụ: cộng Ví B và lưu
        // walletB.setBalance(walletB.getBalance().add(amount));
        // walletRepository.save(walletB);
    }

    /**
     * Câu 4.2 — Luôn tạo transaction mới, độc lập: vẫn commit log kể cả khi {@link #transferMoney} rollback.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveSystemLog(String message) {
        systemLogRepository.save(new SystemLog(message));
    }
}
