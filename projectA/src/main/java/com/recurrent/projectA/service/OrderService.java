
package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recurrent.projectA.dto.DeliveryDto;
import com.recurrent.projectA.dto.OrderDishDto;
import com.recurrent.projectA.dto.OrderDishIngredientDto;
import com.recurrent.projectA.dto.OrderDto;
import com.recurrent.projectA.entity.Delivery;
import com.recurrent.projectA.entity.DeliveryStatusMaster;
import com.recurrent.projectA.entity.Order;
import com.recurrent.projectA.entity.OrderDish;
import com.recurrent.projectA.entity.OrderDishIngredient;
import com.recurrent.projectA.entity.OrderStatusMaster;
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

    /**
     * コンストラクタインジェクション
     */
    public OrderService(
            OrderRepository orderRepository,
            OrderDishRepository orderDishRepository,
            OrderDishIngredientRepository orderDishIngredientRepository,
            DeliveryRepository deliveryRepository,
            DeliveryStatusMasterRepository deliveryStatusMasterRepository,
            OrderStatusMasterRepository orderStatusMasterRepository) {

        this.orderRepository = orderRepository;
        this.orderDishRepository = orderDishRepository;
        this.orderDishIngredientRepository = orderDishIngredientRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryStatusMasterRepository = deliveryStatusMasterRepository;
        this.orderStatusMasterRepository = orderStatusMasterRepository;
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
            orderDto.setOrderStatusId(order.getOrderStatus().getOrderStatusId());
            orderDto.setOrderStatusName(order.getOrderStatus().getOrderStatusName());

            // 注文料理DTOリストを生成
            List<OrderDishDto> orderDishDtos = new ArrayList<>();

            List<OrderDish> orderDishs =
                    orderDishRepository.findByOrder_OrderId(order.getOrderId());

            for (OrderDish orderDish : orderDishs) {

                OrderDishDto orderDishDto = new OrderDishDto();

                orderDishDto.setOrderDishId(orderDish.getOrderDishId());
                orderDishDto.setSoupId(orderDish.getSoup().getSoupId());
                orderDishDto.setSoupName(orderDish.getSoup().getSoupName());
                orderDishDto.setSoupCalories(orderDish.getSoupCalories());
                orderDishDto.setSpyceLevel(orderDish.getSpicyLevel());
                orderDishDto.setTotalPrice(orderDish.getTotalPrice());
                orderDishDto.setBowlCalories(orderDish.getBowlCalories());
                orderDishDto.setQuantity(orderDish.getQuantity());
                orderDishDto.setSubtotal(orderDish.getSubtotal());

                // 注文料理食材DTOリストを生成
                List<OrderDishIngredientDto> ingredientDtos = new ArrayList<>();

                List<OrderDishIngredient> ingredients =
                        orderDishIngredientRepository.findByOrderDish_OrderDishId(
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
                    ingredientDto.setCalories(ingredient.getCalories());
                    ingredientDto.setQuantity(ingredient.getQuantity());
                    ingredientDto.setUnitPrice(ingredient.getUnitPrice());
                    ingredientDto.setWeightGrams(ingredient.getWeightGrams());

                    ingredientDtos.add(ingredientDto);
                }

                orderDishDto.setOrderDishIngredients(ingredientDtos);
                orderDishDtos.add(orderDishDto);
            }

            orderDto.setOrderDishDtos(orderDishDtos);

            // 配達情報を取得
            Delivery delivery =
                    deliveryRepository.findByOrder_OrderId(order.getOrderId());

            if (delivery != null) {

                DeliveryDto deliveryDto = new DeliveryDto();

                deliveryDto.setDeliveryId(delivery.getDeliveryId());
                deliveryDto.setOrderId(delivery.getOrder().getOrderId());
                deliveryDto.setDeliveryStatusId(
                        delivery.getDeliveryStatus().getDeliveryStatusId());
                deliveryDto.setDeliveryStatusName(
                        delivery.getDeliveryStatus().getDeliveryStatusName());
                deliveryDto.setOrderUserName(delivery.getOrderUserName());
                deliveryDto.setPostalCode(delivery.getPostalCode());
                deliveryDto.setPrefecture(delivery.getPrefecture());
                deliveryDto.setCity(delivery.getCity());
                deliveryDto.setAddressLine(delivery.getAddressLine());
                deliveryDto.setPhone(delivery.getPhone());
                deliveryDto.setDepartureAt(delivery.getDepartureAt());
                deliveryDto.setCompletedAt(delivery.getCompletedAt());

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
     * 配達ステータスと注文ステータスを更新する。
     *
     * @param deliveryDto 配達情報DTO
     * @return エラーメッセージ（正常終了時はnull）
     */
    @Transactional
    public String updateDeliveryStatus(DeliveryDto deliveryDto) {

        // 注文IDを取得
        Integer orderId = deliveryDto.getOrderId();

        // 配達ステータスIDを取得
        Integer deliveryStatusId = deliveryDto.getDeliveryStatusId();

        // 注文IDの入力チェック
        if (orderId == null || orderId <= 0) {
            return "注文IDが正しくありません。";
        }

        // 配達ステータスIDの入力チェック
        if (deliveryStatusId == null) {
            return "配達ステータスを選択してください。";
        }

        // 注文情報を取得
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            return "注文情報が存在しません。";
        }

        // 配達情報を取得
        Delivery delivery = deliveryRepository.findByOrder_OrderId(orderId);

        if (delivery == null) {
            return "配達情報が存在しません。";
        }

        // 配達ステータスを取得
        DeliveryStatusMaster deliveryStatus = deliveryStatusMasterRepository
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
        OrderStatusMaster orderStatus = orderStatusMasterRepository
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
