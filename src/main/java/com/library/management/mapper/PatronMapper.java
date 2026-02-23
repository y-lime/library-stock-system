package com.library.management.mapper;

import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

/**
 * 利用者データアクセス用Mapperインターフェース
 */
@Mapper
public interface PatronMapper {
    
    /**
     * 利用者を挿入する
     * @param patron 挿入する利用者
     */
    void insert(Patron patron);
    
    /**
     * IDで利用者を検索する
     * @param id 利用者ID
     * @return 利用者、見つからない場合はnull
     */
    Patron selectById(UUID id);
    
    /**
     * 全ての利用者を取得する
     * @return 利用者リスト
     */
    List<Patron> selectAll();
    
    /**
     * 利用者を更新する
     * @param patron 更新する利用者
     */
    void update(Patron patron);
    
    /**
     * 氏名で部分一致検索する
     * @param name 氏名（部分一致）
     * @return 該当する利用者リスト
     */
    List<Patron> selectByNameLike(String name);
    
    /**
     * 連絡先で利用者を検索する
     * @param contact 連絡先
     * @return 該当する利用者、見つからない場合はnull
     */
    Patron selectByContact(String contact);
    
    /**
     * 状態で利用者を検索する
     * @param status 利用者の状態
     * @return 該当する利用者リスト
     */
    List<Patron> selectByStatus(PatronStatus status);
    
    /**
     * 状態別の利用者数を取得する
     * @param status 利用者の状態
     * @return 該当する利用者数
     */
    long countByStatus(PatronStatus status);
}