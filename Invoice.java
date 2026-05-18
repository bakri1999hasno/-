package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "invoices", indexes = {
        @Index(name = "idx_order_id", columnList = "orderId"),
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_invoice_number", columnList = "invoiceNumber"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "createdAt")
})
@Data
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // رقم فاتورة فريد (مثل INV-2024-001234)
    @Column(unique = true, nullable = false)
    private String invoiceNumber;
    private LocalDateTime generatedAt;
    // رقم الطلب المرتبط
    @Column(nullable = false)
    private Long orderId;

    // رقم المستخدم
    @Column(nullable = false)
    private Long userId;

    // ========== تفاصيل المبالغ ==========

    @Column(nullable = false)
    private Double subtotal;           // المجموع قبل الخصم والضريبة

    private Double discountAmount = 0.0;   // قيمة الخصم
    private String discountCode;           // كود الخصم المستخدم

    private Double taxAmount = 0.0;        // قيمة الضريبة
    private Double taxRate = 0.15;         // نسبة الضريبة (15%)

    private Double shippingCost = 0.0;     // تكلفة الشحن
    private Double finalAmount;            // المبلغ النهائي بعد الخصم والضريبة والشحن

    // ========== معلومات الدفع ==========

    private String paymentMethod;          // WALLET, CREDIT_CARD, CASH
    private String transactionId;          // رقم عملية الدفع
    private LocalDateTime paymentDate;     // تاريخ الدفع

    // ========== معلومات الفاتورة ==========

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.PENDING;

    private String billingAddress;         // عنوان الفواتير
    private String billingEmail;           // البريد الإلكتروني للفاتورة
    private String billingPhone;           // رقم الهاتف للفاتورة
    private String billingTaxId;           // الرقم الضريبي (إن وجد)

    // ========== روابط الملفات ==========

    private String pdfUrl;                 // رابط ملف PDF
    private String qrCodeUrl;              // رابط QR Code
    private String qrCodeData;             // بيانات QR Code (نص)

    // ========== معلومات إضافية ==========

    private String notes;                  // ملاحظات على الفاتورة
    private String metadata;               // بيانات إضافية بصيغة JSON

    private Integer retryCount = 0;        // عدد محاولات إعادة إرسال الفاتورة
    private String errorMessage;           // رسالة الخطأ إن وجد

    // ========== التواقيت الزمنية ==========

    @CreationTimestamp
    private LocalDateTime createdAt;       // تاريخ إنشاء الفاتورة

    @UpdateTimestamp
    private LocalDateTime updatedAt;       // تاريخ آخر تحديث

    private LocalDateTime sentAt;          // تاريخ إرسال الفاتورة
    private LocalDateTime paidAt;          // تاريخ الدفع

    // ========== قفل متفائل ==========
    @Version
    private Integer version;

    // ========== Enum لحالات الفاتورة ==========
    public enum InvoiceStatus {
        PENDING,      // قيد الانتظار
        GENERATED,    // تم إنشاؤها
        SENT,         // تم إرسالها
        PAID,         // تم الدفع
        CANCELLED,    // ملغية
        OVERDUE       // متأخرة
    }

    // ========== دوال مساعدة ==========

    @Transient
    public boolean isPaid() {
        return status == InvoiceStatus.PAID;
    }

    @Transient
    public boolean isOverdue() {
        return status == InvoiceStatus.OVERDUE;
    }

    @Transient
    public String getFormattedInvoiceNumber() {
        return invoiceNumber;
    }
}
