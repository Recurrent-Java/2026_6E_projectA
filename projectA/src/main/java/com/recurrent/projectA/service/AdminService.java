package com.recurrent.projectA.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.MemberListDto;
import com.recurrent.projectA.dto.OrderListDto;
import com.recurrent.projectA.dto.OrderStatusDto;
import com.recurrent.projectA.dto.ProductFormDto;
import com.recurrent.projectA.dto.ProductListDto;
import com.recurrent.projectA.entity.AdminAccount;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.AdminAccountRepository;
import com.recurrent.projectA.repository.AllergenMasterRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;
import com.recurrent.projectA.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AllergenMasterRepository allergenMasterRepository;
    private final UserAllergenRepository userAllergenRepository;
    private final AdminAccountRepository adminAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            AllergenMasterRepository allergenMasterRepository,
            UserAllergenRepository userAllergenRepository,
            AdminAccountRepository adminAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.allergenMasterRepository = allergenMasterRepository;
        this.userAllergenRepository = userAllergenRepository;
        this.adminAccountRepository = adminAccountRepository;
        this.passwordEncoder = passwordEncoder;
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

        if (productFormDto.getPrice() == null
                || productFormDto.getPrice() < 0) {
            return "単価を正しく入力してください";
        }

        if (productFormDto.getStock() == null
                || productFormDto.getStock() < 0) {
            return "在庫数を正しく入力してください";
        }

        MultipartFile image = productFormDto.getImage();

        if (image != null && !image.isEmpty()) {

            String contentType = image.getContentType();

            if (!"image/jpeg".equals(contentType)
                    && !"image/png".equals(contentType)
                    && !"image/webp".equals(contentType)) {
                return "画像はJPEG・PNG・WebP形式を選択してください";
            }

            if (image.getSize() > 5 * 1024 * 1024) {
                return "画像のサイズは5MB以下にしてください";
            }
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
        if (adminAccountRepository.existsByEmail(dto.getEmail())
                || userRepository.existsByEmail(dto.getEmail())) {

            return "このメールアドレスは既に登録されています";
        }

        AdminAccount admin = new AdminAccount();

        admin.setAdministratorName(dto.getName());
        admin.setEmail(dto.getEmail());

        // パスワードのハッシュ化
        admin.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        // データベースに保存
        adminAccountRepository.save(admin);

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
    public List<ProductListDto> getProductList() {

        ProductListDto product1 = new ProductListDto();

        product1.setProductId(1);
        product1.setCategory(1);
        product1.setName("麻辣スープ");
        product1.setPrice(1000);
        product1.setStock(30);
        product1.setAllergy(List.of("小麦", "大豆", "ごま", "えび"));
        product1.setComment("花椒と唐辛子が効いた辛口スープ");

        ProductListDto product2 = new ProductListDto();

        product2.setProductId(2);
        product2.setCategory(2);
        product2.setName("中華麺");
        product2.setPrice(200);
        product2.setStock(50);
        product2.setAllergy(List.of("小麦", "卵"));
        product2.setComment("コシのある中華麺");

        ProductListDto product3 = new ProductListDto();

        product3.setProductId(3);
        product3.setCategory(3);
        product3.setName("えび");
        product3.setPrice(150);
        product3.setStock(20);
        product3.setAllergy(List.of("えび"));
        product3.setComment("ぷりぷりとした食感のえび");

        return List.of(product1, product2, product3);
    }

    // 商品IDから商品情報を取得
    public ProductListDto getProductById(Integer id) {

        for (ProductListDto product : getProductList()) {

            if (product.getProductId().equals(id)) {
                return product;
            }
        }

        return null;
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
                    + user.getAddressLine()
            );

            member.setRegisteredDate(
                    user.getCreatedAt().toLocalDate()
            );

            memberList.add(member);
        }

        return memberList;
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
                + user.getAddressLine()
        );

        member.setRegisteredDate(
                user.getCreatedAt().toLocalDate()
        );

        return member;
    }

    // 注文一覧の取得
    public List<OrderListDto> getOrderList() {

        OrderListDto order1 = new OrderListDto();

        order1.setOrderId(11);
        order1.setMemberId(1);
        order1.setName("田中太郎");
        order1.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 12, 30)
        );
        order1.setTotalPrice(1350);
        order1.setStatus(1);

        OrderListDto order2 = new OrderListDto();

        order2.setOrderId(12);
        order2.setMemberId(2);
        order2.setName("山田花子");
        order2.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 13, 15)
        );
        order2.setTotalPrice(1600);
        order2.setStatus(2);

        OrderListDto order3 = new OrderListDto();

        order3.setOrderId(13);
        order3.setMemberId(3);
        order3.setName("佐藤次郎");
        order3.setOrderDate(
                LocalDateTime.of(2026, 12, 14, 14, 20)
        );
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