should support multiple providers
paytm razorpay etc
can add new providers in future
standard payment flow with required validation
should have retry and error handling mechanism


PaymentRequest

String senders;
String reciever;
double amt;
String currency;

<<abstract>>
IBanking System
processPayment(amt);

implements

PaytmBankingSystem  RazorPayBankingSystem


req -> payment gateway -> IBankingSystem(but this resides in any other server)
so PG ->proxy-> IBankingSystem

USER -> proxy (handles retry)-> PG

PaymentGateway
IBankingSystem ibs

![UML.png](../../../../../../../../Low-Level-Design-Course/Lecture%2011/UML.png)