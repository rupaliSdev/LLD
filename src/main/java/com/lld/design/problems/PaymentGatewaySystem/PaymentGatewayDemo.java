package com.lld.design.problems.PaymentGatewaySystem;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


public class PaymentGatewayDemo {

    public static void main(String[] args) {

        PaymentController paymentController = PaymentController.getInstance();
        String idemKey1 = String.valueOf(UUID.randomUUID());
        PaymentRequeest req1 = new PaymentRequeest(idemKey1,"Aditya", "Shubham", 1000.0, "INR");

        System.out.println("Processing via Paytm");
        System.out.println("------------------------------");
        boolean res1 = PaymentController.getInstance().handlePayment(GatewayType.PAYTM, req1);
        System.out.println("Result: " + (res1 ? "SUCCESS" : "FAIL"));
        System.out.println("------------------------------\n");

        String idemKey2 = String.valueOf(UUID.randomUUID());
        PaymentRequeest req2 = new PaymentRequeest(idemKey2,"Shubham", "Aditya", 500.0, "USD");


        System.out.println("Processing via Razorpay");
        System.out.println("------------------------------");
        boolean res2 = PaymentController.getInstance().handlePayment(GatewayType.RAZORPAY, req2);
        System.out.println("Result: " + (res2 ? "SUCCESS" : "FAIL"));
        System.out.println("------------------------------");
    }

}

@Setter
@Getter
class BankRequest {

    private final String idemKey;
    private final String senderAcc;
    private final String receiverAcc;
    private final double amount;

    public BankRequest(String idemKey, String senderAcc, String receiverAcc, double amount) {
        this.idemKey = idemKey;
        this.senderAcc = senderAcc;
        this.receiverAcc = receiverAcc;
        this.amount = amount;
    }
}

@Setter
@Getter
class PaymentRequeest {
    String idemKey;
    String senders;
    String receivers;
    double amount;
    String currency;

    public PaymentRequeest(String idemKey, String senders, String receivers, double amount, String currency) {
        this.idemKey = idemKey;
        this.senders = senders;
        this.receivers = receivers;
        this.amount = amount;
        this.currency = currency;
    }
}

//stretegy for actual payment logic
interface IBankingSystem {
    public PaymentResponse processPayment(BankRequest request);
}


class RazorPayBankingSystem implements IBankingSystem {
    private static final Map<String, PaymentResponse> bankStore = new ConcurrentHashMap<>();
    private static final Map<String, Object> locks = new ConcurrentHashMap<>();
    private Random rand = new Random();

    public RazorPayBankingSystem() {
    }

    @Override
    public PaymentResponse processPayment(BankRequest request) {
        String idemKey = request.getIdemKey();
        Object lock = locks.computeIfAbsent(request.getIdemKey(), k -> new Object());
        synchronized (lock) {
            if (bankStore.containsKey(request.getIdemKey())) return bankStore.get(request.getIdemKey());
            else {
                System.out.println("Processing payment of razorpay banking system " + request.getAmount());
                String txnId = String.valueOf(UUID.randomUUID());
                int r = rand.nextInt(100);
                PaymentResponse paymentResponse;
                if (r < 70) paymentResponse = new PaymentResponse(txnId, "SUCCESS");
                else if (r < 90) paymentResponse = new PaymentResponse(txnId, "PENDING");
                else paymentResponse = new PaymentResponse(txnId, "Failed");
                bankStore.put(idemKey, paymentResponse);
                return paymentResponse;
            }
        }

    }

}

class PaytmBankingSystem implements IBankingSystem {

    private static final Map<String, PaymentResponse> bankStore = new ConcurrentHashMap<>();
    private static final Map<String, Object> locks = new ConcurrentHashMap<>();
    private Random rand = new Random();

    public PaytmBankingSystem() {
    }

    @Override
    public PaymentResponse processPayment(BankRequest request) {
        String idemKey = request.getIdemKey();
        Object lock = locks.computeIfAbsent(idemKey, k -> new Object());
        synchronized (lock) {
            if (bankStore.containsKey(idemKey)) return bankStore.get(idemKey);
            else {
                System.out.println("Processing payment of razorpay banking system " + request.getAmount());
                String txnId = String.valueOf(UUID.randomUUID());
                int r = rand.nextInt(100);
                PaymentResponse paymentResponse;
                if (r < 70) paymentResponse = new PaymentResponse(txnId, "SUCCESS");
                else if (r < 90) paymentResponse = new PaymentResponse(txnId, "PENDING");
                else paymentResponse = new PaymentResponse(txnId, "FAILED");
                bankStore.put(idemKey, paymentResponse);
                return paymentResponse;
            }
        }

    }
}


abstract class PaymentGateway {

    IBankingSystem bankingSystem;

    public PaymentGateway() {
        this.bankingSystem = null;
    }

    //template method defining standard payment flow
    public boolean processPayment(PaymentRequeest request) {
        if (!validatePayment(request)) {
            System.out.println("validation failed");
            return false;
        }
        PaymentResponse paymentResponse = initiatePayment(request);
        if (paymentResponse.getStatus().equals("FAILED")) {
            System.out.println("intiation failed");
            return false;
        }
        if (!confirmPayment(paymentResponse)) {
            System.out.println("confirmation failed");
            return false;
        }
        return true;
    }

    protected abstract boolean confirmPayment(PaymentResponse response);

    protected abstract boolean validatePayment(PaymentRequeest request);

    protected abstract PaymentResponse initiatePayment(PaymentRequeest request);
}

class PaytmGateway extends PaymentGateway {

    private static final Map<String, PaymentResponse> gatewayStore = new ConcurrentHashMap<>();
    private static final Map<String, Object> locks = new ConcurrentHashMap<>();

    public PaytmGateway() {
        this.bankingSystem = new PaytmBankingSystem();
    }

    @Override
    protected boolean confirmPayment(PaymentResponse response) {
        if (response.getStatus().equals("SUCCESS")) {
            return true;
        } else if (response.getStatus().equals("PENDING")) {
            //check status through status api
            int r = new Random().nextInt(100);
            if (r < 90) return true;
        }
        return false;
    }


    @Override
    protected boolean validatePayment(PaymentRequeest request) {
        System.out.println("validating the paytm request for sender " + request.getSenders());
        if (request.getAmount() <= 0 || !request.getCurrency().equals("INR")) return false;
        return true;
    }

    @Override
    protected PaymentResponse initiatePayment(PaymentRequeest request) {
        String idemKey = request.getIdemKey();
        Object lock = locks.computeIfAbsent(idemKey, k -> new Object());

        synchronized (lock) {
            if (gatewayStore.containsKey(idemKey)) return gatewayStore.get(idemKey);
            System.out.println("initiating the paytm request for sender " + request.getSenders() + request.getAmount() + "to" + request.getReceivers());
            BankRequest bankRequest = new BankRequest(
                    String.valueOf(UUID.randomUUID()),
                    request.getSenders(), request.getReceivers(), request.getAmount()
            );
            PaymentResponse paymentResponse = bankingSystem.processPayment(bankRequest);
            gatewayStore.put(idemKey, paymentResponse);
            return paymentResponse;
        }
    }


}

class RazorPayGateway extends PaymentGateway {

    private static final Map<String, PaymentResponse> gatewayStore = new ConcurrentHashMap<>();
    private static final Map<String, Object> locks = new ConcurrentHashMap<>();

    public RazorPayGateway() {
        this.bankingSystem = new RazorPayBankingSystem();
    }

    @Override
    protected boolean confirmPayment(PaymentResponse response) {
        return false;
    }


    @Override
    protected boolean validatePayment(PaymentRequeest request) {
        System.out.println("validating the paytm request for sender " + request.getSenders());
        if (request.getAmount() <= 0 || !request.getCurrency().equals("INR")) return false;
        return true;
    }

    @Override
    protected PaymentResponse initiatePayment(PaymentRequeest request) {
        String idemKey = request.getIdemKey();
        Object lock = locks.computeIfAbsent(idemKey, k -> new Object());

        synchronized (lock) {
            if (gatewayStore.containsKey(idemKey)) return gatewayStore.get(idemKey);
            System.out.println("initiating the paytm request for sender " + request.getSenders() + request.getAmount() + "to" + request.getReceivers());
            BankRequest bankRequest = new BankRequest(
                    String.valueOf(UUID.randomUUID()),
                    request.getSenders(), request.getReceivers(), request.getAmount()
            );
            PaymentResponse paymentResponse = bankingSystem.processPayment(bankRequest);
            gatewayStore.put(idemKey, paymentResponse);
            return paymentResponse;
        }
    }


}

class PaymentGatewayProxy extends PaymentGateway {

    private PaymentGateway realGateway;
    private int retries;

    public PaymentGatewayProxy(PaymentGateway realGateway, int retries) {
        this.realGateway = realGateway;
        this.retries = retries;
    }

    public boolean processPayment(PaymentRequeest request) {
        boolean result = false;
        for (int i = 0; i < retries; ++i) {
            if (i > 0) {
                System.out.println("retrying for attempt " + i + 1);
            }
            result = realGateway.processPayment(request);
            if (result) return true;
            System.out.println("retrying  " + i + 1 + " attempt failed again");
        }
        return result;
    }

    @Override
    protected boolean confirmPayment(PaymentResponse response) {
        return this.realGateway.confirmPayment(response);
    }

    @Override
    protected boolean validatePayment(PaymentRequeest request) {
        return this.realGateway.validatePayment(request);
    }

    @Override
    protected PaymentResponse initiatePayment(PaymentRequeest request) {
        return this.realGateway.initiatePayment(request);
    }
}

@Getter
@Setter
class PaymentResponse {
    String bankTxnId;
    String status;
    String gatewayTxnId;

    public PaymentResponse(String bankTxnId, String status) {
        this.bankTxnId = bankTxnId;
        this.status = status;
        this.gatewayTxnId = gatewayTxnId;
    }
}

enum GatewayType{
    PAYTM,
    RAZORPAY
}
//singleton
class GatewayFactory{
    public static final GatewayFactory instance= new GatewayFactory();
    private GatewayFactory() {

    }
    public static GatewayFactory getInstance(){
        return instance;
    }
    public PaymentGateway getGateway(GatewayType type){
        if(type==GatewayType.PAYTM){
            return new PaymentGatewayProxy(new PaytmGateway(),3);
        }
        return new PaymentGatewayProxy(new RazorPayGateway(),2);
    }

}

@Setter
@Getter
class PaymentService{
    public static final PaymentService instance= new PaymentService();
    PaymentGateway paymentGateway;
    private PaymentService() {

    }
    public static PaymentService getInstance(){
        return instance;
    }
    public boolean processPayment(PaymentRequeest requeest){
        return paymentGateway.processPayment(requeest);
    }

}

class PaymentController{
    public static final PaymentController instance= new PaymentController();

    private PaymentController() {
    }


    public static PaymentController getInstance(){
        return instance;
    }
    public boolean handlePayment(GatewayType type ,PaymentRequeest requeest){
        PaymentGateway  paymentGateway= GatewayFactory.getInstance().getGateway(type);
        PaymentService.getInstance().setPaymentGateway(paymentGateway);
        return PaymentService.getInstance().processPayment(requeest);
    }
}

