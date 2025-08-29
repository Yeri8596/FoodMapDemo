package com.ispan.foodmap_final.utils;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import jakarta.annotation.PostConstruct;

@Component
public class JwtUtil {
	@Value("${jwt.token.expire}")
	private long expire;

	@Value("${jwt.secret}") // 新增：讀取 application.properties 的 jwt.secret
	private String secret;

	private String issuer = "ispan";
	private byte[] sharedKey; // 用在簽章

	@PostConstruct
	public void init() {
		// 修改：改成用設定檔的 secret，而不是 SecureRandom 亂數
		sharedKey = secret.getBytes(StandardCharsets.UTF_8);
	}

	// 修改：改成接收 userId + userType，而不是單一 JSON string
	public String createToken(Integer userId, String userType) {
		Instant now = Instant.now();
		Instant expireAt = now.plusSeconds(this.expire * 60);
		try {
			JWSSigner signer = new MACSigner(sharedKey);

			// 修改：用 claim 存 userId / userType，不再塞進 subject
			JWTClaimsSet claimsSet = new JWTClaimsSet.Builder().issuer(issuer).issueTime(Date.from(now))
					.expirationTime(Date.from(expireAt)).claim("userId", userId) // userId 放在 claim
					.claim("userType", userType) // userType 放在 claim
					.build();

			SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS512), claimsSet);
			signedJWT.sign(signer);

			return signedJWT.serialize();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	// 修改：回傳完整 claims，而不是只回 subject
	public JWTClaimsSet validateToken(String token) {
		try {
			JWSVerifier verifier = new MACVerifier(sharedKey);
			SignedJWT signedJWT = SignedJWT.parse(token);
			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();

			if (signedJWT.verify(verifier) && new Date().before(claimsSet.getExpirationTime())) {
				return claimsSet; // 直接回傳整個 claims
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

//	@Value("${jwt.token.expire}")
//	private long expire;
//	private String issuer = "ispan";
//	private byte[] sharedKey; // 用在簽章
//
//	@PostConstruct
//	public void init() {
//		// 需要長度是512-bit的金鑰以便使用HS512演算法
//		sharedKey = new byte[64];
//
//		// TODO：可以使用其他方式產生金鑰內容
//		SecureRandom secureRandom = new SecureRandom();
//		secureRandom.nextBytes(sharedKey);
//	}
//
//	public String createToken(String data) {
//		Instant now = Instant.now();
//		Instant expire = now.plusSeconds(this.expire * 60);
//		try {
//			// 建立HMAC signer
//			JWSSigner signer = new MACSigner(sharedKey);
//
//			// 準備JWT主體
//			JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
//					.issuer(issuer)
//					.issueTime(Date.from(now))
//					.expirationTime(Date.from(expire))
//					.subject(data)
//					.build();
//
//			// 建立HMAC保護的JWT
//			SignedJWT signedJWT = new SignedJWT(
//					new JWSHeader(JWSAlgorithm.HS512),
//					claimsSet);
//			signedJWT.sign(signer);
//
//			// 產生Token
//			return signedJWT.serialize();
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return null;
//	}
//
//	public String validateToken(String token) {
//		try {
//			// 建立HMAC verifier
//			JWSVerifier verifier = new MACVerifier(sharedKey);
//
//			// 解析JWS
//			SignedJWT signedJWT = SignedJWT.parse(token);
//			JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
//
//			if (signedJWT.verify(verifier) && new Date().before(claimsSet.getExpirationTime())) {
//				String subject = claimsSet.getSubject();
//				return subject;
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return null;
//	}
}