package com.library.management.controller;

import com.library.management.model.Loan;
import com.library.management.model.Patron;
import com.library.management.model.PatronStatus;
import com.library.management.service.LoanService;
import com.library.management.service.PatronService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

/**
 * 利用者管理のコントローラー
 * Requirements: 9.1, 9.2, 10.1, 10.2, 10.3, 11.1, 11.2, 12.1, 12.2, 13.1
 */
@Controller
@RequestMapping("/patrons")
public class PatronController {
    
    private final PatronService patronService;
    private final LoanService loanService;
    
    @Autowired
    public PatronController(PatronService patronService, LoanService loanService) {
        this.patronService = patronService;
        this.loanService = loanService;
    }
    
    /**
     * GET /patrons - 利用者一覧・検索画面
     * Requirements: 10.1, 10.2, 10.3
     * 
     * @param searchType 検索タイプ（name, contact）
     * @param searchQuery 検索クエリ
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping
    public String listPatrons(
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String searchQuery,
            Model model) {
        
        try {
            List<Patron> patrons;
            
            // 検索処理
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                String query = searchQuery.trim();
                
                switch (searchType != null ? searchType : "") {
                    case "name":
                        patrons = patronService.findByName(query);
                        model.addAttribute("searchType", "name");
                        break;
                    case "contact":
                        Patron patron = patronService.findByContact(query);
                        patrons = patron != null ? List.of(patron) : List.of();
                        model.addAttribute("searchType", "contact");
                        break;
                    default:
                        // デフォルトは氏名検索
                        patrons = patronService.findByName(query);
                        model.addAttribute("searchType", "name");
                        break;
                }
                
                model.addAttribute("searchQuery", query);
            } else {
                // 検索クエリがない場合は全件取得
                patrons = patronService.findAll();
            }
            
            model.addAttribute("patrons", patrons);
            return "patrons/list";
            
        } catch (Exception e) {
            model.addAttribute("errorMessage", "利用者の検索中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("patrons", List.of());
            return "patrons/list";
        }
    }
    
    /**
     * GET /patrons/new - 利用者登録画面
     * Requirements: 9.1
     * 
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/new")
    public String newPatronForm(Model model) {
        model.addAttribute("patron", new Patron());
        model.addAttribute("isEdit", false);
        return "patrons/form";
    }
    
    /**
     * POST /patrons - 利用者登録処理
     * Requirements: 9.1, 9.2
     * 
     * @param patron 登録する利用者
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping
    public String createPatron(
            @Valid @ModelAttribute Patron patron,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        // バリデーションエラーチェック
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "patrons/form";
        }
        
        try {
            Patron registeredPatron = patronService.registerPatron(patron);
            redirectAttributes.addFlashAttribute("successMessage", 
                "利用者を登録しました: " + registeredPatron.getName());
            return "redirect:/patrons/" + registeredPatron.getId();
            
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.patron", e.getMessage());
            model.addAttribute("isEdit", false);
            return "patrons/form";
        } catch (Exception e) {
            bindingResult.reject("error.patron", "利用者の登録中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("isEdit", false);
            return "patrons/form";
        }
    }
    
    /**
     * GET /patrons/{id} - 利用者詳細画面
     * Requirements: 10.1
     * 
     * @param id 利用者ID
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/{id}")
    public String showPatron(@PathVariable String id, Model model) {
        try {
            UUID patronId = UUID.fromString(id);
            Patron patron = patronService.findById(patronId);
            
            if (patron == null) {
                model.addAttribute("errorMessage", "指定された利用者が見つかりません");
                return "error/404";
            }
            
            model.addAttribute("patron", patron);
            return "patrons/detail";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効な利用者IDです");
            return "error/404";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "利用者の取得中にエラーが発生しました: " + e.getMessage());
            return "error/500";
        }
    }
    
    /**
     * GET /patrons/{id}/edit - 利用者編集画面
     * Requirements: 11.1
     * 
     * @param id 利用者ID
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/{id}/edit")
    public String editPatronForm(@PathVariable String id, Model model) {
        try {
            UUID patronId = UUID.fromString(id);
            Patron patron = patronService.findById(patronId);
            
            if (patron == null) {
                model.addAttribute("errorMessage", "指定された利用者が見つかりません");
                return "error/404";
            }
            
            // 無効化済みの利用者は編集不可
            if (patron.getStatus() == PatronStatus.INACTIVE) {
                model.addAttribute("errorMessage", "無効化済みの利用者は編集できません");
                return "error/400";
            }
            
            model.addAttribute("patron", patron);
            model.addAttribute("isEdit", true);
            return "patrons/form";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効な利用者IDです");
            return "error/404";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "利用者の取得中にエラーが発生しました: " + e.getMessage());
            return "error/500";
        }
    }
    
    /**
     * POST /patrons/{id} - 利用者更新処理
     * Requirements: 11.1, 11.2
     * 
     * @param id 利用者ID
     * @param patron 更新する利用者
     * @param bindingResult バリデーション結果
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping("/{id}")
    public String updatePatron(
            @PathVariable String id,
            @Valid @ModelAttribute Patron patron,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        // バリデーションエラーチェック
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "patrons/form";
        }
        
        try {
            UUID patronId = UUID.fromString(id);
            patron.setId(patronId);
            
            Patron updatedPatron = patronService.updatePatron(patron);
            redirectAttributes.addFlashAttribute("successMessage", 
                "利用者を更新しました: " + updatedPatron.getName());
            return "redirect:/patrons/" + updatedPatron.getId();
            
        } catch (IllegalArgumentException e) {
            bindingResult.reject("error.patron", e.getMessage());
            model.addAttribute("isEdit", true);
            return "patrons/form";
        } catch (Exception e) {
            bindingResult.reject("error.patron", "利用者の更新中にエラーが発生しました: " + e.getMessage());
            model.addAttribute("isEdit", true);
            return "patrons/form";
        }
    }
    
    /**
     * POST /patrons/{id}/deactivate - 利用者無効化処理
     * Requirements: 12.1, 12.2
     * 
     * @param id 利用者ID
     * @param reason 無効化理由
     * @param redirectAttributes リダイレクト属性
     * @return リダイレクト先
     */
    @PostMapping("/{id}/deactivate")
    public String deactivatePatron(
            @PathVariable String id,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes) {
        
        try {
            UUID patronId = UUID.fromString(id);
            patronService.deactivatePatron(patronId, reason);
            
            redirectAttributes.addFlashAttribute("successMessage", "利用者を無効化しました");
            return "redirect:/patrons";
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/patrons/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "利用者の無効化中にエラーが発生しました: " + e.getMessage());
            return "redirect:/patrons/" + id;
        }
    }
    
    /**
     * GET /patrons/{id}/loans - 利用者貸出状況画面
     * Requirements: 13.1
     * 
     * @param id 利用者ID
     * @param model モデル
     * @return ビュー名
     */
    @GetMapping("/{id}/loans")
    public String showPatronLoans(@PathVariable String id, Model model) {
        try {
            UUID patronId = UUID.fromString(id);
            Patron patron = patronService.findById(patronId);
            
            if (patron == null) {
                model.addAttribute("errorMessage", "指定された利用者が見つかりません");
                return "error/404";
            }
            
            // 利用者の貸出状況を取得
            List<Loan> loans = loanService.getPatronLoans(patronId);
            
            model.addAttribute("patron", patron);
            model.addAttribute("loans", loans);
            return "patrons/loans";
            
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "無効な利用者IDです");
            return "error/404";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "貸出状況の取得中にエラーが発生しました: " + e.getMessage());
            return "error/500";
        }
    }
}
