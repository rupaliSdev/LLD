//kafka
Manual offset commit after successful processing to ensure exactly-once semantics.
Retry and DLQ for transient errors.
Outbox pattern in CQRS-based modules to maintain transactional consistency between DB writes and Kafka publish.


//Outbox + CQRS

In our inventory core module, we separated the command side (create/update inventory, container, item) from the query side (fetch item details, inventory view).

Commands triggered domain events, which were persisted in an outbox table along with business data in a single transaction.
A background job then published these outbox events to Kafka, ensuring that events were never lost even if the system crashed after DB commit but before publish.

This approach ensured eventual consistency between our operational data and external systems, while maintaining strong transactional guarantees within a single microservice.


Core services:

Receiving Service: Handles inbound shipments, creates containers/items.
Inventory Service: Maintains current stock, applies CQRS.
Order Fulfillment Service: Manages picking and dispatching.
Event Processor: Transforms and publishes events to Kafka.
Packaging/EMS Service: Optimizes packing layouts.

Architecture:

Event-driven communication (Kafka for async events).
API Gateway for external and internal REST calls.
Database per service (MySQL for transactional data, Cassandra for historical).
Outbox pattern for reliable event publication.
Caching layer (Redis) for frequently accessed data like item metadata.
Cloud deployment on AWS/Kubernetes with autoscaling and centralized monitoring via Prometheus + Grafana.


scalablity & performance

We designed each Kafka consumer group with multiple partitions to allow horizontal scaling.
Each consumer instance could process messages in parallel, bounded by partition count.

We also introduced backpressure control via thread pools and queue capacity.

Performance tuning included:

Increasing fetch.min.bytes to batch messages efficiently.
Using async commits for throughput-critical consumers.
Profiling and optimizing serialization/deserialization logic (e.g., using Avro or JSON-B).


**event structure** 


Header / Metadata — common across all services

Payload / Data — domain-specific details

Context — source, correlation, and traceability info

```{
"eventId": "8f23b5ac-16d2-4e0a-b3cc-bf8b8f3e9341",
"eventType": "ContainerCreated",
"eventVersion": "v1",
"eventTimestamp": "2025-10-16T10:12:30Z",
"source": "receiving-service",
"correlationId": "cf31d8f5-44d0-47d6-9e1d-cc3f99a8e02e",
"payload": {
"containerId": "C12345",
"warehouseId": "W678",
"createdBy": "system",
"items": [
{
"itemId": "I001",
"sku": "SKU-A123",
"quantity": 50,
"uom": "units"
}
],
"status": "CREATED",
"createdAt": "2025-10-16T10:12:29Z"
},
"metadata": {
"retryCount": 0,
"isReplay": false,
"priority": "HIGH"`
}
}
```

| Section            | Purpose                          | Notes                                           |
| ------------------ | -------------------------------- | ----------------------------------------------- |
| **eventId**        | Unique ID (UUID) for idempotency | Helps detect duplicates.                        |
| **eventType**      | Describes the business action    | Example: `ItemReceived`, `InventoryAdjusted`    |
| **eventVersion**   | Enables schema evolution         | Allows backward compatibility.                  |
| **eventTimestamp** | Time of creation                 | Used for ordering and debugging.                |
| **source**         | Origin microservice              | Helps trace where it came from.                 |
| **correlationId**  | Tracks request flow              | Same ID is propagated across all microservices. |
| **payload**        | Core business data               | Schema validated via JSON schema or Avro.       |
| **metadata**       | Retry/replay controls            | Useful in DLQ and recovery.                     |

⚙️ 4. Event Schema Evolution

Question: How did you handle versioning and schema evolution?

Answer:

We versioned events using the eventVersion field.
For critical domain events, we followed backward-compatible changes only — such as:

Adding new optional fields
Deprecating (not removing) old fields

We used a Schema Registry (in Avro/JSON format) to validate event payloads.
Older consumers could still process older versions safely, ensuring non-breaking changes.

```
[Receiving Service] --> Publishes "ContainerCreated" event --> [Kafka Topic: container-events]
|
|--> [Inventory Service] consumes event --> creates inventory records
|
|--> [Event Processor] consumes --> transforms --> publishes to downstream (Analytics / ERP)

```
Components involved:

1. [ ] Producer: Sends event to Kafka after transaction commit (via Outbox pattern)
2. [ ] Consumer: Subscribes to relevant topic, processes event, triggers domain logic
3. [ ] DLQ: Captures failed events with retry metadata
4. [ ] Cassandra: Stores historical events for audit and replay

| Column      | Type      | Description                            |
| ----------- | --------- | -------------------------------------- |
| id          | UUID      | Unique identifier                      |
| event_type  | VARCHAR   | e.g., `ContainerCreated`               |
| payload     | JSON      | Full serialized event                  |
| created_at  | TIMESTAMP | Event creation time                    |
| status      | ENUM      | `PENDING`, `PUBLISHED`, `FAILED`       |
| retry_count | INT       | For retries in case of publish failure |


8. Event Processor Transformation Example

Question: What kind of transformations did your event processor do before publishing to downstream systems?

Answer:

The Event Processor module acted as an intermediary. It:

Consumed raw events like ContainerCreated.
Transformed the structure (renamed fields, enriched metadata) to match downstream schema.
Published the transformed event (e.g., ContainerRegistered) to another topic.
Persisted all processed events in Cassandra for historical lookup and replay.

Example transformation:

// Input
{
"eventType": "ContainerCreated",
"payload": { "containerId": "C123", "warehouse": "W1" }
}

// Output
{
"eventType": "ContainerRegistered",
"payload": { "containerCode": "C123", "location": "W1", "timestamp": "..." }
}

           +-------------------+
           | Inventory Service |
           +-------------------+
                   |
                   | Transaction Commit
                   v
           +-------------------+
           | Outbox Table      |
           +-------------------+
                   |
                   | Outbox Publisher (cron/stream)
                   v
           +-------------------+
           | Kafka Topic       |
           +-------------------+
                   |
                   | Consumers
                   v
        +-----------------------+
        | Event Processor / DWH |
        +-----------------------+

| Question                                     | Short Answer                                                                                   |
| -------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| How do you ensure idempotency?               | Use unique `eventId` and maintain processed-event log to skip duplicates.                      |
| How do you handle failure during processing? | Implement retries with DLQ, exponential backoff, and poison message handling.                  |
| How do you ensure order of events?           | Use **partitioning key** (e.g., `containerId`) in Kafka to ensure ordering within that entity. |
| How do you guarantee delivery?               | At-least-once semantics + idempotent consumer logic.                                           |
| How do you trace an event?                   | Use `correlationId` propagated across all services for distributed tracing.                    |


🧭 End-to-End Flow: “User places order → Order fulfilled”

Let’s break it down logically, as it would work in Atlas, your warehouse management system.

🧑‍💻 1. Order Placement (Upstream System)

Actor: End-user / ecommerce platform / B2B system
Service: Order Management System (OMS)

The user places an order via the retail portal.
OMS creates the order and determines:
Order ID
Items, quantities, shipping address, and delivery window

OMS emits an event to Kafka:

{
"eventType": "OrderCreated",
"orderId": "ORD12345",
"items": [
{"sku": "SKU-A123", "qty": 2},
{"sku": "SKU-B456", "qty": 1}
],
"destination": "WALMART_BLR_WAREHOUSE_01"
}
Topic: order-events
📦 2. Receiving by Order Fulfillment Service

Microservice: Order Fulfillment Service (part of Atlas)

Subscribes to order-events.
Validates order and splits it by warehouse or fulfillment center (if multi-location).
Creates Fulfillment Requests for each warehouse.

Example:

{
"eventType": "FulfillmentRequested",
"orderId": "ORD12345",
"warehouseId": "WALMART_BLR_WAREHOUSE_01",
"items": [...]
}
Stores fulfillment request in its DB (status = PENDING).
Publishes event → Topic: fulfillment-events.
🧱 3. Inventory Service – Reservation

Microservice: Inventory Service

Consumes FulfillmentRequested event.
Checks stock availability for each item in the warehouse.
If sufficient quantity exists:
Reserves inventory (status = RESERVED)

Publishes event:

{
"eventType": "InventoryReserved",
"orderId": "ORD12345",
"warehouseId": "WALMART_BLR_WAREHOUSE_01",
"reservedItems": [...]
}
If not enough stock:
Publishes InventoryShortage event → OMS can decide to reroute.

🔸 Note: This service uses CQRS internally:

Command side updates inventory & emits event (via outbox).
Query side provides real-time stock view for dashboards.
🧺 4. Receiving and Picking

Microservices:

Receiving Service (for inbound stock)
Picking Service (for outbound order preparation)

Picking Service flow:

Consumes InventoryReserved event.
Generates pick list — warehouse workers know which bins/slots to pick from.
Updates status: PICK_IN_PROGRESS.

Once items are picked, it emits:

{
"eventType": "ItemsPicked",
"orderId": "ORD12345",
"pickedItems": [...]
}
📦 5. Packaging (EMS-based)

Microservice: Unified Packaging Service

Subscribes to ItemsPicked event.
Fetches item dimensions and weights.
Runs EMS-based 3D Bin Packing Algorithm to:
Select optimal container size.
Determine item placement coordinates (x, y, z).

Creates container record:

{
"eventType": "ContainerCreated",
"containerId": "C98765",
"orderId": "ORD12345",
"warehouseId": "WALMART_BLR_WAREHOUSE_01"
}
Publishes event to container-events topic.
Updates status: PACKAGED.
🚚 6. Shipping Service

Microservice: Shipping/Dispatch Service

Consumes ContainerCreated event.
Integrates with Carrier Management System to create shipment labels and tracking IDs.
Updates status: SHIPPED.

Publishes:

{
"eventType": "OrderShipped",
"orderId": "ORD12345",
"shipmentId": "SHIP001",
"carrier": "BlueDart"
}
✅ 7. Order Completion

Order Fulfillment Service

Consumes OrderShipped event.
Updates fulfillment request → COMPLETED.
Publishes OrderFulfilled event to upstream OMS.
OMS updates user-visible order status to Delivered / Completed.


Scenario

Two users (or two upstream requests) try to place the same or overlapping order nearly simultaneously, e.g.:

Same SKU (item)
Same warehouse/location
Limited inventory (e.g., only 1 item left)

You need to ensure:

No overselling or double reservation
No duplicate order creation
No race conditions in DB or Kafka events
🧭 Key Areas Where Concurrency Matters
Order placement (duplicate orders)
Inventory reservation (race for limited stock)
Event processing (idempotency and ordering)
🧱 1. Order Placement Layer (OMS / Order Service)
Problem

Two identical requests may be made by the same user (e.g., double-click or API retry).

Solution — Idempotent Request Handling

Each order request carries a unique requestId / idempotency key, e.g.:

{
"requestId": "UUID-1234",
"userId": "U001",
"items": [...]
}
OMS stores (requestId, orderId) mapping in DB.

Before creating a new order, it checks:

SELECT order_id FROM orders WHERE request_id = :requestId;

If exists → return same response, don’t recreate.

✅ Guarantees:

Duplicate submissions don’t create duplicate orders.
Works even if OMS crashes and retries the request.

🧮 2. Inventory Reservation (Most Critical for Concurrency)
Problem

Two orders (Order A and Order B) request the same SKU from the same warehouse.
If inventory = 1, both may attempt to reserve concurrently.

Solution — Multiple Layers of Concurrency Control
(a) Optimistic Locking

Each item’s inventory record includes a version field.

item_id	available_qty	reserved_qty	version
SKU-A123	1	0	5

When reserving:

UPDATE inventory
SET available_qty = available_qty - 1,
reserved_qty = reserved_qty + 1,
version = version + 1
WHERE item_id = 'SKU-A123' AND version = 5;

If no row is updated → means someone else already modified it → retry or fail gracefully.

✅ Prevents double reservation, no locks held across services.

(b) Pessimistic Locking (Alternative)

If extremely high contention exists, use DB-level row lock:

SELECT * FROM inventory WHERE item_id = 'SKU-A123' FOR UPDATE;
Locks row during transaction.
Ensures serialized access.
Slightly less performant, but stronger consistency.

Typically used only for hot SKUs or high-demand products.

(c) Idempotent Command Handling

Even if the same FulfillmentRequested event is processed twice,
the Inventory Service ensures no duplicate reservation:

Keeps a Processed Event Log with eventId (UUID).
Before executing, it checks if event already processed.
INSERT INTO processed_events (event_id) VALUES (:eventId)
ON CONFLICT DO NOTHING;

✅ Prevents duplicate processing from retries or replays.

🔄 3. Kafka Event Processing
Problem

Multiple consumers could process same event concurrently
(or reprocess due to retry).

Solution — Partitioning + Idempotency
(a) Partitioning
Kafka partition key = orderId or itemId
Ensures all events for the same order/item go to one partition,
and hence one consumer instance at a time.

✅ Sequential processing for the same entity.
✅ Avoids concurrent modifications on same record.

(b) Idempotent Consumer Logic
Consumers must be idempotent.
Check DB before reprocessing.
Store eventId or use versioned updates.
📊 4. CQRS + Outbox Pattern and Transactional Consistency

When publishing an event (InventoryReserved, ContainerCreated),
both DB update + event record are stored in the same transaction.

This ensures:

No partial state (e.g., inventory reserved but no event emitted).
Retry-safe publishing via outbox.
BEGIN TRANSACTION
UPDATE inventory SET reserved_qty = reserved_qty + 1 WHERE ...
INSERT INTO outbox (event_id, payload, status) VALUES (...)
COMMIT;

✅ Consistent system of record
✅ Concurrent transactions safely serialized by DB

🧠 5. Saga Pattern for Distributed Coordination

If multiple microservices (Inventory → Packaging → Shipping) need to coordinate:

Each step emits an event and listens for compensating actions if failure occurs.
E.g., if packaging fails → Inventory rolls back reservation.

This prevents inconsistent distributed states during concurrency conflicts.

💾 6. Data-Level Safeguards
Mechanism	             Role
Unique constraints	Prevent duplicate order IDs
Atomic DB updates	Prevent partial updates
Versioning / CAS (Compare-And-Set)	Avoid lost updates
Event deduplication	Avoid reprocessing same event twice
⚙️ 7. Example: Concurrency Conflict Resolution Flow
Step	Action	Result
User A & B place same SKU order	OMS generates unique requestId	No duplicate orders
Inventory Service receives 2 events	Versioned update attempted	Only one succeeds
Second request fails update	Retries 3 times, then emits InventoryShortage event	Handled gracefully
OMS re-routes order to another warehouse	Uses InventoryShortage event	Order still fulfilled
🧩 8. High-Level Concurrency Strategy Summary
Layer	Technique	Purpose
Order Service	Idempotency Key	Prevent duplicate orders
Inventory Service	Optimistic Locking + Version	Prevent overselling
Kafka	Partitioning + Idempotent Consumer	Maintain order of events
Database	Unique constraints + atomic updates	Ensure data correctness
Cross-Service	Saga + Outbox pattern	Handle distributed consistency

```

User A (Rupali)         User B (Alex)
|                         |
[OrderCreated]           [OrderCreated]
↓                         ↓
Fulfillment Service → publishes → FulfillmentRequested
↓                         ↓
→ Kafka(topic=fulfillment-events, key=SKU-A123)
↓
Inventory Service
┌────────────────────────────┐
│ Consume sequentially by SKU│
│  - First reserves stock     │
│  - Second emits shortage    │
└────────────────────────────┘
↓
Packaging / Shipping / OMS updates
```

🧩 Scenario

SKU: “SKU-A123”
Available stock: 1 unit
Users: Rupali and Alex both place the same item into cart and hit Place Order at the same moment.

🔁 Step-by-Step Flow
1️⃣ Order Placement (OMS Service)
Both Rupali and Alex submit a POST /orders request.
Each request has its own unique requestId and userId.
OMS creates two distinct orders:
ORD-101 (Rupali)
ORD-102 (Alex)
Both orders are accepted since OMS does not yet know about inventory.

OMS emits two events:

{"eventType": "OrderCreated", "orderId": "ORD-101", "sku": "SKU-A123", "qty": 1}
{"eventType": "OrderCreated", "orderId": "ORD-102", "sku": "SKU-A123", "qty": 1}
Both go to Kafka topic order-events.

⚠️ No conflict yet — OMS is decoupled from inventory.
Concurrency control happens in Inventory Service.

2️⃣ Order Fulfillment Service

Consumes both OrderCreated events, creates corresponding fulfillment requests, and publishes:

{"eventType": "FulfillmentRequested", "orderId": "ORD-101", "sku": "SKU-A123", "qty": 1}
{"eventType": "FulfillmentRequested", "orderId": "ORD-102", "sku": "SKU-A123", "qty": 1}
These go to topic fulfillment-events.
3️⃣ Inventory Service (Concurrency Control Point)

This is where the real concurrency happens — both events arrive almost simultaneously.

Step A: Both Consumers Read Same Inventory Row
item_id	available_qty	reserved_qty	version
SKU-A123	1	0	10

Both consumers read available_qty = 1.

Step B: Both Try to Reserve

Each consumer issues:

UPDATE inventory
SET available_qty = available_qty - 1,
reserved_qty = reserved_qty + 1,
version = version + 1
WHERE item_id = 'SKU-A123' AND version = 10;
Transaction 1 (Rupali) commits first → row updated → version = 11.
Transaction 2 (Alex) now tries the same update but fails because the version mismatch (expected 10, found 11).

✅ Optimistic Locking ensures only one reservation succeeds.

4️⃣ Post-Update Handling
User	Update Result	Next Action
Rupali	Success	Publishes InventoryReserved event
Alex	Update count = 0	Publishes InventoryShortage event

Both actions are done atomically — the DB update and event publishing happen within a single transaction using the Outbox Pattern.

5️⃣ Downstream Processing
Rupali’s path
InventoryReserved → triggers Picking → Packaging → Shipping → OrderFulfilled.
Alex’s path
InventoryShortage → consumed by Fulfillment / OMS → order moved to “Backordered” or “Cancelled due to Out of Stock.”
6️⃣ Kafka Partitioning Ensures Sequential Event Handling
Partition key = skuId = SKU-A123
Both FulfillmentRequested events go to the same Kafka partition,
→ guaranteeing sequential consumption by one consumer thread.
Even if messages are produced at the same millisecond, Kafka processes them one-by-one, so there’s no true concurrent DB write.

🧠 So even before optimistic locking, Kafka ordering already provides a concurrency buffer at the event layer.

🧠 7️⃣ What Happens Under the Hood (In Transaction)

For Rupali:

BEGIN;
SELECT * FROM inventory WHERE item_id = 'SKU-A123' FOR UPDATE;
-- available_qty=1
UPDATE inventory SET available_qty=0, reserved_qty=1, version=11;
INSERT INTO outbox(event_id, payload, status) VALUES (...);
COMMIT;

For Alex:

BEGIN;
SELECT * FROM inventory WHERE item_id = 'SKU-A123' FOR UPDATE;
-- available_qty=0 now
UPDATE ... WHERE available_qty >= 1;  -- Fails (0 rows)
INSERT INTO outbox(event_type='InventoryShortage');
COMMIT;
🧭 8️⃣ End Result
User	Inventory Reserved?	Order Status	User Experience
Rupali	✅ Yes	Fulfilled	Order proceeds
Alex	❌ No	Failed / Backordered	“Out of stock” message
🧩 9️⃣ Safety Nets for Race Conditions
Layer	Mechanism	Protection
Kafka	Partitioning by SKU	Sequential processing
Inventory DB	Optimistic Locking	Prevent double reservation
Outbox Pattern	Atomic commit	Prevent lost updates
Idempotent Consumers	Process once per eventId	Avoid duplicates
Saga Pattern	Rollback or compensation	Distributed consistency