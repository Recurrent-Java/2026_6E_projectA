package com.recurrent.projectA.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.CartIngredientDto;
import com.recurrent.projectA.dto.CartOrderDto;
import com.recurrent.projectA.dto.DeliveryDto;
import com.recurrent.projectA.dto.OrderDishDto;
import com.recurrent.projectA.dto.OrderDishIngredientDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.entity.Delivery;
import com.recurrent.projectA.entity.DeliveryStatusMaster;
import com.recurrent.projectA.entity.Ingredient;
import com.recurrent.projectA.entity.Order;
import com.recurrent.projectA.entity.OrderDish;
import com.recurrent.projectA.entity.OrderDishIngredient;
import com.recurrent.projectA.entity.OrderStatusMaster;
import com.recurrent.projectA.entity.PaymentMethodMaster;
import com.recurrent.projectA.entity.Soup;
import com.recurrent.projectA.entity.User;
import com.recurrent.projectA.repository.DeliveryRepository;
import com.recurrent.projectA.repository.DeliveryStatusMasterRepository;
import com.recurrent.projectA.repository.OrderDishIngredientRepository;
import com.recurrent.projectA.repository.OrderDishRepository;
import com.recurrent.projectA.repository.OrderRepository;
import com.recurrent.projectA.repository.OrderStatusMasterRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDishRepository orderDishRepository;
    private final OrderDishIngredientRepository orderDishIngredientRepository;
    private final DeliveryRepository deliveryRepository;
    private final OrderStatusMasterRepository orderStatusMasterRepository;
    private final DeliveryStatusMasterRepository deliveryStatusMasterRepository;
    private final CartService cartService;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * コンストラクタインジェクション
     */
    public OrderService(
            OrderRepository orderRepository,
            OrderDishRepository orderDishRepository,
            OrderDishIngredientRepository orderDishIngredientRepository,
            DeliveryRepository deliveryRepository,
            DeliveryStatusMasterRepository deliveryStatusMasterRepository,
            OrderStatusMasterRepository orderStatusMasterRepository,
            CartService cartService) {

        this.orderRepository = orderRepository;
        this.orderDishRepository = orderDishRepository;
        this.orderDishIngredientRepository = orderDishIngredientRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryStatusMasterRepository = deliveryStatusMasterRepository;
        this.orderStatusMasterRepository = orderStatusMasterRepository;
        this.cartService = cartService;
    }
    /**
     * すべての注文情報をDTO化して取得
     */
    public List<OrderDto> findAll() {

        List<Order> orders = orderRepository.findAll();

        return convertToOrderDtos(orders);
    }

    /**
     * ユーザーIDをもとに注文履歴DTOを取得
     */
    public List<OrderDto> findByUserId(Integer userId) {

        List<Order> orders =
                orderRepository.findByUserUserIdOrderByOrderDateTimeDesc(userId);

        return convertToOrderDtos(orders);
    }

    /**
     * 注文Entityのリストを注文DTOのリストに変換
     */
    private List<OrderDto> convertToOrderDtos(List<Order> orders) {

        List<OrderDto> orderDtos = new ArrayList<>();

        for (Order order : orders) {

            OrderDto orderDto = new OrderDto();

            orderDto.setOrderId(order.getOrderId());
            orderDto.setUserId(order.getUser().getUserId());
            orderDto.setUserName(order.getUser().getUserName());
            orderDto.setTotalCalories(order.getTotalCalories());
            orderDto.setOrderDate(order.getOrderDateTime());
            orderDto.setPaymentMethodName(order.getPaymentMethodName());
            orderDto.setTotalAmount(order.getTotalAmount());
            orderDto.setOrderStatusId(
                    order.getOrderStatus().getOrderStatusId());
            orderDto.setOrderStatusName(
                    order.getOrderStatus().getOrderStatusName());

            // 注文料理DTOリストを生成
            List<OrderDishDto> orderDishDtos = new ArrayList<>();

            List<OrderDish> orderDishs =
                    orderDishRepository.findByOrder_OrderId(
                            order.getOrderId());

            for (OrderDish orderDish : orderDishs) {

                OrderDishDto orderDishDto = new OrderDishDto();

                orderDishDto.setOrderDishId(
                        orderDish.getOrderDishId());

                orderDishDto.setSoupId(
                        orderDish.getSoup().getSoupId());

                orderDishDto.setSoupName(
                        orderDish.getSoup().getSoupName());

                orderDishDto.setSoupCalories(
                        orderDish.getSoupCalories());

                orderDishDto.setSpyceLevel(
                        orderDish.getSpicyLevel());

                orderDishDto.setTotalPrice(
                        orderDish.getTotalPrice());

                orderDishDto.setBowlCalories(
                        orderDish.getBowlCalories());

                orderDishDto.setQuantity(
                        orderDish.getQuantity());

                orderDishDto.setSubtotal(
                        orderDish.getSubtotal());

                // 注文料理食材DTOリストを生成
                List<OrderDishIngredientDto> ingredientDtos =
                        new ArrayList<>();

                List<OrderDishIngredient> ingredients =
                        orderDishIngredientRepository
                                .findByOrderDish_OrderDishId(
                                        orderDish.getOrderDishId());

                for (OrderDishIngredient ingredient : ingredients) {

                    OrderDishIngredientDto ingredientDto =
                            new OrderDishIngredientDto();

                    ingredientDto.setOrderDishIngredientId(
                            ingredient.getOrderDishIngredientId());

                    ingredientDto.setIngredientId(
                            ingredient.getIngredient().getIngredientId());

                    ingredientDto.setIngredientName(
                            ingredient.getIngredient().getIngredientName());

                    ingredientDto.setCalories(
                            ingredient.getCalories());

                    ingredientDto.setQuantity(
                            ingredient.getQuantity());

                    ingredientDto.setUnitPrice(
                            ingredient.getUnitPrice());

                    ingredientDto.setWeightGrams(
                            ingredient.getWeightGrams());

                    ingredientDtos.add(ingredientDto);
                }

                orderDishDto.setOrderDishIngredients(ingredientDtos);

                orderDishDtos.add(orderDishDto);
            }

            orderDto.setOrderDishDtos(orderDishDtos);

            // 配達情報を取得
            Delivery delivery =
                    deliveryRepository.findByOrder_OrderId(
                            order.getOrderId());

            if (delivery != null) {

                DeliveryDto deliveryDto = new DeliveryDto();

                deliveryDto.setDeliveryId(
                        delivery.getDeliveryId());

                deliveryDto.setOrderId(
                        delivery.getOrder().getOrderId());

                deliveryDto.setDeliveryStatusId(
                        delivery.getDeliveryStatus().getDeliveryStatusId());

                deliveryDto.setDeliveryStatusName(
                        delivery.getDeliveryStatus().getDeliveryStatusName());

                deliveryDto.setOrderUserName(
                        delivery.getOrderUserName());

                deliveryDto.setPostalCode(
                        delivery.getPostalCode());

                deliveryDto.setPrefecture(
                        delivery.getPrefecture());

                deliveryDto.setCity(
                        delivery.getCity());

                deliveryDto.setAddressLine(
                        delivery.getAddressLine());

                deliveryDto.setPhone(
                        delivery.getPhone());

                deliveryDto.setDepartureAt(
                        delivery.getDepartureAt());

                deliveryDto.setCompletedAt(
                        delivery.getCompletedAt());

                orderDto.setDeliveryDto(deliveryDto);
            }

            orderDtos.add(orderDto);
        }

        return orderDtos;
    }

    /**
     * 注文IDをもとに注文DTOを取得
     */
    public OrderDto findByOrderId(Integer id) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return null;
        }

        List<OrderDto> orderDtos =
                convertToOrderDtos(List.of(order));

        return orderDtos.get(0);
    }

    /**
     * 新規注文を保存する
     */
    @Transactional
    public Integer createOrder(
            Integer userId,
            List<CartOrderDto> cartItems,
            Integer paymentMethodId,
            Map<String, String> shippingAddress) {

        // カート情報の確認
        if (cartItems == null || cartItems.isEmpty()) {

            throw new IllegalArgumentException(
                    "カートが空です。");
        }

        // ユーザー情報の確認
        if (userId == null) {

            throw new IllegalArgumentException(
                    "会員情報が存在しません。");
        }

        // ユーザー情報を取得
        User user = entityManager.find(User.class, userId);

        if (user == null) {

            throw new IllegalArgumentException(
                    "会員情報が存在しません。");
        }

        // 支払方法の確認
        if (paymentMethodId == null) {

            throw new IllegalArgumentException(
                    "支払方法を選択してください。");
        }

        // 支払方法を取得
        PaymentMethodMaster paymentMethod =
                entityManager.find(
                        PaymentMethodMaster.class,
                        paymentMethodId);

        if (paymentMethod == null) {

            throw new IllegalArgumentException(
                    "支払方法が正しくありません。");
        }

        // 配送先を変更していない場合は会員情報を使用
        if (shippingAddress == null) {

            shippingAddress = new HashMap<>();

            shippingAddress.put("name", user.getUserName());
            shippingAddress.put("phone", user.getPhone());
            shippingAddress.put("postalCode", user.getPostalCode());
            shippingAddress.put("prefecture", user.getPrefecture());
            shippingAddress.put("city", user.getCity());
            shippingAddress.put("address", user.getAddressLine());
        }

        // 配送先情報の必須項目チェック
        for (String key : List.of(
                "name",
                "phone",
                "postalCode",
                "prefecture",
                "city",
                "address")) {

            String value = shippingAddress.get(key);

            if (value == null || value.isBlank()) {

                throw new IllegalArgumentException(
                        "配送先情報が入力されていません。");
            }
        }

        // カート内の注文情報を確認
        for (CartOrderDto cartItem : cartItems) {

            if (cartItem == null
                    || cartItem.getSoupId() == null
                    || cartItem.getQuantity() == null
                    || cartItem.getQuantity() <= 0
                    || cartItem.getTotalPrice() == null
                    || cartItem.getTotalPrice() < 0
                    || cartItem.getTotalCalories() == null
                    || cartItem.getTotalCalories() < 0
                    || cartItem.getSubtotal() == null
                    || cartItem.getSubtotal() < 0
                    || cartItem.getSpicyLevelValue() == null
                    || cartItem.getSpicyLevelValue() < 0
                    || cartItem.getSpicyLevelValue() > 5
                    || cartItem.getIngredients() == null
                    || cartItem.getIngredients().isEmpty()) {

                throw new IllegalArgumentException(
                        "カート内の商品情報が正しくありません。");
            }

            if (cartItem.getSubtotal()
                    != (long) cartItem.getTotalPrice()
                    * cartItem.getQuantity()) {

                throw new IllegalArgumentException(
                        "注文金額が正しくありません。");
            }
        }

        // 初期注文ステータス（注文済み）
        OrderStatusMaster orderStatus =
                orderStatusMasterRepository.findById(1)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "注文ステータスが存在しません。"));

        // 初期配達ステータス（準備中）
        DeliveryStatusMaster deliveryStatus =
                deliveryStatusMasterRepository.findById(1)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "配達ステータスが存在しません。"));

        // 合計金額を計算
        int totalAmount = cartItems.stream()
                .mapToInt(CartOrderDto::getSubtotal)
                .sum();

        // 合計カロリーを計算
        int totalCalories = cartItems.stream()
                .mapToInt(item ->
                        item.getTotalCalories() * item.getQuantity())
                .sum();

        // 注文情報を作成
        Order order = new Order();

        order.setUser(user);
        order.setTotalCalories(totalCalories);
        order.setOrderDateTime(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentMethodName(
                paymentMethod.getPaymentMethodName());
        order.setOrderStatus(orderStatus);

        // ordersテーブルに保存
        order = orderRepository.save(order);

        // 注文料理を保存
        for (CartOrderDto cartItem : cartItems) {

            // スープ情報を取得
            Soup soup = entityManager.find(
                    Soup.class,
                    cartItem.getSoupId());

            // スープが存在しない、または削除済みの場合
            if (soup == null
                    || Boolean.TRUE.equals(soup.getIsDeleted())) {

                throw new IllegalArgumentException(
                        "注文できないスープが含まれています。");
            }

            // 注文料理情報を作成
            OrderDish orderDish = new OrderDish();

            orderDish.setOrder(order);
            orderDish.setSoup(soup);
            orderDish.setSoupName(soup.getSoupName());
            orderDish.setSoupCalories(soup.getCalories());
            orderDish.setSpicyLevel(
                    cartItem.getSpicyLevelValue());
            orderDish.setTotalPrice(
                    cartItem.getTotalPrice());
            orderDish.setBowlCalories(
                    cartItem.getTotalCalories());
            orderDish.setQuantity(
                    cartItem.getQuantity());
            orderDish.setSubtotal(
                    cartItem.getSubtotal());

            // order_dishesテーブルに保存
            orderDish = orderDishRepository.save(orderDish);

            // 注文料理の具材を保存
            for (CartIngredientDto cartIngredient
                    : cartItem.getIngredients()) {

                // 具材情報の確認
                if (cartIngredient == null
                        || cartIngredient.getIngredientId() == null
                        || cartIngredient.getQuantity() == null
                        || cartIngredient.getQuantity() <= 0
                        || cartIngredient.getUnitPrice() == null
                        || cartIngredient.getUnitPrice() < 0
                        || cartIngredient.getCalories() == null
                        || cartIngredient.getCalories() < 0) {

                    throw new IllegalArgumentException(
                            "具材情報が正しくありません。");
                }

                // 食材情報を取得
                Ingredient ingredient = entityManager.find(
                        Ingredient.class,
                        cartIngredient.getIngredientId());

                // 食材が存在しない、または削除済みの場合
                if (ingredient == null
                        || Boolean.TRUE.equals(
                                ingredient.getIsDeleted())) {

                    throw new IllegalArgumentException(
                            "注文できない食材が含まれています。");
                }

                // 注文料理食材情報を作成
                OrderDishIngredient orderDishIngredient =
                        new OrderDishIngredient();

                orderDishIngredient.setOrderDish(orderDish);
                orderDishIngredient.setIngredient(ingredient);

                orderDishIngredient.setIngredientName(
                        ingredient.getIngredientName());

                orderDishIngredient.setCalories(
                        cartIngredient.getCalories());

                orderDishIngredient.setQuantity(
                        cartIngredient.getQuantity());

                orderDishIngredient.setUnitPrice(
                        cartIngredient.getUnitPrice());

                // 1選択あたり50g
                orderDishIngredient.setWeightGrams(50);

                // order_dish_ingredientsテーブルに保存
                orderDishIngredientRepository.save(
                        orderDishIngredient);
            }
        }

        // 配達情報を作成
        Delivery delivery = new Delivery();

        delivery.setOrder(order);
        delivery.setDeliveryStatus(deliveryStatus);

        delivery.setOrderUserName(
                shippingAddress.get("name"));

        delivery.setPhone(
                shippingAddress.get("phone"));

        delivery.setPostalCode(
                shippingAddress.get("postalCode"));

        delivery.setPrefecture(
                shippingAddress.get("prefecture"));

        delivery.setCity(
                shippingAddress.get("city"));

        delivery.setAddressLine(
                shippingAddress.get("address"));

     // deliveriesテーブルに保存
        deliveryRepository.save(delivery);

        // 注文確定後にDBのカート内容を削除
        cartService.clearCart(userId);

        // 保存した注文IDを返す
        return order.getOrderId();
    }

    /**
     * 配達ステータスと注文ステータスを更新する
     *
     * @param deliveryDto 配達情報DTO
     * @return エラーメッセージ（正常終了時はnull）
     */
    @Transactional
    public String updateDeliveryStatus(DeliveryDto deliveryDto) {

        // 注文IDを取得
        Integer orderId = deliveryDto.getOrderId();

        // 配達ステータスIDを取得
        Integer deliveryStatusId =
                deliveryDto.getDeliveryStatusId();

        // 注文IDの入力チェック
        if (orderId == null || orderId <= 0) {

            return "注文IDが正しくありません。";
        }

        // 配達ステータスIDの入力チェック
        if (deliveryStatusId == null) {

            return "配達ステータスを選択してください。";
        }

        // 注文情報を取得
        Order order =
                orderRepository.findById(orderId).orElse(null);

        if (order == null) {

            return "注文情報が存在しません。";
        }

        // 配達情報を取得
        Delivery delivery =
                deliveryRepository.findByOrder_OrderId(orderId);

        if (delivery == null) {

            return "配達情報が存在しません。";
        }

        // 配達ステータスを取得
        DeliveryStatusMaster deliveryStatus =
                deliveryStatusMasterRepository
                        .findById(deliveryStatusId)
                        .orElse(null);

        if (deliveryStatus == null) {

            return "配達ステータスが正しくありません。";
        }

        // 対応する注文ステータスIDを設定
        Integer orderStatusId;

        switch (deliveryStatusId) {

            case 1:
                // 準備中 → 調理中
                orderStatusId = 2;
                break;

            case 2:
                // 配達中 → 配達中
                orderStatusId = 3;
                break;

            case 3:
                // 配達完了 → 配達完了
                orderStatusId = 4;
                break;

            case 4:
                // キャンセル → キャンセル
                orderStatusId = 5;
                break;

            default:
                return "配達ステータスが正しくありません。";
        }

        // 注文ステータスを取得
        OrderStatusMaster orderStatus =
                orderStatusMasterRepository
                        .findById(orderStatusId)
                        .orElse(null);

        if (orderStatus == null) {

            return "注文ステータスが存在しません。";
        }

        // 配達ステータスを設定
        delivery.setDeliveryStatus(deliveryStatus);

        // 注文ステータスを設定
        order.setOrderStatus(orderStatus);

        // 配達情報を更新
        deliveryRepository.save(delivery);

        // 注文情報を更新
        orderRepository.save(order);

        return null;
    }
}