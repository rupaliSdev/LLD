````
                    ┌──────────────────────┐
                    │   Client Services    │
                    │ (Orders, Payments,   │
                    │  URLs, Logs, etc.)   │
                    └─────────┬────────────┘
                              │
                              │ request ID
                              ▼
        ┌────────────────────────────────────────┐
        │      Load Balancer / API Gateway       │
        └────────────────────┬───────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│ Snowflake    │   │ Snowflake    │   │ Snowflake    │
│ Node 1       │   │ Node 2       │   │ Node 3       │
│ (DC1-M1)     │   │ (DC1-M2)     │   │ (DC2-M1)     │
└──────┬───────┘   └──────┬───────┘   └──────┬───────┘
│                  │                  │
│ generate ID      │ generate ID      │ generate ID
▼                  ▼                  ▼

┌────────────────────────────────────────────┐
│      Snowflake ID Generation Logic         │
│                                            │
│  64-bit ID =                              │
│  [timestamp | datacenter | machine | seq]  │
└────────────────────────────────────────────┘

       │
       ▼
Unique ID returned to client
│
▼
Stored/used in DB (Orders, URLs, etc.)

````



              ┌────────────────────────┐
              │   Snowflake Node       │
              └─────────┬──────────────┘
                        │
                        ▼
              ┌───────────────────────┐
              │ Get Current Timestamp │
              └─────────┬─────────────┘
                        │
                        ▼
              ┌───────────────────────┐
              │ Compare last TS       │
              │ - same ms → seq++     │
              │ - new ms → seq = 0    │
              └─────────┬─────────────┘
                        │
                        ▼
              ┌───────────────────────┐
              │ Build 64-bit ID       │
              │ bit shifting logic    │
              └─────────┬─────────────┘
                        │
                        ▼
                  Return Unique ID


“We design a distributed UUID generation system using Snowflake architecture. Each node generates a 64-bit ID composed of timestamp, datacenter ID, machine ID, and sequence number. This removes central dependency and enables high throughput generation. We handle clock drift by waiting for time synchronization or using logical clock fallback. Machine and datacenter IDs are assigned via a coordination service like Zookeeper. This design scales horizontally to millions of IDs per second with low latency and high availability.”