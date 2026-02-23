package com.library.management.controller;

import com.library.management.model.SystemConfig;
import com.library.management.service.ConfigService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * システム設定のコントローラー
 * Requirements: 15.1, 15.2, 15.3, 15.4
 */
@Controller
@RequestMapping("/config")
public class ConfigController {
    
    private final ConfigService configService;
    
    @Autowired
    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }
    
    /**
     * GET /config - システム設定画面
     * Requirements: 15.1, 15.3
     * 
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping
    public String showConfigForm(Model model) {
        try {
            SystemConfig config = configService.getConfig();
            model.addAttribute("config", config);
            return "config/form";
            
        } catch (Exception e) {
            model.addAttribute("errorMessage", "システム設定の取得中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("config", new SystemConfig());
            return "config/form";
        }
    }
    
    /**
     * POST /config - システム設定更新処理
     * Requirements: 15.1, 15.2, 15.3, 15.4
     * 
     * @param config 更新するシステム設定
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping
    public String updateConfig(
            @Valid @ModelAttribute SystemConfig config,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        // バリデーションエラーチェック
        if (bindingResult.hasErrors()) {
            return "config/form";
        }
        
        try {
            // 更新者は現在のところ固定値（将来的には認証情報から取得）
            String updatedBy = "librarian";
            
            SystemConfig updatedConfig = configService.updateConfig(config, updatedBy);
            redirectAttributes.addFlashAttribute("successMessage", 
                "システム設定を更新しました");
            return "redirect:/config";
            
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.config", e.getMessage());
            return "config/form";
        } catch (Exception e) {
            bindingResult.reject("error.config", 
                "システム設定の更新中にエラーが発生しました: " + e.getMessage());
            return "config/form";
        }
    }
}
