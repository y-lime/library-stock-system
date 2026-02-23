package com.library.management.service;

import com.library.management.mapper.LoanMapper;
import com.library.management.mapper.PatronMapper;
import com.library.management.model.LoanStatus;
import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 利用者管理のビジネスロジックを担当するサービス
 */
@Service
@Transactional
public class PatronService {
    
    private final PatronMapper patronMapper;
    private final LoanMapper loanMapper;
    private final Validator validator;
    
    @Autowired
    public PatronService(PatronMapper patronMapper, LoanMapper loanMapper, Validator validator) {
        this.patronMapper = patronMapper;
        this.loanMapper = loanMapper;
        this.validator = validator;
    }
    
    /**
     * 利用者を登録する
     * Requirements: 9.1, 9.2, 9.3, 9.4
     * 
     * @param patron 登録する利用者
     * @return 登録された利用者
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    public Patron registerPatron(Patron patron) {
        // バリデーション (Requirements 9.2)
        validatePatron(patron);
        
        // 連絡先の重複チェック
        if (patron.getContact() != null && !patron.getContact().trim().isEmpty()) {
            Patron existingPatron = patronMapper.selectByContact(patron.getContact().trim());
            if (existingPatron != null) {
                throw new IllegalArgumentException("この連絡先は既に登録されています");
            }
        }
        
        // 一意のIDを割り当て (Requirements 9.1)
        patron.setId(UUID.randomUUID());
        
        // 登録日時を自動記録 (Requirements 9.3)
        LocalDateTime now = LocalDateTime.now();
        patron.setCreatedAt(now);
        patron.setUpdatedAt(now);
        
        // 初期状態を「有効」に設定 (Requirements 9.4)
        patron.setStatus(PatronStatus.ACTIVE);
        
        // データベースに挿入
        patronMapper.insert(patron);
        
        return patron;
    }
    
    /**
     * IDで利用者を検索する
     * Requirements: 10.1
     * 
     * @param id 利用者ID
     * @return 利用者、見つからない場合はnull
     */
    public Patron findById(UUID id) {
        if (id == null) {
            return null;
        }
        return patronMapper.selectById(id);
    }
    
    /**
     * 氏名で利用者を検索する（部分一致）
     * Requirements: 10.2, 10.4
     * 
     * @param name 氏名（部分一致）
     * @return 該当する利用者リスト（氏名昇順）
     */
    public List<Patron> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return patronMapper.selectByNameLike(name.trim());
    }
    
    /**
     * 連絡先で利用者を検索する
     * Requirements: 10.3
     * 
     * @param contact 連絡先
     * @return 該当する利用者、見つからない場合はnull
     */
    public Patron findByContact(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            return null;
        }
        return patronMapper.selectByContact(contact.trim());
    }
    
    /**
     * 全ての利用者を取得する
     * Requirements: 10.4
     * 
     * @return 利用者リスト（氏名昇順）
     */
    public List<Patron> findAll() {
        return patronMapper.selectAll();
    }
    
    /**
     * 利用者情報を更新する
     * Requirements: 11.1, 11.2, 11.3
     * 
     * @param patron 更新する利用者
     * @return 更新された利用者
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    public Patron updatePatron(Patron patron) {
        if (patron == null || patron.getId() == null) {
            throw new IllegalArgumentException("利用者IDは必須です");
        }
        
        // 既存の利用者を取得
        Patron existingPatron = patronMapper.selectById(patron.getId());
        if (existingPatron == null) {
            throw new IllegalArgumentException("指定された利用者が見つかりません");
        }
        
        // バリデーション (Requirements 11.2)
        validatePatron(patron);
        
        // 連絡先の重複チェック（自分以外）
        if (patron.getContact() != null && !patron.getContact().trim().isEmpty()) {
            Patron existingByContact = patronMapper.selectByContact(patron.getContact().trim());
            if (existingByContact != null && !existingByContact.getId().equals(patron.getId())) {
                throw new IllegalArgumentException("この連絡先は既に他の利用者に登録されています");
            }
        }
        
        // 更新日時を記録 (Requirements 11.1, 11.3)
        patron.setUpdatedAt(LocalDateTime.now());
        
        // 作成日時と状態は変更しない
        patron.setCreatedAt(existingPatron.getCreatedAt());
        patron.setStatus(existingPatron.getStatus());
        
        // 無効化情報は変更しない
        patron.setDeactivatedAt(existingPatron.getDeactivatedAt());
        patron.setDeactivationReason(existingPatron.getDeactivationReason());
        
        patronMapper.update(patron);
        return patron;
    }
    
    /**
     * 利用者を無効化する
     * Requirements: 12.1, 12.2, 12.3
     * 
     * @param id 無効化する利用者のID
     * @param reason 無効化理由
     * @throws IllegalArgumentException 貸出中の書籍がある利用者を無効化しようとした場合
     */
    public void deactivatePatron(UUID id, String reason) {
        if (id == null) {
            throw new IllegalArgumentException("利用者IDは必須です");
        }
        
        Patron patron = patronMapper.selectById(id);
        if (patron == null) {
            throw new IllegalArgumentException("指定された利用者が見つかりません");
        }
        
        // 貸出中の書籍がある利用者は無効化できない (Requirements 12.2)
        long activeLoansCount = loanMapper.countByPatronIdAndStatus(id, LoanStatus.ACTIVE);
        if (activeLoansCount > 0) {
            throw new IllegalArgumentException("貸出中の書籍がある利用者は無効化できません");
        }
        
        // 無効化処理 (Requirements 12.1, 12.3)
        patron.setStatus(PatronStatus.INACTIVE);
        patron.setDeactivatedAt(LocalDateTime.now());
        patron.setDeactivationReason(reason != null ? reason : "");
        patron.setUpdatedAt(LocalDateTime.now());
        
        patronMapper.update(patron);
    }
    
    /**
     * 利用者のバリデーションを行う
     * 
     * @param patron バリデーション対象の利用者
     * @throws IllegalArgumentException バリデーションエラーの場合
     */
    private void validatePatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("利用者情報は必須です");
        }
        
        Set<ConstraintViolation<Patron>> violations = validator.validate(patron);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<Patron> violation : violations) {
                sb.append(violation.getMessage()).append("; ");
            }
            throw new IllegalArgumentException(sb.toString());
        }
        
        // 追加のバリデーション
        if (patron.getName() == null || patron.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("氏名は必須です");
        }
        
        if (patron.getContact() == null || patron.getContact().trim().isEmpty()) {
            throw new IllegalArgumentException("連絡先は必須です");
        }
    }
}