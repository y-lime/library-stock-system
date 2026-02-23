package com.library.management.mapper;

import com.library.management.model.Book;
import com.library.management.model.BookStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 蔵書データアクセス用Mapperインターフェース
 */
@Mapper
public interface BookMapper {
    
    /**
     * 蔵書を挿入する
     * @param book 挿入する蔵書
     */
    void insert(Book book);
    
    /**
     * IDで蔵書を検索する
     * @param id 蔵書ID
     * @return 蔵書、見つからない場合はnull
     */
    Book selectById(UUID id);
    
    /**
     * 全ての蔵書を取得する
     * @return 蔵書リスト
     */
    List<Book> selectAll();
    
    /**
     * 蔵書を更新する
     * @param book 更新する蔵書
     */
    void update(Book book);
    
    /**
     * 蔵書を削除する
     * @param id 削除する蔵書のID
     */
    void delete(UUID id);
    
    /**
     * ISBNで蔵書を検索する
     * @param isbn ISBN
     * @return 該当する蔵書リスト
     */
    List<Book> selectByIsbn(String isbn);
    
    /**
     * タイトルで部分一致検索する
     * @param title タイトル（部分一致）
     * @return 該当する蔵書リスト
     */
    List<Book> selectByTitleLike(String title);
    
    /**
     * 著者で部分一致検索する
     * @param author 著者（部分一致）
     * @return 該当する蔵書リスト
     */
    List<Book> selectByAuthorLike(String author);
    
    /**
     * 状態で蔵書を検索する
     * @param status 蔵書の状態
     * @return 該当する蔵書リスト
     */
    List<Book> selectByStatus(BookStatus status);
    
    /**
     * 指定した状態以外の蔵書を検索する
     * @param status 除外する蔵書の状態
     * @return 該当する蔵書リスト
     */
    List<Book> selectByStatusNot(BookStatus status);
    
    /**
     * ISBNごとの在庫集計を取得する
     * @param isbn ISBN
     * @return 在庫集計情報（total_count, available_count, loaned_count, decommissioned_count）
     */
    Map<String, Object> selectInventorySummaryByIsbn(String isbn);
    
    /**
     * 状態別の蔵書数を取得する
     * @param status 蔵書の状態
     * @return 該当する蔵書数
     */
    long countByStatus(BookStatus status);
}