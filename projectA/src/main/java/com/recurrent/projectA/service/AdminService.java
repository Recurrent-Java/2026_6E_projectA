package com.recurrent.projectA.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.MemberListDto;
import com.recurrent.projectA.dto.OrderListDto;
import com.recurrent.projectA.dto.OrderStatusDto;
import com.recurrent.projectA.dto.ProductFormDto;
import com.recurrent.projectA.dto.ProductListDto;
import com.recurrent.projectA.entity.Administrator;
import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.IngredientAllergen;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.entity.SoupAllergen;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.entity.UserAllergen;
import com.recurrent.projectA.repository.AdministratorRepository;
import com.recurrent.projectA.repository.AllergenMasterRepository;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;
import com.recurrent.projectA.repository.UserRepository;


@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AllergenMasterRepository allergenMasterRepository;
    private final UserAllergenRepository userAllergenRepository;
    private final AdministratorRepository administratorRepository;
    private final PasswordEncoder passwordEncoder;
    private final IngredientRepository ingredientRepository;
    private final IngredientAllergenRepository ingredientAllergenRepository;
    private final SoupRepository soupRepository;
    private final SoupAllergenRepository soupAllergenRepository;

    public AdminService(
            UserRepository userRepository,
            AllergenMasterRepository allergenMasterRepository,
            UserAllergenRepository userAllergenRepository,
            AdministratorRepository administratorRepository,
            PasswordEncoder passwordEncoder,
            IngredientRepository ingredientRepository,
            IngredientAllergenRepository ingredientAllergenRepository,
            SoupRepository soupRepository,
            SoupAllergenRepository soupAllergenRepository) {

        this.userRepository = userRepository;
        this.allergenMasterRepository = allergenMasterRepository;
        this.userAllergenRepository = userAllergenRepository;
        this.administratorRepository = administratorRepository;
        this.passwordEncoder = passwordEncoder;
        this.ingredientRepository = ingredientRepository;
        this.ingredientAllergenRepository = ingredientAllergenRepository;
        this.soupRepository = soupRepository;
        this.soupAllergenRepository = soupAllergenRepository;
    }
    // 商品情報の入力チェック
    public String validateProduct(ProductFormDto productFormDto) {

        if (productFormDto.getCategory() == null
                || productFormDto.getCategory() < 1
                || productFormDto.getCategory() > 3) {
            return "カテゴリを正しく選択してください";
        }

        if (productFormDto.getName() == null
                || productFormDto.getName().isBlank()) {
            return "商品名を入力してください";
        }
        if (productFormDto.getCategory() != 1) {
            if (productFormDto.getPrice() == null || productFormDto.getPrice() < 0) {
                return "単価を正しく入力してください";
            }
        }

        if (productFormDto.getStock() == null
                || productFormDto.getStock() < 0) {
            return "在庫数を正しく入力してください";
        }
        String imageFileName = productFormDto.getImageFileName();

        if (imageFileName == null || imageFileName.isBlank()) {
            return "画像ファイル名を入力してください";
        }

        if (!imageFileName.matches("(?i)^[a-z0-9_-]+\\.(png|jpg|jpeg|webp)$")) {
            return "画像ファイル名を正しく入力してください";
        }

        if (!new org.springframework.core.io.ClassPathResource(
                "static/images/" + imageFileName).exists()) {
            return "指定された画像ファイルが存在しません";
        }
        
        return null;
    }
    

    // 管理者情報の入力チェック
    public String validateAdmin(AdminRegisterDto adminRegisterDto) {

        if (adminRegisterDto.getName() == null
                || adminRegisterDto.getName().isBlank()) {
            return "氏名を入力してください";
        }

        if (adminRegisterDto.getName().length() > 50) {
            return "氏名は50文字以内で入力してください";
        }

        if (adminRegisterDto.getEmail() == null
                || !adminRegisterDto.getEmail()
                        .matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "メールアドレスを正しく入力してください";
        }

        if (adminRegisterDto.getEmail().length() > 255) {
            return "メールアドレスは255文字以内で入力してください";
        }

        if (adminRegisterDto.getPassword() == null
                || adminRegisterDto.getPassword().isBlank()) {
            return "パスワードを入力してください";
        }

        if (adminRegisterDto.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            return "パスワードは72バイト以内で入力してください";
        }

        if (!adminRegisterDto.getPassword()
                .equals(adminRegisterDto.getConfirmPassword())) {
            return "パスワードが一致しません";
        }

        return null;
        
        
    }

    // 管理者の登録
    public String registerAdmin(AdminRegisterDto dto) {

        String error = validateAdmin(dto);

        if (error != null) {
            return error;
        }

        // メールアドレスの重複チェック
        if (administratorRepository.existsByEmail(dto.getEmail())
                || userRepository.existsByEmail(dto.getEmail())) {

            return "このメールアドレスは既に登録されています";
        }

        Administrator admin = new Administrator();

        admin.setAdministratorName(dto.getName());
        admin.setEmail(dto.getEmail());

        // パスワードのハッシュ化
        admin.setPassword(
                passwordEncoder.encode(dto.getPassword()));

        // データベースに保存
        administratorRepository.save(admin);

        return null;
    }

    // 配送ステータスの入力チェック
    public String validateOrderStatus(OrderStatusDto orderStatusDto) {

        if (orderStatusDto.getOrderId() == null
                || orderStatusDto.getOrderId() <= 0) {
            return "注文IDが正しくありません";
        }

        if (orderStatusDto.getStatus() == null
                || orderStatusDto.getStatus() < 1
                || orderStatusDto.getStatus() > 4) {
            return "配送ステータスを正しく選択してください";
        }

        return null;
    }

    // 商品一覧の取得
 // 商品一覧の取得
    public List<ProductListDto> getProductList() {

        List<ProductListDto> productList = new ArrayList<>();

        // スープの取得
        for (Soup soup : soupRepository.findAll()) {

            ProductListDto product = new ProductListDto();

            product.setProductId(soup.getSoupId());
            product.setCategory(1);
            product.setName(soup.getSoupName());
            product.setStock(soup.getStockQuantity());
            product.setPrice(null);
            product.setImage(soup.getImageFileName());
            product.setComment(soup.getComment());

            List<String> allergyList = new ArrayList<>();

            for (SoupAllergen allergen :
                    soupAllergenRepository.findBySoup_SoupId(
                            soup.getSoupId())) {

                allergyList.add(
                        allergen.getAllergen().getAllergenName());
            }

            product.setAllergy(allergyList);

            productList.add(product);
        }

        // 食材の取得
        for (Ingredient ingredient : ingredientRepository.findAll()) {

            ProductListDto product = new ProductListDto();

            product.setProductId(ingredient.getIngredientId());
            product.setName(ingredient.getIngredientName());
            product.setStock(ingredient.getStockQuantity());
            product.setPrice(ingredient.getUnitPrice());
            product.setImage(ingredient.getImageFileName());
            product.setComment(ingredient.getComment());

            // 麺とトッピングの分類
            if ("麺類".equals(ingredient.getIngredientCategory()
                    .getIngredientCategoryName())) {

                product.setCategory(2);

            } else {

                product.setCategory(3);
            }

            // アレルギー情報の取得
            List<String> allergyList = new ArrayList<>();

            for (IngredientAllergen allergen :
                    ingredientAllergenRepository
                            .findByIngredient_IngredientId(
                                    ingredient.getIngredientId())) {

                allergyList.add(
                        allergen.getAllergen().getAllergenName());
            }

            product.setAllergy(allergyList);

            productList.add(product);
        }

        return productList;
    }

 // カテゴリと商品IDから商品情報を取得
    public ProductListDto getProductById(Integer category, Integer id) {

        for (ProductListDto product : getProductList()) {

            if (product.getCategory().equals(category)
                    && product.getProductId().equals(id)) {

                return product;
            }
        }

        return null;
    }
    
    
 // 商品情報の更新
 // 商品情報の更新
    @Transactional
    public String updateProduct(ProductFormDto dto) {

        // 選択されたアレルゲンを取得
        var allergens = allergenMasterRepository.findAll()
                .stream()
                .filter(a -> dto.getAllergy() != null
                        && dto.getAllergy().contains(a.getAllergenName()))
                .toList();

        if (dto.getAllergy() != null
                && allergens.size() != dto.getAllergy().size()) {
            return "アレルゲンが正しくありません";
        }

        if (dto.getCategory() == 1) {

            Soup soup = soupRepository
                    .findById(dto.getProductId()).orElse(null);

            if (soup == null) {
                return "商品が見つかりません";
            }
            soup.setSoupName(dto.getName());
            soup.setStockQuantity(dto.getStock());
            soup.setComment(dto.getComment());
            soup.setImageFileName(dto.getImageFileName()); // 追加

            soupRepository.save(soup);
            // 既存のアレルゲンを削除
            soupAllergenRepository.deleteBySoup_SoupId(soup.getSoupId());
            soupAllergenRepository.flush();

            // 選択されたアレルゲンを登録
            for (var allergen : allergens) {

                SoupAllergen soupAllergen = new SoupAllergen();

                soupAllergen.setSoup(soup);
                soupAllergen.setAllergen(allergen);

                soupAllergenRepository.save(soupAllergen);
            }

        } else if (dto.getCategory() == 2 || dto.getCategory() == 3) {

            Ingredient ingredient = ingredientRepository
                    .findById(dto.getProductId()).orElse(null);

            if (ingredient == null) {
                return "商品が見つかりません";
            }

            int category = "麺類".equals(
                    ingredient.getIngredientCategory()
                            .getIngredientCategoryName()
            ) ? 2 : 3;

            if (!dto.getCategory().equals(category)) {
                return "カテゴリが正しくありません";
            }

            ingredient.setIngredientName(dto.getName());
            ingredient.setUnitPrice(dto.getPrice());
            ingredient.setStockQuantity(dto.getStock());
            ingredient.setComment(dto.getComment());
            ingredient.setImageFileName(dto.getImageFileName()); // 追加

            ingredientRepository.save(ingredient);
            // 既存のアレルゲンを削除
            ingredientAllergenRepository
                    .deleteByIngredient_IngredientId(ingredient.getIngredientId());

            ingredientAllergenRepository.flush();

            // 選択されたアレルゲンを登録
            for (var allergen : allergens) {

                IngredientAllergen ingredientAllergen = new IngredientAllergen();

                ingredientAllergen.setIngredient(ingredient);
                ingredientAllergen.setAllergen(allergen);

                ingredientAllergenRepository.save(ingredientAllergen);
            }

        } else {
            return "カテゴリが正しくありません";
        }

        return null;
    }
 // アレルゲンマスタから全アレルゲン名を取得
    public List<String> getAllergenList() {

        List<String> allergenList = new ArrayList<>();

        allergenMasterRepository.findAll().forEach(allergen -> {
            allergenList.add(allergen.getAllergenName());
        });

        return allergenList;
    }

    // 会員一覧の取得
    public List<MemberListDto> getMemberList() {

        List<User> users = userRepository.findAll();

        List<MemberListDto> memberList = new ArrayList<>();

        for (User user : users) {

            MemberListDto member = new MemberListDto();

            member.setMemberId(user.getUserId());
            member.setName(user.getUserName());
            member.setEmail(user.getEmail());
            member.setPhone(user.getPhone());

            member.setAddress(
                    user.getPrefecture()
                            + user.getCity()
                            + user.getAddressLine());

            member.setRegisteredDate(
                    user.getCreatedAt().toLocalDate());

            memberList.add(member);
        }

        return memberList;
    }

    // 会員のアレルギー情報を取得
    public List<String> getMemberAllergies(Integer userId) {

        List<UserAllergen> userAllergens =
                userAllergenRepository.findByUser_UserId(userId);

        List<String> allergyList = new ArrayList<>();

        for (UserAllergen userAllergen : userAllergens) {

            if (userAllergen.getAllergen() != null) {

                allergyList.add(
                        userAllergen.getAllergen().getAllergenName());
            }
        }

        return allergyList;
    }

    // 会員IDから会員情報を取得
    public MemberListDto getMemberById(Integer id) {

        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            return null;
        }

        MemberListDto member = new MemberListDto();

        member.setMemberId(user.getUserId());
        member.setName(user.getUserName());
        member.setEmail(user.getEmail());
        member.setPhone(user.getPhone());

        member.setAddress(
                user.getPrefecture()
                        + user.getCity()
                        + user.getAddressLine());

        member.setRegisteredDate(
                user.getCreatedAt().toLocalDate());

        // アレルギー情報を設定
        member.setAllergy(
                getMemberAllergies(user.getUserId()));

        return member;
    }

    // 注文一覧の取得
    public List<OrderListDto> getOrderList() {

        OrderListDto order1 = new OrderListDto();

        order1.setOrderId(11);
        order1.setMemberId(1);
        order1.setName("田中太郎");
        order1.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 12, 30));
        order1.setTotalPrice(1350);
        order1.setStatus(1);

        OrderListDto order2 = new OrderListDto();

        order2.setOrderId(12);
        order2.setMemberId(2);
        order2.setName("山田花子");
        order2.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 13, 15));
        order2.setTotalPrice(1600);
        order2.setStatus(2);

        OrderListDto order3 = new OrderListDto();

        order3.setOrderId(13);
        order3.setMemberId(3);
        order3.setName("佐藤次郎");
        order3.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 14, 20));
        order3.setTotalPrice(1800);
        order3.setStatus(3);

        return List.of(order1, order2, order3);
    }

    // 注文IDから注文情報を取得
    public OrderListDto getOrderById(Integer id) {

        for (OrderListDto order : getOrderList()) {

            if (order.getOrderId().equals(id)) {
                return order;
            }
        }

        return null;
    }
}