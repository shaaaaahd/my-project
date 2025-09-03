package org.example;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.example.model.Bill;
import org.example.model.Payment;
import org.example.model.BankAccount;
import org.example.model.Ado.BillDAO;
import org.example.model.Ado.PaymentDAO;
import org.example.model.Ado.BankAccountDAO;
import org.example.model.Service;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        BillDAO billDAO = new BillDAO();
        PaymentDAO paymentDAO = new PaymentDAO();
        BankAccountDAO bankDAO = new BankAccountDAO();

        Javalin app = Javalin.create().start(7070);

        app.before(ctx -> {
            ctx.header("Access-Control-Allow-Origin", "*");
            ctx.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            ctx.header("Access-Control-Allow-Headers", "Content-Type");
        });

        app.options("/*", ctx -> ctx.status(204));

        // ===== Bills Endpoints =====

        app.post("/bills", ctx -> {
            UUID userId = UUID.fromString(ctx.formParam("userId"));
            UUID billerId = UUID.fromString(ctx.formParam("billerId"));
            UUID serviceId = UUID.fromString(ctx.formParam("serviceId"));
            String accountReference = ctx.formParam("accountReference");
            BigDecimal amount = new BigDecimal(ctx.formParam("amount"));
            LocalDate dueDate = LocalDate.parse(ctx.formParam("dueDate"));
            String status = "unpaid";
            LocalDateTime createdAt = LocalDateTime.now();

            Bill bill = new Bill(UUID.randomUUID(), userId, billerId, serviceId, accountReference, amount, dueDate, status, createdAt);

            try {
                billDAO.addBill(bill);
                ctx.status(201).result("Bill created successfully");
            } catch (Exception e) {
                ctx.status(500).result("Error creating bill: " + e.getMessage());
            }
        });

        app.get("/bills/{accountReference}", ctx -> {
            String accountReference = ctx.pathParam("accountReference");
            try {
                Bill bill = billDAO.getBillByAccountReference(accountReference);
                if (bill != null) ctx.json(bill);
                else ctx.status(404).result("Bill not found");
            } catch (Exception e) {
                ctx.status(500).result("Error fetching bill: " + e.getMessage());
            }
        });

        // دفع الفاتورة مع التحقق من رصيد الحساب البنكي
        app.post("/bills/{accountReference}/pay", ctx -> {
            String accountReference = ctx.pathParam("accountReference");
            UUID userId = UUID.fromString(ctx.formParam("userId"));
            String cardNumber = ctx.formParam("cardNumber");
            String cardExpiry = ctx.formParam("cardExpiry");
            String cvv = ctx.formParam("cvv");

            try {
                Bill bill = billDAO.getBillByAccountReference(accountReference);
                if (bill == null) {
                    ctx.status(404).result("Bill not found");
                    return;
                }

                if (bill.getStatus().equals("paid")) {
                    ctx.status(400).result("Bill already paid");
                    return;
                }

                // البحث عن الحساب بناءً على بيانات البطاقة
                BankAccount bankAccount = bankDAO.getBankAccountByCardDetails(userId, cardNumber, cardExpiry, cvv);
                if (bankAccount == null || !bankAccount.getUserId().equals(userId)) {
                    ctx.status(404).result("Bank account not found for this user or invalid card details");
                    return;
                }

                if (bankAccount.getBalance() < bill.getAmount().doubleValue()) {
                    ctx.status(400).result("Insufficient balance");
                    return;
                }

                // خصم المبلغ من الحساب
                double newBalance = bankAccount.getBalance() - bill.getAmount().doubleValue();
                bankDAO.updateBalance(bankAccount.getId(), newBalance);

                // تحديث الفاتورة لحالة مدفوعة
                billDAO.payBill(accountReference);

                ctx.status(200).result("Bill paid successfully");
            } catch (Exception e) {
                ctx.status(500).result("Error paying bill: " + e.getMessage());
            }
        });
        // ===== Payments Endpoints =====
        app.post("/payments", ctx -> {
            UUID userId = UUID.fromString(ctx.formParam("userId"));
            UUID billId = UUID.fromString(ctx.formParam("billId"));
            String paymentMethod = ctx.formParam("paymentMethod");
            String cardLastDigits = ctx.formParam("cardLastDigits");
            String status = ctx.formParam("status");

            Payment payment = new Payment(UUID.randomUUID(), userId, billId, paymentMethod, cardLastDigits, LocalDateTime.now(), status);

            try {
                paymentDAO.addPayment(payment);
                ctx.status(201).result("Payment added successfully");
            } catch (Exception e) {
                ctx.status(500).result("Error adding payment: " + e.getMessage());
            }
        });

        app.get("/payments", ctx -> {
            try {
                List<Payment> payments = paymentDAO.getAllPayments();
                ctx.json(payments);
            } catch (Exception e) {
                ctx.status(500).result("Error fetching payments: " + e.getMessage());
            }
        });

        app.get("/payments/user/{userId}", ctx -> {
            UUID userId = UUID.fromString(ctx.pathParam("userId"));
            try {
                List<Payment> payments = paymentDAO.getPaymentsByUser(userId);
                ctx.json(
                        payments.stream()
                                .map(p -> new Object() {
                                    public final String paymentMethod = p.getPaymentMethod();
                                    public final String cardLastDigits = p.getCardLastDigits();
                                    public final LocalDateTime paidAt = p.getPaidAt();
                                    public final String status = p.getStatus();
                                })
                                .collect(Collectors.toList())
                );
            } catch (Exception e) {
                ctx.status(500).result("Error fetching user payments: " + e.getMessage());
            }
        });

        app.put("/payments/{id}", ctx -> {
            UUID id = UUID.fromString(ctx.pathParam("id"));
            String paymentMethod = ctx.formParam("paymentMethod");
            String cardLastDigits = ctx.formParam("cardLastDigits");
            String status = ctx.formParam("status");

            Payment payment = new Payment();
            payment.setPaymentMethod(paymentMethod);
            payment.setCardLastDigits(cardLastDigits);
            payment.setStatus(status);

            try {
                boolean updated = paymentDAO.updatePayment(id, payment);
                if (updated) ctx.status(200).result("Payment updated successfully");
                else ctx.status(404).result("Payment not found");
            } catch (Exception e) {
                ctx.status(500).result("Error updating payment: " + e.getMessage());
            }
        });

        app.delete("/payments/{id}", ctx -> {
            UUID id = UUID.fromString(ctx.pathParam("id"));
            try {
                paymentDAO.deletePayment(id);
                ctx.status(200).result("Payment deleted successfully");
            } catch (Exception e) {
                ctx.status(500).result("Error deleting payment: " + e.getMessage());
            }
        });

        // ===== Bank Accounts Endpoints =====
        app.post("/bank-accounts", ctx -> {
            UUID userId = UUID.fromString(ctx.formParam("userId"));
            String bankName = ctx.formParam("bankName");
            String accountNumber = ctx.formParam("accountNumber");
            double balance = Double.parseDouble(ctx.formParam("balance"));
            String cardNumber = ctx.formParam("cardNumber");
            String cardExpiry = ctx.formParam("cardExpiry");
            String cvv = ctx.formParam("cvv");

            BankAccount account = new BankAccount(userId, bankName, accountNumber, balance, cardNumber, cardExpiry, cvv);

            try {
                bankDAO.addBankAccount(account);
                ctx.status(201).result("Bank account added successfully");
            } catch (Exception e) {
                ctx.status(500).result("Error adding bank account: " + e.getMessage());
            }
        });

        app.get("/bank-accounts/user/{userId}", ctx -> {
            UUID userId = UUID.fromString(ctx.pathParam("userId"));
            try {
                ctx.json(bankDAO.getUserAccountsForUI(userId));
            } catch (Exception e) {
                ctx.status(500).result("Error fetching bank accounts: " + e.getMessage());
            }
        });

        // ===== Services Endpoints =====
        app.get("/services", Main::handle);
    }

    private static void handle(@NotNull Context ctx) {
        try {
            List<Service> services = new org.example.model.Ado.ServiceDAO().getAllServices();
            if (services != null && !services.isEmpty()) {
                ctx.json(services);
            } else {
                ctx.status(404).result("No active services found");
            }
        } catch (Exception e) {
            ctx.status(500).result("Error fetching services: " + e.getMessage());
        }
    }
}