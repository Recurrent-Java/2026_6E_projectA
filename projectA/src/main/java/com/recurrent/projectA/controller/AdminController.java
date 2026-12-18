package com.recurrent.projectA.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.MemberListDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.dto.OrderStatusDto;
import com.recurrent.projectA.dto.ProductFormDto;
import com.recurrent.projectA.dto.ProductListDto;
import com.recurrent.projectA.service.AdminService;
import com.recurrent.projectA.service.OrderService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, OrderService orderService) {
        this.adminService = adminService;
        this.orderService = orderService;
    }

    // ログイン画面
    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    // 管理者ホーム画面
    @GetMapping("/home")
    public String home() {
        return "admin/home";
    }

    // 会員一覧画面
    @GetMapping("/memberList")
    public String memberList(Model model) {

        model.addAttribute(
                "memberList",
                adminService.getMemberList()
        );

        return "admin/memberList";
    }

    // 会員詳細画面
    @GetMapping("/memberDetail/{id}")
    public String memberDetail(
            @PathVariable("id") Integer id,
            Model model) {

        MemberListDto member = adminService.getMemberById(id);

        if (member == null) {
            return "redirect:/admin/memberList";
        }

        model.addAttribute("member", member);

        return "admin/memberDetail";
    }

    // 会員削除完了画面
    @GetMapping("/memberDeleteComplete")
    public String memberDeleteComplete() {
        return "admin/memberDeleteComplete";
    }

    // 商品一覧画面
    @GetMapping("/productList")
    public String productList(Model model) {

        model.addAttribute(
                "productList",
                adminService.getProductList()
        );

        return "admin/productList";
    }

    // 商品追加画面
    @GetMapping("/productAdd")
    public String productAdd(Model model) {

        model.addAttribute(
                "productFormDto",
                new ProductFormDto()
        );
        model.addAttribute("ingredientCategoryList", adminService.getIngredientCategoryList());
        model.addAttribute("allergenList", adminService.getAllergenList());
        return "admin/productAdd";
    }

    // 商品追加処理
    @PostMapping("/productAdd")
    public String productAdd(
            @ModelAttribute ProductFormDto productFormDto,
            BindingResult bindingResult,
            Model model) {

        model.addAttribute("ingredientCategoryList",
                adminService.getIngredientCategoryList());

        model.addAttribute("allergenList",
                adminService.getAllergenList());

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "入力内容を確認してください");
            return "admin/productAdd";
        }

        String error = adminService.registerProduct(productFormDto);

        if (error != null) {
            model.addAttribute("error", error);
            return "admin/productAdd";
        }

        return "redirect:/admin/productList";
    }

    // 商品編集画面
    @GetMapping("/productEdit/{category}/{id}")
    public String productEdit(
            @PathVariable("category") Integer category,
            @PathVariable("id") Integer id,
            Model model) {
    	model.addAttribute("allergenList", adminService.getAllergenList());
        ProductListDto product = adminService.getProductById(category, id);

        if (product == null) {
            return "redirect:/admin/productList";
        }

        ProductFormDto productFormDto = new ProductFormDto();

        productFormDto.setProductId(product.getProductId());
        productFormDto.setCategory(product.getCategory());
        productFormDto.setName(product.getName());
        productFormDto.setCalories(product.getCalories());
        productFormDto.setStock(product.getStock());
        productFormDto.setAllergy(product.getAllergy());
        productFormDto.setComment(product.getComment());
        productFormDto.setImageFileName(product.getImage());

        model.addAttribute("productFormDto", productFormDto);
        model.addAttribute("allergenList", adminService.getAllergenList());

        return "admin/productEdit";
    }

    // 商品編集処理
    @PostMapping("/productEdit")
    public String productEdit(
            @ModelAttribute ProductFormDto productFormDto,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "入力内容を確認してください");
            return "admin/productEdit";
        }

        if (productFormDto.getProductId() == null
                || productFormDto.getProductId() <= 0) {

            model.addAttribute("error", "商品IDが正しくありません");
            return "admin/productEdit";
        }

        String error = adminService.validateProduct(productFormDto);

        if (error != null) {
            model.addAttribute("error", error);
            return "admin/productEdit";
        }

        String updateError = adminService.updateProduct(productFormDto);

        if (updateError != null) {
            model.addAttribute("error", updateError);
            return "admin/productEdit";
        }

        return "redirect:/admin/productList";
    }

    // 管理者登録画面
    @GetMapping("/register")
    public String register(Model model) {

        model.addAttribute(
                "adminRegisterDto",
                new AdminRegisterDto()
        );

        return "admin/adminRegister";
    }

    // 管理者登録処理
    @PostMapping("/register")
    public String register(
            @ModelAttribute AdminRegisterDto adminRegisterDto,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "入力内容を確認してください");
            return "admin/adminRegister";
        }

        String error = adminService.registerAdmin(adminRegisterDto);

        if (error != null) {
            model.addAttribute("error", error);
            return "admin/adminRegister";
        }

        return "redirect:/admin/registerComplete";
    }

    // 管理者登録完了画面
    @GetMapping("/registerComplete")
    public String registerComplete() {
        return "admin/adminRegisterComplete";
    }

    // 注文一覧画面
    @GetMapping("/orderList")
    public String orderList(Model model) {

        model.addAttribute(
                "orderList",
                orderService.findAll()
        );

        return "admin/orderList";
    }

    // 注文詳細画面
    @GetMapping("/orderDetail/{id}")
    public String orderDetail(
            @PathVariable("id") Integer id,
            Model model) {

        OrderDto order = orderService.findByOrderId(id);

        if (order == null) {
            return "redirect:/admin/orderList";
        }

        OrderStatusDto orderStatusDto = new OrderStatusDto();

        orderStatusDto.setOrderId(order.getOrderId());
        orderStatusDto.setStatus(order.getOrderStatusId());

        model.addAttribute("order", order);
        model.addAttribute("orderStatusDto", orderStatusDto);

        return "admin/orderDetail";
    }

    // 注文ステータス更新処理
    @PostMapping("/orderDetail")
    public String orderDetail(
            @ModelAttribute OrderStatusDto orderStatusDto,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "入力内容を確認してください");
            return "admin/orderDetail";
        }

        String error = adminService.validateOrderStatus(orderStatusDto);

        if (error != null) {
            model.addAttribute("error", error);
            return "admin/orderDetail";
        }

        model.addAttribute(
                "message",
                "入力チェックが完了しました（未更新）"
        );

        return "admin/orderDetail";
    }

    // 商品削除処理
    @PostMapping("/productDelete")
    public String productDelete(
            @RequestParam(name = "productId", required = false)
            Integer productId,
            Model model) {

        model.addAttribute(
                "productList",
                adminService.getProductList()
        );

        if (productId == null || productId <= 0) {
            model.addAttribute("error", "商品IDが正しくありません");
            return "admin/productList";
        }

        model.addAttribute(
                "message",
                "削除対象の確認が完了しました（未削除）"
        );

        return "admin/productList";
    }

    // 会員削除処理
    @PostMapping("/memberDelete")
    public String memberDelete(
            @RequestParam(name = "memberId", required = false)
            Integer memberId,
            Model model) {

        if (memberId == null || memberId <= 0) {
            return "redirect:/admin/memberList";
        }

        MemberListDto member = adminService.getMemberById(memberId);

        if (member == null) {
            return "redirect:/admin/memberList";
        }

        model.addAttribute("member", member);

        model.addAttribute(
                "message",
                "削除対象の確認が完了しました（未削除）"
        );

        return "admin/memberDetail";
    }
}