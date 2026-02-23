package com.library.management.controller;

import com.library.management.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

/**
 * 統計情報のコントローラー
 * Requirements: 14.1, 14.2, 14.3, 14.4
 */
@Controller
@RequestMapping("/statistics")
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @Autowired
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }
    
    /**
     * GET /statistics - 統計ダッシュボード画面
     * Requirements: 14.1, 14.2, 14.3, 14.4
     * 
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping
    public String showStatistics(Model model) {
        try {
            // 全体統計を取得
            Map<String, Object> allStatistics = statisticsService.getAllStatistics();
            
            // 各統計をモデルに追加
            model.addAttribute("bookStatistics", allStatistics.get("bookStatistics"));
            model.addAttribute("patronStatistics", allStatistics.get("patronStatistics"));
            model.addAttribute("loanStatistics", allStatistics.get("loanStatistics"));
            model.addAttribute("overdueStatistics", allStatistics.get("overdueStatistics"));
            model.addAttribute("generatedAt", allStatistics.get("generatedAt"));
            
            // エラーがある場合は表示
            if (allStatistics.containsKey("error")) {
                model.addAttribute("errorMessage", allStatistics.get("error"));
            }
            
            return "statistics/dashboard";
            
        } catch (Exception e) {
            model.addAttribute("errorMessage", "統計情報の取得中にエラーが発生しました: " + e.getMessage());
            
            // エラー時は空の統計を表示
            model.addAttribute("bookStatistics", Map.of());
            model.addAttribute("patronStatistics", Map.of());
            model.addAttribute("loanStatistics", Map.of());
            model.addAttribute("overdueStatistics", Map.of());
            
            return "statistics/dashboard";
        }
    }
}
