package com.ispan.foodmap_final.controller;

import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.service.EcpayService;
import com.ispan.foodmap_final.service.OrderService;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/payment")
public class EcpayContoller {

	@Autowired
	private EcpayService ecpayService;

	@Autowired
	private OrderService orderService;

	/**
	 * ✅ 按下「立即付款」時 根據orderId產生綠界付款表單（HTML）並返回給前端， 前端收到 HTML 表單後會自動送出導向綠界金流畫面。
	 *
	 * @param orderId 訂單 ID
	 * @return HTML Form 字串（會自動 submit 至綠界）
	 */
	
	@PostMapping("/ecpayCheckout/{orderId}")
	public String ecpayCheckout(@PathVariable Integer orderId) {
		System.out.println("ecpayCheckout" + orderId);
		String aioCheckOutAllForm = ecpayService.ecpayCheckout(orderId);

		return aioCheckOutAllForm;
	}

	/**
	 * ✅ 綠界付款完成後，會導回這個 API 「ResultURL」：使用者付款完成後，瀏覽器畫面會跳回這裡。
	 * 
	 * @param body 綠界 POST 回傳的資訊（可忽略）
	 * @return 302 redirect 到任意網址
	 */
	
//	@PostMapping("/result")
//	public ResponseEntity<String> ecpayResult(@RequestBody String body) {
////		System.out.println("ecpay result " + System.currentTimeMillis());
////		System.out.println("body " + body);	
//
//		String redirectHtml = 
//				"<html><head><title>Redirecting...</title></head><body>" 
//				+ "<h1>付款成功，正在導向頁面...</h1>"
//				+ "<script type='text/javascript'>" 
//				+ "setTimeout(function(){"
//				+ "  window.location.href = 'http://localhost:5173';" 
//				+ "}, 500);" // 延遲 500 毫秒後導向
//				+ "</script>" + "</body></html>";
//
//		// 回傳 HTML 內容，並設定正確的 Content-Type
//		HttpHeaders headers = new HttpHeaders();
//		headers.add("Content-Type", "text/html; charset=UTF-8");
//
//		return new ResponseEntity<>(redirectHtml, headers, HttpStatus.OK);

//		System.out.println("導向付款成功頁面：");
//		HttpHeaders headers = new HttpHeaders();
//		String targetFrontendUrl = "http://localhost:5173/cart/checkoutOK";
//		headers.add("Location", targetFrontendUrl);
//		// 缺乏解析body內的資料得到orderId，現在可重新導向頁面但會要求登入
//		
//		return new ResponseEntity<>(headers, HttpStatus.FOUND);
//	}

	/**
	 * ✅ 綠界後台通知（Server to Server） 「ReturnURL」：綠界會在付款成功後呼叫markAsPaid 更新訂單狀態為「已付款」。
	 * 流程： 1. 解析 merchantTradeNo 中的 orderId 2. 如果付款成功（RtnCode = 1）就呼叫 service
	 * 更新狀態
	 *
	 * @param params 綠界回傳的所有參數（包含 MerchantTradeNo, RtnCode 等）
	 * @return 必須回傳 "1|OK" 告訴綠界你成功收到並處理
	 */
	@PostMapping("/return")
	public String ecpayReturn(@RequestParam Map<String, String> params) {

		boolean chechMacValue = ecpayService.verifyEcpayReturn(params);

		params.forEach((k, v) -> System.out.println(k + " = " + v));

		if (chechMacValue) {
			System.out.println("綠界return 成功收到:");
			String merchantTradeNo = params.get("MerchantTradeNo");
			String rtnCode = params.get("RtnCode");

			if ("1".equals(rtnCode) && merchantTradeNo != null && merchantTradeNo.startsWith("FoodMapWebSite")) {
				try {
					System.out.println(merchantTradeNo);
					System.out.println(rtnCode);
					Integer orderId = Integer.valueOf(merchantTradeNo.replace("FoodMapWebSite", "")); // 前綴sasa要調整
																										// 因為merchantTradeNo
																										// 超過integer長度
					orderService.markAsPaid(orderId);

					System.out.println("✅ 已將 orderId " + orderId + " 設為 Paid");

				} catch (Exception e) {
					System.out.println("❌ 無法解析 orderId 或更新失敗：" + e.getMessage());
				}
			}
		} else {
			System.out.println("綠界回傳資料不正確");
		}

		return "1|OK";
	}

}
