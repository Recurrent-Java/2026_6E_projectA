package com.recurrent.projectA.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.recurrent.projectA.dto.AdminRegisterDto;
import com.recurrent.projectA.dto.MemberListDto;
import com.recurrent.projectA.dto.OrderStatusDto;
import com.recurrent.projectA.dto.ProductFormDto;
import com.recurrent.projectA.dto.ProductListDto;
import com.recurrent.projectA.entity.Administrator;
import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.IngredientAllergen;
import com.recurrent.projectA.entity.IngredientCategoryMaster;
import com.recurrent.projectA.entity.IngredientUnitSetting;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.entity.SoupAllergen;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.entity.UserAllergen;
import com.recurrent.projectA.repository.AdministratorRepository;
import com.recurrent.projectA.repository.AllergenMasterRepository;
import com.recurrent.projectA.repository.IngredientAllergenRepository;
import com.recurrent.projectA.repository.IngredientCategoryMasterRepository;
import com.recurrent.projectA.repository.IngredientRepository;
import com.recurrent.projectA.repository.IngredientUnitSettingRepository;
import com.recurrent.projectA.repository.SoupAllergenRepository;
import com.recurrent.projectA.repository.SoupRepository;
import com.recurrent.projectA.repository.UserAllergenRepository;
import com.recurrent.projectA.repository.UserRepository;

@Service
public class AdminService {

    // 商品種別（スープ）
    private static final int CATEGORY_SOUP = 1;

    // 商品種別（食材）
    private static final int CATEGORY_INGREDIENT = 3;

    // スープのカテゴリ選択値
    private static final String SOUP_SELECTION = "SOUP";

    // 食材のカテゴリ選択値の接頭辞
    private static final String INGREDIENT_PREFIX = "INGREDIENT_";

    // アレルギーなしを表すアレルゲンID
    private static final int NO_ALLERGEN_ID = 99;

    private final UserRepository userRepository;
    private final AllergenMasterRepository allergenMasterRepository;
    private final UserAllergenRepository userAllergenRepository;
    private final AdministratorRepository administratorRepository;
    private final PasswordEncoder passwordEncoder;
    private final IngredientRepository ingredientRepository;
    private final IngredientAllergenRepository ingredientAllergenRepository;
    private final SoupRepository soupRepository;
    private final SoupAllergenRepository soupAllergenRepository;
    private final IngredientCategoryMasterRepository ingredientCategoryMasterRepository;
    private final IngredientUnitSettingRepository ingredientUnitSettingRepository;
    private final ProductImageService productImageService;

    /**
     * コンストラクタインジェクション
     */
    public AdminService(
            UserRepository userRepository,
            AllergenMasterRepository allergenMasterRepository,
            UserAllergenRepository userAllergenRepository,
            AdministratorRepository administratorRepository,
            PasswordEncoder passwordEncoder,
            IngredientRepository ingredientRepository,
            IngredientAllergenRepository ingredientAllergenRepository,
            SoupRepository soupRepository,
            SoupAllergenRepository soupAllergenRepository,
            IngredientCategoryMasterRepository ingredientCategoryMasterRepository,
            IngredientUnitSettingRepository ingredientUnitSettingRepository,
            ProductImageService productImageService) {

        this.userRepository = userRepository;
        this.allergenMasterRepository = allergenMasterRepository;
        this.userAllergenRepository = userAllergenRepository;
        this.administratorRepository = administratorRepository;
        this.passwordEncoder = passwordEncoder;
        this.ingredientRepository = ingredientRepository;
        this.ingredientAllergenRepository = ingredientAllergenRepository;
        this.soupRepository = soupRepository;
        this.soupAllergenRepository = soupAllergenRepository;
        this.ingredientCategoryMasterRepository = ingredientCategoryMasterRepository;
        this.ingredientUnitSettingRepository = ingredientUnitSettingRepository;
        this.productImageService = productImageService;
    }

    /**
     * 商品情報の入力チェックを行う。
     *
     * @param dto 商品追加・商品編集画面の入力情報
     * @return エラーメッセージ（正常時はnull）
     */
    public String validateProduct(ProductFormDto dto) {

        // カテゴリ選択値のチェック
        String categoryError = validateProductCategory(dto);

        if (categoryError != null) {
            return categoryError;
        }

        // 商品名のチェック
        if (dto.getName() == null || dto.getName().isBlank()) {
            return "商品名を入力してください";
        }

        // カロリーのチェック
        if (dto.getCalories() == null || dto.getCalories() < 0) {
            return "カロリーを正しく入力してください";
        }

        // 在庫数のチェック
        if (dto.getStock() == null || dto.getStock() < 0) {
            return "在庫数を正しく入力してください";
        }

        // 画像アップロードと設定解除の同時指定チェック
        if (dto.isRemoveImage()
                && dto.getImageFile() != null
                && !dto.getImageFile().isEmpty()) {

            return "画像の変更と設定解除は同時に指定できません";
        }

        return null;
    }

    /**
     * カテゴリ選択値をチェックし、
     * 商品種別および食材カテゴリIDを設定する。
     *
     * @param dto 商品追加・商品編集画面の入力情報
     * @return エラーメッセージ（正常時はnull）
     */
    private String validateProductCategory(ProductFormDto dto) {

        // カテゴリ選択値を取得
        String categorySelection = dto.getCategorySelection();

        // 未選択チェック
        if (categorySelection == null
                || categorySelection.isBlank()) {

            return "カテゴリを選択してください";
        }

        // スープの場合
        if (SOUP_SELECTION.equals(categorySelection)) {

            dto.setCategory(CATEGORY_SOUP);
            dto.setIngredientCategoryId(null);

            return null;
        }

        // 食材の場合
        if (categorySelection.matches("INGREDIENT_[0-9]+")) {

            Integer ingredientCategoryId;

            try {

                // 食材カテゴリIDを取得
                ingredientCategoryId = Integer.valueOf(
                        categorySelection.substring(
                                INGREDIENT_PREFIX.length()));

            } catch (NumberFormatException e) {

                return "食材カテゴリが正しくありません";
            }

            // 食材カテゴリの存在チェック
            if (ingredientCategoryId <= 0
                    || !ingredientCategoryMasterRepository
                            .existsById(ingredientCategoryId)) {

                return "食材カテゴリが正しくありません";
            }

            // 商品種別と食材カテゴリIDを設定
            dto.setCategory(CATEGORY_INGREDIENT);
            dto.setIngredientCategoryId(ingredientCategoryId);

            return null;
        }

        return "カテゴリを正しく選択してください";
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

    /**
     * スープおよび食材の商品一覧を取得する。
     *
     * @return 商品情報のDTOリスト
     */
    public List<ProductListDto> getProductList() {

        // 商品一覧の生成
        List<ProductListDto> productList = new ArrayList<>();

        // 削除されていないスープの取得
        for (Soup soup : soupRepository.findAllByIsDeletedFalse()) {

            ProductListDto product = new ProductListDto();

            // スープ情報をDTOに設定
            product.setProductId(soup.getSoupId());
            product.setCategory(CATEGORY_SOUP);
            product.setIngredientCategoryId(null);
            product.setName(soup.getSoupName());
            product.setPrice(null);
            product.setStock(soup.getStockQuantity());
            product.setCalories(soup.getCalories());
            product.setImageFileName(soup.getImageFileName());
            product.setComment(soup.getComment());

            // アレルゲン一覧の生成
            List<String> allergyList = new ArrayList<>();

            // スープのアレルゲン情報を取得
            for (SoupAllergen allergen : soupAllergenRepository.findBySoup_SoupId(
                    soup.getSoupId())) {

                // アレルゲンID99は対象外
                if (allergen.getAllergen().getAllergenId() == NO_ALLERGEN_ID) {
                    continue;
                }

                allergyList.add(
                        allergen.getAllergen().getAllergenName());
            }

            // アレルゲン一覧をDTOに設定
            product.setAllergy(allergyList);

            // 商品一覧に追加
            productList.add(product);
        }

        // 削除されていない食材の取得
        for (Ingredient ingredient : ingredientRepository.findAllByIsDeletedFalse()) {

            ProductListDto product = new ProductListDto();

            // 食材情報をDTOに設定
            product.setProductId(ingredient.getIngredientId());
            product.setCategory(CATEGORY_INGREDIENT);
            product.setIngredientCategoryId(
                    ingredient.getIngredientCategory()
                            .getIngredientCategoryId());
            product.setName(ingredient.getIngredientName());
            product.setPrice(null);
            product.setStock(ingredient.getStockQuantity());
            product.setCalories(ingredient.getCalories());
            product.setImageFileName(ingredient.getImageFileName());
            product.setComment(ingredient.getComment());

            // アレルゲン一覧の生成
            List<String> allergyList = new ArrayList<>();

            // 食材のアレルゲン情報を取得
            for (IngredientAllergen allergen : ingredientAllergenRepository
                    .findByIngredient_IngredientId(
                            ingredient.getIngredientId())) {

                // アレルゲンID99は対象外
                if (allergen.getAllergen().getAllergenId() == NO_ALLERGEN_ID) {
                    continue;
                }

                allergyList.add(
                        allergen.getAllergen().getAllergenName());
            }

            // アレルゲン一覧をDTOに設定
            product.setAllergy(allergyList);

            // 商品一覧に追加
            productList.add(product);
        }

        return productList;
    }

    /**
     * 商品種別と商品IDから商品情報を取得する。
     *
     * @param category 商品種別（1：スープ、3：食材）
     * @param id       商品ID（スープIDまたは食材ID）
     * @return 商品情報のDTO（存在しない場合はnull）
     */
    public ProductListDto getProductById(
            Integer category,
            Integer id) {

        // 商品種別のチェック
        if (category == null
                || (category != CATEGORY_SOUP
                        && category != CATEGORY_INGREDIENT)) {

            return null;
        }

        // 商品IDのチェック
        if (id == null || id <= 0) {
            return null;
        }

        // 商品一覧から対象商品を検索
        for (ProductListDto product : getProductList()) {

            // 商品種別と商品IDの一致チェック
            if (product.getCategory().equals(category)
                    && product.getProductId().equals(id)) {

                return product;
            }
        }

        return null;
    }

    /**
     * 新しい商品情報を登録する。
     *
     * スープまたは食材の商品情報、画像ファイル、
     * アレルゲン情報を登録する。
     *
     * @param dto 商品追加画面の入力情報
     * @return エラーメッセージ（正常時はnull）
     */
    @Transactional
    public String registerProduct(ProductFormDto dto) {

        // 商品情報の入力チェック
        String error = validateProduct(dto);

        if (error != null) {
            return error;
        }

        // 選択されたアレルゲンを取得
        var allergens = allergenMasterRepository.findAll()
                .stream()
                .filter(allergen -> allergen.getAllergenId() != NO_ALLERGEN_ID)
                .filter(allergen -> dto.getAllergy() != null
                        && dto.getAllergy().contains(
                                allergen.getAllergenName()))
                .toList();

        // アレルゲンの入力チェック
        if (dto.getAllergy() != null
                && allergens.size() != dto.getAllergy().size()) {

            return "アレルゲンが正しくありません";
        }

        // 食材カテゴリ情報
        IngredientCategoryMaster ingredientCategory = null;

        // 食材の場合はカテゴリ情報を取得
        if (dto.getCategory() == CATEGORY_INGREDIENT) {

            ingredientCategory = ingredientCategoryMasterRepository
                    .findById(dto.getIngredientCategoryId())
                    .orElse(null);

            // 食材カテゴリの存在チェック
            if (ingredientCategory == null) {
                return "食材カテゴリが正しくありません";
            }
        }

        // 画像ファイル名の初期化
        String imageFileName = null;

        // 画像ファイルの保存
        try {

            imageFileName = saveProductImage(dto);

        } catch (IllegalArgumentException | IllegalStateException e) {

            return e.getMessage();
        }

        // スープの登録
        if (dto.getCategory() == CATEGORY_SOUP) {

            // スープEntityの生成
            Soup soup = new Soup();

            // スープ情報の設定
            soup.setSoupName(dto.getName());
            soup.setStockQuantity(dto.getStock());
            soup.setCalories(dto.getCalories());
            soup.setImageFileName(imageFileName);
            soup.setComment(dto.getComment());

            // スープ情報の保存
            soupRepository.save(soup);

            // スープのアレルゲン情報の登録
            for (var allergen : allergens) {

                SoupAllergen soupAllergen = new SoupAllergen();

                soupAllergen.setSoup(soup);
                soupAllergen.setAllergen(allergen);

                soupAllergenRepository.save(soupAllergen);
            }

            // 食材の登録
        } else if (dto.getCategory() == CATEGORY_INGREDIENT) {

            // 食材Entityの生成
            Ingredient ingredient = new Ingredient();

            // 食材情報の設定
            ingredient.setIngredientName(dto.getName());
            ingredient.setIngredientCategory(ingredientCategory);
            ingredient.setStockQuantity(dto.getStock());
            ingredient.setCalories(dto.getCalories());
            ingredient.setImageFileName(imageFileName);
            ingredient.setComment(dto.getComment());

            // 食材情報の保存
            ingredientRepository.save(ingredient);

            // 食材のアレルゲン情報の登録
            for (var allergen : allergens) {

                IngredientAllergen ingredientAllergen = new IngredientAllergen();

                ingredientAllergen.setIngredient(ingredient);
                ingredientAllergen.setAllergen(allergen);

                ingredientAllergenRepository.save(
                        ingredientAllergen);
            }
        }

        return null;
    }

    /**
     * 既存の商品情報を更新する。
     *
     * スープまたは食材の商品情報、画像ファイル、
     * アレルゲン情報を更新する。
     *
     * @param dto 商品編集画面の入力情報
     * @return エラーメッセージ（正常時はnull）
     */
    @Transactional
    public String updateProduct(ProductFormDto dto) {

        // 更新対象の商品IDを取得
        Integer productId = dto.getProductId();

        // 更新対象の商品種別を取得
        Integer originalCategory = dto.getCategory();

        // 商品IDのチェック
        if (productId == null || productId <= 0) {
            return "商品IDが正しくありません";
        }

        // 更新対象の商品種別チェック
        if (originalCategory == null
                || (originalCategory != CATEGORY_SOUP
                        && originalCategory != CATEGORY_INGREDIENT)) {

            return "商品種別が正しくありません";
        }

        // 商品情報の入力チェック
        String error = validateProduct(dto);

        if (error != null) {
            return error;
        }

        // スープと食材間の商品種別変更を禁止
        if (!originalCategory.equals(dto.getCategory())) {

            dto.setCategory(originalCategory);

            return "スープと食材の商品種別は変更できません";
        }

        // 選択されたアレルゲンを取得
        var allergens = allergenMasterRepository.findAll()
                .stream()
                .filter(allergen -> allergen.getAllergenId() != NO_ALLERGEN_ID)
                .filter(allergen -> dto.getAllergy() != null
                        && dto.getAllergy().contains(
                                allergen.getAllergenName()))
                .toList();

        // アレルゲンの入力チェック
        if (dto.getAllergy() != null
                && allergens.size() != dto.getAllergy().size()) {

            return "アレルゲンが正しくありません";
        }

        // スープの更新
        if (originalCategory == CATEGORY_SOUP) {

            // 更新対象のスープを取得
            Soup soup = soupRepository.findAllByIsDeletedFalse()
                    .stream()
                    .filter(item -> productId.equals(item.getSoupId()))
                    .findFirst()
                    .orElse(null);

            // スープの存在チェック
            if (soup == null) {
                return "商品が見つかりません";
            }

            // 更新後の画像ファイル名
            String imageFileName;

            try {

                // 画像ファイルの更新処理
                imageFileName = resolveProductImage(
                        dto,
                        soup.getImageFileName());

            } catch (IllegalArgumentException | IllegalStateException e) {

                return e.getMessage();
            }

            // スープ情報の更新
            soup.setSoupName(dto.getName());
            soup.setStockQuantity(dto.getStock());
            soup.setCalories(dto.getCalories());
            soup.setImageFileName(imageFileName);
            soup.setComment(dto.getComment());

            // スープ情報の保存
            soupRepository.save(soup);

            // 既存のアレルゲン情報を削除
            soupAllergenRepository.deleteBySoup_SoupId(
                    soup.getSoupId());

            soupAllergenRepository.flush();

            // 選択されたアレルゲン情報を再登録
            for (var allergen : allergens) {

                SoupAllergen soupAllergen = new SoupAllergen();

                soupAllergen.setSoup(soup);
                soupAllergen.setAllergen(allergen);

                soupAllergenRepository.save(soupAllergen);
            }

            // 食材の更新
        } else if (originalCategory == CATEGORY_INGREDIENT) {

            // 更新対象の食材を取得
            Ingredient ingredient = ingredientRepository
                    .findByIngredientIdAndIsDeletedFalse(productId)
                    .orElse(null);

            // 食材の存在チェック
            if (ingredient == null) {
                return "商品が見つかりません";
            }

            // 変更後の食材カテゴリを取得
            IngredientCategoryMaster ingredientCategory = ingredientCategoryMasterRepository
                    .findById(dto.getIngredientCategoryId())
                    .orElse(null);

            // 食材カテゴリの存在チェック
            if (ingredientCategory == null) {
                return "食材カテゴリが正しくありません";
            }

            // 更新後の画像ファイル名
            String imageFileName;

            try {

                // 画像ファイルの更新処理
                imageFileName = resolveProductImage(
                        dto,
                        ingredient.getImageFileName());

            } catch (IllegalArgumentException | IllegalStateException e) {

                return e.getMessage();
            }

            // 食材情報の更新
            ingredient.setIngredientName(dto.getName());
            ingredient.setIngredientCategory(ingredientCategory);
            ingredient.setStockQuantity(dto.getStock());
            ingredient.setCalories(dto.getCalories());
            ingredient.setImageFileName(imageFileName);
            ingredient.setComment(dto.getComment());

            // 食材情報の保存
            ingredientRepository.save(ingredient);

            // 既存のアレルゲン情報を削除
            ingredientAllergenRepository
                    .deleteByIngredient_IngredientId(
                            ingredient.getIngredientId());

            ingredientAllergenRepository.flush();

            // 選択されたアレルゲン情報を再登録
            for (var allergen : allergens) {

                IngredientAllergen ingredientAllergen = new IngredientAllergen();

                ingredientAllergen.setIngredient(ingredient);
                ingredientAllergen.setAllergen(allergen);

                ingredientAllergenRepository.save(
                        ingredientAllergen);
            }
        }

        return null;
    }

    /**
     * 更新後の商品画像ファイル名を取得する。
     *
     * 新しい画像が選択された場合は画像を保存する。
     * 設定解除が指定された場合はnullを返す。
     * 画像の変更がない場合は既存のファイル名を返す。
     *
     * @param dto                  商品編集画面の入力情報
     * @param currentImageFileName 現在の画像ファイル名
     * @return 更新後の画像ファイル名
     */
    private String resolveProductImage(
            ProductFormDto dto,
            String currentImageFileName) {

        // 画像の設定解除
        if (dto.isRemoveImage()) {
            return null;
        }

        // 新しい画像ファイルが選択された場合
        if (dto.getImageFile() != null
                && !dto.getImageFile().isEmpty()) {

            return saveProductImage(dto);
        }

        // 画像の変更がない場合は既存画像を保持
        return currentImageFileName;
    }

    /**
     * 商品画像を保存する。
     *
     * DB登録・更新処理がロールバックされた場合は、
     * 新しく保存した画像ファイルを削除する。
     *
     * @param dto 商品情報の入力DTO
     * @return 保存後の画像ファイル名
     */
    private String saveProductImage(ProductFormDto dto) {

        // トランザクションの有効性を確認
        if (!TransactionSynchronizationManager
                .isActualTransactionActive()
                || !TransactionSynchronizationManager
                        .isSynchronizationActive()) {

            throw new IllegalStateException(
                    "トランザクションが開始されていません");
        }

        // 画像ファイルを保存
        String imageFileName = productImageService.saveImage(
                dto.getImageFile());

        // 画像ファイルが選択されていない場合
        if (imageFileName == null) {
            return null;
        }

        // トランザクション終了時の処理を登録
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        // ロールバックされた場合
                        if (status == STATUS_ROLLED_BACK) {

                            // 新しく保存した画像ファイルを削除
                            productImageService.deleteImage(
                                    imageFileName);
                        }
                    }
                });

        return imageFileName;
    }

    // 指定された商品を論理削除する
    @Transactional
    public boolean deleteProduct(Integer category, Integer productId) {

        // 商品IDの入力チェック
        if (productId == null || productId <= 0) {
            return false;
        }

        // 商品区分の入力チェック
        if (category == null
                || (category != CATEGORY_SOUP
                        && category != CATEGORY_INGREDIENT)) {
            return false;
        }

        // スープの論理削除
        if (category == CATEGORY_SOUP) {
            return soupRepository.logicalDeleteById(productId) > 0;
        }

        // 食材の論理削除（麺類を含む）
        return ingredientRepository.logicalDeleteById(productId) > 0;
    }

    // 食材の基本単位設定を取得
    public IngredientUnitSetting getIngredientUnitSetting() {
        return ingredientUnitSettingRepository.findById(1)
                .orElseThrow(() -> new IllegalStateException("食材基本単位設定が存在しません"));
    }

    /**
     * 食材カテゴリマスタからカテゴリ一覧を取得する。
     *
     * 食材カテゴリIDの昇順で取得する。
     *
     * @return 食材カテゴリ一覧
     */
    public List<IngredientCategoryMaster> getIngredientCategoryList() {

        return ingredientCategoryMasterRepository.findAll(
                Sort.by(
                        Sort.Direction.ASC,
                        "ingredientCategoryId"));
    }

    /**
     * 商品登録・商品編集画面で使用する
     * アレルゲン名の一覧を取得する。
     *
     * アレルギーなしを表すID99は取得対象から除外する。
     *
     * @return アレルゲン名一覧
     */
    public List<String> getAllergenList() {

        // アレルゲン名一覧の生成
        List<String> allergenList = new ArrayList<>();

        // アレルゲンマスタからIDの昇順で取得
        var allergens = allergenMasterRepository.findAll(
                Sort.by(
                        Sort.Direction.ASC,
                        "allergenId"));

        // アレルゲン名一覧の生成
        for (var allergen : allergens) {

            // アレルゲンID99は対象外
            if (allergen.getAllergenId() == NO_ALLERGEN_ID) {
                continue;
            }

            // アレルゲン名を追加
            allergenList.add(allergen.getAllergenName());
        }

        return allergenList;
    }

    // 退会していない会員一覧の取得
    public List<MemberListDto> getMemberList() {

        List<User> users = userRepository.findAllByIsDeletedFalse();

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

        List<UserAllergen> userAllergens = userAllergenRepository.findByUser_UserId(userId);

        List<String> allergyList = new ArrayList<>();

        for (UserAllergen userAllergen : userAllergens) {

            if (userAllergen.getAllergen() != null) {

                allergyList.add(
                        userAllergen.getAllergen().getAllergenName());
            }
        }

        return allergyList;
    }

    // 会員IDから退会していない会員情報を取得
    public MemberListDto getMemberById(Integer id) {

        User user = userRepository.findByUserIdAndIsDeletedFalse(id).orElse(null);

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

    // 指定された会員IDの会員を論理削除する
    @Transactional
    public boolean deleteMember(Integer memberId) {

            // 会員IDの入力チェック
            if (memberId == null || memberId <= 0) {
                    return false;
            }

            // 会員の論理削除
            int result = userRepository.logicalDeleteById(memberId);

            // 削除結果を返却
            return result > 0;
    }

    // // 注文一覧の取得
    // public List<OrderDto> getOrderList() {
    //
    // OrderDto order1 = new OrderDto();
    //
    // order1.setOrderId(11);
    // order1.setMemberId(1);
    // order1.setName("田中太郎");
    // order1.setOrderDate(
    // LocalDateTime.of(2026, 12, 14, 12, 30));
    // order1.setTotalPrice(1350);
    // order1.setStatus(1);
    //
    // OrderDto order2 = new OrderDto();
    //
    // order2.setOrderId(12);
    // order2.setMemberId(2);
    // order2.setName("山田花子");
    // order2.setOrderDate(
    // LocalDateTime.of(2026, 12, 14, 13, 15));
    // order2.setTotalPrice(1600);
    // order2.setStatus(2);
    //
    // OrderDto order3 = new OrderDto();
    //
    // order3.setOrderId(13);
    // order3.setMemberId(3);
    // order3.setName("佐藤次郎");
    // order3.setOrderDate(
    // LocalDateTime.of(2026, 12, 14, 14, 20));
    // order3.setTotalPrice(1800);
    // order3.setStatus(3);
    //
    // return List.of(order1, order2, order3);
    // }
    //
    // // 注文IDから注文情報を取得
    // public OrderDto findByOrderId(Integer id) {
    //
    // for (OrderDto order : getOrderList()) {
    //
    // if (order.getOrderId().equals(id)) {
    // return order;
    // }
    // }
    //
    // return null;
    // }
}
