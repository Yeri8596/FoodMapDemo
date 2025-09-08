package com.ispan.foodmap_final.service;

import java.text.SimpleDateFormat;
import java.util.Hashtable;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.dto.order.OrderResponseDto;

import ecpay.payment.integration.AllInOne;
import ecpay.payment.integration.domain.AioCheckOutALL;

@Service
public class EcpayService {

	@Autowired
	private OrderService orderService;

	@Autowired
	private Hashids hashids;

	// 產生付款表單
	public String ecpayCheckout(String hashId) {
			
			Optional<OrderResponseDto> opOrder = orderService.findOrdersByOrderId(hashId);
			OrderResponseDto dto = new OrderResponseDto();
			if (opOrder.isPresent()) {
				dto = opOrder.get();
				dto.getOrderTotalAmount();
			}

//		System.out.println("ecpayCheckout內層" + orderId);
//		String uuId = UUID.randomUUID().toString().replace("-", "");

//		String orderString = String.valueOf(orderId);

		AllInOne all = new AllInOne("");

		AioCheckOutALL obj = new AioCheckOutALL();

		// MerchantTradeNo : 必填 特店訂單編號 (不可重複，因此需要動態產生)
		obj.setMerchantTradeNo(new String("FoodMapWebSite" + hashId));

		obj.setMerchantTradeDate(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new java.util.Date()));

		obj.setTotalAmount(String.valueOf(dto.getOrderTotalAmount()));

		// 交易描述 必填
		obj.setTradeDesc("test Description");

		obj.setItemName(dto.getOrderDetails().get(0).getProductName());
		// 交易結果回傳網址，只接受 https 開頭的網站，可以使用 ngrok
		obj.setReturnURL("https://22a959c4e233.ngrok-free.app/api/payment/return");
		// OrderResultURL : 選填 消費者完成付費後。重新導向的位置
//		obj.setOrderResultURL("https://a3c48bcfd745.ngrok-free.app/api/payment/result");
		obj.setNeedExtraPaidInfo("N");

		// 回傳form訂單 並自動將使用者導到 綠界
		String form = all.aioCheckOut(obj, null);
		System.out.println(form);

		return form;

	}

	/**
	 * 驗證綠界回傳的 CheckMacValue
	 * 
	 * @param params 綠界回傳的參數 Map
	 * @return true 如果 CheckMacValue 驗證成功，false 則否
	 */
	public boolean verifyEcpayReturn(Map<String, String> params) {

		// AllInOne 物件將自動從 payment_conf.xml 載入 HashKey 和 HashIV
		AllInOne all = new AllInOne(""); // 傳入空字串表示使用預設設定檔路徑

		// 將 Map 轉換為 Hashtable，因為 compareCheckMacValue 接受 Hashtable
		Hashtable<String, String> hsParams = new Hashtable<>(params);
		try {
			boolean isMacValueTrue = all.compareCheckMacValue(hsParams);
			if (isMacValueTrue) {
				System.out.println("CheckMacValue 驗證成功！");
				return true;

			} else {
				System.err.println("CheckMacValue 驗證失敗: 計算值與綠界回傳值不符。");
				return false;
			}

		} catch (Exception e) {
			System.err.println("驗證過程中發生未知錯誤: " + e.getMessage());
			return false;
		}
	}

}
