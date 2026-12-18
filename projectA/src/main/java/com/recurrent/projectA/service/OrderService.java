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
	 * 
	 * @param orderRepository
	 * @param orderDishRepository
	 * @param orderDishIngredientRepository
	 * @param deliveryRepository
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
	 * 
	 * @return
	 */
	public List<OrderDto> findAll() {

		// 注文DTOリストを生成
		List<OrderDto> orderDtos = new ArrayList<>();

		List<Order> orders = orderRepository.findAll();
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

			List<OrderDish> orderDishs = orderDishRepository.findByOrder_OrderId(order.getOrderId());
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
				List<OrderDishIngredientDto> orderDishIngredientDtos = new ArrayList<>();

				List<OrderDishIngredient> orderDishIngredients = orderDishIngredientRepository
						.findByOrderDish_OrderDishId(orderDish.getOrderDishId());
				for (OrderDishIngredient orderDishIngredient : orderDishIngredients) {
					OrderDishIngredientDto orderDishIngredientDto = new OrderDishIngredientDto();
					orderDishIngredientDto.setOrderDishIngredientId(orderDishIngredient.getOrderDishIngredientId());
					orderDishIngredientDto.setIngredientId(orderDishIngredient.getIngredient().getIngredientId());
					orderDishIngredientDto.setIngredientName(orderDishIngredient.getIngredient().getIngredientName());
					orderDishIngredientDto.setCalories(orderDishIngredient.getCalories());
					orderDishIngredientDto.setQuantity(orderDishIngredient.getQuantity());
					orderDishIngredientDto.setUnitPrice(orderDishIngredient.getUnitPrice());
					orderDishIngredientDto.setWeightGrams(orderDishIngredient.getWeightGrams());

					// 注文料理食材DTOをリストに追加
					orderDishIngredientDtos.add(orderDishIngredientDto);
				}

				// 注文料理食材DTOリストを注文料理DTOに設定
				orderDishDto.setOrderDishIngredients(orderDishIngredientDtos);

				// 注文料理DTOをリストに追加
				orderDishDtos.add(orderDishDto);
			}
			// 注文料理DTOリストを注文DTOに設定
			orderDto.setOrderDishDtos(orderDishDtos);

			Delivery delivery = deliveryRepository.findByOrder_OrderId(order.getOrderId());

			DeliveryDto deliveryDto = new DeliveryDto();

			deliveryDto.setDeliveryId(delivery.getDeliveryId());
			deliveryDto.setOrderId(delivery.getOrder().getOrderId());
			deliveryDto.setDeliveryStatusId(delivery.getDeliveryStatus().getDeliveryStatusId());
			deliveryDto.setDeliveryStatusName(delivery.getDeliveryStatus().getDeliveryStatusName());
			deliveryDto.setOrderUserName(delivery.getOrderUserName());
			deliveryDto.setPostalCode(delivery.getPostalCode());
			deliveryDto.setPrefecture(delivery.getPrefecture());
			deliveryDto.setCity(delivery.getCity());
			deliveryDto.setAddressLine(delivery.getAddressLine());
			deliveryDto.setPhone(delivery.getPhone());
			deliveryDto.setDepartureAt(delivery.getDepartureAt());
			deliveryDto.setCompletedAt(delivery.getCompletedAt());

			orderDto.setDeliveryDto(deliveryDto);

			// 注文DTOをリストに追加
			orderDtos.add(orderDto);
		}

		return orderDtos;
	}

	/**
	 * 注文IDを注文情報をDTO化して取得
	 * 
	 * @param Integer id
	 * @return
	 */
	public OrderDto findByOrderId(Integer id) {

		Order order = orderRepository.findById(id).orElse(null);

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

		List<OrderDish> orderDishs = orderDishRepository.findByOrder_OrderId(order.getOrderId());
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
			List<OrderDishIngredientDto> orderDishIngredientDtos = new ArrayList<>();

			List<OrderDishIngredient> orderDishIngredients = orderDishIngredientRepository
					.findByOrderDish_OrderDishId(orderDish.getOrderDishId());
			for (OrderDishIngredient orderDishIngredient : orderDishIngredients) {
				OrderDishIngredientDto orderDishIngredientDto = new OrderDishIngredientDto();
				orderDishIngredientDto.setOrderDishIngredientId(orderDishIngredient.getOrderDishIngredientId());
				orderDishIngredientDto.setIngredientId(orderDishIngredient.getIngredient().getIngredientId());
				orderDishIngredientDto.setIngredientName(orderDishIngredient.getIngredient().getIngredientName());
				orderDishIngredientDto.setCalories(orderDishIngredient.getCalories());
				orderDishIngredientDto.setQuantity(orderDishIngredient.getQuantity());
				orderDishIngredientDto.setUnitPrice(orderDishIngredient.getUnitPrice());
				orderDishIngredientDto.setWeightGrams(orderDishIngredient.getWeightGrams());

				// 注文料理食材DTOをリストに追加
				orderDishIngredientDtos.add(orderDishIngredientDto);
			}

			// 注文料理食材DTOリストを注文料理DTOに設定
			orderDishDto.setOrderDishIngredients(orderDishIngredientDtos);

			// 注文料理DTOをリストに追加
			orderDishDtos.add(orderDishDto);

			Delivery delivery = deliveryRepository.findByOrder_OrderId(order.getOrderId());

			DeliveryDto deliveryDto = new DeliveryDto();

			deliveryDto.setDeliveryId(delivery.getDeliveryId());
			deliveryDto.setOrderId(delivery.getOrder().getOrderId());
			deliveryDto.setDeliveryStatusId(delivery.getDeliveryStatus().getDeliveryStatusId());
			deliveryDto.setDeliveryStatusName(delivery.getDeliveryStatus().getDeliveryStatusName());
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
		// 注文料理DTOリストを注文DTOに設定
		orderDto.setOrderDishDtos(orderDishDtos);

		return orderDto;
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
