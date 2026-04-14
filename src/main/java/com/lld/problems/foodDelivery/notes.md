
food
user can place order
can cancel the order
user can search any food from any resturants
Restaurant can accept the orderrequest
restaurant should provide menu and update the price ,availablity
order tracking and status updates
should support multiple payment methods
it should handle concurrent orders 
user will have the cart



user ->restaurant->Menu->cart->place order (delivery/pickup)->payment->notification->user


uml diagaram
<<singleton>>
RestaurantManager
List<Restaurant>
+create();
+searchByLoc(String address)

User <<model>>
id
email
contact
address
cart


Cart
id
Restaurant
user
List<FoodItems>
totalprice

+addToCart(foodItem)
+removeFromCart(foodItem)

Restaurant <<model>>
id
name
Address
Menu

Restaurant has a Menu(composite)

Menu <<model>>
id
List<FoodItems>
Menu has a foodItems (composite)

FoodItems <<model>>
long id
name
double price
available

PaymentStrategy
pay();

Order
id
user
List<FoodItem>
Restaurant
double totalAmount
Booking
Order_Type


+getType();

extended by

DeliveryOrder

PickUpOrder



OrderFactory
extended by
NowOrderFactory
ScheduleOrder



OrderManager
List<Order> orders

Notification
notify();
