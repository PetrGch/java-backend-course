Java has built-in serialization: ObjectOutputStream turns an object graph into bytes, class names included, and ObjectInputStream rebuilds it. It's convenient, and it's one of the biggest security problems in Java's history.

The core problem: deserialization creates instances of any class named in the byte stream, as long as it's on the classpath. Attackers discovered gadget chains: crafted bytes that, while being deserialized, chain together methods of ordinary library classes until they execute arbitrary commands. The famous case in 2015 used Apache Commons Collections, which was on the classpath of countless servers, and it led to remote code execution in many products.

There are more problems. Deserialized objects are created without calling your constructor, so your validation is bypassed. And versioning through serialVersionUID is fragile.

If legacy code must deserialize, Java 9 added ObjectInputFilter. An allow-list filter like this one accepts only the classes you name and rejects everything else. In the lab, a test shows a HashMap being rejected. One nice detail: records are deserialized through their canonical constructor, so their validation does run.

But the real rule is simple. Never deserialize Java-serialized data from outside your trust boundary. For data that crosses services or is stored, use JSON, Protobuf or Avro, which we'll cover with Kafka in Chapter 12.
