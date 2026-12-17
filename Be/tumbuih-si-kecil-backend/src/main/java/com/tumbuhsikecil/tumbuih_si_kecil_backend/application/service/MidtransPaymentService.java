package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CreatePaymentResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.entity.SubscriptionOrderEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.repository.SubscriptionOrderDataRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.script.ScriptException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class MidtransPaymentService {

    @Value("${midtrans.server-key}")
    private String serverKey;

    @Value("${midtrans.snap-url}")
    private String snapUrl;

     private final SubscriptionOrderDataRepository orderRepository;
     private final UserRepository userRepository;
     private final RestClient restClient;

     public MidtransPaymentService(
             SubscriptionOrderDataRepository orderRepository,
             UserRepository userRepository,
             @Value("${midtrans.server-key}") String serverKey,
             @Value("${midtrans.snap-url}") String snapUrl)
      {
          if (serverKey == null || serverKey.isBlank()) {
              throw new IllegalStateException("MIDTRANS_SERVER_KEY wajib di set. Aplikasi tidak boleh start tanpa server key.");
          }
         this.orderRepository = orderRepository;
         this.userRepository = userRepository;
         this.restClient = RestClient.builder().build();
     }

     public CreatePaymentResponse createTransaction(UUID userId) {
         User user = userRepository.findById(userId).orElseThrow(
                 () -> new RuntimeException("User not found!")
         );

         String orderId = "VIP-" + System.currentTimeMillis();
         long amount = 99000L; // Biaya VIP

         Map<String, Object> requestBody = getRequestBody(orderId, amount, user);

         // Basic Autth Header
         String authHeader = "Basic " +
                 Base64.getEncoder().encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));

         // Panggil Midtrans Snap API
         Map<?, ?> response = restClient.post()
                 .uri(snapUrl)
                 .header("Authorization", authHeader)
                 .contentType(MediaType.APPLICATION_JSON)
                 .body(requestBody)
                 .retrieve()
                 .body(Map.class);

         String snapToken = (String) response.get("snap_token");
         String redirectUrl = (String) response.get("redirect_url");

         SubscriptionOrderEntity order = new SubscriptionOrderEntity(
                 UUID.randomUUID(),
                 userId,
                 orderId,
                 amount,
                 "PENDING",
                 snapToken,
                 redirectUrl
         );

         orderRepository.save(order);

         return new CreatePaymentResponse(orderId, amount, snapToken, redirectUrl);
     }

     public void handleMidtransNotification(Map<String, Object> payload){
         String orderId = (String) payload.get("order_id");
         String statusCode =  (String) payload.get("status_code");
         String grossAmount = (String) payload.get("gross_amount");
         String signatureKey = (String) payload.get("signature_key");
         String transactionStatus = (String) payload.get("transaction_status");
         String paymentType = (String) payload.get("payment_type");

         // verifikasi signature Key
         String expectedSignature = hashSha512(orderId + statusCode + grossAmount + serverKey);
         if (!expectedSignature.equalsIgnoreCase(signatureKey)) {
             throw new SecurityException("Invalid Signature Key from Midtrans Webhook");
         }

         SubscriptionOrderEntity order = orderRepository.findByOrderId(orderId).orElseThrow(
                 () -> new IllegalArgumentException("Order tidak ditemukan: " + orderId)
         );

         order.setPaymentType(paymentType);

         if ("settlement".equalsIgnoreCase(transactionStatus) || "capture".equalsIgnoreCase(transactionStatus)) {
             order.setStatus("SETTLEMENT");
             order.setPaidAt(LocalDateTime.now());
             orderRepository.save(order);


             User user = userRepository.findById(order.getUserId()).orElseThrow(
                     () -> new RuntimeException("User not found!")
             );
             user.setPremium(true);
             userRepository.save(user);
         } else if ("expire".equalsIgnoreCase(transactionStatus)) {
             order.setStatus("EXPIRED");
             orderRepository.save(order);
         } else if ("cancel".equalsIgnoreCase(transactionStatus)) {
             order.setStatus("CANCELLED");
             orderRepository.save(order);
         }


     }

     private String hashSha512(String input) {
         try {
             MessageDigest md = MessageDigest.getInstance("SHA-512");
             byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
             StringBuilder sb = new StringBuilder();
             for (Byte b : bytes) {
                 sb.append(String.format("%02x", b));
             }
             return sb.toString();
         } catch (Exception e) {
             throw  new RuntimeException("Gagal menghitung SHA-512");
         }
     }

    private static @NonNull Map<String, Object> getRequestBody(String orderId, long amount, User user) {
        Map<String, Object> transactionDetails = Map.of(
                "order_id", orderId,
                "gross_amount", amount
        );

        Map<String, Object> customerDetails = Map.of(
                "first_name", user.getFullName(),
                "email", user.getEmail()
        );

        Map<String, Object> itemDetails = Map.of(
                "id", "VIP_YEARLY",
                "price", amount,
                "quantity", 1,
                "name", "Langganan Tumbuh si Kecil VIP 1 Tahun"
        );

        Map<String, Object> requesttBody = Map.of(
                "transaction_details", transactionDetails,
                "customer_details", customerDetails,
                "item_details", itemDetails
        );
        return requesttBody;
    }
}
