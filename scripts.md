# Create a proposal
```shell
curl -X POST http://localhost:8091/api/proposal \
     -H "Content-Type: application/json" \
     -d '{
         "customer": "new cus",
         "priceTonne": 200,
         "tonnes": 10000,
         "country": "Brasil",
         "proposalValidityDays": 15
     }'
```

# GET a proposal
```shell
curl -X GET http://localhost:8091/api/proposal/1
```





# Consume messages from proposal topic
```shell
docker exec -it kafka-broker \
  /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic proposal \
  --from-beginning
```

# Start keycloak
```shell
docker run -p 127.0.0.1:8080:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.8.2 start-dev
```