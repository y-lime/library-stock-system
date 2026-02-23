package com.library.management.mapper;

import com.library.management.model.SystemConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ConfigMapperのユニットテスト
 */
@MybatisTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(locations = "classpath:application-test.properties")
class ConfigMapperTest {

    @Autowired
    private ConfigMapper configMapper;

    @BeforeEach
    @Sql(statements = {
        "DELETE FROM system_config",
        "INSERT INTO system_config (id, max_loan_limit, loan_period_days, updated_at, updated_by) VALUES (1, 5, 14, CURRENT_TIMESTAMP, 'system')"
    })
    void setUp() {
        // テストデータは@Sqlアノテーションで設定
    }

    @Test
    void testSelectConfig() {
        // When
        SystemConfig config = configMapper.selectConfig();

        // Then
        assertThat(config).isNotNull();
        assertThat(config.getId()).isEqualTo(1L);
        assertThat(config.getMaxLoanLimit()).isEqualTo(5);
        assertThat(config.getLoanPeriodDays()).isEqualTo(14);
        assertThat(config.getUpdatedBy()).isEqualTo("system");
        assertThat(config.getUpdatedAt()).isNotNull();
    }

    @Test
    void testUpdate() {
        // Given
        SystemConfig config = configMapper.selectConfig();
        assertThat(config).isNotNull();

        config.setMaxLoanLimit(10);
        config.setLoanPeriodDays(21);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("admin");

        // When
        configMapper.update(config);
        SystemConfig updated = configMapper.selectConfig();

        // Then
        assertThat(updated).isNotNull();
        assertThat(updated.getMaxLoanLimit()).isEqualTo(10);
        assertThat(updated.getLoanPeriodDays()).isEqualTo(21);
        assertThat(updated.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void testUpdatePartialFields() {
        // Given
        SystemConfig config = configMapper.selectConfig();
        assertThat(config).isNotNull();

        // 最大貸出数のみ変更
        config.setMaxLoanLimit(3);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("librarian");

        // When
        configMapper.update(config);
        SystemConfig updated = configMapper.selectConfig();

        // Then
        assertThat(updated.getMaxLoanLimit()).isEqualTo(3);
        assertThat(updated.getLoanPeriodDays()).isEqualTo(14); // 変更されていない
        assertThat(updated.getUpdatedBy()).isEqualTo("librarian");
    }

    @Test
    void testUpdateBoundaryValues() {
        // Given
        SystemConfig config = configMapper.selectConfig();
        assertThat(config).isNotNull();

        // 境界値でテスト
        config.setMaxLoanLimit(1); // 最小値
        config.setLoanPeriodDays(365); // 最大値
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("test");

        // When
        configMapper.update(config);
        SystemConfig updated = configMapper.selectConfig();

        // Then
        assertThat(updated.getMaxLoanLimit()).isEqualTo(1);
        assertThat(updated.getLoanPeriodDays()).isEqualTo(365);
    }

    @Test
    @Sql(statements = "DELETE FROM system_config")
    void testSelectConfigWhenNoData() {
        // When
        SystemConfig config = configMapper.selectConfig();

        // Then
        assertThat(config).isNull();
    }

    @Test
    void testMultipleUpdates() {
        // Given
        SystemConfig config = configMapper.selectConfig();
        assertThat(config).isNotNull();

        // 最初の更新
        config.setMaxLoanLimit(7);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("admin1");
        configMapper.update(config);

        // 2回目の更新
        config.setLoanPeriodDays(30);
        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("admin2");

        // When
        configMapper.update(config);
        SystemConfig updated = configMapper.selectConfig();

        // Then
        assertThat(updated.getMaxLoanLimit()).isEqualTo(7);
        assertThat(updated.getLoanPeriodDays()).isEqualTo(30);
        assertThat(updated.getUpdatedBy()).isEqualTo("admin2");
    }
}