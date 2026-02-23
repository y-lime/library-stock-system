package com.library.management.mapper;

import com.library.management.model.SystemConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * システム設定データアクセス用Mapperインターフェース
 */
@Mapper
public interface ConfigMapper {
    
    /**
     * システム設定を取得する（ID=1のレコード）
     * @return システム設定、見つからない場合はnull
     */
    SystemConfig selectConfig();
    
    /**
     * システム設定を更新する
     * @param config 更新するシステム設定
     */
    void update(SystemConfig config);
    /**
     * システム設定を挿入する
     * @param config 挿入するシステム設定
     */
    void insert(SystemConfig config);
}