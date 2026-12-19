In practice, objects become bytes as JSON, and in the Java world that means Jackson. Spring Boot 4 moved to Jackson 3, which lives in a new package, tools dot jackson, and builds mappers through an immutable builder, like JsonMapper dot builder. Its exceptions are unchecked, matching yesterday's advice.

Writing an object is writeValueAsString; reading is readValue with the target class. For a generic type like a list of BookingRecord you pass a TypeReference, the super type token from 1.4. Now you see why it exists.

Three practical points. Creating a mapper is expensive, because it builds and caches serializers, while using one is thread-safe. So build it once and share it; in Spring you inject the auto-configured mapper, so your global settings apply everywhere.

Records map naturally through their components, and java dot time types like Instant and LocalDate are supported out of the box in Jackson 3.

And unknown properties: failing on unknown fields catches typos, but between services it means that when a producer adds a new field, every older consumer breaks. Being a tolerant reader, ignoring unknown fields, is usually the right default between services. We'll come back to schema evolution with Kafka.
